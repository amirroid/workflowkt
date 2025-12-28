package ir.amirroid.workflowkt.samples

import ir.amirroid.workflowkt.ActionResult
import ir.amirroid.workflowkt.GithubAction
import ir.amirroid.workflowkt.context.PushContext
import ir.amirroid.workflowkt.environment.GithubEnvironment
import java.time.Instant

/**
 * GitHub Action that validates commit messages on push events.
 *
 * Ensures commits follow conventional commit format.
 */
class ValidateCommitsAction : GithubAction<PushContext> {

    private val conventionalCommitPattern =
        Regex("^(feat|fix|docs|style|refactor|test|chore)(\\(.+\\))?: .+")

    override fun run(context: PushContext, environment: GithubEnvironment): ActionResult {
        println("📝 Validating commits for push to ${context.ref}")
        println("Pushed by: @${context.sender.login}")
        println("Repository: ${context.repository.fullName}")

        val commits = context.commits
        println("Checking ${commits.size} commit(s)...")

        val invalidCommits = mutableListOf<InvalidCommit>()

        commits.forEach { commit ->
            val message = commit.message
            val firstLine = message.lines().first()

            if (!conventionalCommitPattern.matches(firstLine)) {
                invalidCommits.add(
                    InvalidCommit(
                        sha = commit.id.take(7),
                        message = firstLine,
                        author = commit.author.name
                    )
                )
            }
        }

        if (invalidCommits.isEmpty()) {
            println("✅ All commits follow conventional commit format")
            return ActionResult.Success(
                mapOf(
                    "MESSAGE" to "All commits follow conventional commit format",
                    "TIME" to Instant.now().toString()
                )
            )
        }

        println("❌ Found ${invalidCommits.size} invalid commit(s):")
        invalidCommits.forEach { commit ->
            println("  - ${commit.sha}: ${commit.message}")
        }

        println()
        println("ℹ️ Conventional commit format:")
        println("  type(scope?): description")
        println("  ")
        println("  Types: feat, fix, docs, style, refactor, test, chore")
        println("  Example: feat(api): add user authentication")

        return ActionResult.Failure("Invalid commit messages found")
    }

    private data class InvalidCommit(
        val sha: String,
        val message: String,
        val author: String
    )
}
