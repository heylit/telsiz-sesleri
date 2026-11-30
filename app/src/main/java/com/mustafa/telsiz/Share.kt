package com.mustafa.telsiz

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File

object Share {
    private const val WA = "com.whatsapp"
    private const val WAB = "com.whatsapp.w4b"

    private fun ext(voice: Boolean) = if (voice) "ogg" else "mp3"

    fun mime(voice: Boolean) = if (voice) "audio/ogg" else "audio/mpeg"

    private fun fileFor(ctx: Context, i: Int, voice: Boolean): File {
        val e = ext(voice)
        val dir = File(ctx.cacheDir, "share")
        dir.mkdirs()
        val out = File(dir, Sounds.fileName(ctx, i, e))
        if (!out.exists()) {
            ctx.assets.open("$e/${Sounds.asset(i)}.$e").use { input ->
                out.outputStream().use { input.copyTo(it) }
            }
        }
        return out
    }

    fun uri(ctx: Context, i: Int, voice: Boolean): Uri =
        FileProvider.getUriForFile(ctx, ctx.packageName + ".files", fileFor(ctx, i, voice))

    @Suppress("DEPRECATION")
    private fun installed(ctx: Context, pkg: String): Boolean = try {
        ctx.packageManager.getPackageInfo(pkg, 0)
        true
    } catch (e: PackageManager.NameNotFoundException) {
        false
    }

    private fun sendIntent(ctx: Context, i: Int): Intent {
        val voice = Prefs.voice(ctx)
        val u = uri(ctx, i, voice)
        return Intent(Intent.ACTION_SEND).apply {
            type = mime(voice)
            putExtra(Intent.EXTRA_STREAM, u)
            clipData = ClipData.newRawUri("", u)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    /** Paylaşım menüsünü atlayıp doğrudan WhatsApp'ın kişi seçme ekranını açar. */
    fun toWhatsApp(ctx: Context, i: Int, fromService: Boolean) {
        val send = sendIntent(ctx, i)
        val pkg = listOf(WA, WAB).firstOrNull { installed(ctx, it) }
        val launch = if (pkg != null) send.setPackage(pkg) else Intent.createChooser(send, "Gönder")
        if (fromService) launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        ctx.startActivity(launch)
    }

    fun toAny(ctx: Context, i: Int) {
        ctx.startActivity(Intent.createChooser(sendIntent(ctx, i), Sounds.name(ctx, i)))
    }
}
