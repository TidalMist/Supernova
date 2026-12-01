package com.supernova.launcher.ui

import android.annotation.SuppressLint
import android.content.Context
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import android.widget.LinearLayout

// An app's or a folder's tile. Android owns its visual press timing: in a
// scrolling container it delays the pressed state while deciding whether a
// touch becomes a scroll. A tap still gets the normal pressed feedback.
//
// Folder preparation is separate from that visual state: onTouched reports
// when a finger lands and lifts so FolderParts can prepare the card.
class IconTileLayout @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : LinearLayout(context, attrs, defStyleAttr) {

    // A folder's: true as a finger lands on it, false as it lifts or a
    // scroll takes the touch. It gets the card's views ready (FolderParts).
    var onTouched: ((down: Boolean) -> Unit)? = null


    // A very short tap can be confirmed as a click before Android's delayed
    // pressed state ever appears. Give that click its own immediate icon
    // feedback; a scroll, swipe or drag never calls performClick().
    override fun performClick(): Boolean {
        val icon = findViewById<View>(com.supernova.launcher.R.id.icon)
            ?: findViewById(com.supernova.launcher.R.id.appIcon)
        if (icon != null && !icon.isPressed) PressScale.tap(icon)
        return super.performClick()
    }


    // The click stays View's own.
    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        val handled = super.onTouchEvent(event)
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> if (handled && isClickable) {
                // Keep folder preparation separate from the visual press.
                // View itself delays pressed feedback inside scrolling containers
                // until it can distinguish a tap from a scroll.
                onTouched?.invoke(true)
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> onTouched?.invoke(false)
        }
        return handled
    }
}
