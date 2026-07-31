package com.example.template.data.local.datastore

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

@OptIn(ExperimentalCoroutinesApi::class)
class SessionPreferencesStoreTest {

    @get:Rule
    val tmpFolder = TemporaryFolder()

    @Test
    fun save_read_and_clear_session() = runTest {
        val scope = TestScope(UnconfinedTestDispatcher(testScheduler))
        val dataStore = PreferenceDataStoreFactory.create(
            scope = scope,
            produceFile = { tmpFolder.newFile("session.preferences_pb") },
        )
        val store = SessionPreferencesStore(dataStore)

        store.sessionFlow.test {
            assertThat(awaitItem().isLoggedIn).isFalse()

            store.saveSession(token = "tok", email = "eve@reqres.in", name = "Eve")
            val saved = awaitItem()
            assertThat(saved.isLoggedIn).isTrue()
            assertThat(saved.token).isEqualTo("tok")
            assertThat(saved.email).isEqualTo("eve@reqres.in")
            assertThat(saved.name).isEqualTo("Eve")

            store.clearSession()
            val cleared = awaitItem()
            assertThat(cleared.isLoggedIn).isFalse()
            assertThat(cleared.token).isEmpty()
            cancelAndIgnoreRemainingEvents()
        }
    }
}
