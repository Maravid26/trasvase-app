package com.ismartcoding.plain.ui.lock

import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ismartcoding.plain.MainActivity
import com.ismartcoding.plain.i18n.Res
import com.ismartcoding.plain.i18n.app_lock
import com.ismartcoding.plain.i18n.app_lock_desc
import com.ismartcoding.plain.i18n.app_lock_needs_screen_lock
import com.ismartcoding.plain.ui.base.PCard
import com.ismartcoding.plain.ui.base.PListItem
import com.ismartcoding.plain.ui.base.VerticalSpace
import com.ismartcoding.plain.ui.components.DialogHelper
import com.ismartcoding.plain.ui.components.PSwitch
import com.ismartcoding.plain.ui.resources.Res as UiRes
import com.ismartcoding.plain.ui.resources.lock as ui_drawable_lock
import com.ismartcoding.plain.ui.theme.PlainTheme
import org.jetbrains.compose.resources.stringResource

@Composable
internal actual fun AppLockSetting() {
    val lock = (LocalActivity.current as? MainActivity)?.appLock ?: return
    var enabled by remember { mutableStateOf(lock.enabled) }
    VerticalSpace(16.dp)
    PCard(modifier = Modifier.padding(horizontal = PlainTheme.PAGE_HORIZONTAL_MARGIN)) {
        PListItem(
            title = stringResource(Res.string.app_lock),
            subtitle = stringResource(Res.string.app_lock_desc),
            icon = UiRes.drawable.ui_drawable_lock,
        ) {
            PSwitch(checked = enabled, onCheckedChange = { value ->
                if (value && !canUseAppLock()) {
                    DialogHelper.showMessage(Res.string.app_lock_needs_screen_lock)
                } else {
                    // Turning it off asks too: otherwise an unlocked phone is enough to remove it.
                    lock.authenticate {
                        lock.enabled = value
                        enabled = value
                    }
                }
            })
        }
    }
}
