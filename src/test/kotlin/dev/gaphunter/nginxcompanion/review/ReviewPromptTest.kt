package dev.gaphunter.nginxcompanion.review

import com.intellij.ide.util.PropertiesComponent
import com.intellij.notification.Notification
import com.intellij.notification.Notifications
import com.intellij.testFramework.fixtures.BasePlatformTestCase

/** The rating prompt: once, at the fifteenth accepted completion, and no file path left in the IDE's settings. */
class ReviewPromptTest : BasePlatformTestCase() {
    private val seenKey = "dev.gaphunter.nginxcompanion.review.seenFindingHashes"
    private val legacyKey = "dev.gaphunter.nginxcompanion.review.seenFindings"
    private val answeredKey = "dev.gaphunter.nginxcompanion.review.answered"
    private val shown = mutableListOf<Notification>()
    private var savedSeen: List<String>? = null
    private var savedLegacy: List<String>? = null
    private var savedAnswered: String? = null

    override fun setUp() {
        super.setUp()
        val p = PropertiesComponent.getInstance()
        savedSeen = p.getList(seenKey)
        savedLegacy = p.getList(legacyKey)
        savedAnswered = p.getValue(answeredKey)
        p.setList(seenKey, null)
        p.setList(legacyKey, null)
        p.unsetValue(answeredKey)
        project.messageBus.connect(testRootDisposable).subscribe(Notifications.TOPIC, object : Notifications {
            override fun notify(notification: Notification) {
                if (notification.groupId == "Nginx Companion") shown += notification
            }
        })
    }

    override fun tearDown() {
        try {
            val p = PropertiesComponent.getInstance()
            p.setList(seenKey, savedSeen)
            p.setList(legacyKey, savedLegacy)
            p.setValue(answeredKey, savedAnswered)
        } finally {
            super.tearDown()
        }
    }

    private fun hits(from: Int, count: Int) =
        (from until from + count).forEach { ReviewPrompt.recordHit(project, "/etc/nginx/nginx.conf:$it:listen") }

    private fun seed(count: Int) =
        PropertiesComponent.getInstance().setList(seenKey, (0 until count).map { "%016x".format(it) })

    private fun stored() = PropertiesComponent.getInstance().getList(seenKey).orEmpty()

    /** 0.1.3 and 0.1.4 stored "path:offset:directive" with setList. The list has to be gone, answered or not. */
    fun `test the old list of file paths is deleted`() {
        for (answered in listOf(false, true)) {
            val p = PropertiesComponent.getInstance()
            p.setList(legacyKey, listOf("/home/someone/sites/shop.conf:120:proxy_pass"))
            p.setValue(answeredKey, answered)
            ReviewPrompt.recordHit(project, "nginx.conf:1:listen")
            assertNull("answered=$answered: the old list of paths is still stored", p.getList(legacyKey))
        }
    }

    fun `test the old key stored as a plain value is deleted`() {
        val p = PropertiesComponent.getInstance()
        p.setValue(legacyKey, "/home/someone/sites/shop.conf:120")
        ReviewPrompt.recordHit(project, "nginx.conf:1:listen")
        assertNull(p.getValue(legacyKey))
        assertNull(p.getList(legacyKey))
    }

    fun `test the cleanup creates nothing when there is no old list`() {
        ReviewPrompt.recordHit(project, "nginx.conf:1:listen")
        assertNull(PropertiesComponent.getInstance().getList(legacyKey))
        assertNull(PropertiesComponent.getInstance().getValue(legacyKey))
    }

    fun `test the stored keys are fingerprints, not paths`() {
        ReviewPrompt.recordHit(project, "/home/someone/sites/shop.conf:120:proxy_pass")
        val key = stored().single()
        assertTrue(key, key.matches(Regex("[0-9a-f]{16}")))
    }

    fun `test the fifteenth distinct completion shows the prompt once`() {
        hits(0, 14)
        assertEquals(0, shown.size)
        hits(14, 1)
        assertEquals(1, shown.size)
        hits(15, 30)
        assertEquals(1, shown.size)
    }

    fun `test the same completion seen again doesn't count`() {
        repeat(30) { ReviewPrompt.recordHit(project, "nginx.conf:1:listen") }
        assertEquals(0, shown.size)
        assertEquals(1, stored().size)
    }

    fun `test an answered install is never asked`() {
        PropertiesComponent.getInstance().setValue(answeredKey, true)
        hits(0, 20)
        assertEquals(0, shown.size)
        assertEquals(0, stored().size)
    }

    /** Below, at and above the 500 tracked keys: the count stops there, it never starts over. */
    fun `test the count stops at the cap and never restarts`() {
        for ((before, after) in listOf(499 to 500, 500 to 500, 520 to 520)) {
            seed(before)
            ReviewPrompt.recordHit(project, "nginx.conf:1:listen")
            assertEquals("stored before: $before", after, stored().size)
        }
        hits(0, 20)
        assertEquals(0, shown.size)
    }
}
