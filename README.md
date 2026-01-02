# WorkflowKt

![Maven Central](https://img.shields.io/maven-central/v/ir.amirroid/workflowkt-core?style=flat-square)
![Kotlin](https://img.shields.io/badge/kotlin-jvm-blueviolet?style=flat-square)
![GitHub Actions](https://img.shields.io/badge/github-actions-black?style=flat-square)

**WorkflowKt** is a Kotlin-based framework that allows you to run **GitHub Actions workflows as real Kotlin code** inside your project.

Instead of writing complex YAML files and shell scripts, workflows are implemented as first-class Kotlin code with access to your application modules and JVM libraries.

---

## Why WorkflowKt

GitHub Actions workflows tend to become fragile and hard to maintain as they grow.

WorkflowKt helps you:

* Replace YAML and shell scripts with Kotlin
* Reuse application and shared modules
* Use any Kotlin or JVM library
* Test workflows locally with real GitHub event payloads

Your CI logic becomes part of your codebase.

---

## Installation

### Gradle Plugin

```kotlin
plugins {
    id("ir.amirroid.workflowkt") version "0.1.0"
}
```

### Runtime Dependency

```kotlin
dependencies {
    implementation("ir.amirroid:workflowkt-core:0.1.0")
}
```

---

## Usage

### Core Concepts

Each workflow is implemented as a Kotlin class that implements `GithubAction`.

You define:

* The GitHub event via an `ActionContext`
* The workflow logic as Kotlin code
* The execution result using `ActionResult`

---

### Defining an Action

```kotlin
class RunTestsAndNotifyWithEmail : GithubAction<WorkflowDispatchContext> {

    override fun run(
        context: WorkflowDispatchContext,
        environment: GithubEnvironment
    ): ActionResult {
        return ActionResult.Success()
    }
}
```

* `ActionResult.Success` marks the workflow as successful
* `ActionResult.Failure` fails the GitHub Action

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

| Context                   | GitHub Event      |
| ------------------------- | ----------------- |
| `IssueContext`            | issues            |
| `PullRequestContext`      | pull_request      |
| `PushContext`             | push              |
| `ReleaseContext`          | release           |
| `ScheduleContext`         | schedule          |
| `WorkflowDispatchContext` | workflow_dispatch |
| `CreateContext`           | create            |

Each context provides a typed view of the corresponding GitHub event payload.

---

### Registering an Action

```kotlin
workflowkt {
    registerAction(
        "run_tests",
        "ir.amirroid.workflowkt.samples.RunTestsAndNotifyWithEmail"
    )
}
```
* The **first parameter** (`"run_tests"`) is the **action key**. This is the identifier you use when running the workflow from Gradle or GitHub Actions.
* The **second parameter** is the **fully qualified class name** of the `GithubAction` implementation that contains the workflow logic.

---

### Running in GitHub Actions

```bash
./gradlew runWorkflowKt --key=run_tests
```

---

## LocalTest

WorkflowKt allows workflows to be executed locally without GitHub Actions.

### Environment Configuration

Default environment file:

```
rootProject/workflowkt.properties
```

Override it if needed:

```kotlin
workflowkt {
    testEnvironmentFile = rootProject.file("custom_env.properties")
}
```

### Required Environment Variables

* `GITHUB_EVENT_PATH` – path to the GitHub event payload JSON
* `GITHUB_EVENT_NAME` – optional, inferred automatically if omitted

---

### Running Locally

```bash
./gradlew testWorkflowKt --key=print_helloworld
```

---

## Summary

WorkflowKt enables you to write **maintainable, testable, and expressive** GitHub workflows using Kotlin instead of YAML and shell scripts.

---

## License
[MIT](LICENSE)