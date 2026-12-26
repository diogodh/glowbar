package pt.diogo.glowbar.overlay

import android.accessibilityservice.AccessibilityService
import android.provider.Settings
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import pt.diogo.glowbar.SettingsRepository

/**
 * Modo alternativo, sem qualquer notificação.
 *
 * Um serviço de acessibilidade pode criar janelas TYPE_ACCESSIBILITY_OVERLAY
 * sem a permissão SYSTEM_ALERT_WINDOW — e é essa permissão que faz o Android
 * mostrar o aviso "está a sobrepor-se a outras apps". Como também não é preciso
 * um foreground service, desaparecem as duas notificações.
 */
class GlowAccessibilityService : AccessibilityService() {

    private var controller: GlowController? = null

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        val c = GlowController(
            context = this,
            windowType = WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            onStopRequested = { stopOverlay() }
        )
        c.foregroundFromAccessibility = true
        controller = c

        val settings = SettingsRepository(this).load()
        if (settings.enabled && settings.accessibilityMode) c.start()
    }

    /** Chamado pela MainActivity quando as definições mudam. */
    fun refresh() {
        val c = controller ?: return
        val settings = SettingsRepository(this).load()
        if (settings.enabled && settings.accessibilityMode) {
            if (GlowController.active !== c) c.start() else c.rebuild()
        } else {
            stopOverlay()
        }
    }

    private fun stopOverlay() {
        controller?.stop()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val e = event ?: return
        if (e.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED &&
            e.eventType != AccessibilityEvent.TYPE_WINDOWS_CHANGED
        ) return

        val c = controller ?: return
        val currentSettings = c.settings ?: return
        if (!currentSettings.enabled || !currentSettings.accessibilityMode) return
        if (GlowController.active !== c) return
        val pkg = e.packageName?.toString() ?: return
        if (isTransientWindow(pkg)) return
        c.onForegroundApp(pkg)
    }

    /**
     * O teclado, os pop-ups e o painel de notificações aparecem por cima da app,
     * mas ela continua aberta. Contá-los como app em primeiro plano criaria
     * avisos de uma conversa que o utilizador está a ver.
     */
    private fun isTransientWindow(pkg: String): Boolean {
        if (pkg == "com.android.systemui") return true
        val keyboard = Settings.Secure.getString(
            contentResolver,
            Settings.Secure.DEFAULT_INPUT_METHOD
        )?.substringBefore('/')
        return pkg == keyboard
    }

    override fun onInterrupt() = Unit

    override fun onDestroy() {
        stopOverlay()
        controller = null
        if (instance === this) instance = null
        super.onDestroy()
    }

    companion object {
        @Volatile
        var instance: GlowAccessibilityService? = null
            private set
    }
}
