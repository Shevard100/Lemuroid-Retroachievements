package com.swordfish.lemuroid.app.shared.game.viewmodel

import android.content.Context
import com.swordfish.lemuroid.R
import com.swordfish.lemuroid.app.shared.achievements.RetroAchievementsHttp
import com.swordfish.lemuroid.lib.achievements.RetroAchievementsStore
import com.swordfish.lemuroid.lib.achievements.RetroAchievementsSystems
import com.swordfish.lemuroid.lib.library.GameSystem
import com.swordfish.lemuroid.lib.library.SystemCoreConfig
import com.swordfish.lemuroid.lib.library.db.entity.Game
import com.swordfish.libretrodroid.session.AchievementEvent
import com.swordfish.libretrodroid.session.AchievementsConfig
import com.swordfish.libretrodroid.session.LibretroDroidSession
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.ConcurrentHashMap

class GameViewModelAchievements(
    private val appContext: Context,
    private val game: Game,
    private val system: GameSystem,
    private val systemCoreConfig: SystemCoreConfig,
    private val sideEffects: GameViewModelSideEffects,
) {
    // Outlives the view model, so that unlocks sent while leaving the game are not cancelled.
    private val requestScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val inFlight: MutableSet<Job> = ConcurrentHashMap.newKeySet()

    /** Null when the user is not logged in or the system is not supported. */
    val config: AchievementsConfig? by lazy { buildConfig() }

    val hardcoreRequested: Boolean get() = config?.hardcore == true

    private fun buildConfig(): AchievementsConfig? {
        val store = RetroAchievementsStore(appContext)
        val account = store.getAccount() ?: return null
        val consoleId = RetroAchievementsSystems.getSystemId(system.id, game.fileName) ?: return null
        return AchievementsConfig(account.username, account.token, consoleId, store.isHardcoreEnabled())
    }

    suspend fun run() {
        if (config == null) return

        coroutineScope {
            launch {
                LibretroDroidSession.achievementRequests.collect { request ->
                    val job =
                        requestScope.launch {
                            val response =
                                RetroAchievementsHttp.execute(request, systemCoreConfig.coreID.coreName)
                            LibretroDroidSession.respondAchievementRequest(
                                request.id,
                                response.status,
                                response.body,
                            )
                        }
                    inFlight.add(job)
                    job.invokeOnCompletion { inFlight.remove(job) }
                }
            }

            launch {
                LibretroDroidSession.achievementEvents.collect { showEvent(it) }
            }

            while (true) {
                delay(IDLE_INTERVAL_MILLIS)
                LibretroDroidSession.idleAchievements()
            }
        }
    }

    suspend fun flush() {
        withTimeoutOrNull(FLUSH_TIMEOUT_MILLIS) {
            inFlight.toList().joinAll()
        }
    }

    private fun showEvent(event: AchievementEvent) {
        val message =
            when (event.type) {
                AchievementEvent.Type.GAME_LOADED ->
                    appContext.getString(R.string.retroachievements_game_loaded, event.title, event.description)
                AchievementEvent.Type.UNLOCKED ->
                    appContext.getString(R.string.retroachievements_unlocked, event.title, event.description)
                AchievementEvent.Type.GAME_COMPLETED ->
                    appContext.getString(R.string.retroachievements_completed, event.title)
                AchievementEvent.Type.GAME_UNSUPPORTED ->
                    appContext.getString(R.string.retroachievements_unsupported)
                AchievementEvent.Type.ERROR ->
                    appContext.getString(R.string.retroachievements_error, event.description)
                AchievementEvent.Type.HARDCORE_DISABLED ->
                    appContext.getString(R.string.retroachievements_hardcore_disabled, event.description)
                AchievementEvent.Type.LEADERBOARD_STARTED ->
                    appContext.getString(R.string.retroachievements_leaderboard_started, event.title)
                AchievementEvent.Type.LEADERBOARD_FAILED ->
                    appContext.getString(R.string.retroachievements_leaderboard_failed, event.title)
                AchievementEvent.Type.LEADERBOARD_SUBMITTED ->
                    appContext.getString(
                        R.string.retroachievements_leaderboard_submitted,
                        event.title,
                        event.description,
                    )
                AchievementEvent.Type.DISCONNECTED ->
                    appContext.getString(R.string.retroachievements_disconnected)
                AchievementEvent.Type.RECONNECTED ->
                    appContext.getString(R.string.retroachievements_reconnected)
            }
        sideEffects.showToast(message)
    }

    companion object {
        private const val IDLE_INTERVAL_MILLIS = 1000L
        private const val FLUSH_TIMEOUT_MILLIS = 5000L
    }
}
