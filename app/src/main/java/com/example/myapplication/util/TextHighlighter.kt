package com.example.myapplication.util

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle

object TextHighlighter {

    fun highlightText(text: String, query: String): AnnotatedString {
        if (query.isEmpty()) return AnnotatedString(text)

        return buildAnnotatedString {
            var currentIndex = 0
            val lowerText = text.lowercase()
            val lowerQuery = query.lowercase()

            while (currentIndex < lowerText.length) {
                val startIndex = lowerText.indexOf(lowerQuery, currentIndex)
                if (startIndex == -1) {
                    // 添加剩余的非高亮文本
                    append(text.substring(currentIndex))
                    break
                }

                // 添加高亮前的文本
                if (startIndex > currentIndex) {
                    append(text.substring(currentIndex, startIndex))
                }

                // 添加高亮文本
                withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                    append(text.substring(startIndex, startIndex + query.length))
                }

                currentIndex = startIndex + query.length
            }
        }
    }
}