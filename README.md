# 1. 整体架构设计

## 1.1 架构概览
本应用采用 MVVM + Clean Architecture 架构模式，结合 Jetpack Compose 实现UI层，使用 Room 作为本地数据库，Hilt 进行依赖注入。

### text应用架构分层：

![alt text](image.png)

## 1.2 技术栈选择

- UI层: Jetpack Compose + Material 3
- 架构: MVVM + Repository 模式
- 数据层: Room + Flow
- 依赖注入: Hilt
- 异步处理: Kotlin Coroutines + Flow
- 数据库: SQLite with Room
## 1.3 数据流设计

### 数据流向：
用户操作 → ViewModel → Repository → DAO → Database

         ↑          ↓
UI更新 ← StateFlow ← 数据处理
# 2. 功能点实现方式
## 2.1 消息列表展示
### 实现方式：
- 使用 MessageListViewModel 管理状态
- MessageListUiState 密封类处理不同状态（加载、成功、空、错误、搜索）
- 结合 PullRefresh 实现下拉刷新
- LazyColumn 展示消息列表，支持分页加载

![alt text](image-1.png)

## 2.2 消息搜索功能
### 实现策略：
- 实时搜索：使用 Flow + 防抖机制（300ms）
- 搜索状态：SearchResult 和 SearchEmpty 状态
- 搜索算法：Room SQL 的 LIKE 查询

![alt text](image-2.png)
## 2.3 备注功能系统
### 实现方式：
- 独立 RemarkRepository 和 RemarkDao
- 备注优先级：消息列表优先显示备注名
- RemarkViewModel 管理备注状态

### 显示逻辑
![alt text](image-3.png)

## 2.4 下拉刷新机制
### 技术实现：
- PullRefresh：使用 pullRefresh 和 PullRefreshIndicator
- 异步加载：配合 Coroutines 实现非阻塞刷新
- 状态管理：独立的 isRefreshing 状态控制

![alt text](image-4.png)

# 3. 数据库设计与迁移方案
## 3.1 数据表设计
### 消息表 (messages)
![alt text](image-5.png)

### 备注表 (remarks)

![alt text](image-6.png)

## 3.2 数据迁移方案
### 版本管理
- v1: 初始版本，包含基础消息表
- v2: 添加 isPinned 字段支持置顶功能

### 迁移实现
![alt text](image-7.png)

### 数据库展示

![alt text](image-8.png)

# 4. 消息中心/动态插入机制说明
## 4.1 消息模拟机制
### 设计目标：
- 实时性：模拟真实消息接收场景
- 可控性：可配置的模拟频率和内容
- 扩展性：易于添加新的消息类型

### 工作机制
- ViewModel初始化时启动模拟协程
- 每10秒自动生成一条新消息
- 使用 FakeData 生成随机消息数据
- 通过 Repository 插入数据库

## 4.2 消息类型系统
- 五种消息类型

![alt text](image-9.png)


## 4.3 未读计数管理

### 实现方式

- 独立协程定时查询未读总数
- 每5秒更新一次，平衡性能与实时性
- 使用 StateFlow 确保UI一致性

![alt text](image-10.png)


## 4.4 实时更新机制
### 数据流
- Room → Repository → ViewModel → UI

### 更新流程
- 数据库变化通过 Flow 通知 Repository
- Repository 转换数据模型并发出
- ViewModel 收集 Flow 更新 UIState
- Compose 响应状态变化重新组合
# 5. 遇到的典型问题与解决方案
## 问题一：搜索时UI抖动
### 问题描述：
- 用户输入时，每次按键都会触发数据库查询，导致UI频繁刷新和性能问题。

### 解决方案：
- 实现搜索防抖机制（300ms延迟）
- 使用 LaunchedEffect + delay 控制触发频率
- 仅在搜索框有内容时执行搜索

![alt text](image-11.png)

## 问题二：ViewModel 生命周期管理
### 问题描述：
消息模拟协程和未读计数协程在 ViewModel 销毁后继续运行，导致内存泄漏。
### 解决方案：
- 使用 viewModelScope 自动管理协程生命周期
- 在 onCleared() 中取消所有协程
- 为每个协程任务维护独立的 Job 引用

![alt text](image-12.png)

## 问题三：Compose 列表性能优化
### 问题描述：
消息列表项复杂（包含图片、文本、角标等），导致滚动时出现卡顿。

### 解决方案：
- 为 LazyColumn 的 items 设置唯一 key
- 使用 rememberLazyListState 维护列表状态
- 优化 MessageItem 组件，减少不必要的重组
- 实现骨架屏提升用户体验

# 如何运行

将我的项目可以直接导入Android studio中，直接运行MainActivity文件即可运行成功。
