package com.ismartcoding.plain.lib

object UrlHelper {
    const val SOURCE_CODE_URL = "https://github.com/Maravid26/trasvase-app"

    /**
     * Build `scheme://host[:port][/path]`. The port is omitted when it is the
     * scheme default (http: 80, https/wss: 443).
     */
    fun buildUrl(scheme: String, host: String, port: Int, path: String = ""): String {
        val portPart = if ((scheme == "http" && port == 80) || (scheme == "https" || scheme == "wss") && port == 443) "" else ":$port"
        val authority = if (host.contains(':')) "[$host]" else host
        return "$scheme://$authority$portPart$path"
    }

    fun getPolicyUrl(): String {
        return "$SOURCE_CODE_URL/blob/main/PRIVACY.md"
    }

    fun getTermsUrl(): String {
        return "$SOURCE_CODE_URL/blob/main/TERMS.md"
    }
}
