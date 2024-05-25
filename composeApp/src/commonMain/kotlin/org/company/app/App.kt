package org.company.app

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import installJimmerInterceptor
import io.ktor.client.HttpClient
import io.ktor.client.request.*
import io.ktor.client.statement.bodyAsText
import io.ktor.http.content.*
import io.ktor.utils.io.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.company.app.theme.AppTheme


@OptIn(InternalAPI::class)
@Composable
internal fun App() = AppTheme {
    val client = HttpClient()
    client.installJimmerInterceptor()
    val scope = CoroutineScope(Dispatchers.Default)
    Column {
        Button(
            onClick = {
                scope.launch {
                    client.post {
                        url("https://orioneeeserver.onrender.com/api/awards/")
                        body = ByteArrayContent("{'name': 'test'}".toByteArray())
                    }.let {
                        println(it.bodyAsText())
                    }
                }
            }
        ) {
            Text("Send Request")
        }
    }
}

internal expect fun openUrl(url: String?)