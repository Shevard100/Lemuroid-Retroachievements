package com.swordfish.lemuroid.app.mobile.feature.settings.general

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.swordfish.lemuroid.R
import com.swordfish.lemuroid.app.shared.achievements.RetroAchievementsHttp
import com.swordfish.lemuroid.app.utils.android.settings.LemuroidSettingsGroup
import com.swordfish.lemuroid.app.utils.android.settings.LemuroidSettingsMenuLink
import com.swordfish.lemuroid.app.utils.android.settings.LemuroidSettingsSwitch
import com.swordfish.lemuroid.app.utils.android.settings.booleanPreferenceState
import com.swordfish.lemuroid.lib.achievements.RetroAchievementsStore
import kotlinx.coroutines.launch

@Composable
fun RetroAchievementsSettings() {
    val context = LocalContext.current
    val store = remember { RetroAchievementsStore(context.applicationContext) }
    var account by remember { mutableStateOf(store.getAccount()) }
    var showLogin by rememberSaveable { mutableStateOf(false) }

    LemuroidSettingsGroup(title = { Text(text = "RetroAchievements") }) {
        val currentAccount = account
        if (currentAccount == null) {
            LemuroidSettingsMenuLink(
                title = { Text(text = stringResource(R.string.retroachievements_login)) },
                subtitle = { Text(text = stringResource(R.string.retroachievements_login_description)) },
                onClick = { showLogin = true },
            )
        } else {
            LemuroidSettingsMenuLink(
                title = { Text(text = stringResource(R.string.retroachievements_logout)) },
                subtitle = {
                    Text(text = stringResource(R.string.retroachievements_logged_as, currentAccount.username))
                },
                onClick = {
                    store.clearAccount()
                    account = null
                },
            )
            LemuroidSettingsSwitch(
                state = booleanPreferenceState(RetroAchievementsStore.KEY_HARDCORE, false),
                title = { Text(text = stringResource(R.string.retroachievements_hardcore)) },
                subtitle = { Text(text = stringResource(R.string.retroachievements_hardcore_description)) },
            )
        }
    }

    if (showLogin) {
        LoginDialog(
            onDismiss = { showLogin = false },
            onLoggedIn = {
                store.setAccount(it)
                account = it
                showLogin = false
            },
        )
    }
}

@Composable
private fun LoginDialog(
    onDismiss: () -> Unit,
    onLoggedIn: (RetroAchievementsStore.Account) -> Unit,
) {
    val scope = rememberCoroutineScope()
    var username by rememberSaveable { mutableStateOf("") }
    // Intentionally not saveable: the password must not end up in the instance state.
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(R.string.retroachievements_login)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    singleLine = true,
                    label = { Text(text = stringResource(R.string.retroachievements_username)) },
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    label = { Text(text = stringResource(R.string.retroachievements_password)) },
                )
                error?.let { Text(text = it) }
            }
        },
        confirmButton = {
            TextButton(
                enabled = !busy && username.isNotBlank() && password.isNotEmpty(),
                onClick = {
                    busy = true
                    error = null
                    scope.launch {
                        RetroAchievementsHttp
                            .login(username.trim(), password)
                            .onSuccess(onLoggedIn)
                            .onFailure { error = it.message }
                        busy = false
                    }
                },
            ) {
                Text(text = stringResource(R.string.ok))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.cancel))
            }
        },
    )
}
