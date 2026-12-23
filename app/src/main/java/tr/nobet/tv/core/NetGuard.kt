package tr.nobet.tv.core

import java.net.InetAddress

/** Yerel ağ dışından ve yabancı adlarla gelen istekleri eler. */
object NetGuard {
    private val ipv4 = Regex("""^(\d{1,3}\.){3}\d{1,3}$""")

    /** Yalnızca IP yazımı kabul edilir; ad çözümlemesi yapılmaz. */
    private fun literal(address: String): InetAddress? {
        val a = address.removeSurrounding("[", "]").substringBefore('%')
        if (!ipv4.matches(a) && ':' !in a) return null
        return runCatching { InetAddress.getByName(a) }.getOrNull()
    }

    fun isLocal(address: String): Boolean {
        val ip = literal(address) ?: return false
        if (ip.isLoopbackAddress || ip.isLinkLocalAddress || ip.isSiteLocalAddress) return true
        // IPv6 benzersiz yerel adresler (fc00::/7).
        return ip.address.size == 16 && (ip.address[0].toInt() and 0xfe) == 0xfc
    }

    /** DNS yeniden bağlama saldırısına karşı: Host yalnızca yerel bir IP ya da localhost olabilir. */
    fun hostAllowed(host: String?, port: Int): Boolean {
        if (host.isNullOrEmpty()) return false
        val name: String
        val given: String
        if (host.startsWith("[")) {
            name = host.substringBefore(']') + "]"
            given = host.substringAfter(']').removePrefix(":")
        } else {
            name = host.substringBefore(':')
            given = host.substringAfter(':', "")
        }
        if (given.isNotEmpty() && given.toIntOrNull() != port) return false
        if (given.isEmpty() && port != 80) return false
        return name.equals("localhost", ignoreCase = true) || isLocal(name)
    }

    fun originAllowed(origin: String?, host: String): Boolean = origin == null || origin == "http://$host"
}
