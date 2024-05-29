package com.orioneee.jimmer.private.room


class HttpRequestRepo(
    private val database: JimmerDatabase
) {

    private val dao = database.getHttpRequestDao()
    suspend fun clear() {
        dao.clear()
    }

    suspend fun updateErrorMessage(id: Long, error: String) = dao.updateError(id, error)



    suspend fun insert(httpRequest: HttpRequest): Long? {
        return dao.upsert(httpRequest)
    }

    suspend fun getAll() = dao.getAllRequests()

    fun getAllRequests() = dao.getAll()

    fun getRequestById(id: Long) = dao.getById(id)
    suspend fun getRequestByIdNl(id: Long) = dao.getByIdNl(id)

    suspend fun updateResponce(
        statusCode: Long,
        responseDate: Long,
        responceHeaders: List<Pair<String, String>>,
        responceBody: String?,

        insertedId: Long
    ) {
        dao.updateResponce(
            insertedId,
            statusCode,
            responseDate,
            responceHeaders,
            responceBody
        )
    }

}