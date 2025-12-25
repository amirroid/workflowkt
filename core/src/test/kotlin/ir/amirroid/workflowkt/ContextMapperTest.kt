package ir.amirroid.workflowkt

import ir.amirroid.workflowkt.context.IssueContext
import ir.amirroid.workflowkt.context.PullRequestContext
import ir.amirroid.workflowkt.context.ScheduleContext
import ir.amirroid.workflowkt.core.CompositeActionContextFactory
import ir.amirroid.workflowkt.utils.EventNames
import org.junit.jupiter.api.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertIs

class ContextMapperTest {
    val actionContextFactory = CompositeActionContextFactory()

    @Test
    fun testIssueContextMapper() {
        val context = actionContextFactory.fromValues(
            eventName = EventNames.ISSUES,
            events = readFile("sample_issue_action.json")
        )
        assertIs<IssueContext>(context)
        assertEquals(context.repository.name, "ActionPayloudTest")
        assertEquals(context.issue.labels.first().color, "d73a4a")
        assertContains(context.changes, "title")
    }

    @Test
    fun testScheduleContextMapper() {
        val context = actionContextFactory.fromValues(
            eventName = EventNames.SCHEDULE,
            events = readFile("sample_schedule_action.json")
        )
        assertIs<ScheduleContext>(context)
        assertEquals(context.repository.name, "ActionPayloudTest")
        assertEquals(context.workflow, ".github/workflows/read-payload.yml")
        assertEquals(context.schedule, "0 0 * * *")
    }


    @Test
    fun testPullRequestContextMapper() {
        val context = actionContextFactory.fromValues(
            eventName = EventNames.PULL_REQUEST,
            events = readFile("sample_pull_request_action.json")
        )
        assertIs<PullRequestContext>(context)
        assertEquals(context.sender.login, "amirroid")
        assertEquals(context.before, "5b0c782bebe7562137fd7230463bd40d62a44df8")
        assertEquals(context.action, "synchronize")
    }

    private fun readFile(fileName: String) =
        javaClass.classLoader?.getResource(fileName)?.readText()!!
}