# WorkflowKt

**WorkflowKt** is a Kotlin-based framework that allows you to run GitHub Actions workflows **directly as Kotlin code** inside a dedicated module of your project.

Instead of isolating workflows in YAML and shell scripts, WorkflowKt lets you execute workflows as real Kotlin code with full access to your application modules, shared logic, and any third-party libraries.

---

## Why WorkflowKt?

GitHub Actions workflows often become hard to maintain when they grow beyond a few shell commands. They are difficult to test locally and disconnected from your application logic.

WorkflowKt enables you to:

* Run workflows inside Kotlin code
* Access other modules of your application
* Reuse shared and common code
* Use any Kotlin or JVM library
* Test workflows locally with real event payloads

Your CI logic becomes a first-class citizen of your codebase.

---

## Core Concept

Each workflow is implemented as a Kotlin class that implements `GithubAction`.

You define:

* The GitHub event it handles via an `ActionContext`
* The workflow logic inside Kotlin code
* The execution result using `ActionResult`

---

## Basic Implementation

### Creating an Action

Implement `GithubAction` and specify the desired context type. The workflow logic is written directly inside the class.

```kotlin
class RunTestsAndNotifyWithEmail : GithubAction<WorkflowDispatchContext> {

    override fun run(
        context: WorkflowDispatchContext,
        environment: GithubEnvironment
    ): ActionResult {
        // Your workflow implementation here
        // You have full access to context and environment

        return ActionResult.Success
    }
}
```

* Returning `ActionResult.Success` marks the workflow as successful
* Returning `ActionResult.Failure` causes the GitHub Action to fail

---

## Supported Action Contexts

WorkflowKt currently provides the following action contexts:

* `IssueContext`
* `ScheduleContext`
* `PullRequestContext`
* `WorkflowDispatchContext`
* `PushContext`
* `ReleaseContext`
* `CreateContext`

Each context represents a structured view of the corresponding GitHub event payload.

---

## Registering an Action

Actions must be registered using the WorkflowKt Gradle plugin:

```kotlin
workflowkt {
    registerAction(
        "run_tests",
        "ir.amirroid.workflowkt.samples.RunTestsAndNotifyWithEmail"
    )
}
```

* The first parameter is the action key
* The second parameter is the fully qualified class name of the implementation

---

## Running an Action in GitHub Actions

To execute a registered action inside a GitHub Actions workflow, run:

```bash
./gradlew runWorkflowKt --key=run_tests
```

---

## Local Testing

WorkflowKt allows you to run and test workflows locally without GitHub Actions.

### Environment Configuration

A default environment file is located at:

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

The environment file must contain at least:

* `GITHUB_EVENT_PATH` — path to the GitHub event payload JSON file

Optional:

* `GITHUB_EVENT_NAME` — if not defined, it is inferred from the action context

---

### Running an Action Locally

Run the following command to execute an action locally:

```bash
./gradlew testWorkflowKt --key=print_helloworld
```

This makes it possible to debug and validate workflows without pushing commits.

---

## Summary

WorkflowKt enables you to build powerful, testable, and maintainable GitHub workflows using Kotlin.

Instead of scripting your CI logic, you implement it as real code with full access to your application ecosystem.