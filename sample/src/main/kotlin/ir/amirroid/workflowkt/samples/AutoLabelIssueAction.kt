package ir.amirroid.workflowkt.samples

import ir.amirroid.workflowkt.ActionResult
import ir.amirroid.workflowkt.GithubAction
import ir.amirroid.workflowkt.context.IssueContext
import ir.amirroid.workflowkt.environment.GithubEnvironment
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody

/**
 * GitHub Action that automatically labels issues based on their content.
 *
 * This action analyzes the issue title and body to automatically apply relevant labels
 * such as "bug", "feature", "documentation", or "question".
 */
class AutoLabelIssueAction : GithubAction<IssueContext> {

    private val client = OkHttpClient()
    private val json = "application/json; charset=utf-8".toMediaTypeOrNull()

    override fun run(context: IssueContext, environment: GithubEnvironment): ActionResult {
        if (context.action !in listOf("opened", "edited")) {
            println("Skipping: Action is '${context.action}', expected 'opened' or 'edited'")
            return ActionResult.Success()
        }

        val issue = context.issue
        val title = issue.title.lowercase()
        val body = issue.body?.lowercase() ?: ""
        val combinedText = "$title $body"

        val labelsToAdd = mutableSetOf<String>()

        when {
            combinedText.contains("bug") || combinedText.contains("error") || combinedText.contains(
                "broken"
            ) -> {
                labelsToAdd.add("bug")
            }

            combinedText.contains("feature") || combinedText.contains("enhancement") || combinedText.contains(
                "add"
            ) -> {
                labelsToAdd.add("enhancement")
            }

            combinedText.contains("documentation") || combinedText.contains("docs") || combinedText.contains(
                "readme"
            ) -> {
                labelsToAdd.add("documentation")
            }

            combinedText.contains("question") || combinedText.contains("how to") || combinedText.contains(
                "help"
            ) -> {
                labelsToAdd.add("question")
            }
        }

        if (combinedText.contains("urgent") || combinedText.contains("critical") || combinedText.contains(
                "asap"
            )
        ) {
            labelsToAdd.add("priority: high")
        }

        if (labelsToAdd.isEmpty()) {
            println("No relevant labels found for issue #${issue.number}")
            return ActionResult.Success()
        }

        println("Issue #${issue.number} by @${context.sender.login}")
        println("Title: ${issue.title}")
        println("Detected labels: ${labelsToAdd.joinToString(", ")}")

        val githubToken = environment.require("GITHUB_TOKEN")
        val repository = environment.require("GITHUB_REPOSITORY")

        return try {
            addLabelsToIssue(repository, issue.number, labelsToAdd.toList(), githubToken)
            println("✅ Successfully added labels to issue #${issue.number}")
            ActionResult.Success()
        } catch (e: Exception) {
            println("❌ Failed to add labels: ${e.message}")
            ActionResult.Failure(e.message ?: "Unknown error")
        }
    }

    private fun addLabelsToIssue(
        repository: String,
        issueNumber: Int,
        labels: List<String>,
        token: String
    ) {
        val url = "https://api.github.com/repos/$repository/issues/$issueNumber/labels"

        val jsonBody = buildString {
            append("{\"labels\":[")
            append(labels.joinToString(",") { "\"$it\"" })
            append("]}")
        }

        val requestBody = jsonBody.toRequestBody(json)

        val request = Request.Builder()
            .url(url)
            .addHeader("Authorization", "Bearer $token")
            .addHeader("Accept", "application/vnd.github+json")
            .addHeader("X-GitHub-Api-Version", "2022-11-28")
            .post(requestBody)
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw Exception(
                    "GitHub API error: ${response.code} - ${
                        response.body.string()
                    }"
                )
            }

            println("API Response: ${response.code}")
        }
    }
}