package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.myapplication.data.AppDatabase
import com.example.myapplication.data.repository.MessageRepository
import com.example.myapplication.data.repository.RemarkRepository
import com.example.myapplication.Messages.MessageListScreen
import com.example.myapplication.Messages.MessageListViewModel
import com.example.myapplication.Messages.RemarkScreen
import com.example.myapplication.Messages.RemarkViewModel
import com.example.myapplication.ui.theme.DouyinMessagesTheme

class MainActivity : ComponentActivity() {

    private val database by lazy { AppDatabase.getInstance(this) }
    private val messageRepository by lazy {
        MessageRepository(database.messageDao())
    }
    private val remarkRepository by lazy {
        RemarkRepository(database.remarkDao())
    }

    private val messageListViewModel by viewModels<MessageListViewModel> {
        object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return MessageListViewModel(messageRepository) as T
            }
        }
    }

    @Composable
    private fun RemarkViewModelFactory(
        userId: String,
        originalNickname: String
    ): RemarkViewModel {
        return remember(userId, originalNickname) {
            RemarkViewModel(remarkRepository, userId, originalNickname)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            DouyinMessagesTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background  // 修复这里
                ) {
                    var currentScreen by remember { mutableStateOf<Screen>(Screen.MessageList) }
                    var selectedMessageUserId by remember { mutableStateOf<String?>(null) }
                    var selectedMessageNickname by remember { mutableStateOf<String?>(null) }

                    when (currentScreen) {
                        is Screen.MessageList -> {
                            MessageListScreen(
                                viewModel = messageListViewModel,
                                onMessageClick = { message ->
                                    selectedMessageUserId = message.id
                                    selectedMessageNickname = message.nickname
                                    currentScreen = Screen.Remark
                                },
                                onNavIconPressed = {
                                    // 处理导航菜单点击
                                }
                            )
                        }
                        is Screen.Remark -> {
                            val userId = selectedMessageUserId ?: return@Surface
                            val nickname = selectedMessageNickname ?: return@Surface

                            val remarkViewModel = RemarkViewModelFactory(userId, nickname)

                            RemarkScreen(
                                viewModel = remarkViewModel,
                                onBack = {
                                    currentScreen = Screen.MessageList
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

sealed class Screen {
    object MessageList : Screen()
    object Remark : Screen()
}