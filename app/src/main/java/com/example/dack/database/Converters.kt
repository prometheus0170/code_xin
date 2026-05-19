package com.example.dack.database

import androidx.room.TypeConverter
import java.util.Date
import com.example.dack.R

class Converters {
    @TypeConverter
    fun fromTimestamp(value: Long?): Long? = value

    @TypeConverter
    fun dateToTimestamp(date: Date?): Long? = date?.time
}