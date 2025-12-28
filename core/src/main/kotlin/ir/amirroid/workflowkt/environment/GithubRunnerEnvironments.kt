package ir.amirroid.workflowkt.environment

import ir.amirroid.workflowkt.utils.GithubEnvironmentKeys

interface GithubRunnerEnvironments : Environment {

    val runnerOs: String?
        get() = get(GithubEnvironmentKeys.RUNNER_OS)

    val runnerArch: String?
        get() = get(GithubEnvironmentKeys.RUNNER_ARCH)

    val runnerName: String?
        get() = get(GithubEnvironmentKeys.RUNNER_NAME)

    val runnerTemp: String?
        get() = get(GithubEnvironmentKeys.RUNNER_TEMP)

    val runnerWorkspace: String?
        get() = get(GithubEnvironmentKeys.RUNNER_WORKSPACE)
}
