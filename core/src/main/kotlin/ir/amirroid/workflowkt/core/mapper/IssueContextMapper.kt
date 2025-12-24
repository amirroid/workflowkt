package ir.amirroid.workflowkt.core.mapper

import ir.amirroid.workflowkt.context.IssueContext
import ir.amirroid.workflowkt.models.Changes
import ir.amirroid.workflowkt.models.Issue
import ir.amirroid.workflowkt.models.Repository
import ir.amirroid.workflowkt.utils.EventNames
import ir.amirroid.workflowkt.utils.JsonKeys
import ir.amirroid.workflowkt.utils.extensions.getOrThrow
import ir.amirroid.workflowkt.utils.parsers.parseJsonElement
import ir.amirroid.workflowkt.utils.parsers.parseJsonElementNullable
import kotlinx.serialization.json.JsonObject

class IssueContextMapper : ActionContextMapper<IssueContext> {
    override val eventName: String = EventNames.ISSUES

    override fun map(values: JsonObject): IssueContext {
        val issue = parseJsonElement<Issue>(values.getOrThrow(JsonKeys.ISSUE))
        val changes = parseJsonElementNullable<Changes>(values[JsonKeys.CHANGES]) ?: emptyMap()
        val repository = parseJsonElement<Repository>(values.getOrThrow(JsonKeys.REPOSITORY))

        return IssueContext(
            repository = repository,
            changes = changes,
            issue = issue
        )
    }
}