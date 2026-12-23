package tr.nobet.tv.core

/**
 * Günlüğe ya da ekrana gidecek her metinden kimlik bilgisini siler.
 * Kararsız durumda fazla maskelemeyi seçer.
 */
object Mask {
    // Şifre kodlanmamış '@' veya '/' içerebilir: son '@' işaretine kadar her şey gizlenir.
    private val userInfo = Regex("""((?i:rtsps?)://)\S*@""")
    private val secretParam = Regex("""(?i)\b(user|username|usr|pass|password|passwd|pwd|auth|token)=[^&\s]*""")
    private val authHeader = Regex("""(?i)\b(Authorization:\s*)[^\r\n]+""")

    fun text(value: String?): String {
        if (value == null) return ""
        return value
            .replace(userInfo, "$1***@")
            .replace(secretParam, "$1=***")
            .replace(authHeader, "$1***")
    }
}
