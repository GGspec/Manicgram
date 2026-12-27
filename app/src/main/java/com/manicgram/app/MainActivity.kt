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

private val Bg = Color(0xFF101820)
private val Panel = Color(0xFF192630)
private val Accent = Color(0xFF39BDF8)
private val Muted = Color(0xFF91A4B2)

data class Chat(val name: String, val message: String, val time: String, val unread: Int)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ManicGramApp() }
    }
}

@Composable
fun ManicGramApp() {
    var selectedTab by remember { mutableStateOf("Чаты") }
    var search by remember { mutableStateOf("") }
    var openedChat by remember { mutableStateOf<Chat?>(null) }

    val chats = listOf(
        Chat("Manic Gram", "Добро пожаловать в Manic Gram!", "16:42", 1),
        Chat("Избранное", "Сохранённые сообщения", "15:30", 0),
        Chat("Александр", "Увидимся сегодня", "14:18", 2),
        Chat("Новости", "Новые возможности скоро", "Вчера", 0),
        Chat("Друзья", "Как дела?", "Вчера", 0)
    )

    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = Bg) {
            if (openedChat != null) {
                ChatScreen(chat = openedChat!!, onBack = { openedChat = null })
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Panel)
                            .padding(horizontal = 18.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("MANIC GRAM", color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                            Text("Твой новый мессенджер", color = Muted, fontSize = 12.sp)
                        }
                        Text("⭐ 250", color = Color(0xFFFFD45C), fontWeight = FontWeight.Bold)
                    }

                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        placeholder = { Text("Поиск") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Accent,
                            unfocusedBorderColor = Muted,
                            focusedPlaceholderColor = Muted,
                            unfocusedPlaceholderColor = Muted
                        )
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Сообщения", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text("⋮", color = Muted, fontSize = 24.sp)
                    }

                    LazyColumn(modifier = Modifier.weight(1f)) {
                        items(chats.filter {
                            it.name.contains(search, ignoreCase = true)
                        }) { chat ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { openedChat = chat }
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .background(Accent.copy(alpha = 0.18f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(chat.name.take(1), color = Accent, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                                }
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(start = 12.dp)
                                ) {
                                    Text(chat.name, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                                    Text(chat.message, color = Muted, fontSize = 13.sp, maxLines = 1)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(chat.time, color = Muted, fontSize = 11.sp)
                                    if (chat.unread > 0) {
                                        Spacer(Modifier.height(5.dp))
                                        Box(
                                            modifier = Modifier
                                                .background(Accent, CircleShape)
                                                .padding(horizontal = 7.dp, vertical = 3.dp)
                                        ) {
                                            Text("${chat.unread}", color = Bg, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                            HorizontalDivider(color = Panel)
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Panel)
                            .padding(vertical = 13.dp),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        listOf("Чаты", "Контакты", "Звонки", "Настройки").forEach { tab ->
                            Text(
                                tab,
                                color = if (selectedTab == tab) Accent else Muted,
                                fontSize = 12.sp,
                                fontWeight = if (selectedTab == tab) FontWeight.Bold else FontWeight.Normal,
                                modifier = Modifier.clickable { selectedTab = tab }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ChatScreen(chat: Chat, onBack: () -> Unit) {
    var message by remember { mutableStateOf("") }
    var sentMessages by remember { mutableStateOf(listOf<String>()) }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Panel)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("‹", color = Accent, fontSize = 30.sp, modifier = Modifier.clickable { onBack() })
            Column(modifier = Modifier.padding(start = 16.dp)) {
                Text(chat.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("Manic Gram", color = Muted, fontSize = 12.sp)
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Text(
                    chat.message,
                    color = Color.White,
                    modifier = Modifier
                        .background(Panel, RoundedCornerShape(14.dp))
                        .padding(12.dp)
                )
            }
            items(sentMessages) { text ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Text(
                        text,
                        color = Color.White,
                        modifier = Modifier
                            .background(Color(0xFF145B7A), RoundedCornerShape(14.dp))
                            .padding(12.dp)
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Panel)
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = message,
                onValueChange = { message = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Сообщение...") },
                singleLine = true
            )
            Text(
                "➤",
                color = Accent,
                fontSize = 25.sp,
                modifier = Modifier
                    .clickable {
                        if (message.isNotBlank()) {
                            sentMessages = sentMessages + message.trim()
                            message = ""
                        }
                    }
                    .padding(12.dp)
            )
        }
    }
}
