package com.orioneee.jimmer.private.room

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface HttpRequestDao {
    @Query("SELECT * FROM HttpRequest ORDER BY requestDate DESC")
    fun getAll(): Flow<List<HttpRequest>>

    @Upsert
    suspend fun upsert(request: HttpRequest): Long

    @Query("UPDATE HttpRequest SET responceStatusCode = :statusCode, responseDate = :responseDate, responceHeaders = :headers, responceBody = :body WHERE id = :id")
    suspend fun updateResponce(
        id: Long,
        statusCode: Long,
        responseDate: Long,
        headers: List<Pair<String, String>>,
        body: String?
    )

    @Query("DELETE FROM HttpRequest")
    suspend fun clear()

    @Query("SELECT * FROM HttpRequest WHERE id = :id")
    fun getById(id: Long): Flow<HttpRequest?>

    @Query("SELECT * FROM HttpRequest")
    suspend fun getAllRequests(): List<HttpRequest>

    @Query("SELECT * FROM HttpRequest WHERE id = :id")
    suspend fun getByIdNl(id: Long): HttpRequest?

    @Query("UPDATE HttpRequest SET errorMessage = :errorMessage WHERE id = :id")
    suspend fun updateError(id: Long, errorMessage: String)
}