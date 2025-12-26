package ir.amirroid.workflowkt

import ir.amirroid.workflowkt.context.ActionContext
import ir.amirroid.workflowkt.context.CreateContext
import ir.amirroid.workflowkt.context.IssueContext
import ir.amirroid.workflowkt.context.PullRequestContext
import ir.amirroid.workflowkt.context.PushContext
import ir.amirroid.workflowkt.context.ReleaseContext
import ir.amirroid.workflowkt.context.ScheduleContext
import ir.amirroid.workflowkt.context.WorkflowDispatchContext
import ir.amirroid.workflowkt.core.CompositeActionContextFactory
import ir.amirroid.workflowkt.models.PusherType
import ir.amirroid.workflowkt.models.RefType
import ir.amirroid.workflowkt.models.common.AccountType
import ir.amirroid.workflowkt.utils.GithubEventNames
import org.junit.jupiter.api.Test
import java.time.Instant
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class ContextMapperTest {
    val actionContextFactory = CompositeActionContextFactory()

    @Test
    fun testIssueContextMapper() {
        val context = actionContextFactory.fromValues(
            eventName = GithubEventNames.ISSUES,
            events = readFile("sample_issue_action.json")
        )
        assertIs<IssueContext>(context)
        assertEquals(context.issue.labels.first().color, "d73a4a")
        assertContains(context.changes, "title")
        assertCommonRepository(context)
    }

    @Test
    fun testScheduleContextMapper() {
        val context = actionContextFactory.fromValues(
            eventName = GithubEventNames.SCHEDULE,
            events = readFile("sample_schedule_action.json")
        )
        assertIs<ScheduleContext>(context)
        assertEquals(context.workflow, ".github/workflows/read-payload.yml")
        assertEquals(context.schedule, "0 0 * * *")
        assertCommonRepository(context)
    }


    @Test
    fun testPullRequestContextMapper() {
        val context = actionContextFactory.fromValues(
            eventName = GithubEventNames.PULL_REQUEST,
            events = readFile("sample_pull_request_action.json")
        )
        assertIs<PullRequestContext>(context)
        assertEquals(context.sender.login, "amirroid")
        assertEquals(context.before, "5b0c782bebe7562137fd7230463bd40d62a44df8")
        assertEquals(context.action, "synchronize")
        assertCommonRepository(context)
    }


    @Test
    fun testWorkflowDispatchContextMapper() {
        val context = actionContextFactory.fromValues(
            eventName = GithubEventNames.WORKFLOW_DISPATCH,
            events = readFile("sample_workflow_dispatch_action.json")
        )
        assertIs<WorkflowDispatchContext>(context)
        assertEquals(context.sender.login, "amirroid")
        assertNotNull(context.inputs)
        assertContains(context.inputs, "debug")
        assertEquals(context.ref, "refs/heads/main")
        assertCommonRepository(context)
    }

    @Test
    fun testWorkflowDispatchContextMapperWithNullInputs() {
        val context = actionContextFactory.fromValues(
            eventName = GithubEventNames.WORKFLOW_DISPATCH,
            events = readFile("sample2_workflow_dispatch_action.json")
        )
        assertIs<WorkflowDispatchContext>(context)
        assertNull(context.inputs)
        assertCommonRepository(context)
    }

    @Test
    fun testPushContextMapper() {
        val context = actionContextFactory.fromValues(
            eventName = GithubEventNames.PUSH,
            events = readFile("sample_push_action.json")
        )
        assertIs<PushContext>(context)
        assertEquals(context.before, "4a71370caed771fe88c3c86c8eb93d10645a3a8d")
        assertEquals(context.after, "a4fc963f44cf5101ca28ecc2fc7b039eb75f394a")
        assertEquals(
            context.headCommit?.author?.email,
            "129018081+amirroid@users.noreply.github.com"
        )
        assertCommonRepository(context)
    }

    @Test
    fun testReleaseContextMapper() {
        val context = actionContextFactory.fromValues(
            eventName = GithubEventNames.RELEASE,
            events = readFile("sample_release_action.json")
        )
        assertIs<ReleaseContext>(context)
        assertEquals(context.release.assets.size, 1)
        assertEquals(context.release.assets[0].uploader.login, "amirroid")
        assertEquals(context.release.author.type, AccountType.User)
        assertCommonRepository(context)
    }


    @Test
    fun testPreReleaseContextMapper() {
        val context = actionContextFactory.fromValues(
            eventName = GithubEventNames.RELEASE,
            events = readFile("sample_pre_release_action.json")
        )
        assertIs<ReleaseContext>(context)
        assertEquals(context.release.assets.size, 2)
        assertEquals(context.release.assets[0].uploader.login, "amirroid")
        assertEquals(context.release.author.type, AccountType.User)
        assertCommonRepository(context)
    }

    @Test
    fun testCreateTagContextMapper() {
        val context = actionContextFactory.fromValues(
            eventName = GithubEventNames.CREATE,
            events = readFile("sample_create_tag_action.json")
        )
        assertIs<CreateContext>(context)
        assertEquals(context.pusherType, PusherType.USER)
        assertEquals(context.refType, RefType.TAG)
        assertEquals(context.ref, "tagtest")
        assertEquals(context.masterBranch, "main")
        assertCommonRepository(context)
    }

    @Test
    fun testCreateBranchContextMapper() {
        val context = actionContextFactory.fromValues(
            eventName = GithubEventNames.CREATE,
            events = readFile("sample_create_branch_action.json")
        )
        assertIs<CreateContext>(context)
        assertEquals(context.pusherType, PusherType.USER)
        assertEquals(context.refType, RefType.BRANCH)
        assertEquals(context.ref, "create-test-branch")
        assertEquals(context.masterBranch, "main")
        assertCommonRepository(context)
    }

    private fun assertCommonRepository(context: ActionContext) {
        assertEquals("ActionPayloudTest", context.repository.name)
        assertEquals(
            Instant.parse("2025-12-23T21:38:14Z"),
            context.repository.createdAt
        )
    }

    private fun readFile(fileName: String) =
        javaClass.classLoader?.getResource(fileName)?.readText()!!
}