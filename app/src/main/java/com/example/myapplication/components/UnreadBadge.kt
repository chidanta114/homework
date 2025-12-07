package com.example.myapplication.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Badge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun UnreadBadge(
    count: Int,
    modifier: Modifier = Modifier
) {
    if (count > 0) {
        Badge(
            containerColor = MaterialTheme.colorScheme.error,
            modifier = modifier
        ) {
            Text(
                text = if (count > 99) "99+" else count.toString(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onError
            )
        }
    }
}

@Composable
fun SmallUnreadDot(
    modifier: Modifier = Modifier
) {
    Badge(
        containerColor = MaterialTheme.colorScheme.error,
        modifier = modifier.size(8.dp)
    ) {}
}