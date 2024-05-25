import com.orioneee.jimmer.Builder
import com.orioneee.jimmer.db.HttpRequests
import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpSend
import io.ktor.client.plugins.SaveBodyPlugin
import io.ktor.client.plugins.plugin
import io.ktor.client.statement.bodyAsText
import io.ktor.http.*
import io.ktor.util.toMap
import kotlinx.datetime.Clock
import room.HttpRequestRepositoty


fun HttpClient.installJimmerInterceptor() {
    val repositoty = HttpRequestRepositoty(Builder.getDataBase())
    plugin(SaveBodyPlugin)
    plugin(HttpSend).intercept { request ->
        try {
            val url = request.url.toString()
            val requestMethod = request.method.value
            val buildet = request.build()
            val bode = buildet.body
            val requestBody = bode.toString() ?: ""
            println("Body: $requestBody type: ${request.bodyType}")
            val requestHeaders = request.headers.build().toMap().map {
                "${it.key}: ${it.value.joinToString(", ")}"
            }.joinToString("\n")
            val time = Clock.System.now().toEpochMilliseconds()
            val httpRequest = HttpRequests(
                requestDate = time,
                requestMethod = requestMethod,
                url = url,
                host = request.url.host,
                path = request.url.encodedPath,
                requestHeaders = requestHeaders,
                requestBody = requestBody.toString(),
                responseStatusCode = null,
                responseStatusMessage = null,
                responseDate = null,
                responseHeaders = null,
                responseBody = null,
                id = 0
            )
            val id = repositoty.upsert(httpRequest)
            println("Inserted id: $id")
            val response = execute(request)
            val responseBody = response.response.bodyAsText()
            val responseTime = Clock.System.now().toEpochMilliseconds()
            id.let {
                repositoty.updateResponce(
                    statusCode = response.response.status.value.toLong(),
                    statusMessage = response.response.status.description,
                    responseDate = responseTime,
                    headers = response.response.headers.toMap().map {
                        "${it.key}: ${it.value.joinToString(", ")}"
                    }.joinToString("\n"),
                    body = responseBody,
                    id = it
                )
            }
            response
        } catch (e: Exception) {
            throw e
        }
    }
}