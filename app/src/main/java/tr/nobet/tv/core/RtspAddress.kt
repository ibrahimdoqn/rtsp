package tr.nobet.tv.core

/** Yapıştırılan bir RTSP adresinin ayrılmış hâli. */
data class RtspAddress(
    val secure: Boolean,
    val host: String,
    val port: Int,
    /** '/' ile başlar ya da boştur; sorgu kısmını da içerir. */
    val path: String,
    val username: String = "",
    val password: String = "",
) {
    /** Kimlik bilgisi olmayan adres. */
    val bare: String
        get() {
            val h = if (':' in host) "[$host]" else host
            val p = if (port == defaultPort(secure)) "" else ":$port"
            return "${if (secure) "rtsps" else "rtsp"}://$h$p$path"
        }

    companion object {
        fun defaultPort(secure: Boolean) = if (secure) 322 else 554

        private val hostPort = Regex("""^(\[[0-9A-Fa-f:.]+]|[A-Za-z0-9._-]+)(?::(\d{1,5}))?(?=[/?#]|$)""")

        /** Geçersizse null. Şifre kodlanmamış `@ : / # %` içerebilir. */
        fun parse(text: String): RtspAddress? {
            val input = text.trim()
            val scheme = input.substringBefore("://", "").lowercase()
            if (scheme != "rtsp" && scheme != "rtsps") return null
            val rest = input.substring(scheme.length + 3)
            if (rest.any { it.isWhitespace() || it.isISOControl() }) return null

            var userInfo: String? = null
            var remainder = rest
            val authority = rest.takeWhile { it != '/' && it != '?' && it != '#' }
            // İlk parçadaki '@' geçerli bir sunucuyla devam etmiyorsa şifrenin içindedir.
            val inAuthority = authority.lastIndexOf('@')
            val at = if (inAuthority >= 0 && hostPort.find(rest.substring(inAuthority + 1)) != null) inAuthority
            else userInfoEnd(rest, authority)
            if (at >= 0) {
                userInfo = rest.substring(0, at)
                remainder = rest.substring(at + 1)
            }

            val match = hostPort.find(remainder) ?: return null
            val secure = scheme == "rtsps"
            val port = match.groupValues[2].ifEmpty { null }?.toInt() ?: defaultPort(secure)
            if (port !in 1..65535) return null
            val host = match.groupValues[1].removeSurrounding("[", "]")
            val path = remainder.substring(match.value.length).substringBefore('#')
            return RtspAddress(
                secure, host, port, path,
                username = percentDecode(userInfo?.substringBefore(':') ?: ""),
                password = percentDecode(userInfo?.substringAfter(':', "") ?: ""),
            )
        }

        /**
         * Şifrede kodlanmamış '/', '?' veya '#' varsa '@' ilk parçanın dışında kalır.
         * İlk parça tek başına geçerli bir sunucu gibi duruyorsa (noktalı ad veya IP)
         * '@' yola aittir.
         */
        private fun userInfoEnd(rest: String, authority: String): Int {
            val asHost = hostPort.find(authority)
            if (asHost != null && ('.' in asHost.groupValues[1] || asHost.groupValues[1].startsWith("["))) return -1
            var at = rest.lastIndexOf('@')
            while (at >= 0) {
                if (hostPort.find(rest.substring(at + 1)) != null) return at
                at = rest.lastIndexOf('@', at - 1)
            }
            return -1
        }

        /** Yalnızca geçerli %XX dizilerini çözer; tek başına '%' olduğu gibi kalır. */
        fun percentDecode(value: String): String {
            if ('%' !in value) return value
            val out = java.io.ByteArrayOutputStream()
            var i = 0
            while (i < value.length) {
                val hex = if (value[i] == '%' && i + 2 < value.length) value.substring(i + 1, i + 3) else null
                val byte = hex?.takeIf { h -> h.all { it.digitToIntOrNull(16) != null } }?.toInt(16)
                if (byte != null) {
                    out.write(byte)
                    i += 3
                } else {
                    val n = Character.charCount(value.codePointAt(i))
                    out.write(value.substring(i, i + n).toByteArray())
                    i += n
                }
            }
            return out.toString("UTF-8")
        }

        fun percentEncode(value: String): String = buildString {
            for (b in value.toByteArray()) {
                val c = (b.toInt() and 0xff).toChar()
                if (c in 'a'..'z' || c in 'A'..'Z' || c in '0'..'9' || c in "-._~") append(c)
                else append('%').append("%02X".format(b.toInt() and 0xff))
            }
        }

        /** Oynatıcıya verilecek, kimlik bilgisi yüzde kodlanmış adres. Şema her zaman rtsp. */
        fun playbackUrl(url: String, username: String, password: String): String? {
            val a = parse(url) ?: return null
            val h = if (':' in a.host) "[${a.host}]" else a.host
            val user = if (username.isEmpty()) "" else "${percentEncode(username)}:${percentEncode(password)}@"
            return "rtsp://$user$h:${a.port}${a.path}"
        }
    }
}
