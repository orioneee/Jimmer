package com.orioneee.jimmer

import com.orioneee.jimmer.db.HttpRequests
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant.Companion.fromEpochMilliseconds
import kotlinx.datetime.format
import kotlinx.datetime.format.DateTimeComponents
import kotlinx.datetime.format.FormatStringsInDatetimeFormats
import kotlinx.datetime.format.byUnicodePattern

data class HttpRequest(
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
    val responceHeaders: String?,
    val responceBody: String?
)
{
    val tookTime: Long? = responseDate?.minus(requestDate)
    val bodySizeInKb: Double = responceBody?.length?.div(1024.0) ?: 0.0
    @OptIn(FormatStringsInDatetimeFormats::class)
    val sendedAt: String
        get() {
            val date = fromEpochMilliseconds(requestDate)
            val format = DateTimeComponents.Format {
                byUnicodePattern("HH:mm:ss")
            }
            return date.format(format)
        }


    companion object{
        fun from(res: HttpRequests): HttpRequest {
            return HttpRequest(
                requestDate = res.requestDate,
                requestMethod = res.requestMethod,
                url = res.url,
                host = res.host,
                path = res.path,
                requestHeaders = res.requestHeaders,
                requestBody = res.requestBody,
                responceStatusCode = res.responceStatusCode,
                responceStatusMessage = res.responceStatusMessage,
                responseDate = res.responseDate,
                responceHeaders = res.responceHeaders,
                responceBody = res.responseBody
            )
        }
    }
}