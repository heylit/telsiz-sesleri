package com.mustafa.telsiz

import android.content.Context
import android.media.MediaPlayer
import android.widget.Toast

object Player {
    private var mp: MediaPlayer? = null
    var current = -1
        private set
    var listener: (() -> Unit)? = null

    fun toggle(ctx: Context, i: Int) {
        if (current == i) stop() else play(ctx, i)
    }

    fun play(ctx: Context, i: Int) {
        stop()
        try {
            ctx.assets.openFd("mp3/${Sounds.asset(i)}.mp3").use { afd ->
                val p = MediaPlayer()
                p.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                p.setOnCompletionListener { Player.stop() }
                p.prepare()
                p.start()
                mp = p
            }
            current = i
        } catch (e: Exception) {
            Player.stop()
            Toast.makeText(ctx, "Ses çalınamadı", Toast.LENGTH_SHORT).show()
        }
        listener?.invoke()
    }

    fun stop() {
        val p = mp
        mp = null
        if (p != null) {
            try { p.stop() } catch (e: Exception) { }
            p.release()
        }
        val had = current != -1
        current = -1
        if (had) listener?.invoke()
    }
}
