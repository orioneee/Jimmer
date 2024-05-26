import room.HttpRequest
import room.HttpRequestRepo
import room.JimmerDatabase
import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpSend
import io.ktor.client.plugins.SaveBodyPlugin
import io.ktor.client.plugins.plugin
import io.ktor.client.statement.bodyAsText
import io.ktor.http.*
import io.ktor.http.content.*
import io.ktor.util.toMap
import io.ktor.utils.io.core.*
import kotlinx.datetime.Clock
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import room.BodyType
import kotlin.text.String


fun HttpClient.installJimmerInterceptor() {
    val repositoty = HttpRequestRepo(JimmerDatabase.getDataBase())
    plugin(SaveBodyPlugin)
    plugin(HttpSend).intercept { request ->
        try {
            val url = request.url.toString()
            val requestMethod = request.method.value
            val buildet = request.build()
            val bodyType: BodyType
            val bodyData: String? = when (buildet.body) {
                is OutgoingContent.ByteArrayContent -> {
                    bodyType = BodyType.ByteArrayContent
                    (buildet.body as? OutgoingContent.ByteArrayContent)?.bytes()?.toString(Charsets.UTF_8)
                }

                is OutgoingContent.NoContent -> {
                    bodyType = BodyType.NoContent
                    null
                }

                is OutgoingContent.ProtocolUpgrade -> {
                    bodyType = BodyType.ProtocolUpgrade
                    null
                }

                is OutgoingContent.ReadChannelContent -> {
                    bodyType = BodyType.ReadChannelContent
                    null
                }

                is OutgoingContent.WriteChannelContent -> {
                    bodyType = BodyType.WriteChannelContent
                    null
                }
            }
            println("Body: $bodyData type: ${request.bodyType}")
            val requestHeaders = request.headers.build().toMap().map {
                "${it.key}: ${it.value.joinToString(", ")}"
            }.joinToString("\n")
            val time = Clock.System.now().toEpochMilliseconds()
            val httpRequest = HttpRequest(
                requestDate = time,
                requestMethod = requestMethod,
                url = url,
                host = request.url.host,
                path = request.url.encodedPath,
                requestHeaders = requestHeaders,
                requestBody = bodyData ?: "",
                requestBodyType = bodyType,

                responceStatusCode = null,
                responseDate = null,
                responceHeaders = null,
                responceBody = null
            )
            val id = repositoty.insert(httpRequest)
            println("Inserted id: $id")
            val response = execute(request)
            val responseBody = response.response.bodyAsText()
            val responseTime = Clock.System.now().toEpochMilliseconds()
            id?.let {
                repositoty.updateResponce(
                    statusCode = response.response.status.value.toLong(),
                    responseDate = responseTime,
                    responceHeaders = response.response.headers.toMap().map {
                        "${it.key}: ${it.value.joinToString(", ")}"
                    }.joinToString("\n"),
                    responceBody = responseBody,
                    insertedId = it
                )
            }
            response
        } catch (e: Exception) {
            throw e
        }
    }
}