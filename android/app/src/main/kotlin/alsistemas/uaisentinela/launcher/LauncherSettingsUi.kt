package alsistemas.uaisentinela.launcher

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.graphics.Typeface
import android.view.ContextThemeWrapper
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.Switch
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView

/** Native settings primitives, using the same appearance tokens as HOME and AL Sistemas. */
internal class LauncherSettingsUi(activity: Activity, val design: LauncherDesign) {
    val context: Context = ContextThemeWrapper(activity, if (design.dark)
        android.R.style.Theme_Material_Dialog_Alert else android.R.style.Theme_Material_Light_Dialog_Alert)
    val popupContext: Context = ContextThemeWrapper(activity, if (design.dark)
        android.R.style.Theme_Material else android.R.style.Theme_Material_Light)
    fun dp(value: Int) = LauncherDesign.dp(context, value)
    fun column() = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
    fun label(value: String, size: Float = 14f, muted: Boolean = false) = TextView(context).apply {
        text = value; textSize = size; setTextColor(if (muted) design.muted else design.text)
    }
    fun button(value: String, description: String = value, action: () -> Unit) = Button(context).apply {
        text = value; contentDescription = description; textSize = 14f; isAllCaps = false
        minimumHeight = dp(48); minimumWidth = dp(48); minWidth = dp(48); elevation = 0f
        stateListAnimator = null; backgroundTintList = null
        background = design.interactive(context, design.raised, 12, false)
        setTextColor(design.text); setPadding(dp(10), dp(4), dp(10), dp(4))
        setOnClickListener { action() }
    }
    fun heading(value: String) = label(value, 13f).apply {
        setTextColor(design.primary); setTypeface(null, Typeface.BOLD)
        setPadding(dp(8), dp(12), dp(8), dp(5))
    }
    fun selector(parent: LinearLayout, title: String, options: List<String>, selected: Int): Spinner {
        val horizontal = context.resources.configuration.screenWidthDp >= 360
        val row = LinearLayout(context).apply {
            orientation = if (horizontal) LinearLayout.HORIZONTAL else LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
            background = design.shape(context, design.raised, 12, false)
            setPadding(dp(12), dp(4), dp(8), dp(4))
            addView(label(title, 14f).apply { setPadding(0, 0, dp(6), 0) },
                if (horizontal) LinearLayout.LayoutParams(0, -2, 1f) else LinearLayout.LayoutParams(-1, -2))
        }
        val spinner = Spinner(context).apply {
            adapter = ArrayAdapter(context, android.R.layout.simple_spinner_item, options).also {
                it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            }
            setSelection(selected.coerceIn(options.indices))
            minimumHeight = dp(48); contentDescription = title
            backgroundTintList = android.content.res.ColorStateList.valueOf(design.muted)
        }
        row.addView(spinner, if (horizontal) LinearLayout.LayoutParams(0, -2, 1.15f) else LinearLayout.LayoutParams(-1, -2))
        append(parent, row)
        return spinner
    }
    fun switch(parent: LinearLayout, title: String, selected: Boolean): Switch {
        val control = Switch(context).apply {
            text = title; textSize = 15f; setTextColor(design.text); isChecked = selected
            minimumHeight = dp(48); setPadding(dp(12), dp(6), dp(12), dp(6))
            switchPadding = dp(12)
            background = design.shape(context, design.raised, 12, false)
            thumbTintList = android.content.res.ColorStateList(
                arrayOf(intArrayOf(android.R.attr.state_checked), intArrayOf()),
                intArrayOf(design.primary, design.muted))
        }
        append(parent, control)
        return control
    }
    fun searchField() = EditText(context).apply {
        hint = "Buscar configurações"; contentDescription = "Buscar configurações"
        setSingleLine(true); textSize = 15f; setTextColor(design.text); setHintTextColor(design.muted)
        inputType = android.text.InputType.TYPE_CLASS_TEXT
        imeOptions = android.view.inputmethod.EditorInfo.IME_ACTION_DONE
        minHeight = dp(48); setPadding(dp(12), dp(8), dp(12), dp(8))
        background = design.shape(context, design.raised, 12)
    }
    fun navigationRow(symbol: String, title: String, subtitle: String? = null, action: () -> Unit): View =
        LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(52); setPadding(dp(10), dp(7), dp(10), dp(7))
            background = design.interactive(context, design.raised, 12, false)
            isFocusable = true; contentDescription = listOfNotNull(title, subtitle).joinToString(", ")
            val icon = label(symbol, 20f).apply {
                gravity = Gravity.CENTER; setTextColor(design.primary)
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }
            addView(icon, LinearLayout.LayoutParams(dp(36), -2))
            val labels = column().apply {
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
                addView(label(title, 15f))
                if (subtitle != null) addView(label(subtitle, 12f, true))
            }
            addView(labels, LinearLayout.LayoutParams(0, -2, 1f).apply { marginStart = dp(8) })
            addView(label("›", 22f, true).apply {
                gravity = Gravity.CENTER; importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }, LinearLayout.LayoutParams(dp(24), -2))
            setOnClickListener { action() }
        }
    fun append(parent: LinearLayout, child: View) {
        parent.addView(child, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(4) })
    }
    fun style(dialog: AlertDialog) {
        dialog.window?.setBackgroundDrawable(design.shape(context, design.surface, 20, false))
        dialog.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE or
            WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN)
        for (which in listOf(AlertDialog.BUTTON_POSITIVE, AlertDialog.BUTTON_NEGATIVE, AlertDialog.BUTTON_NEUTRAL)) {
            dialog.getButton(which)?.apply { isAllCaps = false; setTextColor(design.primary); minimumHeight = dp(48) }
        }
    }
    fun show(builder: AlertDialog.Builder): AlertDialog = builder.create().also {
        it.show(); style(it)
    }
    fun help(title: String, message: String) {
        show(AlertDialog.Builder(context).setTitle(title).setMessage(message)
            .setPositiveButton("Entendi", null))
    }
}
