package ir.amirroid.workflowkt.environment

import ir.amirroid.workflowkt.utils.GithubEnvironmentKeys

interface GithubCoreEnvironments : Environment {

    val action: String?
        get() = get(GithubEnvironmentKeys.GITHUB_ACTION)

    val actor: String?
        get() = get(GithubEnvironmentKeys.GITHUB_ACTOR)

    val repository: String?
        get() = get(GithubEnvironmentKeys.GITHUB_REPOSITORY)

    val repositoryOwner: String?
        get() = get(GithubEnvironmentKeys.GITHUB_REPOSITORY_OWNER)

    val eventName: String?
        get() = get(GithubEnvironmentKeys.GITHUB_EVENT_NAME)

    val workflow: String?
        get() = get(GithubEnvironmentKeys.GITHUB_WORKFLOW)

    val sha: String?
        get() = get(GithubEnvironmentKeys.GITHUB_SHA)

    val runId: String?
        get() = get(GithubEnvironmentKeys.GITHUB_RUN_ID)

    val runNumber: Long?
        get() = getLong(GithubEnvironmentKeys.GITHUB_RUN_NUMBER)

    val workspace: String?
        get() = get(GithubEnvironmentKeys.GITHUB_WORKSPACE)

    val eventPath: String?
        get() = get(GithubEnvironmentKeys.GITHUB_EVENT_PATH)

    val output: String?
        get() = get(GithubEnvironmentKeys.GITHUB_OUTPUT)

    val requireEventName: String
        get() = require(GithubEnvironmentKeys.GITHUB_EVENT_NAME)

    val requireEventPath: String
        get() = require(GithubEnvironmentKeys.GITHUB_EVENT_PATH)
}