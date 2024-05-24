package org.company.app

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.cash.sqldelight.Query.Listener
import com.orioneee.jimmer.HttpRequest
import com.orioneee.jimmer.HttpRequestRepo
import com.orioneee.jimmer.db.JimmerDatabase
import com.orioneee.jimmer.provideDbDriver
import installJimmerInterceptor
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.url
import io.ktor.client.statement.bodyAsText
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import org.company.app.theme.AppTheme

@Composable
fun DisplayTookTime(request: HttpRequest) {
    if (request.tookTime != null) {
        Text("${request.tookTime} ms")
    } else {
        var took by remember { mutableStateOf(0L) }
        LaunchedEffect(request.requestDate) {
            while (true) {
                took = Clock.System.now().toEpochMilliseconds() - request.requestDate
                delay(20)
            }
        }
        Text("$took ms")
    }
}

@Composable
internal fun App() = AppTheme {
    val database = remember { JimmerDatabase(provideDbDriver()) }
    val repo = HttpRequestRepo(database)
    val state by HttpRequestRepo.allRequests.collectAsState()
    val client = HttpClient()
    client.installJimmerInterceptor()
    val scope = CoroutineScope(Dispatchers.Default)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row {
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
                        repo.clear()
                    }
                }
            ) {
                Text("Clear")
            }
        }
        state.forEach {
            ListItem(
                headlineContent = {
                    Text(it.requestMethod.uppercase() + " " + it.path)
                },
                leadingContent = {
                    Text(it.responceStatusCode.toString())
                },
                supportingContent = {
                    Column {
                        Text(it.host)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(it.sendedAt)
                            DisplayTookTime(it)
                            Text("${it.bodySizeInKb} kb")
                        }
                    }
                },
            )
            HorizontalDivider()
        }
    }
}

internal expect fun openUrl(url: String?)