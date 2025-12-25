package com.example.googlesigninapp.utils

import java.util.regex.Pattern

fun containsEmojiOrInvalid(text: String): Boolean {
    val emojiRegex = Pattern.compile("[\\p{So}\\p{Cn}]+")
    return emojiRegex.matcher(text).find()
}