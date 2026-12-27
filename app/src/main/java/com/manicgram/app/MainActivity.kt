package com.manicgram.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Bg = Color(0xFF17212B)
private val Top = Color(0xFF17212B)
private val Panel = Color(0xFF212D3B)
private val Accent = Color(0xFF3390EC)
private val Muted = Color(0xFF8796A5)
private val White = Color(0xFFF5F7FA)
private val Green = Color(0xFF4FAE4E)

data class Chat(
    val name: String,
    val message: String,
    val time: String,
    val unread: Int,
    val avatar: String,
    val online: Boolean = false
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ManicGramApp()
        }
    }
}

@Composable
fun ManicGramApp() {
    var selectedTab by remember { mutableStateOf("Все") }
    var search by remember { mutableStateOf("") }
    var openedChat by remember { mutableStateOf<Chat?>(null) }
    var stars by remember { mutableStateOf(5000) }

    val chats = listOf(
        Chat("Manic Gram", "Добро пожаловать в Manic Gram!", "16:42", 1, "M"),
        Chat("Избранное", "Сохранённые сообщения", "15:30", 0, "★"),
        Chat("Александр", "Увидимся сегодня", "14:18", 2, "А", true),
        Chat("Новости", "Новые возможности скоро", "Вчера", 0, "N"),
        Chat("Друзья", "Как дела?", "Вчера", 0, "Д")
    )

    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Bg
        ) {
            if (openedChat != null) {
                ChatScreen(
                    chat = openedChat!!,
                    onBack = { openedChat = null }
                )
            } else {
                Column(Modifier.fillMaxSize()) {

                    // Верхняя панель
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Top)
                            .padding(horizontal = 16.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "☰",
                            color = White,
                            fontSize = 26.sp,
                            modifier = Modifier.clickable { selectedTab = "Меню" }
                        )

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 20.dp)
                        ) {
                            Text(
                                "Manic Gram",
                                color = White,
                                fontSize = 21.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "мессенджер",
                                color = Muted,
                                fontSize = 12.sp
                            )
                        }

                        Text(
                            "⭐ $stars",
                            color = Color(0xFFFFD45C),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Поиск
                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        placeholder = {
                            Text("Поиск", color = Muted)
                        },
                        leadingIcon = {
                            Text("⌕", color = Muted, fontSize = 25.sp)
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = White,
                            unfocusedTextColor = White,
                            focusedContainerColor = Panel,
                            unfocusedContainerColor = Panel,
                            focusedBorderColor = Accent,
                            unfocusedBorderColor = Panel,
                            cursorColor = Accent
                        )
                    )

                    // Фильтры
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        listOf("Все", "Личные", "Группы", "Каналы").forEach { item ->
                            Box(
                                modifier = Modifier
                                    .background(
                                        if (selectedTab == item) Accent else Panel,
                                        RoundedCornerShape(20.dp)
                                    )
                                    .clickable { selectedTab = item }
                                    .padding(horizontal = 15.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    item,
                                    color = White,
                                    fontSize = 12.sp,
                                    fontWeight = if (selectedTab == item)
                                        FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }

                    HorizontalDivider(
                        color = Color(0xFF263442),
                        modifier = Modifier.padding(top = 8.dp)
                    )

                    // Список чатов
                    LazyColumn(
                        modifier = Modifier.weight(1f)
                    ) {
                        items(
                            chats.filter {
                                it.name.contains(search, ignoreCase = true) ||
                                    it.message.contains(search, ignoreCase = true)
                            }
                        ) { chat ->
                            ChatItem(chat) {
                                openedChat = chat
                            }
                        }
                    }

                    // Нижняя панель
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Panel)
                            .padding(vertical = 11.dp),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        listOf(
                            "☰" to "Чаты",
                            "♙" to "Контакты",
                            "☎" to "Звонки",
                            "⚙" to "Настройки"
                        ).forEach { pair ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.clickable {
                                    selectedTab = pair.second
                                }
                            ) {
                                Text(
                                    pair.first,
                                    fontSize = 21.sp,
                                    color = if (selectedTab == pair.second ||
                                        (selectedTab == "Все" && pair.second == "Чаты"))
                                        Accent else Muted
                                )
                                Text(
                                    pair.second,
                                    fontSize = 10.sp,
                                    color = if (selectedTab == pair.second ||
                                        (selectedTab == "Все" && pair.second == "Чаты"))
                                        Accent else Muted
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ChatItem(chat: Chat, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 13.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .background(
                        when (chat.name) {
                            "Избранное" -> Color(0xFF547DA5)
                            "Новости" -> Color(0xFF7D65A5)
                            "Manic Gram" -> Accent
                            else -> Color(0xFF568A83)
                        },
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    chat.avatar,
                    color = White,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            if (chat.online) {
                Box(
                    modifier = Modifier
                        .size(13.dp)
                        .background(Green, CircleShape)
                        .align(Alignment.BottomEnd)
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 12.dp)
        ) {
            Text(
                chat.name,
                color = White,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(4.dp))
            Text(
                chat.message,
                color = Muted,
                fontSize = 13.sp,
                maxLines = 1
            )
        }

        Column(horizontalAlignment = Alignment.End) {
            Text(chat.time, color = Muted, fontSize = 11.sp)

            if (chat.unread > 0) {
                Spacer(Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .background(Accent, CircleShape)
                        .padding(horizontal = 7.dp, vertical = 3.dp)
                ) {
                    Text(
                        "${chat.unread}",
                        color = White,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }

    HorizontalDivider(
        color = Color(0xFF263442),
        modifier = Modifier.padding(start = 79.dp)
    )
}

@Composable
fun ChatScreen(chat: Chat, onBack: () -> Unit) {
    var message by remember { mutableStateOf("") }
    var sentMessages by remember { mutableStateOf(listOf<String>()) }
    var attachmentMenu by remember { mutableStateOf(false) }
    var emojiMenu by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Bg)
    ) {
        // Шапка переписки
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Panel)
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "‹",
                color = Accent,
                fontSize = 34.sp,
                modifier = Modifier.clickable { onBack() }
            )

            Box(
                modifier = Modifier
                    .padding(start = 9.dp)
                    .size(43.dp)
                    .background(Accent, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    chat.avatar,
                    color = White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 11.dp)
            ) {
                Text(
                    chat.name,
                    color = White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Text(
                    if (chat.online) "в сети" else "был(а) недавно",
                    color = if (chat.online) Green else Muted,
                    fontSize = 12.sp
                )
            }

            Text("☎", color = Accent, fontSize = 23.sp)
            Spacer(Modifier.width(17.dp))
            Text("⋮", color = White, fontSize = 25.sp)
        }

        // Сообщения
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            item {
                Row(Modifier.fillMaxWidth()) {
                    Text(
                        chat.message,
                        color = White,
                        modifier = Modifier
                            .background(Panel, RoundedCornerShape(15.dp))
                            .padding(12.dp)
                    )
                }
            }

            items(sentMessages) { text ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Text(
                        text,
                        color = White,
                        modifier = Modifier
                            .background(
                                Color(0xFF2B5278),
                                RoundedCornerShape(15.dp)
                            )
                            .padding(12.dp)
                    )
                }
            }
        }

        // Меню вложений
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Bg)
        ) {
            DropdownMenu(
                expanded = attachmentMenu,
                onDismissRequest = { attachmentMenu = false },
                modifier = Modifier.background(Panel)
            ) {
                listOf("Фото", "Файл", "Контакт", "Геопозиция").forEach {
                    DropdownMenuItem(
                        text = { Text(it, color = White) },
                        onClick = { attachmentMenu = false }
                    )
                }
            }

            // Меню эмодзи
            DropdownMenu(
                expanded = emojiMenu,
                onDismissRequest = { emojiMenu = false },
                modifier = Modifier.background(Panel)
            ) {
                listOf("😀", "😂", "❤️", "🔥", "👍", "⭐").forEach { emoji ->
                    DropdownMenuItem(
                        text = { Text(emoji, fontSize = 22.sp) },
                        onClick = {
                            message += emoji
                            emojiMenu = false
                        }
                    )
                }
            }

            // Поле ввода
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box {
                    Text(
                        "＋",
                        color = Muted,
                        fontSize = 27.sp,
                        modifier = Modifier
                            .clickable { attachmentMenu = true }
                            .padding(7.dp)
                    )
                }

                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    modifier = Modifier.weight(1f),
                    placeholder = {
                        Text("Сообщение", color = Muted)
                    },
                    shape = RoundedCornerShape(25.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = White,
                        unfocusedTextColor = White,
                        focusedContainerColor = Panel,
                        unfocusedContainerColor = Panel,
                        focusedBorderColor = Accent,
                        unfocusedBorderColor = Panel,
                        cursorColor = Accent
                    )
                )

                Text(
                    "☺",
                    color = Muted,
                    fontSize = 25.sp,
                    modifier = Modifier
                        .clickable { emojiMenu = true }
                        .padding(7.dp)
                )

                Box(
                    modifier = Modifier
                        .padding(start = 4.dp)
                        .size(44.dp)
                        .background(Accent, CircleShape)
                        .clickable {
                            if (message.isNotBlank()) {
                                sentMessages = sentMessages + message.trim()
                                message = ""
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "➤",
                        color = White,
                        fontSize = 21.sp
                    )
                }
            }
        }
    }
}
