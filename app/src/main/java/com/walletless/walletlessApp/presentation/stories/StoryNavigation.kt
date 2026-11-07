package com.walletless.walletlessApp.presentation.stories

import com.walletless.walletlessApp.domain.Story

/** How long one story stays on screen before the viewer moves to the next one. */
const val StoryDurationMillis = 5_000

enum class StoryTap { PREVIOUS, NEXT }

/** The left third of the screen goes back, the rest goes forward. */
fun tapTarget(x: Float, width: Float): StoryTap =
    if (x < width / 3f) StoryTap.PREVIOUS else StoryTap.NEXT

/** The story to show after [current], or null when [current] is the last one (the viewer closes). */
fun indexAfterNext(current: Int, count: Int): Int? =
    if (current + 1 < count) current + 1 else null

/** The story before [current]. On the first story this restarts it. */
fun indexAfterPrevious(current: Int): Int = (current - 1).coerceAtLeast(0)

/** The viewer starts at the first story not seen yet, or at the beginning when all were seen. */
fun firstUnseenIndex(stories: List<Story>, seen: Set<String>): Int =
    stories.indexOfFirst { it.seenKey !in seen }.coerceAtLeast(0)
