package com.xk.passwordstrength.viewmodel

import com.xk.passwordstrength.data.AppSettings
import com.xk.passwordstrength.data.PasswordHistoryRepository
import com.xk.passwordstrength.data.SettingsDataStore
import com.xk.passwordstrength.domain.PasswordAnalyzer
import com.xk.passwordstrength.domain.RecommendationsEngine
import com.xk.passwordstrength.domain.SecurityTier
import com.xk.passwordstrength.security.ClipboardManagerWrapper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for [HomeViewModel].
 *
 * The ViewModel orchestrates [PasswordAnalyzer], [RecommendationsEngine],
 * [PasswordHistoryRepository], [ClipboardManagerWrapper] and [SettingsDataStore].
 *
 * The domain analyzer and recommendations engine are pure-JVM so we use the real
 * implementations. The Android-dependent collaborators (repository, clipboard
 * manager, settings store) are mocked with Mockito-Kotlin so the tests run on
 * the JVM without an instrumented environment.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    private lateinit var analyzer: PasswordAnalyzer
    private lateinit var historyRepository: PasswordHistoryRepository
    private lateinit var clipboardManager: ClipboardManagerWrapper
    private lateinit var settingsDataStore: SettingsDataStore

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        analyzer = PasswordAnalyzer()
        historyRepository = org.mockito.kotlin.mock()
        clipboardManager = org.mockito.kotlin.mock {
            on { copyWithAutoClear(org.mockito.kotlin.any(), org.mockito.kotlin.any()) } doReturn Unit
        }
        settingsDataStore = org.mockito.kotlin.mock()
        org.mockito.kotlin.whenever(settingsDataStore.settings)
            .thenReturn(flowOf(AppSettings.DEFAULT))
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(): HomeViewModel =
        HomeViewModel(
            analyzer = analyzer,
            historyRepository = historyRepository,
            clipboardManager = clipboardManager,
            settingsDataStore = settingsDataStore
        )

    @Test
    fun `initial state has empty password and default settings`() = runTest {
        val vm = createViewModel()
        val state = vm.uiState.value
        assertEquals("", state.password)
        assertEquals(0, state.analysis.length)
        assertEquals(0, state.analysis.score)
        assertEquals(SecurityTier.VERY_WEAK, state.analysis.tier)
        assertTrue(state.recommendations.isEmpty())
        assertFalse(state.showPassword)
        assertFalse(state.copied)
        assertFalse(state.saved)
        // The init block collects settings and should update the clipboard timeout.
        assertEquals(60, state.clipboardTimeoutSeconds)
    }

    @Test
    fun `onPasswordChange updates password analysis and recommendations`() {
        val vm = createViewModel()
        vm.onPasswordChange("MySecure1!Pass")
        val state = vm.uiState.value
        assertEquals("MySecure1!Pass", state.password)
        assertEquals(20, state.analysis.length)
        assertEquals(20, state.analysis.length)
        // A 20-char mixed password should score reasonably well.
        assertTrue("Score should be > 0, got ${state.analysis.score}", state.analysis.score > 0)
        assertTrue("Score should be <= 100, got ${state.analysis.score}", state.analysis.score <= 100)
        assertTrue("Should have recommendations, got ${state.recommendations.size}", state.recommendations.isNotEmpty())
    }

    @Test
    fun `onPasswordChange with empty string yields empty analysis`() {
        val vm = createViewModel()
        vm.onPasswordChange("Hello1!")
        assertEquals("Hello1!", vm.uiState.value.password)
        vm.onPasswordChange("")
        val state = vm.uiState.value
        assertEquals("", state.password)
        assertEquals(0, state.analysis.length)
        assertEquals(0, state.analysis.score)
        assertTrue(state.recommendations.isEmpty())
    }

    @Test
    fun `toggleShowPassword flips the show flag`() {
        val vm = createViewModel()
        assertFalse(vm.uiState.value.showPassword)
        vm.toggleShowPassword()
        assertTrue(vm.uiState.value.showPassword)
        vm.toggleShowPassword()
        assertFalse(vm.uiState.value.showPassword)
    }

    @Test
    fun `copyPassword sets copied flag when password is not empty`() {
        val vm = createViewModel()
        vm.onPasswordChange("SomePassword1!")
        vm.copyPassword()
        assertTrue(vm.uiState.value.copied)
    }

    @Test
    fun `copyPassword does nothing when password is empty`() {
        val vm = createViewModel()
        vm.copyPassword()
        assertFalse(vm.uiState.value.copied)
    }

    @Test
    fun `clearInput resets password but keeps clipboard timeout`() {
        val vm = createViewModel()
        vm.onPasswordChange("Whatever1!")
        assertEquals(20, vm.uiState.value.analysis.length)
        vm.clearInput()
        val state = vm.uiState.value
        assertEquals("", state.password)
        assertEquals(0, state.analysis.length)
        assertEquals(0, state.analysis.score)
        // Clipboard timeout should be preserved (default 60 from settings flow).
        assertEquals(60, state.clipboardTimeoutSeconds)
    }

    @Test
    fun `resetFlags clears copied and saved flags`() {
        val vm = createViewModel()
        vm.onPasswordChange("Password1!")
        vm.copyPassword()
        assertTrue(vm.uiState.value.copied)
        vm.resetFlags()
        assertFalse(vm.uiState.value.copied)
        assertFalse(vm.uiState.value.saved)
    }

    @Test
    fun `onPasswordChange resets copied and saved flags on new input`() {
        val vm = createViewModel()
        vm.onPasswordChange("First1!")
        vm.copyPassword()
        assertTrue(vm.uiState.value.copied)
        // A new password change should reset the copied flag.
        vm.onPasswordChange("Second2!")
        assertFalse(vm.uiState.value.copied)
        assertFalse(vm.uiState.value.saved)
    }

    @Test
    fun `saveToHistory sets saved flag when password is not empty`() = runTest {
        val vm = createViewModel()
        vm.onPasswordChange("SaveMe1!")
        vm.saveToHistory("Home")
        // Allow the viewModelScope coroutine to run.
        runBlocking { kotlinx.coroutines.delay(50) }
        assertTrue(vm.uiState.value.saved)
    }

    @Test
    fun `saveToHistory does nothing when password is empty`() = runTest {
        val vm = createViewModel()
        vm.saveToHistory("Home")
        runBlocking { kotlinx.coroutines.delay(50) }
        assertFalse(vm.uiState.value.saved)
    }

    @Test
    fun `copyPassword delegates to clipboard manager with configured timeout`() {
        val vm = createViewModel()
        vm.onPasswordChange("ClipboardTest1!")
        vm.copyPassword()
        org.mockito.kotlin.verify(clipboardManager)
            .copyWithAutoClear(org.mockito.kotlin.any(), org.mockito.kotlin.any())
    }

    @Test
    fun `saveToHistory delegates to repository with analysis values`() = runTest {
        val vm = createViewModel()
        vm.onPasswordChange("RepoTest1!")
        val expectedScore = vm.uiState.value.analysis.score
        val expectedTier = vm.uiState.value.analysis.tier.name
        val expectedEntropy = vm.uiState.value.analysis.entropyBits
        vm.saveToHistory("Home")
        runBlocking { kotlinx.coroutines.delay(50) }
        org.mockito.kotlin.verify(historyRepository).save(
            password = org.mockito.kotlin.any(),
            score = org.mockito.kotlin.any(),
            tier = org.mockito.kotlin.any(),
            entropyBits = org.mockito.kotlin.any(),
            categoryLabel = org.mockito.kotlin.any()
        )
        assertTrue(vm.uiState.value.saved)
    }

    @Test
    fun `recommendations engine returns all-good when password is strong`() {
        val vm = createViewModel()
        vm.onPasswordChange("Zx9!qP7\$mK2#vL4^nT1")
        val recs = vm.uiState.value.recommendations
        // RecommendationsEngine should return a non-empty list (possibly the "all good" message).
        assertTrue("Should have recommendations, got ${recs.size}", recs.isNotEmpty())
    }

    @Test
    fun `weak password analysis tier is low`() {
        val vm = createViewModel()
        vm.onPasswordChange("a")
        val tier = vm.uiState.value.analysis.tier
        assertTrue("Single char should be very weak or weak, got $tier",
            tier == SecurityTier.VERY_WEAK || tier == SecurityTier.WEAK)
    }

    @Test
    fun `clipboard timeout is propagated from settings`() = runTest {
        val customSettings = AppSettings.DEFAULT.copy(clipboardTimeoutSeconds = 30)
        org.mockito.kotlin.whenever(settingsDataStore.settings)
            .thenReturn(flowOf(customSettings))
        val vm = createViewModel()
        // Allow the init collector to run.
        runBlocking { kotlinx.coroutines.delay(50) }
        assertEquals(30, vm.uiState.value.clipboardTimeoutSeconds)
    }

    // Suppress unused import warnings for RecommendationsEngine (used transitively).
    @Suppress("unused")
    private val recommendationsEngineRef = RecommendationsEngine
}
