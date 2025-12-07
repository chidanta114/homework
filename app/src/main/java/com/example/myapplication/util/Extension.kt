package com.example.myapplication.util

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle

fun String.highlightQuery(query: String): AnnotatedString {
    if (query.isEmpty()) return AnnotatedString(this)

    return buildAnnotatedString {
        var currentIndex = 0
        val lowerThis = this@highlightQuery.lowercase()
        val lowerQuery = query.lowercase()

        while (currentIndex < lowerThis.length) {
            val startIndex = lowerThis.indexOf(lowerQuery, currentIndex)
            if (startIndex == -1) {
                append(this@highlightQuery.substring(currentIndex))
                break
            }

            // 添加非高亮部分
            if (startIndex > currentIndex) {
                append(this@highlightQuery.substring(currentIndex, startIndex))
            }

            // 添加高亮部分
            withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                append(this@highlightQuery.substring(startIndex, startIndex + query.length))
            }

            currentIndex = startIndex + query.length
        }
    }
}
