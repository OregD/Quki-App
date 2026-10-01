package com.prototype001.app.data.local

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.prototype001.app.domain.model.DisplayContent
import com.prototype001.app.domain.model.SourceEvidence

class Converters {
    private val gson = Gson()

    // --- Converter for SourceEvidence ---
    @TypeConverter
    fun fromSourceEvidence(value: SourceEvidence?): String? {
        return gson.toJson(value)
    }

    @TypeConverter
    fun toSourceEvidence(value: String?): SourceEvidence? {
        return gson.fromJson(value, SourceEvidence::class.java)
    }

    // --- Converter for DisplayContent ---
    @TypeConverter
    fun fromDisplayContent(value: DisplayContent?): String? {
        return gson.toJson(value)
    }

    @TypeConverter
    fun toDisplayContent(value: String?): DisplayContent? {
        return gson.fromJson(value, DisplayContent::class.java)
    }

    // --- Converter for List<String> (if you have any list fields) ---
    @TypeConverter
    fun fromStringList(value: List<String>?): String? {
        return gson.toJson(value)
    }

    @TypeConverter
    fun toStringList(value: String?): List<String>? {
        val listType = object : com.google.gson.reflect.TypeToken<List<String>>() {}.type
        return gson.fromJson(value, listType)
    }
}