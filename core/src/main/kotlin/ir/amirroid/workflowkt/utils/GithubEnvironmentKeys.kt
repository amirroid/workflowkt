package ir.amirroid.workflowkt.utils

object GithubEnvironmentKeys {

    // 1. GitHub context (core)
    const val GITHUB_ACTION = "GITHUB_ACTION"
    const val GITHUB_ACTOR = "GITHUB_ACTOR"
    const val GITHUB_REPOSITORY = "GITHUB_REPOSITORY"
    const val GITHUB_REPOSITORY_OWNER = "GITHUB_REPOSITORY_OWNER"
    const val GITHUB_EVENT_NAME = "GITHUB_EVENT_NAME"
    const val GITHUB_WORKFLOW = "GITHUB_WORKFLOW"
    const val GITHUB_SHA = "GITHUB_SHA"
    const val GITHUB_RUN_ID = "GITHUB_RUN_ID"
    const val GITHUB_RUN_NUMBER = "GITHUB_RUN_NUMBER"
    const val GITHUB_WORKSPACE = "GITHUB_WORKSPACE"
    const val GITHUB_EVENT_PATH = "GITHUB_EVENT_PATH"
    const val GITHUB_OUTPUT = "GITHUB_OUTPUT"

    // 2. Ref & source
    const val GITHUB_REF = "GITHUB_REF"
    const val GITHUB_REF_NAME = "GITHUB_REF_NAME"
    const val GITHUB_REF_TYPE = "GITHUB_REF_TYPE"
    const val GITHUB_BASE_REF = "GITHUB_BASE_REF"
    const val GITHUB_HEAD_REF = "GITHUB_HEAD_REF"

    // 3. Runner
    const val RUNNER_OS = "RUNNER_OS"
    const val RUNNER_ARCH = "RUNNER_ARCH"
    const val RUNNER_NAME = "RUNNER_NAME"
    const val RUNNER_TEMP = "RUNNER_TEMP"
    const val RUNNER_WORKSPACE = "RUNNER_WORKSPACE"

    // 4. CI & system
    const val CI = "CI"
    const val HOME = "HOME"
    const val PATH = "PATH"
}
