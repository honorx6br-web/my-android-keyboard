package com.example.mykeyboard

import android.inputmethodservice.InputMethodService
import android.view.KeyEvent
import android.view.View
import android.widget.Button

class SimpleKeyboardService : InputMethodService() {

    override fun onCreateInputView(): View {
        val view = layoutInflater.inflate(R.layout.keyboard_view, null)

        val charButtons = listOf(
            R.id.btn_a to "a",
            R.id.btn_b to "b",
            R.id.btn_c to "c"
        )

        for ((id, text) in charButtons) {
            view.findViewById<Button>(id).setOnClickListener {
                currentInputConnection?.commitText(text, 1)
            }
        }

        view.findViewById<Button>(R.id.btn_space).setOnClickListener {
            currentInputConnection?.commitText(" ", 1)
        }

        view.findViewById<Button>(R.id.btn_del).setOnClickListener {
            val ic = currentInputConnection ?: return@setOnClickListener
            val selected = ic.getSelectedText(0)
            if (!selected.isNullOrEmpty()) {
                ic.commitText("", 1)
            } else {
                ic.deleteSurroundingText(1, 0)
            }
        }

        view.findViewById<Button>(R.id.btn_enter).setOnClickListener {
            val ic = currentInputConnection ?: return@setOnClickListener
            val editorInfo = currentInputEditorInfo
            val imeOptions = editorInfo?.imeOptions ?: 0
            val actionId = imeOptions and android.view.inputmethod.EditorInfo.IME_MASK_ACTION

            if (actionId != android.view.inputmethod.EditorInfo.IME_ACTION_NONE &&
                actionId != android.view.inputmethod.EditorInfo.IME_ACTION_UNSPECIFIED
            ) {
                ic.performEditorAction(actionId)
            } else {
                ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))
                ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER))
            }
        }

        return view
    }
}
