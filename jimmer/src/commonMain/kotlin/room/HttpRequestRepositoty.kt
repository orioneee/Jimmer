package room

import androidx.compose.runtime.*
import app.cash.sqldelight.Query
import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOne
import com.orioneee.jimmer.db.HttpRequests
import com.orioneee.jimmer.db.JimmerDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

@Composable
fun <T: Any> Flow<Query<T>>.toStateList(): State<List<T>?> {
    val newFlow: MutableStateFlow<List<T>?> = MutableStateFlow(null)
    val lates by collectAsState(null)
    LaunchedEffect(Unit){
        CoroutineScope(Dispatchers.IO).launch {
            newFlow.emit(lates?.executeAsList())
        }
    }
    return newFlow.collectAsState(null)
}

@Composable
fun <T: Any> Flow<Query<T>>.toState(): State<T?> {
    val newFlow: MutableStateFlow<T?> = MutableStateFlow(null)
    val lates by collectAsState(null)
    LaunchedEffect(Unit){
        CoroutineScope(Dispatchers.IO).launch {
            newFlow.emit(lates?.executeAsOneOrNull())
        }
    }
    return newFlow.collectAsState(null)
}

class HttpRequestRepositoty(
    private val database: JimmerDatabase
) {
    private val queries = database.httpRequestsQueries

    fun getAll(): Flow<List<HttpRequests>> {
        println("getAll")
        return queries.selectAll().asFlow().map { it.executeAsList() }
    }
    fun getById(id: Long) = queries.selectById(id).asFlow()

    suspend fun upsert(request: HttpRequests): Long {
        return database.transactionWithResult {
            queries.upsertRequest(
                requestDate = request.requestDate,
                requestMethod = request.requestMethod,
                url = request.url,
                host = request.host,
                path = request.path,
                requestHeaders = request.requestHeaders,
                requestBody = request.requestBody,
                responseStatusCode = request.responseStatusCode,
                responseStatusMessage = request.responseStatusMessage,
                responseDate = request.responseDate,
                responseHeaders = request.responseHeaders,
                responseBody = request.responseBody
            )
            queries.selectLastInsertRowId().executeAsOne()
        }
    }

    suspend fun updateResponce(
        id: Long,
        statusCode: Long,
        statusMessage: String,
        responseDate: Long,
        headers: String,
        body: String
    ) {
        queries.updateResponseFields(
            id = id,
            responseStatusCode = statusCode,
            responseStatusMessage = statusMessage,
            responseDate = responseDate,
            responseHeaders = headers,
            responseBody = body
        )
    }

    suspend fun clear() {
        queries.clearRequests()
    }
}