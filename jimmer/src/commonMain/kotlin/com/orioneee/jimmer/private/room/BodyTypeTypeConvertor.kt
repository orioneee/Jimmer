package com.orioneee.jimmer.private.room

import androidx.room.TypeConverter

class BodyTypeTypeConvertor {
    @TypeConverter
    fun fromBodyType(bodyType: BodyType) = bodyType.toString()

    @TypeConverter
    fun toBodyType(bodyType: String) = BodyType.fromString(bodyType)
}