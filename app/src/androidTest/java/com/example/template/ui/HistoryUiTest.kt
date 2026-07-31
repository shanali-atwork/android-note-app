package com.example.template.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.template.HiltTestActivity
import com.example.template.di.FakeHistoryStore
import com.example.template.di.FakeSessionStore
import com.example.template.domain.model.HistoryAction
import com.example.template.domain.model.HistoryItem
import com.example.template.presentation.main.MainShell
import com.example.template.ui.theme.TemplateTheme
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import javax.inject.Inject

@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class HistoryUiTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<HiltTestActivity>()

    @Inject
    lateinit var sessionStore: FakeSessionStore

    @Inject
    lateinit var historyStore: FakeHistoryStore

    @Before
    fun setup() {
        hiltRule.inject()
        sessionStore.seedLoggedIn(name = "Eve", email = "eve.holt@reqres.in")
        composeRule.setContent {
            TemplateTheme {
                MainShell(onLogout = {})
            }
        }
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("dashboard_welcome").fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun drawerOpensHistory_showsEmptyState() {
        composeRule.onNodeWithTag("menu_button").performClick()
        composeRule.onNodeWithTag("drawer_history").performClick()
        composeRule.onNodeWithTag("history_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("history_empty").assertIsDisplayed()
        composeRule.onNodeWithTag("history_clear").assertIsNotEnabled()
    }

    @Test
    fun historyList_showsSeededItems() {
        historyStore.items.value = listOf(
            HistoryItem(
                id = 1,
                userEmail = "eve.holt@reqres.in",
                action = HistoryAction.ADDED,
                noteTitle = "Shopping list",
                noteId = 10,
                timestamp = System.currentTimeMillis(),
            ),
            HistoryItem(
                id = 2,
                userEmail = "eve.holt@reqres.in",
                action = HistoryAction.DELETED,
                noteTitle = "Old note",
                noteId = 11,
                timestamp = System.currentTimeMillis() - 1_000,
            ),
        )

        composeRule.onNodeWithTag("menu_button").performClick()
        composeRule.onNodeWithTag("drawer_history").performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("history_list").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Shopping list").assertIsDisplayed()
        composeRule.onNodeWithText("Old note").assertIsDisplayed()
        composeRule.onNodeWithText("Added note").assertIsDisplayed()
        composeRule.onNodeWithText("Deleted note").assertIsDisplayed()
    }

    @Test
    fun clearButton_clearsHistoryList() {
        historyStore.items.value = listOf(
            HistoryItem(
                id = 1,
                userEmail = "eve.holt@reqres.in",
                action = HistoryAction.EDITED,
                noteTitle = "Edited title",
                noteId = 5,
                timestamp = System.currentTimeMillis(),
            )
        )

        composeRule.onNodeWithTag("menu_button").performClick()
        composeRule.onNodeWithTag("drawer_history").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("history_list").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithTag("history_clear").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("history_empty").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("history_empty").assertIsDisplayed()
        composeRule.onNodeWithTag("history_clear").assertIsNotEnabled()
    }
}
