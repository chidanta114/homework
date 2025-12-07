package com.example.myapplication.Messages

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.model.Message
import com.example.myapplication.data.repository.MessageRepository
import com.example.myapplication.data.repository.RemarkRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MessageListViewModel @Inject constructor(
    private val messageRepository: MessageRepository,
    //private val remarkRepository: RemarkRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<MessageListUiState>(MessageListUiState.Loading)
    val uiState: StateFlow<MessageListUiState> = _uiState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _totalUnreadCount = MutableStateFlow(0)
    val totalUnreadCount: StateFlow<Int> = _totalUnreadCount.asStateFlow()

    private var loadDataJob: Job? = null
    private var unreadCountJob: Job? = null
    private var simulationJob: Job? = null

    init {
        initializeData()
    }
    private fun initializeData() {
        viewModelScope.launch {
            loadInitialMessages()
            startMessageSimulation()
            startUnreadCountObserver()
        }
    }

    fun loadInitialMessages() {
        loadDataJob?.cancel()
        loadDataJob = viewModelScope.launch {
            _uiState.value = MessageListUiState.Loading

            try {
                // 模拟网络延迟
                delay(1000)

                // 观察消息流
                messageRepository.getMessages()
                    .collect { messages ->
                        if (messages.isEmpty()) {
                            _uiState.value = MessageListUiState.Empty
                        } else {
                            _uiState.value = MessageListUiState.Success(messages)
                        }
                    }
            } catch (e: Exception) {
                _uiState.value = MessageListUiState.Error(
                    message = e.message ?: "未知错误"
                )
            }
        }
    }
    private fun startMessageSimulation() {
        simulationJob?.cancel()
        simulationJob = viewModelScope.launch {
            while (true) {
                delay(10000) // 每10秒模拟一条新消息
                messageRepository.addSimulatedMessage()
            }
        }
    }

    fun refreshMessages() {
        viewModelScope.launch {
            _isRefreshing.value = true
            delay(800)

            try {
                loadInitialMessages()
            } finally {
                _isRefreshing.value = false
            }
        }
    }

    fun loadMoreMessages() {
        // 分页加载逻辑
        viewModelScope.launch {
            // 模拟加载更多
            delay(500)
        }
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
        _isSearching.value = query.isNotEmpty()

        if (query.isNotEmpty()) {
            performSearch(query)
        } else {
            loadInitialMessages()
        }
    }

    fun onSearchActiveChanged(active: Boolean) {
        _isSearching.value = active
        if (!active) {
            _searchQuery.value = ""
            loadInitialMessages()
        }
    }

    fun markMessageAsRead(messageId: String) {
        viewModelScope.launch {
            messageRepository.markAsRead(messageId)
        }
    }

    fun onMessageClick(message: Message) {
        viewModelScope.launch {
            // 标记为已读
            if (message.unreadCount > 0) {
                markMessageAsRead(message.id)
            }
        }
    }

    fun retry() {
        loadInitialMessages()
    }

    private fun performSearch(query: String) {
        viewModelScope.launch {
            messageRepository.searchMessages(query)
                .collect { messages ->
                    if (messages.isEmpty()) {
                        _uiState.value = MessageListUiState.SearchEmpty(query)
                    } else {
                        _uiState.value = MessageListUiState.SearchResult(messages, query)
                    }
                }
        }
    }

    private fun startUnreadCountObserver() {
        unreadCountJob?.cancel()
        unreadCountJob = viewModelScope.launch {
            // 定期更新未读数量
            while (true) {
                val count = messageRepository.getTotalUnreadCount()
                _totalUnreadCount.value = count
                delay(5000) // 每5秒更新一次
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        loadDataJob?.cancel()
        unreadCountJob?.cancel()
    }
}



sealed interface MessageListUiState {
    object Loading : MessageListUiState
    data class Success(val messages: List<Message>) : MessageListUiState
    object Empty : MessageListUiState
    data class Error(val message: String) : MessageListUiState
    data class SearchResult(val messages: List<Message>, val query: String) : MessageListUiState
    data class SearchEmpty(val query: String) : MessageListUiState
}
