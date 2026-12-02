package com.example.flashquiz.data.repository

import android.content.Context
import android.net.Uri
import com.example.flashquiz.data.model.DeckFile
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.google.gson.JsonParser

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

    suspend fun importDeck(uri: Uri): DeckFile =
        withContext(Dispatchers.IO) {

            val stream = context.contentResolver.openInputStream(uri)
                ?: error("Cannot open file")

            val json = stream.bufferedReader().use { reader ->
                reader.readText()
            }

            val root = JsonParser.parseString(json)

            require(root.isJsonObject) {
                "Invalid file format"
            }

            val obj = root.asJsonObject

            require(
                obj.get("name")?.let {
                    it.isJsonPrimitive &&
                            it.asJsonPrimitive.isString &&
                            it.asString.isNotBlank()
                } == true
            ) {
                "Invalid deck name"
            }

            require(obj.get("cards")?.isJsonArray == true) {
                "Invalid cards list"
            }

            obj.getAsJsonArray("cards").forEach { element ->

                require(element.isJsonObject) {
                    "Invalid card format"
                }

                val card = element.asJsonObject

                for (field in listOf("question", "answer")) {
                    require(
                        card.get(field)?.let {
                            it.isJsonPrimitive &&
                                    it.asJsonPrimitive.isString &&
                                    it.asString.isNotBlank()
                        } == true
                    ) {
                        "Invalid $field"
                    }
                }

                val wrongAnswers = card.get("wrongAnswers")

                require(
                    wrongAnswers != null &&
                            wrongAnswers.isJsonArray &&
                            wrongAnswers.asJsonArray.all {
                                it.isJsonPrimitive &&
                                        it.asJsonPrimitive.isString
                            }
                ) {
                    "Invalid wrong answers"
                }
            }

            gson.fromJson(root, DeckFile::class.java)
                ?: error("Invalid deck file")
        }
}