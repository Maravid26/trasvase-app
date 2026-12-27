package com.ismartcoding.plain.ui.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.ismartcoding.plain.ui.components.PSwitch
import com.ismartcoding.plain.events.OpenNotificationSettingsEvent
import com.ismartcoding.plain.i18n.grant_permission
import com.ismartcoding.plain.i18n.service_notification_prompt
import com.ismartcoding.plain.lib.sendEvent
import com.ismartcoding.plain.platform.permissions.Permission
import com.ismartcoding.plain.platform.permissions.isGranted
import com.ismartcoding.plain.platform.system.supportsBackgroundService
import com.ismartcoding.plain.ui.components.confirmActionAsync
import com.ismartcoding.plain.Prefs
import com.ismartcoding.plain.features.sessions.onlineClientIds
import com.ismartcoding.plain.features.settings.ServiceState
import com.ismartcoding.plain.i18n.Res
import com.ismartcoding.plain.i18n.access_settings
import com.ismartcoding.plain.i18n.desktop_access_desc
import com.ismartcoding.plain.i18n.desktop_access_instructions
import com.ismartcoding.plain.i18n.home_remote_access
import com.ismartcoding.plain.i18n.http_server_state_starting
import com.ismartcoding.plain.i18n.link_connected
import com.ismartcoding.plain.i18n.link_connected_desc
import com.ismartcoding.plain.i18n.link_off
import com.ismartcoding.plain.i18n.link_ready
import com.ismartcoding.plain.platform.system.setRemoteAccessEnabled
import com.ismartcoding.plain.ui.base.PTextButton
import com.ismartcoding.plain.ui.media.extensions.collectAsStateValue
import com.ismartcoding.plain.ui.navigation.Routing
import com.ismartcoding.plain.ui.settings.DesktopAccessSettingsViewModel
import com.ismartcoding.plain.ui.state.launchSafe
import com.ismartcoding.plain.ui.theme.AppTheme
import com.ismartcoding.plain.ui.theme.LocalAmoledDarkTheme
import com.ismartcoding.plain.ui.theme.LocalDarkTheme
import com.ismartcoding.plain.ui.web.components.WebAddressPager
import kotlinx.coroutines.flow.map
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun DesktopAccessSection(navController: NavHostController, state: ServiceState) {
    val remoteAccessEnabled = Prefs.remoteAccess.collectAsStateValue()
    val https = Prefs.https.collectAsStateValue()
    val accessible = state == ServiceState.STARTED && remoteAccessEnabled
    val scope = rememberCoroutineScope()
    val onlineCount by remember { onlineClientIds.map { it.size } }.collectAsState(0)
    val connected = accessible && onlineCount > 0
    val dark = LocalDarkTheme.current
    val amoled = LocalAmoledDarkTheme.current

    LinkCard(
        active = accessible,
        encrypted = https,
        title = stringResource(
            when {
                connected -> Res.string.link_connected
                accessible -> Res.string.link_ready
                else -> Res.string.link_off
            },
        ),
        subtitle = stringResource(
            when {
                connected -> Res.string.link_connected_desc
                accessible -> Res.string.desktop_access_instructions
                state == ServiceState.STARTING -> Res.string.http_server_state_starting
                else -> Res.string.desktop_access_desc
            },
        ),
        toggle = {
            val label = stringResource(Res.string.home_remote_access)
            PSwitch(
                modifier = Modifier.semantics { contentDescription = label },
                checked = accessible || (remoteAccessEnabled && state == ServiceState.STARTING),
                enabled = !state.isProcessing(),
                onCheckedChange = { enable ->
                    scope.launchSafe {
                        if (setRemoteAccessEnabled(enable) && enable && supportsBackgroundService && !Permission.POST_NOTIFICATIONS.isGranted()) {
                            confirmActionAsync(Res.string.grant_permission, Res.string.service_notification_prompt, callback = {
                                sendEvent(OpenNotificationSettingsEvent)
                            })
                        }
                    }
                },
            )
        },
    ) {
        if (accessible) {
            val webVM: DesktopAccessSettingsViewModel = viewModel { DesktopAccessSettingsViewModel() }
            val lanIpv4Addresses by webVM.lanIpv4Addresses.collectAsState()
            LaunchedEffect(webVM) { webVM.observeNetworkAddresses() }
            lanIpv4Addresses?.let {
                WebAddressPager(
                    lanIpv4Addresses = it,
                    modifier = Modifier.padding(top = 8.dp),
                    // Los diálogos salen de la tarjeta oscura: recuperan el tema de la app.
                    dialogTheme = { dialog -> AppTheme(dark, amoled, dialog) },
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp, top = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.weight(1f)) {
                if (connected) {
                    OnlineSessionsIndicator(
                        count = onlineCount,
                        onClick = { navController.navigate(Routing.Connections) },
                    )
                }
            }
            PTextButton(
                text = stringResource(Res.string.access_settings),
                onClick = { navController.navigate(Routing.DesktopAccessSettings) },
            )
        }
    }
}
