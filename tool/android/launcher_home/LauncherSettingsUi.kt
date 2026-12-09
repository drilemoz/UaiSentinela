package alsistemas.uaisentinela.launcher

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.res.ColorStateList
import android.view.ViewGroup
import android.widget.RadioButton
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
    enum class ActionStyle { PRIMARY, SECONDARY, TERTIARY }

    private fun stateColors(enabled: Int, disabled: Int = design.muted) = ColorStateList(
        arrayOf(intArrayOf(-android.R.attr.state_enabled), intArrayOf()), intArrayOf(disabled, enabled))
    fun dp(value: Int) = LauncherDesign.dp(context, value)
    fun column() = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
    fun label(value: String, size: Float = 14f, muted: Boolean = false) = TextView(context).apply {
        text = value; textSize = size; setTextColor(stateColors(if (muted) design.muted else design.text))
    }
    fun dialogHeader(title: String, close: () -> Unit) = LinearLayout(context).apply {
        gravity = Gravity.CENTER_VERTICAL
        setPadding(dp(LauncherDesign.SCREEN_MARGIN_DP), dp(8), dp(8), dp(4))
        addView(label(title, 20f).apply { setTypeface(null, Typeface.BOLD) }, LinearLayout.LayoutParams(0, -2, 1f))
        addView(LauncherHeaderIcons.button(context, design, LauncherHeaderIcons.Kind.CLOSE, "Fechar $title", close),
            LinearLayout.LayoutParams(dp(LauncherDesign.TOUCH_DP), dp(LauncherDesign.TOUCH_DP)))
    }
    fun button(value: String, description: String = value, style: ActionStyle = ActionStyle.SECONDARY, action: () -> Unit) = Button(context).apply {
        text = value; contentDescription = description; textSize = 14f; isAllCaps = false
        minimumHeight = dp(48); minimumWidth = dp(48); minWidth = dp(48); elevation = 0f
        stateListAnimator = null; backgroundTintList = null
        val fill = when (style) {
            ActionStyle.PRIMARY -> design.primary
            ActionStyle.SECONDARY -> design.raised
            ActionStyle.TERTIARY -> android.graphics.Color.TRANSPARENT
        }
        background = design.interactive(context, fill, LauncherDesign.CONTROL_RADIUS_DP, style == ActionStyle.SECONDARY)
        val foreground = when (style) {
            ActionStyle.PRIMARY -> if (design.dark) design.background else android.graphics.Color.WHITE
            ActionStyle.SECONDARY -> design.text
            ActionStyle.TERTIARY -> design.primary
        }
        setTextColor(stateColors(foreground)); setPadding(dp(10), dp(4), dp(10), dp(4))
        setOnClickListener { action() }
    }
    fun helpButton(description: String, action: () -> Unit) = button("?", description, ActionStyle.TERTIARY, action)
    fun helpRow(title: String, subtitle: String? = null, action: () -> Unit) = navigationRow("?", title, subtitle, action)
    fun status(value: String, positive: Boolean = false) = label(value, 13f, true).apply {
        setTextColor(if (positive) design.green else design.muted)
        background = design.shape(context, design.raised, 12, false)
        setPadding(dp(12), dp(8), dp(12), dp(8))
    }
    fun heading(value: String) = label(value, 13f).apply {
        setTextColor(design.primary); setTypeface(null, Typeface.BOLD)
        setPadding(dp(8), dp(12), dp(8), dp(5))
    }
    fun selector(parent: LinearLayout, title: String, options: List<String>, selected: Int): Spinner {
        val horizontal = context.resources.configuration.screenWidthDp >= 360 && context.resources.configuration.fontScale <= 1.15f &&
            options.all { it.length <= 22 } && title.length <= 30
        val row = LinearLayout(context).apply {
            orientation = if (horizontal) LinearLayout.HORIZONTAL else LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
            background = design.shape(context, design.raised, 12, false)
            setPadding(dp(12), dp(4), dp(8), dp(4))
            addView(label(title, 14f).apply { setPadding(0, 0, dp(6), 0) },
                if (horizontal) LinearLayout.LayoutParams(0, -2, 1f) else LinearLayout.LayoutParams(-1, -2))
        }
        val spinner = Spinner(context, Spinner.MODE_DROPDOWN).apply {
            adapter = object : ArrayAdapter<String>(context, android.R.layout.simple_spinner_item, options) {
                private fun themed(view: View): View = view.apply {
                    (this as? TextView)?.apply {
                        setTextColor(stateColors(design.text)); textSize = 14f
                        minimumHeight = dp(48); gravity = Gravity.CENTER_VERTICAL
                        setSingleLine(false)
                        setPadding(dp(8), dp(6), dp(8), dp(6))
                    }
                }
                override fun getView(position: Int, convertView: View?, parent: ViewGroup): View =
                    themed(super.getView(position, convertView, parent))
                override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View =
                    themed(super.getDropDownView(position, convertView, parent))
            }.also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
            setPopupBackgroundDrawable(design.shape(context, design.surface, 12))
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
            text = title; textSize = 15f; setTextColor(stateColors(design.text)); isChecked = selected
            minimumHeight = dp(48); setPadding(dp(12), dp(6), dp(12), dp(6))
            switchPadding = dp(12)
            background = design.shape(context, design.raised, 12, false)
            thumbTintList = android.content.res.ColorStateList(
                arrayOf(intArrayOf(-android.R.attr.state_enabled), intArrayOf(android.R.attr.state_checked), intArrayOf()),
                intArrayOf(design.border, design.primary, design.muted))
            trackTintList = ColorStateList(
                arrayOf(intArrayOf(-android.R.attr.state_enabled), intArrayOf(android.R.attr.state_checked), intArrayOf()),
                intArrayOf(design.border, (design.primary and 0x00FFFFFF) or 0x66000000, design.border))
        }
        append(parent, control)
        return control
    }
    fun textField(prompt: String) = EditText(context).apply {
        hint = prompt; contentDescription = prompt
        setSingleLine(true); textSize = 15f; setTextColor(stateColors(design.text)); setHintTextColor(design.muted)
        inputType = android.text.InputType.TYPE_CLASS_TEXT
        imeOptions = android.view.inputmethod.EditorInfo.IME_ACTION_DONE
        minHeight = dp(48); setPadding(dp(12), dp(8), dp(12), dp(8))
        background = design.shape(context, design.raised, 12)
    }
    fun searchField(prompt: String = "Buscar configurações") = textField(prompt).apply {
        inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
        imeOptions = android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH
    }
    fun radio(value: String, choiceId: Int) = RadioButton(context).apply {
        id = choiceId; text = value; textSize = 15f; setTextColor(stateColors(design.text))
        minimumHeight = dp(48); setPadding(dp(6), 0, dp(6), 0)
        buttonTintList = ColorStateList(
            arrayOf(intArrayOf(-android.R.attr.state_enabled), intArrayOf(android.R.attr.state_checked), intArrayOf()),
            intArrayOf(design.border, design.primary, design.muted))
    }
    fun navigationRow(symbol: String, title: String, subtitle: String? = null, action: () -> Unit): View =
        LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(LauncherDesign.TOUCH_DP); setPadding(dp(12), dp(8), dp(12), dp(8))
            background = design.interactive(context, design.raised, LauncherDesign.CONTROL_RADIUS_DP, false)
            isFocusable = true; contentDescription = listOfNotNull(title, subtitle).joinToString(", ")
            val icon = label(symbol, 20f).apply {
                gravity = Gravity.CENTER; setTextColor(design.primary)
                background = design.shape(context, design.surface, LauncherDesign.CONTROL_RADIUS_DP, false)
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }
            addView(icon, LinearLayout.LayoutParams(dp(36), dp(36)))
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
    fun append(parent: LinearLayout, child: View, gapDp: Int = 4) {
        parent.addView(child, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(gapDp) })
    }
    fun style(dialog: AlertDialog) = style(dialog, 100)
    fun style(dialog: AlertDialog, backgroundOpacity: Int) {
        dialog.window?.setBackgroundDrawable(design.shape(context, LauncherOpacityPolicy.folderColor(design.surface, backgroundOpacity), LauncherDesign.POPUP_RADIUS_DP, false))
        dialog.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE or
            WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN)
        for (which in listOf(AlertDialog.BUTTON_POSITIVE, AlertDialog.BUTTON_NEGATIVE, AlertDialog.BUTTON_NEUTRAL)) {
            dialog.getButton(which)?.apply { isAllCaps = false; setTextColor(stateColors(design.primary)); minimumHeight = dp(48) }
        }
    }
    fun show(builder: AlertDialog.Builder, backgroundOpacity: Int = 100): AlertDialog = builder.create().also {
        it.show(); style(it, backgroundOpacity)
    }
    /** Shared scrollable action list. Dismiss before dispatch, including nested dialogs. */
    fun choices(title: String, options: List<String>, negative: String = "Cancelar",
                symbol: (Int) -> String = { index -> actionSymbol(options[index]) },
                onNegative: (() -> Unit)? = null, onSelect: (Int) -> Unit) {
        val content = column().apply { setPadding(dp(12), dp(6), dp(12), dp(6)) }
        val dialog = AlertDialog.Builder(context).setTitle(title)
            .setView(android.widget.ScrollView(context).apply { addView(content) })
            .setNegativeButton(negative) { _, _ -> onNegative?.invoke() }.create()
        options.forEachIndexed { index, option ->
            append(content, navigationRow(symbol(index), option) { dialog.dismiss(); onSelect(index) })
        }
        dialog.show(); style(dialog)
    }
    fun actionSymbol(label: String): String = when {
        label.startsWith("Excluir") || label.startsWith("Remover") || label.startsWith("Desinstalar") -> "−"
        label.startsWith("Renomear") -> "✎"
        label.contains("esquerda") || label.contains("antes") -> "←"
        label.contains("direita") || label.contains("depois") -> "→"
        label.startsWith("Adicionar") || label.startsWith("Criar") -> "+"
        label.startsWith("Abrir") -> "↗"
        else -> "›"
    }
    fun help(title: String, message: String) {
        show(AlertDialog.Builder(context).setTitle(title).setMessage(message)
            .setPositiveButton("Entendi", null))
    }
}
