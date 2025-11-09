package com.example.hopestep

import android.app.Application
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@ExperimentalCoroutinesApi
class AppViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var viewModel: AppViewModel
    private lateinit var repository: AppRepository
    private lateinit var application: Application

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repository = mockk()
        application = mockk(relaxed = true)
        viewModel = AppViewModel(repository, application)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `login with invalid credentials sets error`() = runTest {
        // Given
        val email = "test@example.com"
        val password = "wrongpassword"
        coEvery { repository.getUserByEmail(email) } returns null

        // When
        viewModel.login(email, password)

        // Then
        testDispatcher.scheduler.advanceUntilIdle() // Ensure coroutines are executed
        assertEquals("Неверный email или пароль", viewModel.loginError.value)
    }
}
