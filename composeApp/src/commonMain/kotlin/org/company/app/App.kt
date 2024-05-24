package org.company.app

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.orioneee.jimmer.db.JimmerDatabase
import com.orioneee.jimmer.provideDbDriver
import installJimmerInterceptor
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.url
import io.ktor.client.statement.bodyAsText
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.company.app.theme.AppTheme


@Composable
internal fun App() = AppTheme {


    val client = HttpClient()
    client.installJimmerInterceptor()
    val scope = CoroutineScope(Dispatchers.Default)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Button(
            onClick = {
                scope.launch {
                    val res = client.get {
                        url("https://catfact.ninja/fact")
                    }
                    val body = res.bodyAsText()
                    println(body)
                }
            }
        ) {
            Text("Send Request")
        }
        Button(
            onClick = {
                scope.launch {
                    val database = JimmerDatabase(provideDbDriver())
                    database.httpRequestQueries.selectAll().executeAsList().forEach {
                        println("From db: $it")
                    }
                }
            }
        ) {
            Text("Print from db")
        }
    }
}

internal expect fun openUrl(url: String?)