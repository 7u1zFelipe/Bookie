package com.luizfelipe.bookie.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.core.content.FileProvider
import com.luizfelipe.bookie.BuildConfig
import com.luizfelipe.bookie.net.Http
import com.luizfelipe.bookie.net.HttpStatusException
import java.io.File
import java.io.IOException
import java.security.MessageDigest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

data class Release(
    val version: String,
    val notes: String,
    val apkUrl: String,
    val sha256: String?,
)

/** Procura, baixa e instala a versão mais nova publicada nas Releases do GitHub. */
class Updater(private val context: Context) {
    private val folder = File(context.cacheDir, "updates")

    /** Devolve a versão nova, ou nulo se o app já está em dia. */
    suspend fun check(): Release? {
        val json = try {
            Http.getText("https://api.github.com/repos/${BuildConfig.GITHUB_REPO}/releases/latest")
        } catch (e: HttpStatusException) {
            if (e.code == 404) return null // Nenhuma versão publicada ainda.
            throw e
        }
        val release = parseRelease(json) ?: return null
        return release.takeIf { isNewer(it.version, BuildConfig.VERSION_NAME) }
    }

    suspend fun download(release: Release, onProgress: (Float) -> Unit): File {
        val apk = File(folder, "Bookie-${release.version}.apk")
        withContext(Dispatchers.IO) {
            folder.listFiles()?.filter { it != apk }?.forEach { it.delete() }
        }
        if (apk.exists() && release.sha256 != null && sha256(apk) == release.sha256) return apk

        Http.download(release.apkUrl, apk, onProgress)
        if (release.sha256 != null && sha256(apk) != release.sha256) {
            apk.delete()
            throw IOException("O arquivo baixado veio corrompido")
        }
        return apk
    }

    fun canInstall(): Boolean = context.packageManager.canRequestPackageInstalls()

    fun permissionIntent() = Intent(
        Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
        Uri.parse("package:${context.packageName}"),
    )

    /** O próprio Android confere se o APK tem a mesma assinatura do app instalado. */
    fun installIntent(apk: File): Intent = Intent(Intent.ACTION_VIEW)
        .setDataAndType(
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", apk),
            "application/vnd.android.package-archive",
        )
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)

    private suspend fun sha256(file: File): String = withContext(Dispatchers.IO) {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(64 * 1024)
            while (true) {
                val read = input.read(buffer)
                if (read < 0) break
                digest.update(buffer, 0, read)
            }
        }
        digest.digest().joinToString("") { "%02x".format(it) }
    }

    companion object {
        fun parseRelease(json: String): Release? {
            val release = JSONObject(json)
            val assets = release.getJSONArray("assets")
            val apk = (0 until assets.length())
                .map { assets.getJSONObject(it) }
                .find { it.getString("name").endsWith(".apk") }
                ?: return null
            return Release(
                version = release.getString("tag_name").removePrefix("v"),
                notes = if (release.isNull("body")) "" else release.optString("body").trim(),
                apkUrl = apk.getString("browser_download_url"),
                sha256 = apk.optString("digest")
                    .takeIf { it.startsWith("sha256:") }
                    ?.removePrefix("sha256:"),
            )
        }

        fun isNewer(candidate: String, current: String): Boolean {
            fun parts(version: String) = version.substringBefore("-").split(".").map { it.toIntOrNull() ?: 0 }
            val a = parts(candidate)
            val b = parts(current)
            for (i in 0 until maxOf(a.size, b.size)) {
                val difference = a.getOrElse(i) { 0 } - b.getOrElse(i) { 0 }
                if (difference != 0) return difference > 0
            }
            return false
        }
    }
}
