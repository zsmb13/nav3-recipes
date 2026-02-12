package com.example.nav3recipes.scenes.listdetail.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import com.example.nav3recipes.scenes.listdetail.ConversationDetail
import com.example.nav3recipes.scenes.listdetail.ListDetailCombo
import com.example.nav3recipes.ui.theme.colors

@Composable
fun ConversationListScreen(
    onConversationClicked: (ConversationDetail) -> Unit
) {
    val filterList = LocalChatListDetailState.current.filterEnabled
    val indices = if (filterList) {
        (0 until 10).filter { (it + 1) % 2 != 0 }
    } else {
        (0 until 10).toList()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
    ) {
        items(indices.size) { i ->
            val index = indices[i]
            val conversationId = index + 1
            val conversationDetail =
                ConversationDetail(
                    id = conversationId,
                    colorId = conversationId % colors.size
                )
            val backgroundColor = colors[conversationDetail.colorId]
            ListItem(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = { onConversationClicked(conversationDetail) }),
                leadingContent = {
                    Text("\uD83D\uDCAC", style = MaterialTheme.typography.headlineSmall)
                },
                headlineContent = {
                    Text(
                        text = "Conversation $conversationId",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                },
                colors = ListItemDefaults.colors(
                    containerColor = backgroundColor
                )
            )
        }
    }
}

@Composable
fun ConversationDetailScreen(
    conversationDetail: ConversationDetail,
    onProfileClicked: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors[conversationDetail.colorId])
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Conversation Detail Screen: ${conversationDetail.id}",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onProfileClicked) {
            Text("View Profile")
        }
    }
}

class ChatListDetailSharedState {
    var filterEnabled by mutableStateOf(false)
}

val LocalChatListDetailState = compositionLocalOf { ChatListDetailSharedState() }

val ChatListDetailOption =
    ListDetailCombo<NavKey>(
        listKey = "ListDetailScene-ChatList",
        detailKey = "ListDetailScene-ChatDetail",
        provideValue = {
            LocalChatListDetailState provides remember { ChatListDetailSharedState() }
        },
        toolbarContent = {
            val state = LocalChatListDetailState.current
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = state.filterEnabled,
                    onCheckedChange = { state.filterEnabled = it }
                )
                Text(
                    "Filter list",
                    Modifier.clickable { state.filterEnabled = !state.filterEnabled }
                )
            }
        }
    )
