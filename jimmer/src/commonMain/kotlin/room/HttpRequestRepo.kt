package room


class HttpRequestRepo(
    private val database: JimmerDatabase
) {

    private val dao = database.getHttpRequestDao()
    suspend fun clear() {
        dao.clear()
    }



    suspend fun insert(httpRequest: HttpRequest): Long? {
        return dao.upsert(httpRequest)
    }

    fun getAllRequests() = dao.getAll()

    fun getRequestById(id: Long) = dao.getById(id)

    suspend fun updateResponce(
        statusCode: Long,
        responseDate: Long,
        responceHeaders: String,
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