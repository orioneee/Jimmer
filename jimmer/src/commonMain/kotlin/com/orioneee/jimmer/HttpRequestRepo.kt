package com.orioneee.jimmer

import com.orioneee.jimmer.db.HttpRequestQueries

class HttpRequestRepo (
    private val httpRequestQueries: HttpRequestQueries
){
    fun insert(httpRequest: HttpRequest) {
        httpRequestQueries.upsertItem(
            body = httpRequest.body,
            requestDate = httpRequest.requestDate,
            requestMethod = httpRequest.requestMethod,
            url = httpRequest.url,
            host = httpRequest.host,
            path = httpRequest.path,
            requestHeaders = httpRequest.requestHeaders,
            requestBody = httpRequest.requestBody,
            responceStatusCode = httpRequest.responceStatusCode,
            responceStatusMessage = httpRequest.responceStatusMessage,
            responseDate = httpRequest.responseDate,
            responceHeaders = httpRequest.responceHeaders
        )
    }

    suspend fun getAll(): List<HttpRequest> {
        val list = httpRequestQueries.selectAll().executeAsList()
        return list.map {
            HttpRequest(
                body = it.body,
                requestDate = it.requestDate,
                requestMethod = it.requestMethod,
                url = it.url,
                host = it.host,
                path = it.path,
                requestHeaders = it.requestHeaders,
                requestBody = it.requestBody,
                responceStatusCode = it.responceStatusCode,
                responceStatusMessage = it.responceStatusMessage,
                responseDate = it.responseDate,
                responceHeaders = it.responceHeaders
            )
        }
    }
}