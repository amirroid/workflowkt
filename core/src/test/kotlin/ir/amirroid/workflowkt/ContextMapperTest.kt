package ir.amirroid.workflowkt

import ir.amirroid.workflowkt.core.CompositeActionContextFactory
import ir.amirroid.workflowkt.utils.EventNames
import org.junit.jupiter.api.Test

class ContextMapperTest {
    val actionContextFactory = CompositeActionContextFactory()

    @Test
    fun testIssueContextMapper() {
        actionContextFactory.fromValues(
            eventName = EventNames.ISSUES,
            events = readFile("sample_issue_action.json")
        )
    }

    private fun readFile(fileName: String) = javaClass.classLoader?.getResource(fileName)?.readText()!!
}