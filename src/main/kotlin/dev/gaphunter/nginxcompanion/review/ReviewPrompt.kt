package dev.gaphunter.nginxcompanion.review

import com.intellij.ide.BrowserUtil
import com.intellij.ide.util.PropertiesComponent
import com.intellij.notification.NotificationAction
import com.intellij.notification.NotificationGroupManager
import com.intellij.notification.NotificationType
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.project.Project
import com.intellij.openapi.util.IconLoader
import java.security.MessageDigest

/**
 * Asks the user to rate the plugin on Marketplace, once, after a real
 * number of *distinct* nginx directive completions have actually been
 * accepted (an [com.intellij.codeInsight.completion.InsertHandler]
 * firing, not just a suggestion being shown in the popup) -- never on
 * install, never on a timer. This plugin has no finding/action
 * mechanism to key off (pure completion + highlighting), so accepted
 * completions are the only real signal of value delivered; the
 * threshold is higher than the mechanical detector pattern (15 vs. 10)
 * since accepting one suggestion among many is a weaker signal than a
 * real problem being found. [recordHit] takes a small stable key per
 * accepted completion (e.g. `"$filePath:$offset:$directiveName"`) and
 * only counts it the first time that exact key is ever seen.
 *
 * Same "earn the ask" principle as other well-regarded plugins; never
 * re-asks once the user has either rated or dismissed it.
 *
 * Persisted via [PropertiesComponent] at the application level (not
 * per-project) -- how many distinct completions this plugin has helped
 * accept isn't tied to any one project, and neither is whether the
 * user already answered.
 */
object ReviewPrompt {

    /** How many distinct accepted completions before the prompt shows once. */
    private const val HITS_BEFORE_PROMPT = 15

    /** Caps how many dedupe keys are retained -- well past HITS_BEFORE_PROMPT, just a sane upper bound. */
    private const val MAX_TRACKED_KEYS = 500

    // Fingerprints of findings already counted (see fingerprint), never file paths. Versions before
    // this change kept the raw keys under the legacy name; recordHit removes that list.
    private const val KEY_SEEN_FINDINGS = "dev.gaphunter.nginxcompanion.review.seenFindingHashes"
    private const val KEY_LEGACY_SEEN_FINDINGS = "dev.gaphunter.nginxcompanion.review.seenFindings"
    private const val KEY_ANSWERED = "dev.gaphunter.nginxcompanion.review.answered"

    private const val NOTIFICATION_GROUP_ID = "Nginx Companion"

    // Marketplace listing (real ID resolved after first publish).
    private const val MARKETPLACE_URL = "https://plugins.jetbrains.com/plugin/33097-nginx-companion/reviews"

    /**
     * Call this from the real detection code path once per distinct
     * real finding (e.g. once per problem/line-marker actually
     * produced), passing a key that's stable for that same finding
     * across re-highlighting the same unchanged file (a file path +
     * line number is enough -- doesn't need to be globally unique or
     * survive the finding moving to a different line). Safe to call on
     * any thread.
     */
    fun recordHit(project: Project?, dedupeKey: String) {
        if (ApplicationManager.getApplication() == null) return
        val properties = PropertiesComponent.getInstance()
        removeLegacyList(properties) // also for users who already answered
        if (properties.getBoolean(KEY_ANSWERED)) return

        val stored = properties.getList(KEY_SEEN_FINDINGS).orEmpty()
        // Past the cap the milestone is long gone: stop tracking instead of clearing the list, which would
        // start the count again and show the prompt a second time.
        if (stored.size >= MAX_TRACKED_KEYS) return

        val seen = stored.toMutableSet()
        if (!seen.add(fingerprint(dedupeKey))) return // already counted this exact completion
        properties.setList(KEY_SEEN_FINDINGS, seen)

        if (seen.size == HITS_BEFORE_PROMPT) {
            showPrompt(project)
        }
    }

    /**
     * Up to 0.1.4 the raw keys (file path, offset, directive) were stored with setList under the legacy name.
     * `unsetValue` doesn't remove a list, so it's cleared with `setList(key, null)`; `unsetValue` stays for a
     * plain value under the same name.
     */
    private fun removeLegacyList(properties: PropertiesComponent) {
        if (properties.getList(KEY_LEGACY_SEEN_FINDINGS) != null) properties.setList(KEY_LEGACY_SEEN_FINDINGS, null)
        if (properties.getValue(KEY_LEGACY_SEEN_FINDINGS) != null) properties.unsetValue(KEY_LEGACY_SEEN_FINDINGS)
    }

    /**
     * One-way, fixed-length fingerprint of a dedupe key: enough to recognize the same finding again, never
     * reversible to the file path or line it was built from.
     */
    private fun fingerprint(dedupeKey: String): String =
        MessageDigest.getInstance("SHA-256").digest(dedupeKey.toByteArray(Charsets.UTF_8))
            .take(8).joinToString("") { "%02x".format(it) }

    private fun showPrompt(project: Project?) {
        val properties = PropertiesComponent.getInstance()

        val notification = NotificationGroupManager.getInstance()
            .getNotificationGroup(NOTIFICATION_GROUP_ID)
            .createNotification(
                "Nginx Companion",
                "If this plugin has been useful, a rating on the Marketplace helps other developers find it.",
                NotificationType.INFORMATION,
            )
        notification.setIcon(IconLoader.getIcon("/META-INF/pluginIcon.svg", ReviewPrompt::class.java))

        notification.addAction(NotificationAction.createSimpleExpiring("Rate on Marketplace") {
            properties.setValue(KEY_ANSWERED, true)
            BrowserUtil.browse(MARKETPLACE_URL)
        })
        notification.addAction(NotificationAction.createSimpleExpiring("Don't ask again") {
            properties.setValue(KEY_ANSWERED, true)
        })

        notification.notify(project)
    }
}
