package com.freebuff.linkfix

import android.Manifest
import android.animation.ObjectAnimator
import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.view.animation.OvershootInterpolator
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private lateinit var tvStatus: TextView
    private lateinit var tvBanner: TextView
    private lateinit var tvBannerSub: TextView
    private lateinit var cardOriginal: View
    private lateinit var cardResult: View
    private lateinit var tvFixed: TextView
    private lateinit var tvOriginal: TextView
    private lateinit var tvPlatform: TextView
    private lateinit var btnShare: Button
    private lateinit var btnCopy: Button
    private lateinit var btnClipboard: Button
    private lateinit var tvTotal: TextView
    private lateinit var statsList: LinearLayout

    private var lastFixed: String? = null
    private var lastHandledClip: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvStatus = findViewById(R.id.tvStatus)
        tvBanner = findViewById(R.id.tvBanner)
        tvBannerSub = findViewById(R.id.tvBannerSub)
        cardOriginal = findViewById(R.id.cardOriginal)
        cardResult = findViewById(R.id.cardResult)
        tvFixed = findViewById(R.id.tvFixed)
        tvOriginal = findViewById(R.id.tvOriginal)
        tvPlatform = findViewById(R.id.tvPlatform)
        btnShare = findViewById(R.id.btnShare)
        btnCopy = findViewById(R.id.btnCopy)
        btnClipboard = findViewById(R.id.btnClipboard)
        tvTotal = findViewById(R.id.tvTotal)
        statsList = findViewById(R.id.statsList)

        btnShare.setOnClickListener { shareResult() }
        btnCopy.setOnClickListener {
            val fixed = lastFixed
            if (fixed != null) {
                copyToClipboard(fixed)
                Toast.makeText(this, "Link copiado de nuevo", Toast.LENGTH_SHORT).show()
            }
        }
        btnClipboard.setOnClickListener {
            val text = readClipboard()
            if (text.isNullOrBlank()) {
                Toast.makeText(this, "El portapapeles está vacío", Toast.LENGTH_SHORT).show()
            } else {
                convert(text, fromAuto = false)
            }
        }

        askNotificationPermission()
    }

    override fun onResume() {
        super.onResume()
        refreshStats()
        checkClipboard()
    }

    private fun refreshStats() {
        tvTotal.text = Stats.total(this).toString()
        statsList.removeAllViews()
        val stats = Stats.byNetwork(this)
        val max = stats.maxOfOrNull { it.count }?.coerceAtLeast(1) ?: 1
        for (s in stats) {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(0, dp(8), 0, dp(8))
            }
            val label = TextView(this).apply {
                text = s.label
                setTextColor(getColor(R.color.white))
                textSize = 14f
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            }
            val count = TextView(this).apply {
                text = s.count.toString()
                setTextColor(getColor(if (s.count > 0) R.color.accent else R.color.gray))
                textSize = 14f
                setTypeface(typeface, android.graphics.Typeface.BOLD)
                gravity = Gravity.END
            }
            val top = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }
            top.addView(label)
            top.addView(count)

            val track = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                setBackgroundResource(R.drawable.bg_track)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, dp(4)
                ).apply { topMargin = dp(8) }
            }
            if (s.count > 0) {
                track.addView(View(this).apply {
                    setBackgroundResource(R.drawable.bg_fill)
                    layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, s.count.toFloat())
                })
                track.addView(View(this).apply {
                    layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, (max - s.count).toFloat())
                })
            }

            row.addView(top)
            row.addView(track)
            statsList.addView(row)
        }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private fun checkClipboard() {
        val text = readClipboard() ?: return
        if (text == lastHandledClip) return
        lastHandledClip = text
        val result = LinkFixer.fix(text)
        if (result.fixed == null) {
            // Do not shout at the user for normal copied text.
            if (lastFixed == null) resetUi()
            return
        }
        convert(text, fromAuto = true)
    }

    private fun convert(text: String, fromAuto: Boolean) {
        val result = LinkFixer.fix(text)
        val fixed = result.fixed
        if (fixed == null) {
            if (!fromAuto) showError(result.message ?: "No pude arreglar ese link.")
            return
        }

        lastFixed = fixed
        copyToClipboard(fixed)
        Stats.record(this, result.platform)
        refreshStats()

        tvStatus.text = "LINK CONVERTIDO"
        tvStatus.setTextColor(getColor(R.color.accent))
        tvBanner.text = "Listo para Discord"
        tvBannerSub.text = "Ya está copiado. Pégalo en el chat y el video se ve solo."
        tvBannerSub.setTextColor(getColor(R.color.gray))

        cardOriginal.visibility = View.VISIBLE
        cardResult.visibility = View.VISIBLE
        tvOriginal.text = result.original ?: ""
        tvFixed.text = fixed
        tvPlatform.text = result.platform ?: ""

        btnShare.visibility = View.VISIBLE
        showCopy(true)

        animateBanner()
        vibrate()
    }

    private fun showError(message: String) {
        lastFixed = null
        tvStatus.text = "NO SE PUDO ARREGLAR"
        tvStatus.setTextColor(getColor(R.color.red))
        tvBanner.text = "Ese link no se puede arreglar"
        tvBannerSub.text = message
        tvBannerSub.setTextColor(getColor(R.color.gray))
        cardOriginal.visibility = View.GONE
        cardResult.visibility = View.GONE
        btnShare.visibility = View.GONE
        showCopy(false)
        animateBanner()
    }

    private fun resetUi() {
        lastFixed = null
        tvStatus.text = "ESPERANDO LINK"
        tvStatus.setTextColor(getColor(R.color.gray))
        tvBanner.text = "Pega o comparte un link"
        tvBannerSub.text = "Comparte un link desde cualquier app y lo arreglo por ti."
        tvBannerSub.setTextColor(getColor(R.color.gray))
        cardOriginal.visibility = View.GONE
        cardResult.visibility = View.GONE
        tvFixed.text = ""
        tvOriginal.text = ""
        tvPlatform.text = ""
        btnShare.visibility = View.GONE
        showCopy(false)
    }

    private fun showCopy(visible: Boolean) {
        btnCopy.visibility = if (visible) View.VISIBLE else View.GONE
        val lp = btnClipboard.layoutParams as LinearLayout.LayoutParams
        lp.marginStart = if (visible) dp(10) else 0
        btnClipboard.layoutParams = lp
    }

    private fun shareResult() {
        val fixed = lastFixed ?: return
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, fixed)
            clipData = ClipData.newPlainText("link arreglado", fixed)
        }
        startActivity(Intent.createChooser(send, "Compartir enlace arreglado"))
    }

    private fun copyToClipboard(text: String) {
        val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText("link arreglado", text))
        // Do not convert our own result again when the app comes back to the front.
        lastHandledClip = text
    }

    private fun readClipboard(): String? {
        return try {
            val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            if (!cm.hasPrimaryClip()) return null
            val clip = cm.primaryClip ?: return null
            if (clip.itemCount == 0) return null
            clip.getItemAt(0).coerceToText(this)?.toString()?.trim()?.takeIf { it.isNotEmpty() }
        } catch (e: Exception) {
            null
        }
    }

    private fun animateBanner() {
        tvBanner.scaleX = 0.9f
        tvBanner.scaleY = 0.9f
        ObjectAnimator.ofPropertyValuesHolder(
            tvBanner,
            android.animation.PropertyValuesHolder.ofFloat(View.SCALE_X, 0.9f, 1f),
            android.animation.PropertyValuesHolder.ofFloat(View.SCALE_Y, 0.9f, 1f)
        ).apply {
            duration = 380
            interpolator = OvershootInterpolator(1.6f)
            start()
        }
    }

    private fun vibrate() {
        try {
            val effect = VibrationEffect.createOneShot(140, VibrationEffect.DEFAULT_AMPLITUDE)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                vm.defaultVibrator.vibrate(effect)
            } else {
                @Suppress("DEPRECATION")
                val v = getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
                v.vibrate(effect)
            }
        } catch (e: Exception) {
            // Vibration is only a nice extra.
        }
    }

    private fun askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 10)
        }
    }
}
