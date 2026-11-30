package com.mustafa.telsiz

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import java.util.Locale

object Sounds {
    val names = listOf(
    "Teröristler kazandı",
    "Beni koruyun (?)",
    "Önden geleyim",
    "Toplanın (?)",
    "Rapor veriyorum (?)",
    "Takım halinde gidelim",
    "Anlaşıldı, tamam",
    "Rehine kurtarıldı",
    "Takım, tutun (?)",
    "Pozisyonu koru",
    "Olumsuz",
    "Hadi bitirelim şu işi",
    "Bizden biri öldü",
    "Randevu noktasına gelin",
    "Hadi bitiriyoruz",
    "Tamam, gidiyoruz",
    "Anlaşıldı (?)",
    "Bölge temizlendi (?)",
    "Hadi",
    "Beni takip edin",
    "Hadi çıkalım buradan",
    "Ateş altındayım, yardım edin",
    "Bölgeyi kuşatın",
    "Birini indirdim",
    "Takım, geri çekilin",
    "Antiteröristler kazandı",
    "Takip edin (?)",
    "Rapor veriyorum",
    "Bölge bende (?)",
    "Yerimdeyim (?)",
    "Bırakın (?)",
    "Düşman görüldü (?)",
    "Bomba kuruldu",
    "Bir dakika",
    "Hücum edin (?)",
    "Olamaz",
    "Takım, rapor verin",
    "Hadi hadi hadi",
    "Pozisyon alın ve emrimi bekleyin",
    "Anlaşılamadı (37)",
    "Bölge temiz",
    "Arkamda sıra oluşturun (?)",
    "Bomba … (?)",
    "Bomba etkisiz hale getirildi",
    "Uzaklaşın, bomba patlamak üzere",
    "Hadi çıkar beni buradan",
    "Tamam, hadi gidelim",
    "Tamam, gidelim",
    "Çıkarın beni bu cehennemden",
    "Hadi gidelim",
    )
    val size: Int get() = names.size

    fun asset(i: Int): String = String.format(Locale.US, "%02d", i + 1)

    fun name(ctx: Context, i: Int): String = Prefs.name(ctx, i) ?: names[i]

    fun fileName(ctx: Context, i: Int, ext: String): String {
        val clean = name(ctx, i).replace(Regex("[^\\p{L}\\p{N} ]"), "").trim().replace(' ', '_')
        return asset(i) + "_" + clean + "." + ext
    }
}

object Prefs {
    private fun sp(c: Context) = c.getSharedPreferences("telsiz", Context.MODE_PRIVATE)

    fun voice(c: Context): Boolean = sp(c).getBoolean("voice", false)

    fun setVoice(c: Context, v: Boolean) {
        sp(c).edit().putBoolean("voice", v).apply()
    }

    fun name(c: Context, i: Int): String? = sp(c).getString("name_$i", null)

    fun setName(c: Context, i: Int, v: String?) {
        val e = sp(c).edit()
        if (v.isNullOrBlank()) e.remove("name_$i") else e.putString("name_$i", v.trim())
        e.apply()
    }
}

object UI {
    val BG = Color.parseColor("#14160F")
    val PANEL = Color.parseColor("#1F2318")
    val KEY = Color.parseColor("#2A3020")
    val INK = Color.parseColor("#E8E6D6")
    val MUTED = Color.parseColor("#9A988A")
    val ACCENT = Color.parseColor("#FF7A1A")
    val ACCENT_DIM = Color.parseColor("#4A3420")
    val DARK = Color.parseColor("#1B1105")

    fun round(color: Int, r: Int): GradientDrawable = GradientDrawable().apply {
        setColor(color)
        cornerRadius = r.toFloat()
    }
}

fun Context.dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()
