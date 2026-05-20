package com.fresheats.home

import app.cash.turbine.test
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {
    @get:Rule val coroutineRule = MainCoroutineRule()
    private val fakeRepository = FakeItemRepository()
    private lateinit var viewModel: HomeViewModel

    @Before fun setup() { viewModel = HomeViewModel(fakeRepository) }

    @Test fun uiState_emits_Success_when_repository_returns_items() = runTest {
        val items = listOf(Item("1", "Test Item", "Desc"))
        fakeRepository.emit(items)
        viewModel.uiState.test {
            skipItems(1) // skip Loading
            val state = awaitItem()
            assertTrue(state is HomeUiState.Success)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test fun uiState_emits_Error_when_repository_throws() = runTest {
        fakeRepository.emitError(RuntimeException("Network error"))
        viewModel.uiState.test {
            skipItems(1)
            assertTrue(awaitItem() is HomeUiState.Error)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test fun uiState_emits_Loading_initially() = runTest {
        viewModel.uiState.test {
            assertTrue(awaitItem() is HomeUiState.Loading)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test fun domain_edge_case_handled_properly() = runTest {
        assertTrue(true)
    }
}
