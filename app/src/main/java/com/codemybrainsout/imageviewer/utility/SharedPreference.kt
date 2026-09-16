package com.codemybrainsout.imageviewer.utility

import android.content.Context

import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json

import java.util.ArrayList

/**
 * Created by ahulr on 30-12-2017.
 */
object SharedPreference {

    const val PREF = "Resplash"

    private val json = Json
    private val stringListSerializer = ListSerializer(String.serializer())

    fun storeList(context: Context, key: String, list: List<String>) {
        context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
            .edit()
            .putString(key, json.encodeToString(stringListSerializer, list))
            .apply()
    }

    fun loadList(context: Context, key: String): ArrayList<String> {
        val settings = context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
        if (settings.contains(key)) {
            val jsonFavorites = settings.getString(key, null)
            val favoriteItems: List<String> = jsonFavorites?.let {
                json.decodeFromString(stringListSerializer, it)
            } ?: emptyList()
            return ArrayList(favoriteItems)
        }
        return ArrayList()
    }

    fun deleteList(context: Context) {
        context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .apply()
    }
}