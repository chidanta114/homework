package com.example.myapplication.data.fake

import com.example.myapplication.data.model.Message
import com.example.myapplication.data.model.MessageType
import com.example.myapplication.R

object FakeData {

    // 模拟头像资源
    private val avatarResources = listOf(
        R.drawable.haoxuan,
        R.drawable.haoxuan,
        R.drawable.haoxuan,
        R.drawable.haoxuan,
        R.drawable.haoxuan
    )

    // 模拟昵称
    private val nicknames = listOf(
        "抖音小助手",
        "直播运营官",
        "活动中心",
        "好友推荐",
        "系统通知",
        "视频创作者",
        "音乐达人",
        "美食探店",
        "旅行博主",
        "健身教练"
    )

    // 模拟消息预览
    private val messagePreviews = listOf(
        "你关注的直播开始了，快来观看吧！",
        "你有一条新的好友请求",
        "恭喜！你获得了专属优惠券",
        "你发布的视频获得了100个赞",
        "明天记得参加我们的线上活动",
        "你收到了一条新评论",
        "你的好友刚刚发布了新作品",
        "热门挑战赛等你来参与",
        "专属特效模板已上线",
        "周末特惠活动进行中"
    )

    fun generateFakeMessages(count: Int = 20): List<Message> {
        return List(count) { index ->
            val type = when (index % 5) {
                0 -> MessageType.TEXT
                1 -> MessageType.IMAGE
                2 -> MessageType.BUTTON
                3 -> MessageType.SYSTEM
                else -> MessageType.LIVE
            }

            Message(
                id = "msg_${System.currentTimeMillis()}_$index",
                nickname = nicknames[index % nicknames.size],
                avatarRes = avatarResources[index % avatarResources.size],
                preview = messagePreviews[index % messagePreviews.size],
                time = System.currentTimeMillis() - (index * 3600000L), // 模拟不同时间
                unreadCount = if (index < 5) (1..10).random() else 0,
                type = type,
                content = "这是第 ${index + 1} 条消息的完整内容",
                imageUrl = if (type == MessageType.IMAGE) "https://example.com/image.jpg" else null,
                buttonText = if (type == MessageType.BUTTON) "领取奖励" else null,
                isPinned = index < 3 // 前3条消息置顶
            )
        }
    }

    // 生成单条模拟消息
    fun generateFakeMessage(): Message {
        val randomIndex = (0 until nicknames.size).random()
        val type = MessageType.entries.random()

        return Message(
            id = "msg_${System.currentTimeMillis()}_${(0..1000).random()}",
            nickname = nicknames[randomIndex],
            avatarRes = avatarResources[randomIndex % avatarResources.size],
            preview = messagePreviews[randomIndex % messagePreviews.size],
            time = System.currentTimeMillis(),
            unreadCount = (0..5).random(),
            type = type,
            content = "这是一条新的模拟消息内容",
            imageUrl = if (type == MessageType.IMAGE) "https://example.com/new_image.jpg" else null,
            buttonText = if (type == MessageType.BUTTON) "立即参与" else null
        )
    }
}