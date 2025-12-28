package ir.amirroid.workflowkt.samples

import ir.amirroid.workflowkt.ActionResult
import ir.amirroid.workflowkt.GithubAction
import ir.amirroid.workflowkt.context.PullRequestContext
import ir.amirroid.workflowkt.environment.GithubEnvironment
import ir.amirroid.workflowkt.models.PullRequest
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import kotlin.random.Random

/**
 * GitHub Action that runs code quality checks on pull requests and pushes.
 *
 * Performs linting, runs tests, and posts a comment with the results.
 */
class CodeQualityCheckAction : GithubAction<PullRequestContext> {

    private val client = OkHttpClient()
    private val json = "application/json; charset=utf-8".toMediaTypeOrNull()

    override fun run(context: PullRequestContext, environment: GithubEnvironment): ActionResult {
        // Only run on opened, synchronize (new commits), or reopened PRs
        if (context.action !in listOf("opened", "synchronize", "reopened")) {
            println("Skipping: Action is '${context.action}'")
            return ActionResult.Success()
        }

        val pr = context.pullRequest
        println("🔍 Running code quality checks for PR #${pr.number}")
        println("Title: ${pr.title}")
        println("Author: @${pr.user.login}")
        println("Branch: ${pr.head.ref} -> ${pr.base.ref}")

        // Simulate running checks
        val checkResults = runQualityChecks(pr)

        // Post results as comment
        val githubToken = environment.get("GITHUB_TOKEN")
        val repository = environment.repository

        if (githubToken != null && repository != null) {
            try {
                postCheckResults(repository, pr.number, checkResults, githubToken)
                println("✅ Posted check results as comment")
            } catch (e: Exception) {
                println("⚠️ Failed to post comment: ${e.message}")
            }
        } else {
            println("⚠️ Test mode - Check results:")
            println(formatCheckResults(checkResults))
        }

        return if (checkResults.allPassed) {
            ActionResult.Success()
        } else {
            ActionResult.Failure("Some quality checks failed")
        }
    }

    private fun runQualityChecks(pr: PullRequest): CheckResults {

        // Simulate running checks
        println("Running lint checks...")
        Thread.sleep(Random.nextLong(500, 1500)) // Simulate processing time
        val lintPassed = Random.nextBoolean()

        println("Running tests...")
        Thread.sleep(Random.nextLong(1000, 2000))
        val testsPassed = Random.nextBoolean()

        println("Checking code coverage...")
        Thread.sleep(Random.nextLong(500, 1000))
        val coverage = Random.nextInt(60, 100) // Random coverage between 60-100%

        return CheckResults(
            lintPassed = lintPassed,
            testsPassed = testsPassed,
            coverage = coverage,
            allPassed = lintPassed && testsPassed && coverage >= 80
        )
    }

    private fun formatCheckResults(results: CheckResults): String {
        return buildString {
            appendLine("## 🔍 Code Quality Report")
            appendLine()
            appendLine("| Check | Status |")
            appendLine("|-------|--------|")
            appendLine("| Lint | ${if (results.lintPassed) "✅ Passed" else "❌ Failed"} |")
            appendLine("| Tests | ${if (results.testsPassed) "✅ Passed" else "❌ Failed"} |")
            appendLine("| Coverage | ${results.coverage}% ${if (results.coverage >= 80) "✅" else "⚠️"} |")
            appendLine()
            if (results.allPassed) {
                appendLine("✅ All checks passed! Ready for review.")
            } else {
                appendLine("⚠️ Some checks failed. Please fix the issues before merging.")
            }
        }
    }

    private fun postCheckResults(
        repository: String,
        prNumber: Int,
        results: CheckResults,
        token: String
    ) {
        val url = "https://api.github.com/repos/$repository/issues/$prNumber/comments"

        val comment = formatCheckResults(results)
        val jsonBody = """{"body":${escapeJson(comment)}}"""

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
                throw Exception("GitHub API error: ${response.code}")
            }
        }
    }

    private fun escapeJson(text: String): String {
        return buildString {
            append('"')
            text.forEach { char ->
                when (char) {
                    '"' -> append("\\\"")
                    '\\' -> append("\\\\")
                    '\n' -> append("\\n")
                    '\r' -> append("\\r")
                    '\t' -> append("\\t")
                    else -> append(char)
                }
            }
            append('"')
        }
    }

    private data class CheckResults(
        val lintPassed: Boolean,
        val testsPassed: Boolean,
        val coverage: Int,
        val allPassed: Boolean
    )
}