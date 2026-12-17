import java.io.File
import org.apache.tools.ant.taskdefs.condition.Os
import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.logging.LogLevel
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.TaskAction

open class BuildTask : DefaultTask() {
    @Input
    var rootDirRel: String? = null
    @Input
    var target: String? = null
    @Input
    var release: Boolean? = null

    @TaskAction
    fun assemble() {
        val defaultExec = if (Os.isFamily(Os.FAMILY_WINDOWS)) {
            val winPath = """C:\Program Files\nodejs\node"""
            if (File("$winPath.exe").exists() || File(winPath).exists()) winPath else "node"
        } else {
            "node"
        }
        val executable = (project.findProperty("tauri.android.nodeBinary") as? String) ?: defaultExec
        try {
            runTauriCli(executable)
        } catch (e: Exception) {
            if (Os.isFamily(Os.FAMILY_WINDOWS)) {
                // Try different Windows-specific extensions
                val fallbacks = listOf(
                    "$executable.exe",
                    "$executable.cmd",
                    "$executable.bat",
                    "node",
                    "npx"
                )
                
                var lastException: Exception = e
                for (fallback in fallbacks) {
                    try {
                        runTauriCli(fallback)
                        return
                    } catch (fallbackException: Exception) {
                        lastException = fallbackException
                    }
                }
                throw lastException
            } else {
                val fallbacks = listOf("node", "nodejs", "npx", "tauri")
                var lastException: Exception = e
                for (fallback in fallbacks) {
                    if (fallback != executable) {
                        try {
                            runTauriCli(fallback)
                            return
                        } catch (fallbackException: Exception) {
                            lastException = fallbackException
                        }
                    }
                }
                throw lastException
            }
        }
    }

    fun runTauriCli(executable: String) {
        val rootDirRel = rootDirRel ?: throw GradleException("rootDirRel cannot be null")
        val target = target ?: throw GradleException("target cannot be null")
        val release = release ?: throw GradleException("release cannot be null")
        val projectDir = File(project.projectDir, rootDirRel)
        val cliJs = File(projectDir, "node_modules/@tauri-apps/cli/tauri.js")

        val args = if (cliJs.exists()) {
            listOf(cliJs.absolutePath, "android", "android-studio-script")
        } else {
            listOf("tauri", "android", "android-studio-script")
        }

        project.exec {
            workingDir(projectDir)
            executable(executable)
            args(args)
            if (project.logger.isEnabled(LogLevel.DEBUG)) {
                args("-vv")
            } else if (project.logger.isEnabled(LogLevel.INFO)) {
                args("-v")
            }
            if (release) {
                args("--release")
            }
            args(listOf("--target", target))
        }.assertNormalExitValue()
    }
}
