package com.example

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.example.data.SalfahCatalog
import com.example.data.localizedInsiderPrompt
import com.example.data.localizedOutsiderPrompt
import com.example.data.localizedQuestionStarters
import com.example.data.localizedWords
import com.example.model.GameMode
import com.example.model.GamePhase
import com.example.ui.components.extractRoomCodeFromLinkOrQr
import com.example.viewmodel.GameViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read app name string from context`() {
        val context = ApplicationProvider.getApplicationContext<Application>()
        val appName = context.getString(R.string.app_name)
        assertEquals("برا السالفة", appName)
    }

    @Test
    fun `extractRoomCodeFromLinkOrQr handles direct codes links and invalid inputs`() {
        assertEquals("2YG6", extractRoomCodeFromLinkOrQr("2yg6"))
        assertEquals("AB3K", extractRoomCodeFromLinkOrQr("https://k9rde.github.io/Play/?room=ab3k"))
        assertEquals("9X2P", extractRoomCodeFromLinkOrQr("barra://room/9x2p"))
        assertNull(extractRoomCodeFromLinkOrQr("not-a-room"))
        assertNull(extractRoomCodeFromLinkOrQr(""))
        assertNull(extractRoomCodeFromLinkOrQr(null))
    }

    @Test
    fun `GameViewModel completes local Classic round and updates scores`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = GameViewModel(app)
        val players = vm.players.value
        assertTrue(players.size >= 3)

        vm.startRound(categoryId = "food", mode = GameMode.CLASSIC)
        val initialRound = vm.activeRound.value
        assertNotNull(initialRound)
        assertEquals(GamePhase.ROLE_REVEAL, initialRound!!.phase)
        assertEquals(8, initialRound.guessOptions.size)
        assertTrue(initialRound.secretWord in initialRound.guessOptions)

        repeat(players.size) {
            vm.toggleRolePeek()
            vm.confirmRoleSeenAndNext()
        }

        val discussionRound = vm.activeRound.value!!
        assertEquals(GamePhase.CLASSIC_DISCUSSION, discussionRound.phase)
        vm.nextQuestionPair()
        vm.refreshSuggestedQuestion()

        vm.goToVoting()
        assertEquals(GamePhase.VOTING, vm.activeRound.value!!.phase)

        val currentPlayers = vm.players.value
        currentPlayers.forEach { voter ->
            val suspect = currentPlayers.first { it.id != voter.id }
            vm.castVote(suspect.id)
        }

        assertEquals(GamePhase.REVEAL_OUTSIDER, vm.activeRound.value!!.phase)
        vm.proceedFromRevealToGuessOrSummary()

        if (vm.activeRound.value!!.phase == GamePhase.OUTSIDER_GUESS) {
            vm.submitOutsiderGuess(vm.activeRound.value!!.secretWord)
        }

        val summary = vm.activeRound.value!!
        assertEquals(GamePhase.ROUND_SUMMARY, summary.phase)
        assertEquals(currentPlayers.size, summary.scoreDeltas.size)
        assertTrue(summary.category.localizedWords(false).isNotEmpty())
        assertTrue(summary.category.localizedWords(true).isNotEmpty())
        assertTrue(summary.category.localizedQuestionStarters(true).isNotEmpty())
        assertTrue(summary.category.localizedInsiderPrompt(true).isNotBlank())
        assertTrue(summary.category.localizedOutsiderPrompt(true).isNotBlank())
        assertTrue(SalfahCatalog.builtInCategories.size >= 13)
    }
}
