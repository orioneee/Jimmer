package com.orioneee.jimmer

import app.cash.sqldelight.Query
import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.orioneee.jimmer.db.HttpRequestQueries
import com.orioneee.jimmer.db.HttpRequests
import com.orioneee.jimmer.db.JimmerDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class HttpRequestRepo(
    private val database: JimmerDatabase
) {
    private val httpRequestQueries: HttpRequestQueries = database.httpRequestQueries

    suspend fun clear() {
        database.transaction {
            httpRequestQueries.clear()
        }
        updateAllRequests()
    }

    init {
        CoroutineScope(Dispatchers.Default).launch {
            updateAllRequests()
        }
    }

    val testFlow = httpRequestQueries.selectAll().asFlow().mapToList(Dispatchers.Default)

    suspend fun insert(httpRequest: HttpRequest): Long? {
        val r = database.transactionWithResult {
            httpRequestQueries.upsertItem(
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
                responceHeaders = httpRequest.responceHeaders,
                responseBody = httpRequest.responceBody
            )
            httpRequestQueries.lastId().executeAsOneOrNull()?.MAX
        }
        updateAllRequests()
        return r
    }

    suspend fun getAll(): List<HttpRequest> {
        val list = httpRequestQueries.selectAll().executeAsList()
        return list.map {
            HttpRequest(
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
                responceHeaders = it.responceHeaders,
                responceBody = it.responseBody
            )
        }
    }

    suspend fun updateResponce(
        statusCode: Long,
        statusMessage: String,
        responseDate: Long,
        responceHeaders: String,
        responceBody: String,

        insertedId: Long
    ) {
        httpRequestQueries.updateResponce(
            responceStatusCode = statusCode,
            responceStatusMessage = statusMessage,
            responseDate = responseDate,
            responceHeaders = responceHeaders,
            responseBody = responceBody,
            id = insertedId
        )
        updateAllRequests()
    }

    private suspend fun updateAllRequests() {
        _allRequests.emit(getAll())
    }

    companion object {
        private val _allRequests = MutableStateFlow<List<HttpRequest>>(emptyList())
        val allRequests: StateFlow<List<HttpRequest>> = _allRequests
    }
}