package com.orioneee.jimmer

import kotlinx.coroutines.runBlocking
import kotlinx.datetime.Clock
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import room.HttpRequestRepo
import room.JimmerDatabase

fun OkHttpClient.Builder.installJimmer(): OkHttpClient.Builder {
    addInterceptor(
        object : Interceptor {
            override fun intercept(chain: Interceptor.Chain): Response {
                val original = chain.request()
                val repository = HttpRequestRepo(JimmerDatabase.getDataBase())
                val requestMethod = original.method
                val headers = original.headers.joinToString("\n") { "${it.first}: ${it.second}" }
                val requestBody = original.body?.toString()
                val requestBodyType = requestBody?.let { "ByteArrayContent" } ?: "NoContent"
                val time = Clock.System.now().toEpochMilliseconds()
                println("Body: $requestBody type: $requestBodyType")
                val httpRequest = room.HttpRequest(
                    requestDate = time,
                    requestMethod = requestMethod,
                    url = original.url.toString(),
                    host = original.url.host,
                    path = original.url.encodedPath,
                    requestHeaders = headers,
                    requestBody = requestBody ?: "",
                    requestBodyType = room.BodyType.fromString(requestBodyType),
                    responceStatusCode = null,
                    responseDate = null,
                    responceHeaders = null,
                    responceBody = null
                )

                val id = runBlocking {
                    repository.insert(httpRequest)
                }
                val response = chain.proceed(original)
                val body = response.body?.string()
                val contentType = response.body?.contentType()
                val responceStatusCode = response.code
                val responceHeaders = response.headers.joinToString("\n") { "${it.first}: ${it.second}" }
                id?.let {
                    runBlocking {
                        repository.updateResponce(
                            insertedId = it,
                            statusCode = responceStatusCode.toLong(),
                            responseDate = Clock.System.now().toEpochMilliseconds(),
                            responceHeaders = responceHeaders,
                            responceBody = body
                        )
                    }
                }
                return response.newBuilder()
                    .headers(response.headers)
                    .body(body?.let { okhttp3.ResponseBody.create(contentType, it) })
                    .build()
            }
        }
    )
    return this

}