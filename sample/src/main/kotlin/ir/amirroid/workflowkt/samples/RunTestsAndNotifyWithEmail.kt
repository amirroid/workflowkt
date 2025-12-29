package ir.amirroid.workflowkt.samples

import ir.amirroid.workflowkt.ActionResult
import ir.amirroid.workflowkt.GithubAction
import ir.amirroid.workflowkt.context.WorkflowDispatchContext
import ir.amirroid.workflowkt.environment.GithubEnvironment
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

/**
 * Runs tests and sends an email notification with detailed results.
 */
class RunTestsAndNotifyWithEmail : GithubAction<WorkflowDispatchContext> {

    private val client = OkHttpClient()
    private val json = "application/json; charset=utf-8".toMediaTypeOrNull()

    override fun run(
        context: WorkflowDispatchContext,
        environment: GithubEnvironment
    ): ActionResult {
        val testResult = runTests(environment)

        val subject = if (testResult.success) {
            "✅ Tests Passed - ${context.repository.fullName}"
        } else {
            "❌ Tests Failed - ${context.repository.fullName}"
        }

        val html = buildEmailHtml(context, environment, testResult)

        val apiUrl = environment.get("EMAIL_API_URL")
            ?: return ActionResult.Failure("EMAIL_API_URL is not set")

        val apiKey = environment.get("EMAIL_API_KEY")
            ?: return ActionResult.Failure("EMAIL_API_KEY is not set")

        val notifyEmail = environment.get("NOTIFY_EMAIL")
            ?: return ActionResult.Failure("NOTIFY_EMAIL is not set")

        try {
            sendEmail(
                apiUrl = apiUrl,
                apiKey = apiKey,
                to = notifyEmail,
                subject = subject,
                html = html
            )
        } catch (e: Exception) {
            return ActionResult.Failure("Failed to send email: ${e.message}")
        }

        return if (testResult.success) {
            ActionResult.Success()
        } else {
            ActionResult.Failure("Tests failed. Notification sent.")
        }
    }

    private fun runTests(environment: GithubEnvironment): TestResult {
        return try {
            val process = ProcessBuilder()
                .command("./gradlew", "test", "--no-daemon", "--stacktrace")
                .redirectErrorStream(true)
                .start()

            val exitCode = process.waitFor()
            val success = exitCode == 0

            val testSuites = parseAllTestResults(environment)

            val totalTests = testSuites.sumOf { it.tests }
            val totalPassed = testSuites.sumOf { it.passed }
            val totalFailed = testSuites.sumOf { it.failed }
            val totalSkipped = testSuites.sumOf { it.skipped }

            TestResult(
                success = success,
                exitCode = exitCode,
                testSuites = testSuites,
                total = totalTests,
                passed = totalPassed,
                failed = totalFailed,
                skipped = totalSkipped,
                summary = if (success) "All tests passed" else "Some tests failed"
            )
        } catch (e: Exception) {
            TestResult(
                success = false,
                exitCode = -1,
                testSuites = emptyList(),
                total = 0,
                passed = 0,
                failed = 0,
                skipped = 0,
                summary = "Failed to run tests: ${e.message}"
            )
        }
    }

    private fun parseAllTestResults(environment: GithubEnvironment): List<TestSuite> {
        val testSuites = mutableListOf<TestSuite>()
        val projectDir = File(environment.workspace ?: System.getProperty("user.dir"))

        projectDir.walkTopDown()
            .filter { it.isDirectory && it.name == "test" && it.parent.endsWith("test-results") }
            .forEach { testDir ->
                testDir.listFiles { file -> file.extension == "xml" }?.forEach { xmlFile ->
                    parseTestSuiteXml(xmlFile)?.let { testSuites.add(it) }
                }
            }

        return testSuites
    }

    private fun parseTestSuiteXml(xmlFile: File): TestSuite? {
        return try {
            val factory = DocumentBuilderFactory.newInstance()
            val builder = factory.newDocumentBuilder()
            val doc = builder.parse(xmlFile)
            doc.documentElement.normalize()

            val root = doc.documentElement
            val name = root.getAttribute("name")
            val tests = root.getAttribute("tests").toIntOrNull() ?: 0
            val skipped = root.getAttribute("skipped").toIntOrNull() ?: 0
            val failures = root.getAttribute("failures").toIntOrNull() ?: 0
            val errors = root.getAttribute("errors").toIntOrNull() ?: 0
            val time = root.getAttribute("time").toDoubleOrNull() ?: 0.0

            val failed = failures + errors
            val passed = tests - failed - skipped

            val testCases = mutableListOf<TestCase>()
            val testCaseNodes = root.getElementsByTagName("testcase")

            for (i in 0 until testCaseNodes.length) {
                val testCaseNode = testCaseNodes.item(i)
                val attrs = testCaseNode.attributes

                val testName = attrs.getNamedItem("name")?.nodeValue ?: "Unknown"
                val className = attrs.getNamedItem("classname")?.nodeValue ?: ""
                val testTime = attrs.getNamedItem("time")?.nodeValue?.toDoubleOrNull() ?: 0.0

                // Check if test has failure or error
                val childNodes = testCaseNode.childNodes
                var hasFailure = false
                var failureMessage = ""

                for (j in 0 until childNodes.length) {
                    val child = childNodes.item(j)
                    if (child.nodeName == "failure" || child.nodeName == "error") {
                        hasFailure = true
                        failureMessage = child.attributes.getNamedItem("message")?.nodeValue
                            ?: child.textContent ?: "Test failed"
                        break
                    }
                }

                testCases.add(
                    TestCase(
                        name = testName,
                        className = className,
                        time = testTime,
                        status = if (hasFailure) TestStatus.FAILED else TestStatus.PASSED,
                        failureMessage = failureMessage.ifEmpty { null }
                    )
                )
            }

            TestSuite(
                name = name,
                tests = tests,
                passed = passed,
                failed = failed,
                skipped = skipped,
                time = time,
                testCases = testCases
            )
        } catch (e: Exception) {
            println("Failed to parse XML file ${xmlFile.name}: ${e.message}")
            null
        }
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
              "from": "Amirroid CI/CD <onboarding@resend.dev>",
              "to": ["$to"],
              "subject": "$subject",
              "html": ${html.quote()}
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

    private fun buildEmailHtml(
        context: WorkflowDispatchContext,
        environment: GithubEnvironment,
        result: TestResult
    ): String {
        val statusColor = if (result.success) "#4caf50" else "#f44336"
        val statusIcon = if (result.success) "✅" else "❌"
        val statusText = if (result.success) "PASSED" else "FAILED"

        val testSuitesHtml = result.testSuites.joinToString("") { suite ->
            buildTestSuiteHtml(suite)
        }

        return """
            <html>
              <head>
                <style>
                  body { font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Arial, sans-serif; background:#f6f6f6; padding:24px; margin:0; }
                  .container { max-width:800px; margin:auto; background:#ffffff; border-radius:8px; box-shadow: 0 2px 8px rgba(0,0,0,0.1); overflow:hidden; }
                  .header { text-align:center; padding:24px; background:${statusColor}; color:#fff; }
                  .header h1 { margin:0; font-size:28px; }
                  .content { padding:24px; }
                  .summary { background:#f9f9f9; padding:20px; border-radius:8px; margin-bottom:24px; }
                  .summary-grid { display:grid; grid-template-columns:repeat(4, 1fr); gap:16px; text-align:center; }
                  .summary-item { padding:12px; }
                  .summary-value { font-size:32px; font-weight:bold; margin:4px 0; }
                  .summary-label { color:#666; font-size:12px; text-transform:uppercase; }
                  .passed { color:#4caf50; }
                  .failed { color:#f44336; }
                  .skipped { color:#ff9800; }
                  .test-suite { margin-bottom:24px; border:1px solid #e0e0e0; border-radius:8px; overflow:hidden; }
                  .suite-header { background:#fafafa; padding:16px; border-bottom:1px solid #e0e0e0; }
                  .suite-name { font-size:16px; font-weight:600; color:#333; margin:0 0 8px 0; }
                  .suite-stats { color:#666; font-size:14px; }
                  .test-case { padding:12px 16px; border-bottom:1px solid #f0f0f0; display:flex; align-items:center; justify-content:space-between; }
                  .test-case:last-child { border-bottom:none; }
                  .test-case:hover { background:#f9f9f9; }
                  .test-name { flex:1; color:#333; }
                  .test-time { color:#999; font-size:12px; margin-left:16px; }
                  .test-status { width:60px; text-align:right; font-weight:600; }
                  .repo-info { margin-top:24px; padding-top:24px; border-top:1px solid #e0e0e0; }
                  .repo-table { width:100%; border-collapse:collapse; }
                  .repo-table td { padding:8px; }
                  .repo-table td:first-child { color:#666; width:120px; }
                  .footer { margin-top:24px; padding-top:24px; border-top:1px solid #eee; text-align:center; color:#999; font-size:12px; }
                </style>
              </head>
              <body>
                <div class="container">
                  <div class="header">
                    <h1>${statusIcon} Tests ${statusText}</h1>
                  </div>
                  
                  <div class="content">
                    <div class="summary">
                      <div class="summary-grid">
                        <div class="summary-item">
                          <div class="summary-value">${result.total}</div>
                          <div class="summary-label">Total</div>
                        </div>
                        <div class="summary-item">
                          <div class="summary-value passed">${result.passed}</div>
                          <div class="summary-label">Passed</div>
                        </div>
                        <div class="summary-item">
                          <div class="summary-value failed">${result.failed}</div>
                          <div class="summary-label">Failed</div>
                        </div>
                        <div class="summary-item">
                          <div class="summary-value skipped">${result.skipped}</div>
                          <div class="summary-label">Skipped</div>
                        </div>
                      </div>
                    </div>
                    
                    $testSuitesHtml
                    
                    <div class="repo-info">
                      <h3 style="margin-top:0; color:#222;">Repository Information</h3>
                      <table class="repo-table">
                        <tr>
                          <td>Repository</td>
                          <td><strong>${context.repository.fullName}</strong></td>
                        </tr>
                        <tr>
                          <td>Ref</td>
                          <td>${context.ref}</td>
                        </tr>
                        <tr>
                          <td>Workflow</td>
                          <td>${environment.workflow}</td>
                        </tr>
                      </table>
                    </div>
                    
                    <div class="footer">
                      Automated message from GitHub Actions CI/CD
                    </div>
                  </div>
                </div>
              </body>
            </html>
        """.trimIndent()
    }

    private fun buildTestSuiteHtml(suite: TestSuite): String {
        val testCasesHtml = suite.testCases.joinToString("") { testCase ->
            val statusColor = when (testCase.status) {
                TestStatus.PASSED -> "passed"
                TestStatus.FAILED -> "failed"
                TestStatus.SKIPPED -> "skipped"
            }
            val statusText = when (testCase.status) {
                TestStatus.PASSED -> "✓"
                TestStatus.FAILED -> "✗"
                TestStatus.SKIPPED -> "⊘"
            }

            """
            <div class="test-case">
              <div class="test-name">${testCase.name.escapeHtml()}</div>
              <div class="test-time">${String.format("%.3f", testCase.time)}s</div>
              <div class="test-status $statusColor">$statusText</div>
            </div>
            """
        }

        return """
        <div class="test-suite">
          <div class="suite-header">
            <div class="suite-name">${suite.name.escapeHtml()}</div>
            <div class="suite-stats">
              ${suite.tests} tests • 
              <span class="passed">${suite.passed} passed</span> • 
              <span class="failed">${suite.failed} failed</span> • 
              <span class="skipped">${suite.skipped} skipped</span> • 
              ${String.format("%.3f", suite.time)}s
            </div>
          </div>
          $testCasesHtml
        </div>
        """
    }

    private fun String.escapeHtml(): String = this
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
        .replace("'", "&#39;")

    private fun String.quote(): String =
        "\"" + replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", "\\n")
            .replace("\r", "\\r")
            .replace("\t", "\\t") + "\""

    data class TestResult(
        val success: Boolean,
        val exitCode: Int,
        val testSuites: List<TestSuite>,
        val total: Int,
        val passed: Int,
        val failed: Int,
        val skipped: Int,
        val summary: String
    )

    data class TestSuite(
        val name: String,
        val tests: Int,
        val passed: Int,
        val failed: Int,
        val skipped: Int,
        val time: Double,
        val testCases: List<TestCase>
    )

    data class TestCase(
        val name: String,
        val className: String,
        val time: Double,
        val status: TestStatus,
        val failureMessage: String?
    )

    enum class TestStatus {
        PASSED, FAILED, SKIPPED
    }
}