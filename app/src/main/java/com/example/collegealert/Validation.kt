package com.example.collegealert

import android.widget.EditText

/** Small helpers that show a clear error message directly under/inside the field. */
object Validation {

    /**
     * Returns the trimmed text when valid, otherwise sets an error on the field and returns null.
     * If [required] is false and the field is empty, an empty string is returned (valid).
     */
    fun text(field: EditText, label: String, min: Int, max: Int, required: Boolean = true): String? {
        val value = field.text.toString().trim()
        if (value.isEmpty()) {
            if (required) {
                field.error = "$label is required"
                return null
            }
            return ""
        }
        if (value.length < min) {
            field.error = "$label must be at least $min characters"
            return null
        }
        if (value.length > max) {
            field.error = "$label must be at most $max characters"
            return null
        }
        return value
    }

    /** Returns the whole number when valid and within [min]..[max], otherwise sets an error and returns null. */
    fun number(field: EditText, label: String, min: Int, max: Int): Int? {
        val raw = field.text.toString().trim()
        if (raw.isEmpty()) {
            field.error = "$label is required"
            return null
        }
        val n = raw.toIntOrNull()
        if (n == null) {
            field.error = "$label must be a whole number"
            return null
        }
        if (n < min || n > max) {
            field.error = "$label must be between $min and $max"
            return null
        }
        return n
    }
}
