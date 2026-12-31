package com.swordfish.lemuroid.lib.achievements

import android.content.Context
import com.frybits.harmony.getHarmonySharedPreferences
import com.swordfish.lemuroid.lib.preferences.SharedPreferencesHelper

/**
 * Credentials live in their own file, excluded from backups. Only the API token is stored, never the
 * password. Harmony is used because the game runs in a separate process.
 */
class RetroAchievementsStore(private val context: Context) {
    data class Account(
        val username: String,
        val token: String,
    )

    private val preferences
        get() = context.getHarmonySharedPreferences(FILE_NAME)

    fun getAccount(): Account? {
        val username = preferences.getString(KEY_USERNAME, null) ?: return null
        val token = preferences.getString(KEY_TOKEN, null) ?: return null
        return Account(username, token)
    }

    fun setAccount(account: Account) {
        preferences
            .edit()
            .putString(KEY_USERNAME, account.username)
            .putString(KEY_TOKEN, account.token)
            .apply()
    }

    fun clearAccount() {
        preferences.edit().clear().apply()
    }

    fun isHardcoreEnabled(): Boolean =
        SharedPreferencesHelper
            .getSharedPreferences(context)
            .getBoolean(KEY_HARDCORE, false)

    companion object {
        const val KEY_HARDCORE = "retroachievements_hardcore"

        private const val FILE_NAME = "retroachievements"
        private const val KEY_USERNAME = "username"
        private const val KEY_TOKEN = "token"
    }
}
