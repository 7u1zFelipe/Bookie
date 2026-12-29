package com.luizfelipe.bookie.sync

import com.luizfelipe.bookie.net.Http
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject

data class DriveFile(val id: String, val name: String)

/** A pasta do Bookie no Google Drive: oculta, e só o próprio app consegue abrir. */
class Drive(
    private val token: String,
    private val base: HttpUrl = "https://www.googleapis.com/".toHttpUrl(),
) {
    suspend fun list(): List<DriveFile> {
        val files = mutableListOf<DriveFile>()
        var page: String? = null
        do {
            val url = url("drive/v3/files")
                .addQueryParameter("spaces", "appDataFolder")
                .addQueryParameter("fields", "nextPageToken,files(id,name)")
                .addQueryParameter("orderBy", "createdTime")
                .addQueryParameter("pageSize", "1000")
            page?.let { url.addQueryParameter("pageToken", it) }
            val json = JSONObject(Http.send(request(url).build()).decodeToString())
            val array = json.getJSONArray("files")
            for (i in 0 until array.length()) {
                val file = array.getJSONObject(i)
                files += DriveFile(file.getString("id"), file.getString("name"))
            }
            page = json.optString("nextPageToken").ifBlank { null }
        } while (page != null)
        return files
    }

    suspend fun read(id: String): ByteArray =
        Http.send(request(url("drive/v3/files/$id").addQueryParameter("alt", "media")).build())

    suspend fun create(name: String, type: String, bytes: ByteArray) {
        val metadata = JSONObject().put("name", name).put("parents", JSONArray().put("appDataFolder")).toString()
        val body = MultipartBody.Builder()
            .setType("multipart/related".toMediaType())
            .addPart(metadata.toRequestBody("application/json; charset=utf-8".toMediaType()))
            .addPart(bytes.toRequestBody(type.toMediaType()))
            .build()
        Http.send(request(url("upload/drive/v3/files").addQueryParameter("uploadType", "multipart")).post(body).build())
    }

    suspend fun replace(id: String, type: String, bytes: ByteArray) {
        val url = url("upload/drive/v3/files/$id").addQueryParameter("uploadType", "media")
        Http.send(request(url).patch(bytes.toRequestBody(type.toMediaType())).build())
    }

    suspend fun delete(id: String) {
        Http.send(request(url("drive/v3/files/$id")).delete().build())
    }

    private fun url(path: String) = base.newBuilder().addPathSegments(path)

    private fun request(url: HttpUrl.Builder) =
        Request.Builder().url(url.build()).header("Authorization", "Bearer $token")
}
