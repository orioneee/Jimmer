package room

import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.PrimaryKey
import kotlinx.datetime.Instant.Companion.fromEpochMilliseconds
import kotlinx.datetime.format
import kotlinx.datetime.format.DateTimeComponents
import kotlinx.datetime.format.FormatStringsInDatetimeFormats
import kotlinx.datetime.format.byUnicodePattern

@Entity
data class HttpRequest(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val requestDate: Long,
    val requestMethod: String,
    val url: String,
    val host: String,
    val path: String,
    val requestHeaders: String,
    val requestBody: String,

    val responceStatusCode: Long?,
    val responceStatusMessage: String?,
    val responseDate: Long?,
    val responceHeaders: String?,
    val responceBody: String?
) {

    @Ignore
    val title: String = "$requestMethod $url"
    @Ignore
    val isSucces: Boolean = responceStatusCode?.let { it in 200..299 } ?: false
    @Ignore
    val isFinnished: Boolean = responceStatusCode != null

    @Ignore
    val tookTime: Long? = responseDate?.minus(requestDate)
    @Ignore
    val bodySizeInKb: Double = responceBody?.length?.div(1024.0) ?: 0.0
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