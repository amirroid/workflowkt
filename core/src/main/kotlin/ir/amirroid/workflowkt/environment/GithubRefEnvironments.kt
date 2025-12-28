package ir.amirroid.workflowkt.environment

import ir.amirroid.workflowkt.utils.GithubEnvironmentKeys

interface GithubRefEnvironments : Environment {

    val ref: String?
        get() = get(GithubEnvironmentKeys.GITHUB_REF)

    val refName: String?
        get() = get(GithubEnvironmentKeys.GITHUB_REF_NAME)

    val refType: String?
        get() = get(GithubEnvironmentKeys.GITHUB_REF_TYPE)

    val baseRef: String?
        get() = get(GithubEnvironmentKeys.GITHUB_BASE_REF)

    val headRef: String?
        get() = get(GithubEnvironmentKeys.GITHUB_HEAD_REF)
}
