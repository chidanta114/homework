package com.example.myapplication.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp

@Composable
fun MessageSkeleton(
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
        ) {
            // 头像骨架
            Surface(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape),
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
            ) {}

            Spacer(modifier = Modifier.width(12.dp))

            // 内容骨架
            Column(
                modifier = Modifier.weight(1f)
            ) {
                // 昵称骨架
                Surface(
                    modifier = Modifier
                        .height(16.dp)
                        .fillMaxWidth(0.6f),
                    shape = RoundedCornerShape(4.dp),
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
                ) {}

                Spacer(modifier = Modifier.height(8.dp))

                // 预览骨架
                Surface(
                    modifier = Modifier
                        .height(14.dp)
                        .fillMaxWidth(0.8f),
                    shape = RoundedCornerShape(4.dp),
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
                ) {}

                Spacer(modifier = Modifier.height(4.dp))

                // 第二行预览骨架
                Surface(
                    modifier = Modifier
                        .height(14.dp)
                        .fillMaxWidth(0.4f),
                    shape = RoundedCornerShape(4.dp),
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
                ) {}
            }

            // 时间骨架
            Surface(
                modifier = Modifier
                    .size(40.dp, 12.dp),
                shape = RoundedCornerShape(4.dp),
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
            ) {}
        }
    }
}

@Composable
fun MessageListSkeleton(
    itemCount: Int = 5
) {
    Column {
        repeat(itemCount) {
            MessageSkeleton()
        }
    }
}
