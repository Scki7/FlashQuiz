package com.example.flashquiz.data.repository

import android.content.Context
import android.net.Uri
import com.example.flashquiz.data.model.DeckFile
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class FileStorageRepository(
    private val context: Context
) {
    private val gson = Gson()

    suspend fun exportDeck(
        uri: Uri,
        deck: DeckFile
    ) = withContext(Dispatchers.IO) {
        val json = gson.toJson(deck)

        val stream = context.contentResolver
            .openOutputStream(uri)
            ?: error("Cannot open file")

        stream.bufferedWriter().use { writer ->
            writer.write(json)
        }
    }

    suspend fun importDeck(
        uri: Uri
    ): DeckFile = withContext(Dispatchers.IO) {
        val stream = context.contentResolver
            .openInputStream(uri)
            ?: error("Cannot open file")

        val json = stream.bufferedReader().use { reader ->
            reader.readText()
        }

        gson.fromJson(json, DeckFile::class.java)
            ?: error("Invalid deck file")
    }
}