package tr.nobet.tv.core

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import javax.crypto.KeyGenerator

private fun box(): SecretBox {
    val key = KeyGenerator.getInstance("AES").apply { init(256) }.generateKey()
    return SecretBox { key }
}

class StorageTest {
    @get:Rule val folder = TemporaryFolder()

    private fun camera(id: String = "1", password: String = "", url: String = "rtsp://10.0.0.2/s") =
        Camera(id = id, name = "Kapı $id", mainUrl = url, username = "admin", passwordEnc = password)

    private fun <T> withStore(file: File, migrator: ConfigMigrator = ConfigMigrator(), use: suspend (ConfigStore) -> T): T =
        runBlocking {
            val job = Job()
            try {
                use(ConfigStore(file, CoroutineScope(Dispatchers.IO + job), migrator))
            } finally {
                job.cancelAndJoin()
            }
        }

    @Test fun secretBoxRoundTripAndTampering() {
        val box = box()
        val sealed = box.seal("p@:/#% şifre")
        assertFalse(sealed.contains("şifre"))
        assertNotEquals(sealed, box.seal("p@:/#% şifre"))
        assertEquals("p@:/#% şifre", box.open(sealed))
        assertNull(box().open(sealed))
        assertNull(box.open("bozuk"))
        assertEquals("", box.open(""))
    }

    @Test fun configSurvivesRestart() {
        val file = File(folder.root, "config.json")
        withStore(file) { store -> store.update { it.copy(cameras = listOf(camera())) } }
        assertEquals("Kapı 1", withStore(file) { it.current() }.cameras.single().name)
    }

    @Test fun corruptFileIsKeptAsideAndReplaced() {
        val file = File(folder.root, "config.json").apply { writeText("{yarım") }
        assertEquals(AppConfig(), withStore(file) { it.current() })
        assertEquals("{yarım", File(file.path + ".bozuk").readText())
    }

    @Test fun migratesOlderSchemaStepByStep() {
        val file = File(folder.root, "config.json").apply {
            writeText("""{"schema":0,"list":[{"id":"1","name":"Eski","mainUrl":"rtsp://10.0.0.2/s"}],"bilinmeyen":1}""")
        }
        val migrator = ConfigMigrator(
            steps = mapOf(0 to { old: JsonObject -> JsonObject(old + ("cameras" to (old["list"] as JsonArray)) + ("schema" to JsonPrimitive(1))) }),
        )
        assertEquals("Eski", withStore(file, migrator) { it.current() }.cameras.single().name)
    }

    @Test fun newerSchemaIsNotSilentlyOverwritten() {
        val text = """{"schema":99,"cameras":[]}"""
        val file = File(folder.root, "config.json").apply { writeText(text) }
        withStore(file) { it.current() }
        assertEquals(text, File(file.path + ".bozuk").readText())
    }

    @Test fun backupNeverContainsPasswords() {
        val device = box()
        val config = AppConfig(cameras = listOf(camera(password = device.seal("cok-gizli"))))
        val text = Backup.export(config)
        assertFalse(text.contains("cok-gizli"))
        assertFalse(text.contains(config.cameras[0].passwordEnc))
        // Aynı sunucudaki kameranın şifresi korunur, başka sunucuya taşınmaz.
        assertEquals(config.cameras[0].passwordEnc, Backup.restore(config, text).cameras[0].passwordEnc)
        val moved = text.replace("10.0.0.2", "10.0.0.66")
        assertEquals("", Backup.restore(config, moved).cameras[0].passwordEnc)
    }

    @Test(expected = BackupException::class) fun rejectsForeignFile() {
        Backup.restore(AppConfig(), """{"a":1}""")
    }

    @Test fun crashGuardTripsAfterThreeQuickDeaths() {
        var now = 1_000_000L
        val guard = CrashGuard(File(folder.root, "marks")) { now }
        repeat(2) { guard.starting(); now += 1_000 }
        assertFalse(guard.safeMode)
        guard.starting()
        assertTrue(guard.safeMode)
        now += CrashGuard.WINDOW_MS + 1
        assertFalse(guard.safeMode)
        repeat(3) { guard.starting() }
        guard.stable()
        assertFalse(guard.safeMode)
    }

    @Test fun logSurvivesRestartAndRotates() {
        val file = File.createTempFile("gunluk", ".txt").apply { delete() }
        LogBuffer(file = file).add("ilk rtsp://admin:gizli@10.0.0.2/s")
        val again = LogBuffer(file = file, maxFileBytes = 10)
        assertTrue(again.dump().contains("ilk"))
        again.add("ikinci")
        assertTrue(File(file.path + ".1").readText().contains("ilk"))
        assertFalse(file.readText().contains("gizli"))
        assertTrue(LogBuffer(file = file).dump().let { "ilk" in it && "ikinci" in it })
        file.delete()
        File(file.path + ".1").delete()
    }

    @Test fun logIsMaskedAndBounded() {
        val log = LogBuffer(capacity = 3)
        repeat(5) { log.add("satır $it rtsp://admin:gizli@10.0.0.2/s") }
        val dump = log.dump()
        assertFalse(dump.contains("gizli"))
        assertEquals(3, dump.trim().lines().size)
    }
}
