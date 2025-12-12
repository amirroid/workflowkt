package ir.amirroid.workflowkt.plugin

import org.gradle.api.DefaultTask
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.model.ObjectFactory
import org.gradle.api.provider.MapProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Classpath
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.TaskAction
import org.gradle.api.tasks.options.Option
import org.gradle.kotlin.dsl.property
import java.net.URLClassLoader
import javax.inject.Inject

/**
 * Gradle task that dynamically loads and executes GithubAction implementations from the classpath.
 * This task is configuration-cache compatible.
 */
open class WorkflowKtRunTask @Inject constructor(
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
            validateClassIsGithubAction(clazz, className)

            val instance = createInstance(clazz, className)
            val githubAction = castToGithubAction(instance, className)

            executeGithubAction(githubAction, key)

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
    private fun validateClassIsGithubAction(clazz: Class<*>, className: String) {
        val githubActionClassName = WorkflowKtPlugin.GITHUB_ACTION_CLASS

        val githubActionClass =
            runCatching { clazz.classLoader.loadClass(githubActionClassName) }.getOrNull()
                ?: throw ClassNotFoundException(
                    "GithubAction base class not found in classpath. " +
                            "Ensure 'ir.amirroid.workflowkt.GithubAction' is available in the runtime classpath.",
                )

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
            instance.javaClass.getDeclaredMethod("run")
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
     */
    private fun executeGithubAction(githubAction: Any, key: String) {
        logger.lifecycle("Executing action: $key")

        try {
            val runMethod = githubAction.javaClass.getDeclaredMethod("run")
            runMethod.isAccessible = true
            runMethod.invoke(githubAction)

            logger.lifecycle("Successfully executed action: $key")
        } catch (e: java.lang.reflect.InvocationTargetException) {
            throw RuntimeException(
                "Action '$key' threw an exception during execution",
                e.targetException ?: e
            )
        }
    }
}