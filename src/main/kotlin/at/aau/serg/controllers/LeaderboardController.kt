package at.aau.serg.controllers

import at.aau.serg.models.GameResult
import at.aau.serg.services.GameResultService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException

@RestController
@RequestMapping("/leaderboard")
class LeaderboardController(
    private val gameResultService: GameResultService
) {

    @GetMapping
    fun getLeaderboard(@PathVariable(required = false) rank: Int?): List<GameResult> {

        // ohne rank
        val leaderboard = gameResultService.getGameResults().sortedWith(compareBy({ -it.score }, { it.timeInSeconds }))

        if (rank == null) {
            return leaderboard
        }

        // mit rank

        if (rank < 1 || rank > leaderboard.size) {
            // badRequest: HTTP 400
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "invalid rank")
        }

        val index = rank - 1
        val start = maxOf(0, index - 3)                 // 3 Spieler darüber (max, falls es ins negative geht)
        val end = minOf(leaderboard.size, index + 4)    // 4 Spieler darunter (3 Spieler + 1 weil sublist einen abschneidet, min falls es größer als das Leaderboard sein sollte)

        // gibt starte bis end-1, deshalb oben +4
        val result = leaderboard.subList(start, end)

        return result
    }

}