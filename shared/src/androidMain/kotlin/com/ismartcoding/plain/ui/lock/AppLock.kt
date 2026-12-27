package com.ismartcoding.plain.ui.lock

import android.content.Context
import android.os.SystemClock
import android.view.View
import android.view.WindowManager
import androidx.activity.ComponentDialog
import androidx.activity.OnBackPressedCallback
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_WEAK
import androidx.biometric.BiometricManager.Authenticators.DEVICE_CREDENTIAL
import androidx.biometric.BiometricPrompt
import androidx.compose.ui.platform.ComposeView
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import androidx.core.view.WindowCompat
import com.ismartcoding.plain.MainActivity
import com.ismartcoding.plain.appContext
import com.ismartcoding.plain.i18n.Res
import com.ismartcoding.plain.i18n.app_lock_unlock
import com.ismartcoding.plain.lib.logcat.LogCat
import com.ismartcoding.plain.platform.isTPlus
import com.ismartcoding.plain.shared.R
import com.ismartcoding.plain.ui.app.MainViewModel
import com.ismartcoding.plain.ui.i18n.LocaleHelper

private const val AUTHENTICATORS = BIOMETRIC_WEAK or DEVICE_CREDENTIAL
private const val GRACE_MS = 60_000L

internal fun shouldLock(enabled: Boolean, freshStart: Boolean, stoppedAt: Long?, now: Long): Boolean =
    enabled && (freshStart || stoppedAt != null && now - stoppedAt >= GRACE_MS)

internal fun canUseAppLock(): Boolean =
    BiometricManager.from(appContext).canAuthenticate(AUTHENTICATORS) == BiometricManager.BIOMETRIC_SUCCESS

/** Optional lock over the phone UI. PC access keeps its own sign-in. */
internal class AppLock(private val activity: MainActivity) {
    private val prefs = appContext.getSharedPreferences("app_lock", Context.MODE_PRIVATE)
    private var cover: ComponentDialog? = null
    private var freshStart = false
    private var stoppedAt: Long? = null
    private var authenticating = false
    private var promptPending = false

    var enabled: Boolean
        get() = prefs.getBoolean("enabled", false)
        set(value) {
            prefs.edit { putBoolean("enabled", value) }
            if (isTPlus()) activity.setRecentsScreenshotEnabled(!value)
        }

    fun onCreate(recreated: Boolean) {
        freshStart = !recreated
        // Set here so a cold start never composes request dialogs under the lock.
        MainViewModel.appLocked.value = enabled && (freshStart || MainViewModel.appLocked.value)
        if (isTPlus()) activity.setRecentsScreenshotEnabled(!enabled)
    }

    fun onStart() {
        if (shouldLock(enabled, freshStart, stoppedAt, SystemClock.elapsedRealtime())) MainViewModel.appLocked.value = true
        freshStart = false
        stoppedAt = null
        if (!MainViewModel.appLocked.value) return
        // Without a screen lock there is nothing to ask for, and the user must not be shut out.
        if (!canUseAppLock()) return unlock()
        if (cover == null) showCover()
        promptPending = !authenticating
    }

    fun onResume() {
        if (!isTPlus()) activity.window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        if (promptPending) authenticate(::unlock)
    }

    fun onPause() {
        // Android 12 and older can only keep the app out of the recents thumbnail with FLAG_SECURE.
        if (!isTPlus() && enabled) activity.window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
    }

    fun onStop() {
        if (!activity.isChangingConfigurations) stoppedAt = SystemClock.elapsedRealtime()
    }

    fun onDestroy() {
        cover?.dismiss()
        cover = null
    }

    fun authenticate(onSuccess: () -> Unit) {
        promptPending = false
        if (authenticating) return
        authenticating = true
        BiometricPrompt(activity, ContextCompat.getMainExecutor(activity), object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                authenticating = false
                onSuccess()
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                authenticating = false
                LogCat.d("App lock authentication ended: $errorCode")
            }
        }).authenticate(
            BiometricPrompt.PromptInfo.Builder()
                .setTitle(LocaleHelper.getString(Res.string.app_lock_unlock))
                .setAllowedAuthenticators(AUTHENTICATORS)
                .setConfirmationRequired(false)
                .build(),
        )
    }

    private fun unlock() {
        MainViewModel.appLocked.value = false
        activity.findViewById<View>(android.R.id.content).visibility = View.VISIBLE
        cover?.dismiss()
        cover = null
    }

    // A window of its own, so that it also covers dialogs that were already open.
    private fun showCover() {
        activity.findViewById<View>(android.R.id.content).visibility = View.INVISIBLE
        cover = ComponentDialog(activity, R.style.Theme_PlainActivity).apply {
            setCanceledOnTouchOutside(false)
            onBackPressedDispatcher.addCallback(object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    activity.moveTaskToBack(true)
                }
            })
            window?.let {
                WindowCompat.enableEdgeToEdge(it)
                it.setWindowAnimations(0)
            }
            setContentView(ComposeView(activity).apply { setContent { AppLockScreen(onUnlock = { authenticate(::unlock) }) } })
            show()
        }
    }
}
