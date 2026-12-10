package com.example.spot.core

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import java.io.File
import java.security.MessageDigest

object PhotoStorage {

    private fun file(
        context: Context,
        username: String,
        id: String
    ): File {

        val key = MessageDigest.getInstance("SHA-256")
            .digest("$username:$id".toByteArray())
            .joinToString("") { "%02x".format(it) }

        val directory = File(
            context.filesDir,
            "spot_photos"
        )

        directory.mkdirs()

        return File(directory, "$key.jpg")
    }

    // Salvam fotografia local
    fun save(
        context: Context,
        username: String,
        id: String,
        bitmap: Bitmap
    ) {
        file(context, username, id).outputStream().use {
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, it)
        }
    }

    // Citim fotografia salvata
    fun load(
        context: Context,
        username: String,
        id: String
    ): Bitmap? {

        val photo = file(context, username, id)

        return if (photo.exists())
            BitmapFactory.decodeFile(photo.absolutePath)
        else null
    }
}
