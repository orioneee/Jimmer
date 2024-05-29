package com.orioneee.jimmer.private.room

import androidx.room.TypeConverter
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class HttpRequestConvertor {
    @TypeConverter
    fun fromBodyType(bodyType: BodyType) = bodyType.toString()

    @TypeConverter
    fun toBodyType(bodyType: String) = BodyType.fromString(bodyType)

    @TypeConverter
    fun fromHeadersToJsonObject(headers: List<Pair<String, String>>): String {
        return Json.encodeToString(headers)
    }

    @TypeConverter
    fun toHeadersFromJsonObject(headers: String): List<Pair<String, String>> {
        return Json.decodeFromString(headers)
    }
}