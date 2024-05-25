package room

import com.orioneee.jimmer.db.HttpRequests
import kotlinx.datetime.Instant.Companion.fromEpochMilliseconds
import kotlinx.datetime.format
import kotlinx.datetime.format.DateTimeComponents
import kotlinx.datetime.format.FormatStringsInDatetimeFormats
import kotlinx.datetime.format.byUnicodePattern

val HttpRequests.title: String
    get() = "$requestMethod $url"
val HttpRequests.isSucces: Boolean
    get() = responseStatusCode?.let { it in 200..299 } ?: false

val HttpRequests.isFinnished: Boolean
    get() = responseDate != null

val HttpRequests.tookTime: Long?
    get() = responseDate?.minus(requestDate)

val HttpRequests.bodySizeInBytes: Int?
    get() = responseBody?.length

@OptIn(FormatStringsInDatetimeFormats::class)
val HttpRequests.sendetAt: String
    get() {
        val date = fromEpochMilliseconds(requestDate)
        val format = DateTimeComponents.Format {
            byUnicodePattern("HH:mm:ss")
        }
        return date.format(format)
    }