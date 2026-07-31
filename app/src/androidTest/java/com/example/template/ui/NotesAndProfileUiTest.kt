package com.example.template.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.template.HiltTestActivity
import com.example.template.di.FakeSessionStore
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
class NotesAndProfileUiTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<HiltTestActivity>()

    @Inject
    lateinit var sessionStore: FakeSessionStore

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
    fun drawerOpensProfile() {
        composeRule.onNodeWithTag("menu_button").performClick()
        composeRule.onNodeWithTag("drawer_profile").performClick()
        composeRule.onNodeWithTag("profile_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("profile_name").assertIsDisplayed()
        composeRule.onNodeWithText("Eve").assertIsDisplayed()
        composeRule.onNodeWithText("eve.holt@reqres.in").assertIsDisplayed()
    }

    @Test
    fun addNote_appearsInList() {
        composeRule.onNodeWithTag("dashboard_notes_button").performClick()
        composeRule.onNodeWithTag("add_note_fab").performClick()
        composeRule.onNodeWithTag("note_title").performTextInput("Shopping")
        composeRule.onNodeWithTag("note_content").performTextInput("Milk")
        composeRule.onNodeWithTag("note_save").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Shopping").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Shopping").assertIsDisplayed()
    }
}
