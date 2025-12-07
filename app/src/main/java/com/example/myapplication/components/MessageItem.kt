package com.example.myapplication.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.myapplication.data.model.Message
import com.example.myapplication.data.model.MessageType
import com.example.myapplication.util.TimeFormatter
import com.example.myapplication.util.highlightQuery

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessageItem(
    message: Message,
    onItemClick: (Message) -> Unit,
    modifier: Modifier = Modifier,
    searchQuery: String = ""
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onItemClick(message) }
            .padding(horizontal = 16.dp, vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (message.isPinned) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.1f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 头像和类型标识
            Box {
                // 头像
                androidx.compose.foundation.Image(
                    painter = painterResource(id = message.avatarRes),
                    contentDescription = null,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )

                // 消息类型标识
                MessageTypeIcon(
                    type = message.type,
                    modifier = Modifier
                        .size(20.dp)
                        .align(Alignment.BottomEnd)
                        .background(MaterialTheme.colorScheme.background, CircleShape)
                        .padding(3.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // 消息内容
            Column(
                modifier = Modifier.weight(1f)
            ) {
                // 第一行：昵称 + 时间
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = getDisplayName(message),
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = TimeFormatter.formatMessageTime(message.time),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                // 第二行：消息预览
                MessagePreview(
                    message = message,
                    searchQuery = searchQuery
                )

                // 第三行：特殊内容（图片、按钮等）
                if (message.type == MessageType.IMAGE || message.type == MessageType.BUTTON) {
                    Spacer(modifier = Modifier.height(8.dp))
                    MessageExtraContent(message = message)
                }
            }

            // 未读角标
            if (message.unreadCount > 0) {
                Spacer(modifier = Modifier.width(8.dp))
                Badge(
                    containerColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.align(Alignment.Top)
                ) {
                    Text(
                        text = if (message.unreadCount > 99) "99+" else message.unreadCount.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun MessageTypeIcon(type: MessageType, modifier: Modifier = Modifier) {
    val (icon, tint) = when (type) {
        MessageType.SYSTEM -> Icons.Default.Notifications to MaterialTheme.colorScheme.primary
        MessageType.LIVE -> Icons.Default.LiveTv to Color(0xFFFF3B30)
        MessageType.IMAGE -> Icons.Default.Image to MaterialTheme.colorScheme.secondary
        else -> null to Color.Unspecified
    }

    icon?.let {
        Icon(
            imageVector = it,
            contentDescription = null,
            modifier = modifier,
            tint = tint
        )
    }
}

@Composable
private fun getDisplayName(message: Message): String {
    // 优先显示备注名
    return if (message.remark?.isNotEmpty() == true) {
        message.remark
    } else {
        message.nickname
    }
}

@Composable
private fun MessagePreview(message: Message, searchQuery: String) {
    val previewText = when (message.type) {
        MessageType.IMAGE -> "[图片] ${message.preview}"
        MessageType.BUTTON -> "[活动] ${message.preview}"
        MessageType.LIVE -> "[直播] ${message.preview}"
        MessageType.SYSTEM -> "[系统] ${message.preview}"
        else -> message.preview
    }

    Text(
        text = previewText,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis
    )
}

@Composable
private fun MessageExtraContent(message: Message) {
    when (message.type) {
        MessageType.IMAGE -> {
            // 图片预览
            Card(
                modifier = Modifier
                    .height(80.dp)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Image,
                        contentDescription = "图片消息",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        MessageType.BUTTON -> {
            message.buttonText?.let { buttonText ->
                Button(
                    onClick = { },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text(buttonText)
                }
            }
        }
        else -> {
        }
    }
}