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

    /** معرّف الحساب التوأم = اسم الباكيدج + "#2" (مثلاً com.whatsapp#2) */
    fun base(acct: String): String = acct.substringBefore('#')

    fun isTwin(acct: String): Boolean = acct.contains('#')

    @Suppress("DEPRECATION")
    private fun pkgInstalled(ctx: Context, pkg: String): Boolean = try {
        ctx.packageManager.getPackageInfo(pkg, 0)
        true
    } catch (e: Exception) {
        false
    }

    fun isInstalled(ctx: Context, acct: String): Boolean =
        pkgInstalled(ctx, base(acct)) && (!isTwin(acct) || Store.twinEnabled(ctx))

    /** الحسابات المتاحة: العادي و Business، + واتساب التوأم لو فعّلته من «إعدادات الحسابات» */
    fun installedList(ctx: Context): List<String> {
        val out = ArrayList<String>()
        packages.filter { pkgInstalled(ctx, it) }.forEach {
            out.add(it)
            if (it == "com.whatsapp" && Store.twinEnabled(ctx)) out.add("$it#2")
        }
        return out
    }

    /** أول تطبيق واتساب مثبت */
    fun installed(ctx: Context): String? = installedList(ctx).firstOrNull()

    fun label(pkg: String): String = when (pkg) {
        "com.whatsapp" -> "واتساب"
        "com.whatsapp.w4b" -> "Business"
        "com.whatsapp#2" -> "واتساب 2 (التوأم)"
        else -> "الافتراضي"
    }

    fun badge(pkg: String): String = when (pkg) {
        "com.whatsapp" -> "🟢 واتساب"
        "com.whatsapp.w4b" -> "💼 Business"
        "com.whatsapp#2" -> "🟢② واتساب 2"
        else -> "الافتراضي"
    }

    fun mime(name: String): String {
        val ext = name.substringAfterLast('.', "").lowercase()
        return android.webkit.MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext) ?: "*/*"
    }
}
