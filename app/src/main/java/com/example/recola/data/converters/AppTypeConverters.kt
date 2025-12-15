package com.example.recola.data.converters

import androidx.room.TypeConverter
import java.time.LocalDate

class AppTypeConverters {
    @TypeConverter fun localDateToLong(value: LocalDate?): Long? {
        return value?.toEpochDay()
    }
    @TypeConverter fun longToLocalDate(value: Long?): LocalDate? {
        return value?.let { LocalDate.ofEpochDay(it) }
    }
}