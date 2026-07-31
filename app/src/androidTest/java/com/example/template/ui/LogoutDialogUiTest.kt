package com.example.template.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.template.HiltTestActivity
import com.example.template.di.FakeSessionStore
import com.example.template.presentation.main.MainShell
import com.example.template.ui.theme.TemplateTheme
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject

@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class LogoutDialogUiTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<HiltTestActivity>()

    @Inject
    lateinit var sessionStore: FakeSessionStore

    private val loggedOut = AtomicBoolean(false)

    @Before
    fun setup() {
        hiltRule.inject()
        sessionStore.seedLoggedIn(name = "Eve", email = "eve.holt@reqres.in")
        composeRule.setContent {
            TemplateTheme {
                MainShell(onLogout = { loggedOut.set(true) })
            }
        }
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("dashboard_welcome").fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun logout_showsConfirmationDialog() {
        composeRule.onNodeWithTag("menu_button").performClick()
        composeRule.onNodeWithTag("drawer_logout").performClick()
        composeRule.onNodeWithTag("logout_dialog").assertIsDisplayed()
        composeRule.onNodeWithText("Are you sure you want to logout?").assertIsDisplayed()
    }

    @Test
    fun logout_no_dismissesDialogAndStaysLoggedIn() {
        composeRule.onNodeWithTag("menu_button").performClick()
        composeRule.onNodeWithTag("drawer_logout").performClick()
        composeRule.onNodeWithTag("logout_confirm_no").performClick()
        composeRule.onNodeWithTag("logout_dialog").assertDoesNotExist()
        composeRule.onNodeWithTag("dashboard_welcome").assertIsDisplayed()
        assertFalse(loggedOut.get())
        assertTrue(sessionStore.session.value.isLoggedIn)
    }

    @Test
    fun logout_yes_clearsSessionAndNavigatesToLogin() {
        composeRule.onNodeWithTag("menu_button").performClick()
        composeRule.onNodeWithTag("drawer_logout").performClick()
        composeRule.onNodeWithTag("logout_confirm_yes").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) { loggedOut.get() }
        assertTrue(loggedOut.get())
        assertFalse(sessionStore.session.value.isLoggedIn)
    }
}
