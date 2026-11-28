package com.example.phone

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.model.ExcuseCardData
import com.example.model.PlatformType
import java.io.File
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

object PhoneAppConnector {

    const val PUBLIC_APP_URL =
        "https://ais-pre-pxb5z62ew3bzcqfiaddv24-550120191087.asia-southeast1.run.app"

    fun formatShareText(card: ExcuseCardData): String {
        return buildString {
            append("${card.title}\n\n")
            append("${card.excuseText}\n\n")
            append("— Sent via BahanaBaazi 😂")
        }
    }

    fun formatYouTubeShortsCaption(card: ExcuseCardData): String {
        return buildString {
            append("POV: ${card.situationTitle} 😂\n\n")
            append("${card.title}:\n\"${card.excuseText}\"\n\n")
            append("#BahanaBaazi #DesiComedy #IndianMemes #Shorts #Relatable")
        }
    }

    fun formatInstagramCaption(card: ExcuseCardData): String {
        return buildString {
            append("Mood: ${card.situationTitle} 😭😂\n\n")
            append("${card.title} — \"${card.excuseText}\"\n\n")
            append("#BahanaBaazi #DesiMemes #IndianStudents #RelatableReels #ComedyIndia")
        }
    }

    fun buildGoogleSearchUrl(query: String): String {
        val clean = query.trim()
        return if (clean.isBlank()) {
            PlatformType.GOOGLE.homeUrl
        } else if (clean.startsWith("http://") || clean.startsWith("https://")) {
            clean
        } else {
            "https://www.google.com/search?q=${URLEncoder.encode(clean, StandardCharsets.UTF_8.name())}"
        }
    }

    fun buildYouTubeSearchUrl(query: String): String {
        val clean = query.trim()
        return if (clean.isBlank()) {
            PlatformType.YOUTUBE.homeUrl
        } else if (clean.startsWith("http://") || clean.startsWith("https://")) {
            clean
        } else {
            "https://m.youtube.com/results?search_query=${URLEncoder.encode("$clean comedy skit", StandardCharsets.UTF_8.name())}"
        }
    }

    fun buildInstagramUrl(query: String): String {
        val clean = query.trim()
        return if (clean.isBlank()) {
            PlatformType.INSTAGRAM.homeUrl
        } else if (clean.startsWith("http://") || clean.startsWith("https://")) {
            clean
        } else {
            val tag = clean.lowercase()
                .replace(Regex("[^a-z0-9]"), "")
                .take(28)
            if (tag.length >= 3) {
                "https://www.instagram.com/explore/tags/$tag/"
            } else {
                PlatformType.INSTAGRAM.homeUrl
            }
        }
    }

    fun createCameraPhotoUri(context: Context): Pair<Uri, String> {
        val dir = File(context.cacheDir, "camera_photos").apply { mkdirs() }
        val file = File(dir, "bahana_snap_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        return uri to uri.toString()
    }

    fun copyPickedImageToCache(context: Context, sourceUri: Uri): String? {
        return runCatching {
            val dir = File(context.cacheDir, "camera_photos").apply { mkdirs() }
            val dest = File(dir, "bahana_pick_${System.currentTimeMillis()}.jpg")
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                dest.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            val fileUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                dest
            )
            fileUri.toString()
        }.getOrNull()
    }

    fun loadCrispBitmapFromUri(context: Context, uriString: String, maxDimensionPx: Int = 1080): Bitmap? {
        return runCatching {
            val uri = Uri.parse(uriString)
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, bounds)
            }
            var sampleSize = 1
            val longest = maxOf(bounds.outWidth, bounds.outHeight)
            while (longest > 0 && longest / sampleSize > maxDimensionPx) {
                sampleSize *= 2
            }
            val opts = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            val raw = context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, opts)
            } ?: return null

            // Check orientation via android.media.ExifInterface (API 24+)
            val rotation = runCatching {
                context.contentResolver.openInputStream(uri)?.use { exifStream ->
                    val exif = android.media.ExifInterface(exifStream)
                    when (exif.getAttributeInt(
                        android.media.ExifInterface.TAG_ORIENTATION,
                        android.media.ExifInterface.ORIENTATION_NORMAL
                    )) {
                        android.media.ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                        android.media.ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                        android.media.ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                        else -> 0f
                    }
                } ?: 0f
            }.getOrDefault(0f)

            if (rotation == 0f) {
                raw
            } else {
                val matrix = Matrix().apply { postRotate(rotation) }
                Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, matrix, true)
            }
        }.getOrNull()
    }

    fun copyToClipboard(context: Context, label: String, text: String): Boolean {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            ?: return false
        clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
        return true
    }

    fun sendViaWhatsApp(
        context: Context,
        card: ExcuseCardData,
        onStatus: (String) -> Unit,
        onLogged: ((PlatformType, String, String) -> Unit)? = null
    ) {
        val text = formatShareText(card)
        onLogged?.invoke(PlatformType.WHATSAPP, card.title, card.excuseText)
        val directIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            setPackage("com.whatsapp")
            putExtra(Intent.EXTRA_TEXT, text)
        }
        val launchedDirect = runCatching {
            context.startActivity(directIntent)
            true
        }.getOrDefault(false)

        if (launchedDirect) return

        val waWebIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("https://wa.me/?text=${URLEncoder.encode(text, StandardCharsets.UTF_8.name())}")
        )
        val launchedWeb = runCatching {
            context.startActivity(waWebIntent)
            true
        }.getOrDefault(false)

        if (!launchedWeb) {
            copyToClipboard(context, "BahanaBaazi WhatsApp", text)
            onStatus("WhatsApp text ready & clipboard mein copy ho gaya 💬")
        }
    }

    fun sharePhotoWithText(
        context: Context,
        photoUriString: String,
        captionText: String,
        targetPackage: String?,
        platformLabel: String,
        onStatus: (String) -> Unit
    ) {
        copyToClipboard(context, "BahanaBaazi Caption", captionText)
        val uri = Uri.parse(photoUriString)
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/*"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, captionText)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            if (!targetPackage.isNullOrBlank()) {
                setPackage(targetPackage)
            }
        }
        val openedSpecific = if (!targetPackage.isNullOrBlank()) {
            runCatching {
                context.startActivity(sendIntent)
                true
            }.getOrDefault(false)
        } else false

        if (openedSpecific) return

        val chooser = Intent(Intent.ACTION_SEND).apply {
            type = "image/*"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, captionText)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        runCatching {
            context.startActivity(Intent.createChooser(chooser, "Share Photo to $platformLabel"))
        }.onFailure {
            onStatus("Photo & caption ready — caption clipboard mein copy ho gaya 📸")
        }
    }


    fun openExternalUrl(
        context: Context,
        url: String,
        preferredPackage: String? = null,
        onStatus: (String) -> Unit
    ): Boolean {
        if (!preferredPackage.isNullOrBlank()) {
            val pkgIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                setPackage(preferredPackage)
            }
            if (runCatching { context.startActivity(pkgIntent); true }.getOrDefault(false)) {
                return true
            }
        }
        return runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
            true
        }.getOrElse {
            onStatus("In-app viewer mein open ho raha hai 🌐")
            false
        }
    }

    fun openYouTubeSearch(
        context: Context,
        query: String,
        onStatus: (String) -> Unit
    ) {
        val url = buildYouTubeSearchUrl(query)
        openExternalUrl(context, url, "com.google.android.youtube", onStatus)
    }

    fun shareSystemChooser(
        context: Context,
        card: ExcuseCardData,
        onStatus: (String) -> Unit
    ) {
        val text = formatShareText(card)
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, card.title)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        runCatching {
            context.startActivity(Intent.createChooser(sendIntent, "Bahana Share Karo 😂"))
        }.onFailure {
            copyToClipboard(context, "BahanaBaazi", text)
            onStatus("Bahana clipboard mein pahunch gaya 😂")
        }
    }

    fun shareAppInvite(context: Context, onStatus: (String) -> Unit) {
        val inviteText = "Phas gaye? Bahana Ready Hai! 😂 Try BahanaBaazi — \"Situation tumhari. Bahana cinematic.\" 🎬🔥\n$PUBLIC_APP_URL"
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "BahanaBaazi App 😂")
            putExtra(Intent.EXTRA_TEXT, inviteText)
        }
        runCatching {
            context.startActivity(Intent.createChooser(sendIntent, "Share BahanaBaazi with Friends"))
        }.onFailure {
            copyToClipboard(context, "BahanaBaazi Link", inviteText)
            onStatus("App link clipboard mein copy ho gaya 😂")
        }
    }
}
