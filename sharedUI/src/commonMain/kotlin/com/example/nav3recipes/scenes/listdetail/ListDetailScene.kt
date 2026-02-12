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

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ProvidedValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.scene.Scene
import androidx.navigation3.scene.SceneStrategy
import androidx.navigation3.scene.SceneStrategyScope
import androidx.window.core.layout.WindowSizeClass
import androidx.window.core.layout.WindowSizeClass.Companion.WIDTH_DP_MEDIUM_LOWER_BOUND

/**
 * A [Scene] that displays a list and a detail [NavEntry] side-by-side in a 40/60 split.
 *
 */
class ListDetailScene<T : Any>(
    override val key: Any,
    override val previousEntries: List<NavEntry<T>>,
    val listEntry: NavEntry<T>,
    val detailEntry: NavEntry<T>?,
    val provideValue: @Composable () -> ProvidedValue<*>,
    val toolbarContent: @Composable (() -> Unit)?,
) : Scene<T> {
    override val entries: List<NavEntry<T>> = listOfNotNull(listEntry, detailEntry)
    override val content: @Composable (() -> Unit) = {
        CompositionLocalProvider(provideValue()) {
            Column {
                toolbarContent?.invoke()

                Row(Modifier.fillMaxSize()) {
                    Column(modifier = Modifier.weight(0.4f)) {
                        listEntry.Content()
                    }
                    AnimatedContent(
                        targetState = detailEntry,
                        contentKey = { entry -> entry?.contentKey },
                        transitionSpec = {
                            slideInHorizontally(initialOffsetX = { it }) togetherWith
                                    slideOutHorizontally(targetOffsetX = { -it })
                        },
                        modifier = Modifier.weight(0.6f)
                    ) { entry ->
                        entry?.Content()
                    }
                }
            }
        }
    }
}

@Composable
fun <T : Any> rememberListDetailSceneStrategy(
    vararg supportedCombinations: ListDetailCombo<T>,
): ListDetailSceneStrategy<T> {
    val windowSizeClass = currentWindowAdaptiveInfo().windowSizeClass

    return remember(windowSizeClass, supportedCombinations) {
        ListDetailSceneStrategy(windowSizeClass, supportedCombinations.asList())
    }
}

data class ListDetailCombo<T : Any>(
    val listKey: String,
    val detailKey: String,
    val provideValue: @Composable () -> ProvidedValue<*>,
    val toolbarContent: @Composable (() -> Unit)?,
) {
    fun resolve(entries: List<NavEntry<T>>): Scene<T>? {
        val detailEntry = entries.lastOrNull()?.takeIf { it.metadata.containsKey(detailKey) }
        val listEntry = entries.findLast { it.metadata.containsKey(listKey) } ?: return null

        val sceneKey = listEntry.contentKey

        return ListDetailScene(
            key = sceneKey,
            previousEntries = entries.dropLast(1),
            listEntry = listEntry,
            detailEntry = detailEntry,
            provideValue = provideValue,
            toolbarContent = toolbarContent,
        )
    }

    fun list() = mapOf(listKey to true)
    fun detail() = mapOf(detailKey to true)
}

class ListDetailSceneStrategy<T : Any>(
    val windowSizeClass: WindowSizeClass,
    val supportedCombinations: List<ListDetailCombo<T>>,
) : SceneStrategy<T> {

    override fun SceneStrategyScope<T>.calculateScene(entries: List<NavEntry<T>>): Scene<T>? {
        if (!windowSizeClass.isWidthAtLeastBreakpoint(WIDTH_DP_MEDIUM_LOWER_BOUND)) {
            return null
        }
        return supportedCombinations.firstNotNullOfOrNull { it.resolve(entries) }
    }
}
