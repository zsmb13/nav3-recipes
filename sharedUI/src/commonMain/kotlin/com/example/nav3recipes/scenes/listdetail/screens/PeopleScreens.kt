package com.example.nav3recipes.scenes.listdetail.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import com.example.nav3recipes.scenes.listdetail.ListDetailCombo
import com.example.nav3recipes.scenes.listdetail.PersonDetailRoute
import com.example.nav3recipes.ui.theme.colors

data class Person(val id: Int, val name: String, val colorId: Int)

val samplePersons = listOf(
    Person(1, "Alice", 0),
    Person(2, "Bob", 1),
    Person(3, "Charlie", 2),
    Person(4, "Diana", 3),
    Person(5, "Eve", 4),
    Person(6, "Frank", 5),
    Person(7, "Grace", 6),
    Person(8, "Hank", 7),
    Person(9, "Ivy", 0),
    Person(10, "Jack", 1),
)

@Composable
fun PeopleListScreen(
    onPersonClicked: (PersonDetailRoute) -> Unit
) {
    val searchQuery = LocalPeopleListDetailState.current.searchQuery
    val filteredPersons = if (searchQuery.isBlank()) {
        samplePersons
    } else {
        samplePersons.filter { it.name.contains(searchQuery, ignoreCase = true) }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
    ) {
        items(filteredPersons.size) { i ->
            val person = filteredPersons[i]
            val backgroundColor = colors[person.colorId]
            ListItem(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = {
                        onPersonClicked(
                            PersonDetailRoute(
                                id = person.id,
                                name = person.name,
                                colorId = person.colorId
                            )
                        )
                    }),
                leadingContent = {
                    Text("\uD83D\uDC64", style = MaterialTheme.typography.headlineSmall)
                },
                headlineContent = {
                    Text(
                        text = person.name,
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
fun PersonDetailScreen(
    person: PersonDetailRoute,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors[person.colorId])
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = person.name,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Person #${person.id}",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

class PeopleListDetailSharedState {
    var searchQuery by mutableStateOf("")
}

val LocalPeopleListDetailState = compositionLocalOf { PeopleListDetailSharedState() }

val PeopleListDetailOption =
    ListDetailCombo<NavKey>(
        listKey = "ListDetailScene-PeopleList",
        detailKey = "ListDetailScene-PersonDetail",
        provideValue = {
            LocalPeopleListDetailState provides remember { PeopleListDetailSharedState() }
        },
        toolbarContent = {
            val state = LocalPeopleListDetailState.current
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = { state.searchQuery = it },
                label = { Text("Search people") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }
    )
