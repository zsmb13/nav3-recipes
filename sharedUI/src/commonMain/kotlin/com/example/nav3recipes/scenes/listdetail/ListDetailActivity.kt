/*
 * Copyright 2025 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.example.nav3recipes.scenes.listdetail

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import androidx.savedstate.serialization.SavedStateConfiguration
import com.example.nav3recipes.scenes.listdetail.screens.ChatListDetailOption
import com.example.nav3recipes.scenes.listdetail.screens.ConversationDetailScreen
import com.example.nav3recipes.scenes.listdetail.screens.ConversationListScreen
import com.example.nav3recipes.scenes.listdetail.screens.PeopleListDetailOption
import com.example.nav3recipes.scenes.listdetail.screens.PeopleListScreen
import com.example.nav3recipes.scenes.listdetail.screens.PersonDetailScreen
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic

@Serializable
data object ConversationList : NavKey

@Serializable
data class ConversationDetail(
    val id: Int,
    val colorId: Int
) : NavKey

@Serializable
data object Profile : NavKey

@Serializable
data object PeopleList : NavKey

@Serializable
data class PersonDetailRoute(
    val id: Int,
    val name: String,
    val colorId: Int
) : NavKey


private val config = SavedStateConfiguration {
    serializersModule = SerializersModule {
        polymorphic(NavKey::class) {
            subclass(ConversationList::class, ConversationList.serializer())
            subclass(ConversationDetail::class, ConversationDetail.serializer())
            subclass(Profile::class, Profile.serializer())
            subclass(PeopleList::class, PeopleList.serializer())
            subclass(PersonDetailRoute::class, PersonDetailRoute.serializer())
        }
    }
}

private enum class RailDestination { Chats, People }

@Composable
fun ListDetailActivity() {
    Scaffold { paddingValues ->
        val backStack = rememberNavBackStack(config, ConversationList)
        val listDetailStrategy = rememberListDetailSceneStrategy(
            ChatListDetailOption,
            PeopleListDetailOption,
        )

        val selectedRail by remember {
            derivedStateOf {
                if (backStack.any { it is PeopleList || it is PersonDetailRoute }) {
                    RailDestination.People
                } else {
                    RailDestination.Chats
                }
            }
        }

        Row(modifier = Modifier.padding(paddingValues)) {
            NavigationRail {
                NavigationRailItem(
                    selected = selectedRail == RailDestination.Chats,
                    onClick = {
                        backStack.clear()
                        backStack.add(ConversationList)
                    },
                    icon = { Text("\uD83D\uDCAC") },
                    label = { Text("Chats") }
                )
                NavigationRailItem(
                    selected = selectedRail == RailDestination.People,
                    onClick = {
                        backStack.clear()
                        backStack.add(PeopleList)
                    },
                    icon = { Text("\uD83D\uDC64") },
                    label = { Text("People") }
                )
            }

            NavDisplay(
                backStack = backStack,
                onBack = { backStack.removeLastOrNull() },
                sceneStrategy = listDetailStrategy,
                modifier = Modifier.weight(1f),
                entryProvider = entryProvider {
                    entry<ConversationList>(
                        metadata = ChatListDetailOption.list()
                    ) {
                        ConversationListScreen(
                            onConversationClicked = { detailRoute ->
                                backStack.removeAll { it is ConversationDetail }
                                backStack.add(detailRoute)
                            }
                        )
                    }
                    entry<ConversationDetail>(
                        metadata = ChatListDetailOption.detail()
                    ) { conversationDetail ->
                        ConversationDetailScreen(
                            conversationDetail = conversationDetail,
                            onProfileClicked = { backStack.add(Profile) }
                        )
                    }
                    entry<Profile> {
                        ProfileScreen()
                    }
                    entry<PeopleList>(
                        metadata = PeopleListDetailOption.list()
                    ) {
                        PeopleListScreen(
                            onPersonClicked = { personRoute ->
                                backStack.removeAll { it is PersonDetailRoute }
                                backStack.add(personRoute)
                            }
                        )
                    }
                    entry<PersonDetailRoute>(
                        metadata = PeopleListDetailOption.detail()
                    ) { person ->
                        PersonDetailScreen(person = person)
                    }
                }
            )
        }
    }
}
