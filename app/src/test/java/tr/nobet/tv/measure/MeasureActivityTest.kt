package tr.nobet.tv.measure

import android.content.Intent
import android.os.Looper
import android.util.Base64
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLog

/** Hedef kutunun API düzeyinde ölçüm ekranının çökmeden açılıp kapandığını denetler. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29], qualifiers = "w1280dp-h720dp-mdpi")
class MeasureActivityTest {

    @Test fun startsFourPlayersAndReleasesThem() {
        val urls = List(4) { "rtsp://user:s3cr%40t@127.0.0.1:1/s$it" }.joinToString("\n")
        val intent = Intent(RuntimeEnvironment.getApplication(), MeasureActivity::class.java)
            .putExtra("layout", "QUAD")
            .putExtra("urls", Base64.encodeToString(urls.toByteArray(), Base64.DEFAULT))
        val controller = Robolectric.buildActivity(MeasureActivity::class.java, intent).setup().visible()
        repeat(60) {
            shadowOf(Looper.getMainLooper()).idle()
            Thread.sleep(50)
        }
        controller.pause().stop().destroy()

        val logs = ShadowLog.getLogsForTag("NobetOlcum").joinToString("\n") { it.msg }
        assertTrue(logs, logs.contains("\"kind\":\"start\""))
        assertTrue(logs, logs.contains("\"streams\":4"))
        assertTrue(logs, logs.contains("\"kind\":\"error\""))
        assertTrue("Günlükte şifre var:\n$logs", !logs.contains("s3cr"))
    }

    @Test fun opensWithoutStreams() {
        Robolectric.buildActivity(MeasureActivity::class.java).setup().pause().stop().destroy()
    }
}
