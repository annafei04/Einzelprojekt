package at.aau.serg.controllers

import at.aau.serg.models.GameResult
import at.aau.serg.services.GameResultService
import org.junit.jupiter.api.BeforeEach
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when`
import kotlin.test.Test
import kotlin.test.assertEquals
import org.mockito.Mockito.`when` as whenever // when is a reserved keyword in Kotlin

class GameResultControllerTests
{
    private lateinit var mockedService: GameResultService
    private lateinit var controller: GameResultController

    @BeforeEach
    fun setup() {
        mockedService = mock<GameResultService>()
        controller = GameResultController(mockedService)
    }

    @Test
    fun test_getGameResult_Existing() {
        val first = GameResult(1, "first", 20, 20.0)

        whenever(mockedService.getGameResult(1)).thenReturn(first)

        val res = controller.getGameResult(1)

        assertEquals(first, res)
        verify(mockedService).getGameResult(1)
    }

    @Test
    fun test_getGameResult_NonExisting() {
        whenever(mockedService.getGameResult(99)).thenReturn(null)

        val res = controller.getGameResult(99)

        assertEquals(null, res)
        verify(mockedService).getGameResult(99)
    }

    @Test
    fun test_getAllGameResults_notEmpty() {
        val first = GameResult(1, "first", 20, 20.0)
        val second = GameResult(2, "second", 15, 10.0)
        val third = GameResult(3, "third", 10, 15.0)

        whenever(mockedService.getGameResults()).thenReturn(listOf(first, second, third))

        val res = controller.getAllGameResults()

        verify(mockedService).getGameResults()
        assertEquals(3, res.size)
        assertEquals("first", res[0].playerName)
        assertEquals("second", res[1].playerName)
        assertEquals("third", res[2].playerName)
    }

    @Test
    fun test_getAllGameResults_empty() {
        whenever(mockedService.getGameResults()).thenReturn(emptyList())

        val res = controller.getAllGameResults()

        verify(mockedService).getGameResults()
        assertEquals(0, res.size)
    }

    @Test
    fun test_addGameResult() {
        val first = GameResult(0, "first", 20, 20.0)
        whenever(mockedService.getGameResults()).thenReturn(emptyList())

        controller.addGameResult(first)

        verify(mockedService).addGameResult(first)
    }

    @Test
    fun test_deleteGameResult() {
        controller.deleteGameResult(1)
        verify(mockedService).deleteGameResult(1)
    }
}