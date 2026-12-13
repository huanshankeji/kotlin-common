package com.huanshankeji.web.cors

fun corsAllowedOriginPattern(isHttps: Boolean, host: String, port: Int? = null): String =
    Regex.escape(origin(isHttps, host, port))

fun corsAllowedOriginPattern(isHttps: Boolean, hosts: List<String>, port: Int? = null): String {
    require(hosts.isNotEmpty())
    return origin(isHttps, hosts.joinToString("|", "(?:", ")") { Regex.escape(it) }, port)
}

const val CORS_LOCALHOST_ALL_PORTS_ALLOWED_ORIGIN_PATTERN = "http:\\/\\/localhost(?::\\d+)?"
