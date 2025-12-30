package ir.amirroid.workflowkt.plugin.utils

internal object WorkflowKtClassNames {
    object Core {
        const val GITHUB_ACTION = "ir.amirroid.workflowkt.GithubAction"
    }

    object Environment {
        const val GITHUB_ACTION_ENV = "ir.amirroid.workflowkt.environment.GithubActionEnvironment"
        const val FAKE_ENV = "ir.amirroid.workflowkt.environment.FakeEnvironment"
    }

    object Context {
        const val FACTORY = "ir.amirroid.workflowkt.core.CompositeActionContextFactory"
        const val MAPPERS = "ir.amirroid.workflowkt.core.mapper.DefaultActionContextMappers"
    }

    object Results {
        const val SUCCESS = "ir.amirroid.workflowkt.ActionResult.Success"
        const val FAILURE = "ir.amirroid.workflowkt.ActionResult.Failure"
    }
}