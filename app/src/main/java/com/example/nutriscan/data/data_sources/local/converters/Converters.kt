package com.example.nutriscan.data.data_sources.local.converters

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

/**
 * Convertisseurs de types pour Room (listes de chaînes, tags d'allergènes et catégories).
 */
class Converters {
    private val gson = Gson()

    /** Convertit une liste de chaînes en tableau JSON pour stockage Room. */
    @TypeConverter
    fun fromStringList(value: List<String>?): String {
        return gson.toJson(value ?: emptyList<String>())
    }

    /** Reconstruit une liste de chaînes depuis son JSON stocké dans Room. */
    @TypeConverter
    fun toStringList(value: String?): List<String> {
        if (value.isNullOrBlank()) return emptyList()
        val type = object : TypeToken<List<String>>() {}.type
        return gson.fromJson(value, type) ?: emptyList()
    }
}
