package tr.nobet.tv.core

import androidx.datastore.core.CorruptionException
import androidx.datastore.core.DataStore
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.core.Serializer
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.io.File
import java.io.InputStream
import java.io.OutputStream

/** Eski şema sürümlerini adım adım güncel sürüme taşır. */
class ConfigMigrator(
    private val target: Int = AppConfig.SCHEMA,
    /** Anahtar: kaynak sürüm; değer: bir sonraki sürüme dönüşüm. */
    private val steps: Map<Int, (JsonObject) -> JsonObject> = emptyMap(),
) {
    fun migrate(input: JsonObject): JsonObject {
        var version = input["schema"]?.jsonPrimitive?.intOrNull ?: error("schema yok")
        check(version <= target) { "Veri daha yeni bir sürümden: $version" }
        var data = input
        while (version < target) {
            data = (steps[version] ?: error("$version için geçiş yok"))(data)
            version++
        }
        return data
    }
}

class ConfigSerializer(private val migrator: ConfigMigrator = ConfigMigrator()) : Serializer<AppConfig> {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true; coerceInputValues = true }

    override val defaultValue = AppConfig()

    override suspend fun readFrom(input: InputStream): AppConfig = try {
        val tree = json.parseToJsonElement(input.readBytes().decodeToString()).jsonObject
        json.decodeFromJsonElement(AppConfig.serializer(), migrator.migrate(tree))
            .copy(schema = AppConfig.SCHEMA)
    } catch (e: Exception) {
        throw CorruptionException("Ayar dosyası okunamadı", e)
    }

    override suspend fun writeTo(t: AppConfig, output: OutputStream) {
        output.write(json.encodeToString(AppConfig.serializer(), t).toByteArray())
    }
}

/**
 * Kalıcı ayarlar. DataStore yeni dosyayı yazıp eskisinin yerine taşır; elektrik kesintisinde
 * ya eski ya yeni sürüm kalır. Okunamayan dosya silinmeden kenara kopyalanır.
 */
class ConfigStore(file: File, scope: CoroutineScope, migrator: ConfigMigrator = ConfigMigrator()) {
    private val store: DataStore<AppConfig> = DataStoreFactory.create(
        serializer = ConfigSerializer(migrator),
        corruptionHandler = ReplaceFileCorruptionHandler {
            runCatching { file.copyTo(File(file.path + ".bozuk"), overwrite = true) }
            AppConfig()
        },
        scope = scope,
        produceFile = { file },
    )

    val config: Flow<AppConfig> = store.data

    suspend fun current(): AppConfig = store.data.first()

    suspend fun update(change: (AppConfig) -> AppConfig): AppConfig = store.updateData(change)
}
