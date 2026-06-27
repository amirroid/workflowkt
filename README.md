# WorkflowKt

![Maven Central](https://img.shields.io/maven-central/v/ir.amirroid/workflowkt-core?style=flat-square)
![Kotlin](https://img.shields.io/badge/kotlin-jvm-blueviolet?style=flat-square)
![GitHub Actions](https://img.shields.io/badge/github-actions-black?style=flat-square)

**WorkflowKt** is a Kotlin-first framework for building and running **GitHub Actions workflows as executable Kotlin code** inside your project.

Instead of maintaining brittle YAML files and shell scripts, WorkflowKt lets you express CI logic using real Kotlin, with direct access to your application modules, shared utilities, and the entire JVM ecosystem. Workflows become type-safe, testable, and versioned alongside your code.

---

## Why WorkflowKt

GitHub Actions workflows often start simple but quickly grow into complex, hard-to-test YAML files that are disconnected from the actual application logic.

WorkflowKt is designed to close that gap by allowing you to:

* Implement workflows as strongly typed Kotlin code
* Share logic between CI and application modules
* Use existing Kotlin and JVM libraries without workarounds
* Run and debug workflows locally before pushing changes

With WorkflowKt, CI is no longer configuration. It is part of your software.

---

## Installation

WorkflowKt is distributed as a Gradle plugin and a runtime library.

### Gradle Plugin

The plugin is responsible for discovering and registering workflow actions.

```kotlin
plugins {
    id("ir.amirroid.workflowkt") version "0.0.2"
}
```

### Runtime Dependency

The runtime provides core abstractions such as `GithubAction`, `ActionContext`, and `ActionResult`.

```kotlin
dependencies {
    implementation("ir.amirroid:workflowkt-core:0.0.2")
}
```

---

## Usage

### Core Concepts

In WorkflowKt, every workflow is a Kotlin class that implements `GithubAction`.

A workflow defines:

* **When it runs** – by selecting an `ActionContext` that maps to a GitHub event
* **What it does** – implemented as normal Kotlin code
* **How it finishes** – communicated through an `ActionResult`

This model keeps workflows explicit, readable, and type-safe.

---

### Defining an Action

```kotlin
class RunTestsAndNotifyWithEmail : GithubAction<WorkflowDispatchContext> {

    override fun run(
        context: WorkflowDispatchContext,
        environment: GithubEnvironment
    ): ActionResult {
        // Execute tests, publish reports, send notifications, etc.
        return ActionResult.Success()
    }
}
```

The returned `ActionResult` controls the outcome of the GitHub Actions step:

* `ActionResult.Success` completes the step successfully and allows the workflow to continue.
* `ActionResult.Failure` fails the step and stops further workflow execution.

---

### ActionResult

```kotlin
sealed interface ActionResult {
    data class Success(val result: Map<String, String>? = null) : ActionResult
    data class Failure(val reason: String? = null) : ActionResult
}
```

---

### Supported Action Contexts

WorkflowKt provides typed representations of common GitHub event payloads:

| Context                   | GitHub Event      |
|---------------------------|-------------------|
| `IssueContext`            | issues            |
| `PullRequestContext`      | pull_request      |
| `PushContext`             | push              |
| `ReleaseContext`          | release           |
| `ScheduleContext`         | schedule          |
| `WorkflowDispatchContext` | workflow_dispatch |
| `CreateContext`           | create            |

Each context provides typed access to the corresponding GitHub event payload.

---

### Registering an Action

Actions must be registered using the Gradle plugin so they can be executed by GitHub Actions or locally.

```kotlin
workflowkt {
    registerAction(
        key = "print_helloworld",
        implementationClass = "ir.amirroid.workflowkt.samples.PrintHelloWorldGithubAction"
    )
}
```

* The **first parameter** is the action key used to reference the workflow.
* The **second parameter** is the fully qualified class name of the `GithubAction` implementation.

---

### Running in GitHub Actions

Once registered, an action can be executed by invoking the Gradle task:

```bash
./gradlew runWorkflowKt --key=run_tests
```

This task is typically called from a minimal GitHub Actions YAML file.

---

## LocalTest

WorkflowKt supports executing workflows locally, without GitHub Actions, to simplify development and debugging.

### Environment Configuration

Local execution relies on an environment properties file that mimics GitHub Actions variables.

Default location:

```
rootProject/workflowkt.properties
```

You can override this file in Gradle:

```kotlin
workflowkt {
    testEnvironmentFile = rootProject.file("custom_env.properties")
}
```

### Required Environment Variables

* `GITHUB_EVENT_PATH` – path to the JSON file containing the GitHub event payload
* `GITHUB_EVENT_NAME` – optional; inferred automatically if not provided

---

### Running Locally

```bash
./gradlew testWorkflowKt --key=print_helloworld
```

This makes it possible to validate workflow behavior before pushing commits or opening pull requests.

---

## Summary

WorkflowKt turns GitHub Actions from configuration files into **real, testable Kotlin code**.

It improves maintainability, enables local testing, and keeps CI logic close to the application it builds.

---

## License

Licensed under the [MIT License](LICENSE).