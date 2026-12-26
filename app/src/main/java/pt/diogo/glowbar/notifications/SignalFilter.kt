package pt.diogo.glowbar.notifications

import android.app.Notification
import android.app.NotificationManager
import android.service.notification.StatusBarNotification

/**
 * Decide se uma notificação corresponde a algo novo para o utilizador.
 *
 * O Android avisa de tudo o que é publicado, o que inclui resumos de grupo,
 * sincronizações e a mesma notificação publicada outra vez. Sem este filtro,
 * tudo isso acenderia a Glowbar sem haver nada de novo na app.
 *
 * Usa apenas metadados (hora, tipo, contagens); nunca o título nem o texto.
 * Na dúvida responde NEW: um sinal a mais incomoda, um a menos perde-se.
 */
internal class SignalFilter {

    enum class Verdict {
        /** Há algo novo: dar sinal. */
        NEW,
        /** Resumo ou repetição de algo que já deu sinal. */
        REPEAT,
        /** Atividade da app em segundo plano (sincronizar, enviar...). */
        BACKGROUND,
        /** Minimizada pela app ou pelo utilizador: não mexer nem dar sinal. */
        MINIMIZED
    }

    private data class Fingerprint(val time: Long, val number: Int, val messages: Int)

    private val signalled = lru<String, Fingerprint>()
    private val groupsWithChildren = lru<String, Boolean>()

    fun classify(sbn: StatusBarNotification, importance: Int?): Verdict {
        val n = sbn.notification
        val isSummary = (n.flags and Notification.FLAG_GROUP_SUMMARY) != 0
        if (!isSummary) groupsWithChildren[sbn.groupKey] = true

        if (importance == NotificationManager.IMPORTANCE_MIN) return Verdict.MINIMIZED
        if (isBackgroundWork(n)) return Verdict.BACKGROUND

        if (isSummary) {
            // Resumo criado pelo próprio Android, ou de um grupo cujas
            // notificações individuais já dão sinal por si.
            val auto = (n.flags and FLAG_AUTOGROUP_SUMMARY) != 0
            if (auto || groupsWithChildren.containsKey(sbn.groupKey)) return Verdict.REPEAT
        }

        val current = fingerprint(n)
        // Sem hora não há como distinguir uma repetição de um aviso novo.
        if (current.time > 0L && signalled[sbn.key] == current) return Verdict.REPEAT
        return Verdict.NEW
    }

    /** Regista que esta notificação já deu sinal. */
    fun markSignalled(sbn: StatusBarNotification) {
        signalled[sbn.key] = fingerprint(sbn.notification)
    }

    private fun isBackgroundWork(n: Notification): Boolean =
        n.extras.getInt(Notification.EXTRA_PROGRESS_MAX, 0) > 0 ||
            n.extras.getBoolean(Notification.EXTRA_PROGRESS_INDETERMINATE, false) ||
            n.category == Notification.CATEGORY_SERVICE ||
            n.category == Notification.CATEGORY_TRANSPORT

    @Suppress("DEPRECATION")
    private fun fingerprint(n: Notification) = Fingerprint(
        time = n.`when`,
        number = n.number,
        messages = runCatching {
            n.extras.getParcelableArray(Notification.EXTRA_MESSAGES)?.size
        }.getOrNull() ?: 0
    )

    private companion object {
        const val MAX_ENTRIES = 256

        /** Notification.FLAG_AUTOGROUP_SUMMARY, que não faz parte da API pública. */
        const val FLAG_AUTOGROUP_SUMMARY = 0x400

        fun <K, V> lru() = object : LinkedHashMap<K, V>(32, 0.75f, true) {
            override fun removeEldestEntry(eldest: MutableMap.MutableEntry<K, V>): Boolean =
                size > MAX_ENTRIES
        }
    }
}
