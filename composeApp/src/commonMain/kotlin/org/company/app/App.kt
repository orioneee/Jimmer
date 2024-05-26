package org.company.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.orioneee.jimmer.installJimmer
import installJimmerInterceptor
import io.ktor.client.*
import io.ktor.utils.io.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.company.app.theme.AppTheme
import java.io.IOException


@OptIn(InternalAPI::class)
@Composable
internal fun App() = AppTheme {
    val client = HttpClient()
    client.installJimmerInterceptor()
    val scope = CoroutineScope(Dispatchers.Default)
    val okHttp = OkHttpClient.Builder().installJimmer().build()
    Scaffold {
        Column (
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxSize().padding(it)
        ){
            Button(
                onClick = {
                    val request = Request.Builder()
                        .url("https://orioneeeserver.onrender.com/api/awards/")
                        .post(
                            "Hello, World!".toRequestBody(null)
                        )
                        .build()
                    val response = okHttp.newCall(request).enqueue(object : okhttp3.Callback {
                        override fun onFailure(call: okhttp3.Call, e: IOException) {
                            println(e.message)
                        }

                        override fun onResponse(call: okhttp3.Call, response: okhttp3.Response) {
                            println(response.body?.string())
                        }
                    }
                    )
                }
            ) {
                Text("Send Request")
            }
        }
    }
}

internal expect fun openUrl(url: String?)