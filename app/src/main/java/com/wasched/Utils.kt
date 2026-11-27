package com.wasched

import android.content.Context
import android.view.ViewGroup
import android.widget.Toast
import com.google.android.material.button.MaterialButton
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

const val MATCH = ViewGroup.LayoutParams.MATCH_PARENT
const val WRAP = ViewGroup.LayoutParams.WRAP_CONTENT

/** ترتيب الأيام: 0 = الأحد ... 6 = السبت (يطابق Calendar.DAY_OF_WEEK - 1) */
val DAY_NAMES = listOf("الأحد", "الإثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة", "السبت")

fun Context.dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

fun Context.toast(m: String) = Toast.makeText(this, m, Toast.LENGTH_LONG).show()

fun Context.btn(label: String, outlined: Boolean = false, onClick: () -> Unit): MaterialButton {
    val b = if (outlined) {
        MaterialButton(this, null, com.google.android.material.R.attr.materialButtonOutlinedStyle)
    } else {
        MaterialButton(this)
    }
    b.text = label
    b.setOnClickListener { onClick() }
    return b
}

fun daysText(mask: Int): String =
    if (mask == 127) "كل يوم"
    else DAY_NAMES.filterIndexed { i, _ -> ((mask shr i) and 1) == 1 }.joinToString("، ")

/** متغيرات يمكن استخدامها داخل نص الرسالة */
object Vars {
    fun apply(t: String): String {
        val d = Date()
        return t
            .replace("{التاريخ}", SimpleDateFormat("yyyy/MM/dd", Locale.ENGLISH).format(d))
            .replace("{اليوم}", SimpleDateFormat("EEEE", Locale("ar")).format(d))
            .replace("{الوقت}", SimpleDateFormat("HH:mm", Locale.ENGLISH).format(d))
    }
}

object Wa {
    val packages = listOf("com.whatsapp", "com.whatsapp.w4b")

    /** أول تطبيق واتساب مثبت (العادي ثم Business) */
    @Suppress("DEPRECATION")
    fun installed(ctx: Context): String? = packages.firstOrNull {
        try {
            ctx.packageManager.getPackageInfo(it, 0)
            true
        } catch (e: Exception) {
            false
        }
    }

    fun mime(name: String): String {
        val ext = name.substringAfterLast('.', "").lowercase()
        return android.webkit.MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext) ?: "*/*"
    }
}
