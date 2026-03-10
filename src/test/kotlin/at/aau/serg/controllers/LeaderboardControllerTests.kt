package at.aau.serg.controllers

import at.aau.serg.models.GameResult
import at.aau.serg.services.GameResultService
import org.junit.jupiter.api.BeforeEach
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.springframework.web.server.ResponseStatusException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import org.mockito.Mockito.`when` as whenever // when is a reserved keyword in Kotlin

class LeaderboardControllerTests {

    private lateinit var mockedService: GameResultService
    private lateinit var controller: LeaderboardController

    @BeforeEach
    fun setup() {
        mockedService = mock<GameResultService>()
        controller = LeaderboardController(mockedService)
    }

    @Test
    fun test_getLeaderboard_correctScoreSorting_noRank() {
        val first = GameResult(1, "first", 20, 20.0)
        val second = GameResult(2, "second", 15, 10.0)
        val third = GameResult(3, "third", 10, 15.0)

        whenever(mockedService.getGameResults()).thenReturn(listOf(second, first, third))

        val res: List<GameResult> = controller.getLeaderboard(null)

        verify(mockedService).getGameResults()
        assertEquals(3, res.size)
        assertEquals(first, res[0])
        assertEquals(second, res[1])
        assertEquals(third, res[2])
    }

    @Test
    fun test_getLeaderboard_sameScore_CorrectTimeSorting_NoRank() {
        val first = GameResult(1, "first", 20, 20.0)
        val second = GameResult(2, "second", 20, 10.0)
        val third = GameResult(3, "third", 20, 15.0)

        whenever(mockedService.getGameResults()).thenReturn(listOf(second, first, third))

        val res: List<GameResult> = controller.getLeaderboard(null)

        verify(mockedService).getGameResults()
        assertEquals(3, res.size)
        assertEquals(first, res[2])
        assertEquals(second, res[0])
        assertEquals(third, res[1])
    }

    @Test
    fun test_getLeaderboard_rankWindow() {
        // erstellt 10 Spieler, Scores (100 - 1, 100 - 2, ...) und Zeit (1, 2, ...)
        val list = (1..10).map { GameResult(it.toLong(), "p$it", 100-it, it.toDouble()) }

        whenever(mockedService.getGameResults()).thenReturn(list)

        val res = controller.getLeaderboard(5)

        assertEquals(7, res.size)
    }

    @Test
    fun test_getLeaderboard_rankNegative(){
        whenever(mockedService.getGameResults()).thenReturn(emptyList())

        assertFailsWith<ResponseStatusException> { controller.getLeaderboard(-1) }
    }

    @Test
    fun test_getLeaderboard_rankTooLarge(){
        val list = listOf(GameResult(1, "first", 10, 1.0))

        whenever(mockedService.getGameResults()).thenReturn(list)

        assertFailsWith<ResponseStatusException> { controller.getLeaderboard(10) }
    }

}