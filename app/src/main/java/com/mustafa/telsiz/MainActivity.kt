package com.mustafa.telsiz

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.ClipData
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import java.util.Locale

class MainActivity : Activity() {
    private lateinit var list: LinearLayout
    private lateinit var search: EditText
    private var bubbleBtn: Button? = null
    private val tr = Locale("tr", "TR")

    private val pickMode: Boolean
        get() = intent?.action == Intent.ACTION_GET_CONTENT || intent?.action == Intent.ACTION_PICK

    private fun lp(top: Int = 0) = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
    ).apply { topMargin = dp(top) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = UI.BG
        window.navigationBarColor = UI.BG

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(UI.BG)
            setPadding(dp(16), dp(20), dp(16), 0)
        }
        root.addView(TextView(this).apply {
            text = if (pickMode) "Gönderilecek sesi seç" else "Telsiz Sesleri"
            textSize = 28f
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(UI.INK)
        })
        root.addView(TextView(this).apply {
            text = if (pickMode) "Sese dokun: dinle · Seç: ekle" else "Sese dokun: dinle · WhatsApp: gönder · Basılı tut: diğer seçenekler"
            textSize = 13f
            setTextColor(UI.MUTED)
        })

        search = EditText(this).apply {
            hint = "Ses ara…"
            setSingleLine()
            setTextColor(UI.INK)
            setHintTextColor(UI.MUTED)
            background = UI.round(UI.KEY, dp(12))
            setPadding(dp(14), dp(12), dp(14), dp(12))
        }
        root.addView(search, lp(12))

        if (!pickMode) {
            val voice = Switch(this)
            voice.text = "Sesli mesaj gibi gönder (deneme)"
            voice.setTextColor(UI.INK)
            voice.isChecked = Prefs.voice(this)
            voice.setOnCheckedChangeListener { _, checked -> Prefs.setVoice(this, checked) }
            root.addView(voice, lp(12))

            val b = Button(this)
            b.setTextColor(UI.DARK)
            b.background = UI.round(UI.ACCENT, dp(12))
            b.setOnClickListener { toggleBubble() }
            root.addView(b, lp(10))
            bubbleBtn = b
        }

        val scroll = ScrollView(this)
        list = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(6), 0, dp(24))
        }
        scroll.addView(list)
        root.addView(scroll, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f))
        setContentView(root)

        search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun afterTextChanged(s: Editable?) { render() }
        })
        render()
    }

    override fun onResume() {
        super.onResume()
        Player.listener = { runOnUiThread { render() } }
        refreshBubbleButton()
        render()
    }

    override fun onPause() {
        super.onPause()
        Player.listener = null
    }

    private fun render() {
        list.removeAllViews()
        val q = search.text.toString().trim().lowercase(tr)
        var shown = 0
        for (i in 0 until Sounds.size) {
            val label = Sounds.name(this, i)
            if (q.isNotEmpty() && !label.lowercase(tr).contains(q)) continue
            shown++
            val playing = Player.current == i

            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                background = UI.round(if (playing) UI.ACCENT_DIM else UI.KEY, dp(12))
                setPadding(dp(14), dp(6), dp(6), dp(6))
            }
            val name = TextView(this).apply {
                text = if (playing) "▶  $label" else label
                textSize = 17f
                setTextColor(UI.INK)
                setPadding(0, dp(10), dp(8), dp(10))
            }
            row.addView(name, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))

            val send = Button(this).apply {
                text = if (pickMode) "Seç" else "WhatsApp"
                isAllCaps = false
                setTextColor(UI.DARK)
                background = UI.round(UI.ACCENT, dp(10))
                setPadding(dp(14), 0, dp(14), 0)
            }
            row.addView(send, LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, dp(44)))

            row.setOnClickListener { Player.toggle(this, i) }
            row.setOnLongClickListener { options(i); true }
            send.setOnClickListener { if (pickMode) pick(i) else sendWhatsApp(i) }
            list.addView(row, lp(8))
        }
        if (shown == 0) {
            list.addView(TextView(this).apply {
                text = "Bu aramaya uyan ses yok."
                setTextColor(UI.MUTED)
                setPadding(0, dp(24), 0, 0)
                gravity = Gravity.CENTER
            }, lp())
        }
    }

    private fun sendWhatsApp(i: Int) {
        try {
            Share.toWhatsApp(this, i, false)
        } catch (e: Exception) {
            Toast.makeText(this, "Gönderilemedi: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun pick(i: Int) {
        val u = Share.uri(this, i, false)
        val result = Intent().apply {
            setDataAndType(u, Share.mime(false))
            clipData = ClipData.newRawUri("", u)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        setResult(RESULT_OK, result)
        finish()
    }

    private fun options(i: Int) {
        val items = if (pickMode) arrayOf("Yeniden adlandır") else arrayOf("Yeniden adlandır", "Başka uygulamayla paylaş")
        AlertDialog.Builder(this)
            .setTitle(Sounds.name(this, i))
            .setItems(items) { _, which ->
                if (which == 0) rename(i) else {
                    try { Share.toAny(this, i) } catch (e: Exception) {
                        Toast.makeText(this, "Paylaşılamadı", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .show()
    }

    private fun rename(i: Int) {
        val input = EditText(this).apply {
            setText(Sounds.name(this@MainActivity, i))
            setSingleLine()
            setSelection(text.length)
        }
        val box = LinearLayout(this).apply {
            setPadding(dp(20), dp(8), dp(20), 0)
            addView(input, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))
        }
        AlertDialog.Builder(this)
            .setTitle("Ses adı")
            .setView(box)
            .setPositiveButton("Kaydet") { _, _ -> Prefs.setName(this, i, input.text.toString()); render() }
            .setNeutralButton("Varsayılan") { _, _ -> Prefs.setName(this, i, null); render() }
            .setNegativeButton("Vazgeç", null)
            .show()
    }

    private fun refreshBubbleButton() {
        bubbleBtn?.text = if (BubbleService.running) "Yüzen telsizi kapat" else "Yüzen telsizi aç (WhatsApp'ın üstünde)"
    }

    private fun toggleBubble() {
        val svc = Intent(this, BubbleService::class.java)
        if (BubbleService.running) {
            stopService(svc)
        } else {
            if (Build.VERSION.SDK_INT >= 23 && !Settings.canDrawOverlays(this)) {
                Toast.makeText(this, "\"Diğer uygulamaların üzerinde göster\" iznini aç, sonra geri dön", Toast.LENGTH_LONG).show()
                startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
                return
            }
            if (Build.VERSION.SDK_INT >= 33 &&
                checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
            }
            if (Build.VERSION.SDK_INT >= 26) startForegroundService(svc) else startService(svc)
            Toast.makeText(this, "Yüzen telsiz açıldı. WhatsApp'a geçebilirsin.", Toast.LENGTH_SHORT).show()
        }
        bubbleBtn?.postDelayed({ refreshBubbleButton() }, 400)
    }
}
