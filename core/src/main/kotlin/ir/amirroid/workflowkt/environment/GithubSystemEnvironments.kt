package ir.amirroid.workflowkt.environment

import ir.amirroid.workflowkt.utils.GithubEnvironmentKeys

interface GithubSystemEnvironments : Environment {

    val isCi: Boolean
        get() = getBoolean(GithubEnvironmentKeys.CI, default = false) == true

    val home: String?
        get() = get(GithubEnvironmentKeys.HOME)

    val path: String?
        get() = get(GithubEnvironmentKeys.PATH)
}
