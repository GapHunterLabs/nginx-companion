package dev.gaphunter.nginxcompanion

import com.intellij.openapi.diagnostic.ErrorReportSubmitter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * The plugin registers the IDE's Marketplace error reporter, so the privacy policy and the listing have to say that the
 * IDE can send a report, and can't promise that nothing ever leaves the machine.
 */
class ErrorReportsPrivacyTest {

    private val handler = "com.intellij.diagnostic.JetBrainsMarketplaceErrorReportSubmitter"
    private val realXml = File("src/main/resources/META-INF/plugin.xml").readText()
    private val realPrivacy = File("PRIVACY.md").readText()

    private fun problems(xml: String = realXml, privacy: String = realPrivacy): List<String> {
        val policy = privacy.replace(Regex("""\s+"""), " ")
        val handlers = Regex("""<errorHandler\s+implementation="([^"]*)"""").findAll(xml).map { it.groupValues[1] }.toList()
        val section = Regex("""(?ms)^## Error reports\s*$(.*?)(?=^## |\z)""").find(privacy.replace("\r\n", "\n"))
            ?.groupValues?.get(1).orEmpty().replace(Regex("""\s+"""), " ")
        return buildList {
            if (handlers != listOf(handler)) add("error handlers: $handlers")
            if (section.isBlank()) add("no Error reports section")
            if ("from the IDE's error dialog" !in section) add("the section doesn't name the dialog")
            if ("automatic error reporting" !in section) add("the section doesn't say reports can be automatic")
            if ("stack trace" !in section) add("the section doesn't say what a report carries")
            for (claim in listOf("**Nothing.**", "**None.**", "no crash reports,")) {
                if (claim in policy) add("absolute claim: $claim")
            }
            if ("Nothing you write, open, or edit is ever sent" in policy) add("absolute claim: nothing is ever sent")
            val listing = xml.substringAfter("<description>", "").substringBefore("</description>")
            if ("Error reports" !in listing) add("the listing doesn't mention error reports")
        }
    }

    private fun assertCaught(expected: String, found: List<String>) =
        assertTrue("expected a problem with \"$expected\", got $found", found.any { expected in it })

    @Test
    fun `the real descriptor and privacy policy agree`() {
        assertEquals(emptyList<String>(), problems())
    }

    @Test
    fun `the registered reporter is a platform error report submitter`() {
        assertTrue(ErrorReportSubmitter::class.java.isAssignableFrom(Class.forName(handler)))
    }

    @Test
    fun `a missing, repeated or different reporter is caught`() {
        val line = """<errorHandler implementation="$handler"/>"""
        assertTrue(line in realXml)
        assertCaught("error handlers: []", problems(xml = realXml.replace(line, "")))
        assertCaught("error handlers: [$handler, $handler]", problems(xml = realXml.replace(line, line + line)))
        assertCaught("error handlers: [other.Reporter]", problems(xml = realXml.replace(line, """<errorHandler implementation="other.Reporter"/>""")))
    }

    @Test
    fun `a policy without the section is caught`() {
        assertCaught("no Error reports section", problems(privacy = realPrivacy.replace("## Error reports", "## Something else")))
        assertCaught("no Error reports section", problems(privacy = ""))
    }

    @Test
    fun `a policy that hides how or what is sent is caught`() {
        assertCaught("automatic", problems(privacy = realPrivacy.replace("automatic error reporting", "reporting")))
        assertCaught("dialog", problems(privacy = realPrivacy.replace("error dialog", "menu")))
        assertCaught("carries", problems(privacy = realPrivacy.replace("stack trace", "details")))
    }

    @Test
    fun `an absolute promise is caught`() {
        assertCaught("absolute claim", problems(privacy = "$realPrivacy\n**Nothing.** The plugin sends nothing.\n"))
        assertCaught("absolute claim", problems(privacy = "$realPrivacy\n**None.**\n"))
        assertCaught("absolute claim", problems(privacy = "$realPrivacy\nNothing you write, open, or\nedit is ever sent anywhere.\n"))
    }

    @Test
    fun `a listing that leaves error reports out is caught`() {
        assertCaught("listing", problems(xml = realXml.replace("Error reports", "Reports")))
    }
}
