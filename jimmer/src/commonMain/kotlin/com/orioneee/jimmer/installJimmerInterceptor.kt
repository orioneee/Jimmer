import com.orioneee.jimmer.private.procesKtorRequest
import com.orioneee.jimmer.private.room.HttpRequest
import com.orioneee.jimmer.private.room.HttpRequestRepo
import com.orioneee.jimmer.private.room.JimmerDatabase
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
import com.orioneee.jimmer.private.room.BodyType
import kotlin.text.String


fun HttpClient.installJimmerInterceptor() {
    plugin(SaveBodyPlugin)
    plugin(HttpSend).intercept { request ->
        procesKtorRequest(request, ::execute)
    }
}