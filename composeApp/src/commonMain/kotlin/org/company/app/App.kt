package org.company.app

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import installJimmerInterceptor
import io.ktor.client.HttpClient
import io.ktor.client.request.*
import io.ktor.client.statement.bodyAsText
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
                        url("https://catfact.ninja/fact")
                        body = "{\"session\":\"89q2babuud7ilil54tfg8bu412\",\"id\":\"16545\",\"u_name\":\"Перепелюк Данило Павлович\",\"u_login\":\"01-22-050\",\"num_markbook\":\"01-22-156\",\"gr_id\":\"8722\",\"gr_name\":\"1АКІТ-22б\",\"course_num\":2,\"spring\":1,\"sem_num\":4,\"d_id\":\"206\",\"d_name\":\"Факультет інтелектуальних інформаційних технологій та автоматизації\",\"email\":\"\",\"dob\":null,\"photo_url\":\"https://iq.vntu.edu.ua/b06175/getfile.php?stud_id=16545\",\"spec_id\":\"4682\",\"f_id\":\"206\",\"iq_sid\":\"89q2babuud7ilil54tfg8bu412\"}"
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