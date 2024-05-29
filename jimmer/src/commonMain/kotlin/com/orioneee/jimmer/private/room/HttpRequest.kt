package com.orioneee.jimmer.private.room

import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.PrimaryKey
import kotlinx.datetime.Instant.Companion.fromEpochMilliseconds
import kotlinx.datetime.format
import kotlinx.datetime.format.DateTimeComponents
import kotlinx.datetime.format.FormatStringsInDatetimeFormats
import kotlinx.datetime.format.byUnicodePattern


sealed class BodyType {
    data object ByteArrayContent : BodyType()
    data object NoContent : BodyType()
    data object ProtocolUpgrade : BodyType()
    data object ReadChannelContent : BodyType()
    data object WriteChannelContent : BodyType()

    override fun toString(): String {
        return when(this){
            ByteArrayContent -> "ByteArrayContent"
            NoContent -> "NoContent"
            ProtocolUpgrade -> "ProtocolUpgrade"
            ReadChannelContent -> "ReadChannelContent"
            WriteChannelContent -> "WriteChannelContent"
        }
    }

    companion object{
        fun fromString(string: String): BodyType = when(string){
            "ByteArrayContent" -> ByteArrayContent
            "NoContent" -> NoContent
            "ProtocolUpgrade" -> ProtocolUpgrade
            "ReadChannelContent" -> ReadChannelContent
            "WriteChannelContent" -> WriteChannelContent
            else -> throw IllegalArgumentException("Unknown BodyType: $string")
        }
    }

}

@Entity
data class HttpRequest(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val requestDate: Long,
    val requestMethod: String,
    val url: String,
    val host: String,
    val path: String,
    val requestHeaders: List<Pair<String, String>>,
    val requestBody: String,
    val requestBodyType: BodyType,

    val errorMessage: String?,
    val responceStatusCode: Long?,
    val responseDate: Long?,
    val responceHeaders: String?,
    val responceBody: String?
) {

    @get:Ignore
    val responceStatusMessage: String?
        get() = mapStatusCodeToMessage.getOrDefault(responceStatusCode, null)

    @get:Ignore
    val title: String
        get(){
            return if(errorMessage != null) "$requestMethod $path - $errorMessage"
            else if(isFinnished && responceStatusCode != null) "$requestMethod $path - $responceStatusCode ${responceStatusMessage ?: ""}"
            else "$requestMethod $path"
        }
    @get:Ignore
    val noticationTitle: String
        get() = "${responceStatusCode?: if(errorMessage == null) "..." else ""} $title"

    @get:Ignore
    val isSuccess: Boolean
        get() = responceStatusCode != null && responceStatusCode in 200..299 && errorMessage == null

    @get:Ignore
    val isFinnished: Boolean
        get() = responceStatusCode != null || errorMessage != null
    @get:Ignore
    val isBadRequest: Boolean
        get() = responceStatusCode != null && responceStatusCode in 400..499
    @get:Ignore
    val isServerError: Boolean
        get() = responceStatusCode != null && responceStatusCode in 500..599
    @get:Ignore
    val isFailedByDevice: Boolean
        get() = errorMessage != null


    @get:Ignore
    val tookTime: Long?
        get() =  responseDate?.minus(requestDate)

    @get:Ignore
    val bodySizeInBytes
        get() = responceBody?.toByteArray()?.size

    fun getSize(): String {
        val size = bodySizeInBytes ?: return "0 Bytes"
        if (size <= 0) return "0 Bytes"
        val units = arrayOf("Bytes", "KB", "MB", "GB", "TB")
        val digitGroups = (Math.log10(size.toDouble()) / Math.log10(1024.0)).toInt()
        return String.format("%.1f %s", size / Math.pow(1024.0, digitGroups.toDouble()), units[digitGroups]).let {
            if(it.endsWith(".0")) it.replace(".0", "") else it
        }
    }

    @OptIn(FormatStringsInDatetimeFormats::class)
    val sendedAt: String
        get() {
            val date = fromEpochMilliseconds(requestDate)
            val format = DateTimeComponents.Format {
                byUnicodePattern("HH:mm:ss")
            }
            return date.format(format)
        }
}