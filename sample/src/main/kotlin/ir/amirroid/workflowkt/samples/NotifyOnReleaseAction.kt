package ir.amirroid.workflowkt.samples

import ir.amirroid.workflowkt.ActionResult
import ir.amirroid.workflowkt.GithubAction
import ir.amirroid.workflowkt.context.ReleaseContext
import ir.amirroid.workflowkt.environment.GithubEnvironment
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

/**
 * Sends an HTML email notification when a release is published.
 */
class NotifyOnReleaseAction : GithubAction<ReleaseContext> {

    private val client = OkHttpClient()
    private val json = "application/json; charset=utf-8".toMediaTypeOrNull()

    override fun run(context: ReleaseContext, environment: GithubEnvironment): ActionResult {
        val subject = "New release published: ${context.release.tagName}"
        val html = buildEmailHtml(context)

        val apiUrl = environment["EMAIL_API_URL"]
            ?: return ActionResult.Failure("EMAIL_API_URL is not set")

        val apiKey = environment["EMAIL_API_KEY"]
            ?: return ActionResult.Failure("EMAIL_API_KEY is not set")

        val notifyEmail = environment["NOTIFY_EMAIL"]
            ?: return ActionResult.Failure("NOTIFY_EMAIL is not set")

        sendEmail(
            apiUrl = apiUrl,
            apiKey = apiKey,
            to = notifyEmail,
            subject = subject,
            html = html
        )

        return ActionResult.Success()
    }

    private fun sendEmail(
        apiUrl: String,
        apiKey: String,
        to: String,
        subject: String,
        html: String
    ) {
        val content = """
            {
              "from": "Amirroid <onboarding@resend.dev>",
              "to": ["$to"],
              "subject": "$subject",
              "html": ${html.trimIndent().quote()}
            }
        """.trimIndent()

        val body = content.toRequestBody(json)

        val request = Request.Builder()
            .url(apiUrl)
            .post(body)
            .addHeader("Authorization", "Bearer $apiKey")
            .addHeader("Content-Type", "application/json")
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IllegalStateException("Email send failed: ${response.code}")
            }
        }
    }

    private fun buildEmailHtml(context: ReleaseContext): String {
        val release = context.release

        return """
            <html>
              <body style="font-family: Arial, sans-serif; background:#f6f6f6; padding:24px;">
                <div style="max-width:600px; margin:auto; background:#ffffff; border-radius:8px; padding:24px;">
                  <h2 style="margin-top:0; color:#222;">
                    New release published
                  </h2>

                  <table style="width:100%; border-collapse:collapse;">
                    <tr>
                      <td style="padding:8px; color:#666;">Repository</td>
                      <td style="padding:8px;">${context.repository.fullName}</td>
                    </tr>
                    <tr>
                      <td style="padding:8px; color:#666;">Tag</td>
                      <td style="padding:8px;">${release.tagName}</td>
                    </tr>
                    <tr>
                      <td style="padding:8px; color:#666;">Name</td>
                      <td style="padding:8px;">${release.name ?: "-"}</td>
                    </tr>
                    <tr>
                      <td style="padding:8px; color:#666;">Target branch</td>
                      <td style="padding:8px;">${release.targetCommitish}</td>
                    </tr>
                    <tr>
                      <td style="padding:8px; color:#666;">Prerelease</td>
                      <td style="padding:8px;">${release.prerelease}</td>
                    </tr>
                  </table>

                  <div style="margin-top:16px;">
                    <h3 style="margin-bottom:8px;">Release notes</h3>
                    <div style="white-space:pre-wrap; color:#333;">
                      ${release.body.takeIf { it.isNotEmpty() } ?: "No release notes provided."}
                    </div>
                  </div>
                </div>
              </body>
            </html>
        """.trimIndent()
    }

    private fun String.quote(): String =
        "\"" + replace("\"", "\\\"").replace("\n", "\\n") + "\""
}
