package com.orioneee.jimmer

data class HttpRequest(
    val body: String,
    val requestDate: Long,
    val requestMethod: String,
    val url: String,
    val host: String,
    val path: String,
    val requestHeaders: String,
    val requestBody: String,

    val responceStatusCode: Long?,
    val responceStatusMessage: String?,
    val responseDate: Long?,
    val responceHeaders: String?
)
{
    val tookTime: Long = responseDate?.minus(requestDate) ?: 0
}