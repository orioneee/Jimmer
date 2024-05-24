import androidx.compose.runtime.collectAsState
import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.db.SqlDriver
import com.orioneee.jimmer.HttpRequest
import com.orioneee.jimmer.HttpRequestRepo
import com.orioneee.jimmer.db.JimmerDatabase
import com.orioneee.jimmer.provideDbDriver
import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpSend
import io.ktor.client.plugins.SaveBodyPlugin
import io.ktor.client.plugins.plugin
import io.ktor.client.statement.bodyAsText
import io.ktor.http.*
import io.ktor.util.toMap
import kotlinx.datetime.Clock

fun getDataBase(driver: SqlDriver) = JimmerDatabase(driver)

fun HttpClient.installJimmerInterceptor() {
    val driver = provideDbDriver()
    val database = getDataBase(driver)
    val repositoty = HttpRequestRepo(database)
    plugin(SaveBodyPlugin)
    plugin(HttpSend).intercept { request ->
        try {
            val url = request.url.toString()
            val requestMethod = request.method.value
            val requestBody = request.body
            println("Request: $requestMethod $url body size: ${requestBody.toString().length}")
            val time = Clock.System.now().toEpochMilliseconds()
            val httpRequest = HttpRequest(
                requestDate = time,
                requestMethod = requestMethod,
                url = url,
                host = request.url.host,
                path = request.url.encodedPath,
                requestHeaders = request.headers.toString(),
                requestBody = requestBody.toString(),

                responceStatusCode = null,
                responceStatusMessage = null,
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
                    statusMessage = response.response.status.description,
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