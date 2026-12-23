package tr.nobet.tv.tv

import android.content.Context
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import tr.nobet.tv.R

/** Boş durum, güvenli mod ve "tüm kameralar kapalı" ekranı: adres ve QR. */
class InfoScreen(context: Context) : FrameLayout(context) {

    private val logo = ImageView(context).apply { setImageResource(R.drawable.ic_logo) }
    private val heading = context.text(30f, R.color.text, bold = true).apply { gravity = Gravity.START }
    private val body = context.text(16f, R.color.muted).apply { gravity = Gravity.START }
    private val openOn = context.text(16f, R.color.text).apply {
        gravity = Gravity.START
        setText(R.string.open_on)
    }
    private val address = context.text(30f, R.color.accent, bold = true).apply { gravity = Gravity.START }
    private val qr = ImageView(context)
    private var qrContent = ""

    private val content = LinearLayout(context).apply {
        gravity = Gravity.CENTER_VERTICAL
        val left = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            addView(logo, LinearLayout.LayoutParams(context.dp(64), context.dp(64)).apply { bottomMargin = context.dp(12) })
            addView(heading)
            addView(body, spaced(6))
            addView(openOn, spaced(24))
            addView(address, spaced(2))
        }
        addView(left, LinearLayout.LayoutParams(context.dp(480), LayoutParams.WRAP_CONTENT))
        addView(qr, LinearLayout.LayoutParams(context.dp(220), context.dp(220)).apply { marginStart = context.dp(48) })
    }

    init {
        setBackgroundResource(R.color.background)
        addView(content, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT, Gravity.CENTER))
    }

    private fun spaced(top: Int) = LinearLayout.LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT)
        .apply { topMargin = context.dp(top) }

    fun show(title: String, text: String, url: String?) {
        heading.text = title
        body.text = text
        address.text = url ?: context.getString(R.string.no_network)
        qr.visibility = if (url != null) View.VISIBLE else View.GONE
        if (url != null && url != qrContent) {
            qrContent = url
            qr.setImageBitmap(qrBitmap(url, context.dp(220)))
        }
    }

    /** Uzun süre sabit duran yazı ekran izi bırakmasın. */
    fun shift(step: Int) {
        content.translationX = context.dp((step % 3 - 1) * 12).toFloat()
        content.translationY = context.dp((step / 3 % 3 - 1) * 8).toFloat()
    }
}

/** Kumanda, fare ya da klavyesi olanlar için TV üzerindeki kısa ayar listesi. */
class SettingsMenu(context: Context) : LinearLayout(context) {

    class Item(val label: String, val action: () -> Unit)

    private val items = LinearLayout(context).apply { orientation = VERTICAL }
    private val footer = context.text(12f, R.color.muted)

    init {
        orientation = VERTICAL
        setBackgroundResource(R.drawable.panel)
        setPadding(context.dp(16), context.dp(16), context.dp(16), context.dp(12))
        addView(
            context.text(20f, R.color.text, bold = true).apply {
                setText(R.string.menu_title)
                gravity = Gravity.START
                setPadding(context.dp(14), 0, 0, 0)
            },
            LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT),
        )
        addView(items, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT).apply { topMargin = context.dp(8) })
        addView(footer, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT).apply { topMargin = context.dp(8) })
        visibility = GONE
    }

    fun show(list: List<Item>, about: String) {
        val wasHidden = visibility != VISIBLE
        val focused = (0 until items.childCount).indexOfFirst { items.getChildAt(it).isFocused }
        visibility = VISIBLE
        while (items.childCount > list.size) items.removeViewAt(items.childCount - 1)
        list.forEachIndexed { index, item ->
            val row = items.getChildAt(index) as TextView? ?: context.text(15f, R.color.text).apply {
                setTextColor(context.getColorStateList(R.color.menu_text))
                setBackgroundResource(R.drawable.menu_item)
                gravity = Gravity.CENTER_VERTICAL
                isFocusable = true
                isFocusableInTouchMode = true
                isClickable = true
                setPadding(context.dp(14), context.dp(7), context.dp(14), context.dp(7))
                items.addView(this, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT))
            }
            row.text = item.label
            row.setOnClickListener { item.action() }
            row.setOnTouchListener { view, event ->
                if (event.actionMasked == android.view.MotionEvent.ACTION_DOWN) view.requestFocus()
                false
            }
        }
        footer.text = about
        if (wasHidden || focused < 0) items.getChildAt(0)?.post { items.getChildAt(0)?.requestFocusFromTouch() }
    }
}
