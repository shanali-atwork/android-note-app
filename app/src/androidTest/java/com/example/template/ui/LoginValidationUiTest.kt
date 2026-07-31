package com.example.template.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.template.HiltTestActivity
import com.example.template.presentation.auth.LoginScreen
import com.example.template.ui.theme.TemplateTheme
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class LoginValidationUiTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<HiltTestActivity>()

    @Before
    fun setup() {
        hiltRule.inject()
        composeRule.setContent {
            TemplateTheme {
                LoginScreen(
                    onNavigateToDashboard = {},
                    onNavigateToRegister = {},
                )
            }
        }
    }

    @Test
    fun emptySubmit_showsValidationErrors() {
        composeRule.onNodeWithTag("login_submit").performClick()
        composeRule.onNodeWithText("Email is required").assertIsDisplayed()
        composeRule.onNodeWithText("Password is required").assertIsDisplayed()
    }

    @Test
    fun invalidEmail_showsValidationError() {
        composeRule.onNodeWithTag("login_email").performTextInput("bad")
        composeRule.onNodeWithTag("login_password").performTextInput("cityslicka")
        composeRule.onNodeWithTag("login_submit").performClick()
        composeRule.onNodeWithText("Enter a valid email").assertIsDisplayed()
    }
}
