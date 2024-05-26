package com.orioneee.jimmer.private

import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.http.content.*
import io.ktor.util.*
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.Clock
import okhttp3.Interceptor
import okhttp3.Response
import com.orioneee.jimmer.private.room.BodyType
import com.orioneee.jimmer.private.room.HttpRequest
import com.orioneee.jimmer.private.room.HttpRequestRepo
import com.orioneee.jimmer.private.room.JimmerDatabase

internal suspend fun procesKtorRequest(
    request: HttpRequestBuilder,
    onExecute: suspend (request: HttpRequestBuilder) -> HttpClientCall
): HttpClientCall {
    var respId: Long? = null
    val repositoty = HttpRequestRepo(JimmerDatabase.getDataBase())
    try {
        val url = request.url.toString()
        val requestMethod = request.method.value
        val buildet = request.build()
        val bodyType: BodyType
        val bodyData: String? = when (buildet.body) {
            is OutgoingContent.ByteArrayContent -> {
                bodyType = BodyType.ByteArrayContent
                (buildet.body as? OutgoingContent.ByteArrayContent)?.bytes()
                    ?.toString(Charsets.UTF_8)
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
            responceBody = null,
            errorMessage = null
        )
        respId = repositoty.insert(httpRequest)
        respId?.let {
            onRequestUpdate(httpRequest.copy(id = it))
        }
        val response = onExecute(request)
        val responseBody = response.response.bodyAsText()
        val responseTime = Clock.System.now().toEpochMilliseconds()
        respId?.let {
            repositoty.updateResponce(
                statusCode = response.response.status.value.toLong(),
                responseDate = responseTime,
                responceHeaders = response.response.headers.toMap().map {
                    "${it.key}: ${it.value.joinToString(", ")}"
                }.joinToString("\n"),
                responceBody = responseBody,
                insertedId = it
            )
            repositoty.getRequestByIdNl(it)?.let {
                onRequestUpdate(it)
            }
        }
        return response
    } catch (e: Exception) {
        println("Error: ${e.message}")
        respId?.let {
            repositoty.updateErrorMessage(it, e.message ?: "Unknown error")
        }
        throw e
    }
}

internal class OkHttp3Interceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        var respId: Long? = null
        val repository = HttpRequestRepo(JimmerDatabase.getDataBase())
        try {
            val original = chain.request()
            val requestMethod = original.method
            val headers = original.headers.joinToString("\n") { "${it.first}: ${it.second}" }
            val requestBody = original.body?.toString()
            val requestBodyType = requestBody?.let { "ByteArrayContent" } ?: "NoContent"
            val time = Clock.System.now().toEpochMilliseconds()
            val httpRequest = HttpRequest(
                requestDate = time,
                requestMethod = requestMethod,
                url = original.url.toString(),
                host = original.url.host,
                path = original.url.encodedPath,
                requestHeaders = headers,
                requestBody = requestBody ?: "",
                requestBodyType = BodyType.fromString(requestBodyType),

                responceStatusCode = null,
                responseDate = null,
                responceHeaders = null,
                responceBody = null,
                errorMessage = null
            )

            respId= runBlocking {
                repository.insert(httpRequest)
            }
            respId?.let {
                runBlocking {
                    onRequestUpdate(httpRequest.copy(id = it))
                }
            }
            val response = chain.proceed(original)
            Thread.sleep(5000)
            throw RuntimeException("Test")
            val body = response.body?.string()
            val contentType = response.body?.contentType()
            val responceStatusCode = response.code
            val responceHeaders =
                response.headers.joinToString("\n") { "${it.first}: ${it.second}" }
            respId?.let {
                runBlocking {
                    repository.updateResponce(
                        insertedId = it,
                        statusCode = responceStatusCode.toLong(),
                        responseDate = Clock.System.now().toEpochMilliseconds(),
                        responceHeaders = responceHeaders,
                        responceBody = body
                    )
                    repository.getRequestByIdNl(it)?.let {
                        onRequestUpdate(it)
                    }
                }
            }
            return response.newBuilder()
                .headers(response.headers)
                .body(body?.let { okhttp3.ResponseBody.create(contentType, it) })
                .build()
        } catch (e: Exception) {
            respId?.let {
                runBlocking {
                    repository.updateErrorMessage(it, e.message ?: "Unknown error")
                }
            }
            throw e
        }
    }
}

internal expect suspend fun onRequestUpdate(request: HttpRequest)