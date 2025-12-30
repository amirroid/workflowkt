package ir.amirroid.workflowkt.plugin

import ir.amirroid.workflowkt.plugin.exception.WorkflowFailureException
import ir.amirroid.workflowkt.plugin.utils.WorkflowKtClassNames
import org.gradle.api.DefaultTask
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.model.ObjectFactory
import org.gradle.api.provider.MapProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Classpath
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.Optional
import org.gradle.api.tasks.TaskAction
import org.gradle.api.tasks.options.Option
import org.gradle.kotlin.dsl.property
import java.io.File
import java.lang.reflect.InvocationTargetException
import java.lang.reflect.Method
import java.lang.reflect.Modifier
import java.lang.reflect.ParameterizedType
import java.net.URLClassLoader
import java.util.Properties
import javax.inject.Inject

/**
 * Gradle task that dynamically loads and executes GithubAction implementations from the classpath.
 * This task is configuration-cache compatible.
 */
internal open class WorkflowKtRunTask @Inject constructor(
    objects: ObjectFactory
) : DefaultTask() {

    /**
     * The key identifying which action to run from the actions map.
     */
    @get:Input
    @get:Option(option = "key", description = "Target action key")
    val targetActionKey: Property<String> = objects.property<String>()

    /**
     * The runtime classpath containing the action classes.
     */
    @get:InputFiles
    @get:Classpath
    val runtimeClasspath: ConfigurableFileCollection = objects.fileCollection()

    /**
     * Map of action keys to their fully qualified class names.
     * All classes must extend GithubAction.
     */
    @get:Input
    val actions: MapProperty<String, String> =
        objects.mapProperty(String::class.java, String::class.java)


    /**
     * Enables test mode for the action.
     *
     * When true, the action uses a local environment instead of GitHub-provided
     * environment variables and loads the event payload from local files.
     *
     * Intended for local development and testing only.
     *
     * Defaults to false.
     */
    @get:Input
    val testModeProperty: Property<Boolean> = objects.property<Boolean>()

    @get:Input
    val testMode: Boolean
        get() = testModeProperty.orElse(false).get()


    /**
     * Workflow properties file for test execution, treated as a Gradle input file.
     */
    @get:InputFile
    @get:Optional
    val testWorkflowProperties: RegularFileProperty = objects.fileProperty()

    /**
     * Optional test payload file.
     *
     * Specifies the file path to a local payload to use when test mode is enabled.
     * If not provided, the action will try to use GITHUB_EVENT_PATH from the environment.
     */
    @get:Input
    @get:Option(option = "payload", description = "Test payload file")
    @Optional
    val payload: Property<String> = objects.property<String>()


    @TaskAction
    fun run() {
        val key = targetActionKey.get()
        val implementationClass = getImplementationClass(key)

        executeAction(key, implementationClass)
    }

    /**
     * Retrieves the implementation class name for the given action key.
     *
     * @param key The action key to look up
     * @return The fully qualified class name
     * @throws IllegalArgumentException if the key doesn't exist
     */
    private fun getImplementationClass(key: String): String {
        val actionMap = actions.get()

        require(actionMap.containsKey(key)) {
            "Action with key '$key' not found. Available keys: ${actionMap.keys}"
        }

        return actionMap[key]!!
    }

    /**
     * Executes the action by loading the class, validating it, and invoking its run method.
     *
     * @param key The action key (for logging purposes)
     * @param className The fully qualified class name to execute
     */
    private fun executeAction(key: String, className: String) {
        val classLoader = createClassLoader()
        val originalClassLoader = Thread.currentThread().contextClassLoader

        try {
            // Set context classloader for libraries that depend on it
            Thread.currentThread().contextClassLoader = classLoader

            val clazz = loadClass(classLoader, className)
            validateClassIsGithubAction(clazz, classLoader, className)

            val instance = createInstance(clazz, className)
            val githubAction = castToGithubAction(instance, className)

            executeGithubAction(githubAction, classLoader, key)

        } catch (e: ClassNotFoundException) {
            throw RuntimeException(
                "Failed to execute action '$key' from class '$className'",
                e
            )
        } finally {
            Thread.currentThread().contextClassLoader = originalClassLoader
            classLoader.close()
        }
    }

    /**
     * Creates a URLClassLoader with the runtime classpath.
     *
     * @return A new URLClassLoader instance
     */
    private fun createClassLoader(): URLClassLoader {
        val urls = runtimeClasspath.files.map { it.toURI().toURL() }.toTypedArray()
        return URLClassLoader(urls, Thread.currentThread().contextClassLoader)
    }

    /**
     * Loads a class by name using the provided classloader.
     *
     * @param classLoader The classloader to use
     * @param className The fully qualified class name
     * @return The loaded Class object
     * @throws ClassNotFoundException if the class cannot be found
     */
    private fun loadClass(classLoader: ClassLoader, className: String): Class<*> {
        try {
            return classLoader.loadClass(className)
        } catch (e: ClassNotFoundException) {
            throw ClassNotFoundException(
                "Class '$className' not found in classpath. " +
                        "Ensure the class is compiled and available in the runtime classpath.",
                e
            )
        }
    }

    /**
     * Validates that the loaded class extends GithubAction.
     * Checks the entire inheritance hierarchy, not just the direct superclass.
     *
     * @param clazz The class to validate
     * @param className The class name (for error messages)
     * @throws IllegalArgumentException if the class doesn't extend GithubAction
     */
    private fun validateClassIsGithubAction(
        clazz: Class<*>,
        classLoader: ClassLoader,
        className: String
    ) {
        val githubActionClass = try {
            classLoader.loadClass(WorkflowKtClassNames.Core.GITHUB_ACTION)
        } catch (e: ClassNotFoundException) {
            throw IllegalStateException(
                "GithubAction class not found in classpath. " +
                        "Ensure 'core' module is included in runtime dependencies.",
                e
            )
        }

        if (!githubActionClass.isAssignableFrom(clazz)) {
            throw IllegalArgumentException(
                "Class '$className' must extend GithubAction. " +
                        "Found superclass: ${clazz.superclass?.name ?: "none"}"
            )
        }
    }

    /**
     * Validates that the class is not abstract or an interface.
     *
     * @param clazz The class to validate
     * @param className The class name (for error messages)
     * @throws IllegalArgumentException if the class is abstract or an interface
     */
    private fun validateClassIsInstantiable(clazz: Class<*>, className: String) {
        when {
            clazz.isInterface -> {
                throw IllegalArgumentException(
                    "Cannot instantiate interface '$className'. " +
                            "Provide a concrete implementation of GithubAction."
                )
            }

            java.lang.reflect.Modifier.isAbstract(clazz.modifiers) -> {
                throw IllegalArgumentException(
                    "Cannot instantiate abstract class '$className'. " +
                            "Provide a concrete implementation of GithubAction."
                )
            }
        }
    }

    /**
     * Creates an instance of the given class.
     * Supports both regular classes with no-arg constructors and Kotlin objects.
     *
     * @param clazz The class to instantiate
     * @param className The class name (for error messages)
     * @return An instance of the class
     * @throws IllegalArgumentException if instantiation fails
     */
    private fun createInstance(clazz: Class<*>, className: String): Any {
        validateClassIsInstantiable(clazz, className)

        return try {
            val constructor = clazz.getDeclaredConstructor()
            constructor.isAccessible = true
            constructor.newInstance()
        } catch (e: NoSuchMethodException) {
            try {
                val instanceField = clazz.getDeclaredField("INSTANCE")
                instanceField.isAccessible = true
                instanceField.get(null) ?: throw IllegalStateException("INSTANCE field is null")
            } catch (_: NoSuchFieldException) {
                throw IllegalArgumentException(
                    "Class '$className' must have either a no-arg constructor or be a Kotlin object. " +
                            "Add a no-arg constructor: constructor() or declare as: object $className : GithubAction()",
                    e
                )
            }
        }
    }

    /**
     * Safely casts the instance to GithubAction.
     *
     * @param instance The object instance
     * @param className The class name (for error messages)
     * @return The instance cast as GithubAction
     * @throws IllegalStateException if the cast fails (should not happen after validation)
     */
    private fun castToGithubAction(instance: Any, className: String): Any {
        try {
            instance.javaClass.methods.first { it.name == "run" }
            return instance
        } catch (e: NoSuchMethodException) {
            throw IllegalStateException(
                "Class '$className' extends GithubAction but doesn't have run() method. " +
                        "This should not happen - the class hierarchy may be corrupted.",
                e
            )
        }
    }

    /**
     * Executes the GithubAction's run method.
     *
     * @param githubAction The GithubAction instance (as raw object due to classloader isolation)
     * @param key The action key (for logging)
     * @throws IllegalStateException if the action doesn't have a compatible run method
     * @throws RuntimeException if the action execution fails
     */
    private fun executeGithubAction(githubAction: Any, classLoader: ClassLoader, key: String) {
        logger.lifecycle("Executing action: $key")

        try {
            val environment = createEnvironment(githubAction, classLoader)

            if (!shouldRunAction(githubAction, environment, classLoader, key)) return

            val context = createActionContext(environment, classLoader)
            val runMethod = findRunMethod(githubAction, context, key)

            val result = runMethod.invoke(githubAction, context, environment)
            handleResult(result, environment, key)

        } catch (e: InvocationTargetException) {
            val cause = e.targetException ?: e
            throw RuntimeException("Action '$key' threw an exception during execution", cause)
        } catch (e: WorkflowFailureException) {
            throw e
        } catch (e: Exception) {
            throw e
        }
    }


    /**
     * Handles the result of executing a workflow action.
     *
     * - If the result is an ActionResult.Success, writes the output map to the
     *   environment's output path.
     * - If the result is an ActionResult.Failure, throws a WorkflowFailureException
     *   with the corresponding reason.
     *
     * @param result The result object returned by the action.
     * @param environment The environment object containing output path info.
     * @param key Identifier of the action for logging.
     */
    private fun handleResult(
        result: Any,
        environment: Any,
        key: String
    ) {
        if (result.javaClass.canonicalName == WorkflowKtClassNames.Results.SUCCESS) {
            val output = extractSuccessOutput(result)

            output?.takeIf { it.isNotEmpty() }?.let {
                val outputPath = environment.javaClass.getMethod("getOutput")
                    .invoke(environment) as? String
                    ?: throw IllegalStateException("Output path not found in environment")

                File(outputPath).appendText(it.entries.joinToString("\n") { (k, v) -> "$k=$v" } + "\n")
            }

            logger.lifecycle("Successfully executed action: $key")
        } else {
            val reason = result.javaClass.getDeclaredField("reason").apply { isAccessible = true }
                .get(result)?.toString().takeIf { !it.isNullOrBlank() }
                ?: "Unknown error occurred during action execution"

            throw WorkflowFailureException(message = reason)
        }
    }

    /**
     * Extracts and converts the 'result' field from an ActionResult.Success object.
     *
     * @param successResult The Success object to extract the output from.
     * @return A Map<String, String> representing the output, or null if empty.
     */
    private fun extractSuccessOutput(successResult: Any): Map<String, String>? {
        val field = successResult.javaClass.getDeclaredField("result").apply { isAccessible = true }
        val value = field.get(successResult) as? Map<*, *>
        return value
            ?.filterKeys { it is String }
            ?.mapKeys { it.key as String }
            ?.mapValues { it.value.toString() }
    }

    /**
     * Checks if the action should run for the current event.
     *
     * @param githubAction The action instance
     * @param environment The GitHub environment
     * @param classLoader The classloader for reflection
     * @param actionKey The action key for logging
     * @return true if the action should run, false if it should be skipped
     */
    fun shouldRunAction(
        githubAction: Any,
        environment: Any,
        classLoader: ClassLoader,
        actionKey: String,
    ): Boolean {
        if (testMode) {
            return true
        }

        val expectedEventName = getActionContextEventName(githubAction, classLoader)
        val actualEventName = environment.getEventName()

        if (expectedEventName != actualEventName) {
            logger.lifecycle(
                "Skipping action '$actionKey': Expected event '$expectedEventName' but got '$actualEventName'. " +
                        "This action is not configured to run for this event type."
            )
            return false
        }

        return true
    }

    /**
     * Creates an ActionContext from the given GitHub environment using reflection.
     *
     * Reads the event payload from the file specified in the environment
     * and constructs the context using CompositeActionContextFactory.
     *
     * @param environment The GitHub environment (loaded via reflection) containing:
     *                    - GITHUB_EVENT_PATH
     *                    - GITHUB_EVENT_NAME
     * @param classLoader The classloader containing core classes
     * @return ActionContext instance (as Any due to reflection)
     */
    private fun createActionContext(environment: Any, classLoader: ClassLoader): Any {
        val getEventPathMethod = environment.javaClass.getMethod("getRequireEventPath")
        val eventFilePath = getEventPathMethod.invoke(environment) as String

        val eventFile = File(eventFilePath)
        require(eventFile.exists() && eventFile.isFile) {
            "Event payload file does not exist or is not a file: $eventFilePath"
        }

        val getEventNameMethod = environment.javaClass.getMethod("getRequireEventName")
        val eventName = getEventNameMethod.invoke(environment) as String

        val eventFileContent = eventFile.readText()

        val factoryClass = classLoader.loadClass(WorkflowKtClassNames.Context.FACTORY)
        val factory = factoryClass.getDeclaredConstructor().newInstance()

        val fromValuesMethod = factoryClass.getMethod(
            "fromValues",
            String::class.java,
            String::class.java
        )

        return fromValuesMethod.invoke(factory, eventName, eventFileContent)
            ?: error("Failed to create ActionContext from factory")
    }


    /**
     * Creates the appropriate environment for the given GitHub action using reflection.
     *
     * If [testMode] is enabled, a fake environment is returned using local files.
     * Otherwise, a real GitHub environment is returned.
     *
     * @param githubAction The action instance
     * @param classLoader The classloader containing environment classes
     * @return Environment instance (as Any due to reflection)
     */
    private fun createEnvironment(githubAction: Any, classLoader: ClassLoader): Any {
        return if (testMode) {
            createFakeEnvironment(githubAction, classLoader)
        } else {
            classLoader.loadClass(WorkflowKtClassNames.Environment.GITHUB_ACTION_ENV)
                .getDeclaredConstructor()
                .newInstance()
        }
    }

    /**
     * Creates a fake environment for testing purposes using reflection.
     *
     * Loads properties from [testWorkflowProperties] and ensures that
     * GITHUB_EVENT_NAME is set based on the action's context event.
     *
     * Priority for GITHUB_EVENT_PATH:
     *   1. Use the provided [payload] property if set.
     *   2. Otherwise, use the value from the loaded properties.
     *   3. If neither exists, throw an error.
     *
     * Additionally, verifies that the payload file actually exists and is a regular file.
     *
     * @param githubAction The action for which the context event name is determined
     * @param classLoader The classloader containing environment classes
     * @return FakeEnvironment instance (as Any due to reflection)
     * @throws IllegalStateException if no payload file is provided or the file does not exist
     */
    private fun createFakeEnvironment(githubAction: Any, classLoader: ClassLoader): Any {
        val workflowFile = testWorkflowProperties.asFile.orNull
        if (workflowFile == null || !workflowFile.isFile) {
            error("Test workflow properties file does not exist or is not a file: ${workflowFile?.absolutePath ?: "null"}")
        }

        val properties = workflowFile.inputStream().use { ins ->
            Properties().apply { load(ins) }
        }.entries.associate {
            it.key.toString() to it.value.toString()
        }.toMutableMap()

        properties.putIfAbsent(
            EVENT_NAME,
            getActionContextEventName(githubAction, classLoader)
        )

        val payloadFilePath = payload.orNull ?: properties[EVENT_PATH]
        val finalPayloadFilePath = payloadFilePath
            ?: error("Test payload file must be provided either via 'payload' key or in $EVENT_PATH")

        properties[EVENT_PATH] = finalPayloadFilePath

        return classLoader.loadClass(WorkflowKtClassNames.Environment.FAKE_ENV)
            .getDeclaredConstructor(Map::class.java)
            .newInstance(properties)
    }

    /**
     * Determines the event name for the given action by inspecting the type
     * of its context parameter in the `run` method and matching it with the registered mappers.
     *
     * @param githubAction The action instance
     * @param classLoader The classloader containing mapper classes
     * @return The event name associated with the action's context type
     * @throws IllegalStateException if no matching event name is found
     */
    private fun getActionContextEventName(githubAction: Any, classLoader: ClassLoader): String {
        val contextType = githubAction.getContextType()
        val mappers = loadAllMappers(classLoader)

        return mappers.firstNotNullOfOrNull { mapper ->
            if (mapper.getContextType() == contextType) {
                mapper.getEventName()
            } else null
        } ?: error("No eventName found for context: ${contextType.name}")
    }

    /**
     * Loads all registered action context mappers from the core module via reflection.
     *
     * @param classLoader The classloader containing the mapper classes
     * @return List of mapper instances
     */
    private fun loadAllMappers(classLoader: ClassLoader): List<Any> {
        val mappersClass = classLoader.loadClass(WorkflowKtClassNames.Context.MAPPERS)
        val allField = mappersClass.getDeclaredField("all").apply { isAccessible = true }

        @Suppress("UNCHECKED_CAST")
        return allField.get(null) as List<Any>
    }

    /**
     * Extracts the context type from a GithubAction instance via reflection.
     */
    private fun Any.getContextType(): Class<*> {
        var currentClass: Class<*>? = this::class.java

        while (currentClass != null) {
            val genericSuperclass = currentClass.genericSuperclass
            if (genericSuperclass is ParameterizedType) {
                val typeArg = genericSuperclass.actualTypeArguments.firstOrNull()
                if (typeArg is Class<*> && typeArg.isConcreteType()) {
                    return typeArg
                }
            }

            for (genericInterface in currentClass.genericInterfaces) {
                if (genericInterface is ParameterizedType) {
                    val typeArg = genericInterface.actualTypeArguments.firstOrNull()
                    if (typeArg is Class<*> && typeArg.isConcreteType()) {
                        return typeArg
                    }
                }
            }

            currentClass = currentClass.superclass
        }

        throw IllegalStateException("Could not determine concrete context type for ${javaClass.name}")
    }

    /**
     * Checks if a class is a concrete type (not an interface or abstract class).
     */
    private fun Class<*>.isConcreteType(): Boolean {
        return !this.isInterface && !Modifier.isAbstract(this.modifiers)
    }

    /**
     * Extracts the event name via reflection.
     */
    private fun Any.getEventName(): String {
        val eventNameMethod = this.javaClass.getMethod("getEventName")
        return eventNameMethod.invoke(this) as String
    }


    /**
     * Finds the compatible run method for the given action.
     *
     * @param githubAction The action instance
     * @param context The action context
     * @param key The action key for error reporting
     * @return The run method
     * @throws IllegalStateException if no compatible method is found
     */
    private fun findRunMethod(githubAction: Any, context: Any, key: String): Method {
        return githubAction.javaClass.methods.firstOrNull { method ->
            method.name == "run" &&
                    method.parameterCount == 2 &&
                    method.parameterTypes[0].canonicalName == context.javaClass.canonicalName
        } ?: throw IllegalStateException(
            "The action '$key' does not have a compatible run(context) method."
        )
    }

    companion object {
        const val EVENT_NAME = "GITHUB_EVENT_NAME"
        const val EVENT_PATH = "GITHUB_EVENT_PATH"
    }
}