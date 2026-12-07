package likec4.plugin.lsp

import com.intellij.execution.ExecutionException
import com.intellij.execution.configurations.GeneralCommandLine
import com.intellij.execution.configurations.GeneralCommandLine.ParentEnvironmentType
import com.intellij.execution.configurations.PathEnvironmentVariableUtil
import com.intellij.execution.util.ExecUtil
import com.intellij.notification.NotificationAction
import com.intellij.notification.NotificationGroupManager
import com.intellij.notification.NotificationType
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.ide.CopyPasteManager
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.Messages
import com.intellij.openapi.util.Key
import com.intellij.openapi.util.SystemInfo
import likec4.plugin.icon.LikeC4Icons
import java.awt.datatransfer.StringSelection
import java.nio.file.Files
import java.nio.file.InvalidPathException
import java.nio.file.Path

object LikeC4LanguageServerInstaller {
  private const val executableName = "npx"
  private const val installCommand = "npm install -g @likec4/lsp"
  private val notifiedKey = Key.create<Boolean>("likec4.language.server.missing.notified")

  private var _isAvailable = false

  fun ensureAvailable(project: Project): Boolean {
    if (_isAvailable || isAvailable()) {
      _isAvailable = true
      return true
    }

    if (project.getUserData(notifiedKey) != true) {
      project.putUserData(notifiedKey, true)
      notifyMissingServer(project)
    }
    return false
  }

  /**
   * Resolves [executableName] against the PATH of the user's shell environment (see `EnvironmentUtil`),
   * not the raw IDE process environment. On macOS, IDEs launched from Dock/Finder only get the launchd
   * PATH (`/usr/bin:/bin:/usr/sbin:/sbin`), which misses Homebrew, nvm, etc. This matches the environment
   * used to start the server (`ParentEnvironmentType.CONSOLE`).
   *
   * Uses [PathEnvironmentVariableUtil.getPathVariableValue] instead of the scheduled-for-removal
   * `findExecutableInPathOnAnyOS`.
   */
  private fun isAvailable(): Boolean {
    val pathValue = PathEnvironmentVariableUtil.getPathVariableValue() ?: return false
    val candidateNames = buildList {
      add(executableName)
      if (SystemInfo.isWindows) {
        for (extension in PathEnvironmentVariableUtil.getWindowsExecutableFileExtensions()) {
          add(executableName + extension)
        }
      }
    }
    for (dir in PathEnvironmentVariableUtil.getPathDirs(pathValue)) {
      for (name in candidateNames) {
        try {
          val candidate = Path.of(dir, name)
          if (Files.isRegularFile(candidate) && Files.isExecutable(candidate)) {
            return true
          }
        } catch (_: InvalidPathException) {
          // Ignore malformed PATH entries / names.
        }
      }
    }
    return false
  }

  private fun notifyMissingServer(project: Project) {
    val notification = NotificationGroupManager.getInstance()
      .getNotificationGroup("LikeC4")
      .createNotification(
        "Node.js not found",
        "Install <code>Node.js</code> to enable LikeC4 support. You can also pre-install the language server with <code>npm install -g @likec4/lsp</code>.",
        NotificationType.WARNING
      )
      .setIcon(LikeC4Icons.LikeC4)

    notification.addAction(NotificationAction.createSimpleExpiring("Install with npm") {
      val result = Messages.showYesNoDialog(
        project,
        "Run \"$installCommand\"?",
        "Install LikeC4 Language Server",
        Messages.getQuestionIcon()
      )
      if (result == Messages.YES) {
        installLanguageServer(project)
      }
    })

    notification.addAction(NotificationAction.createSimpleExpiring("Copy install command") {
      CopyPasteManager.getInstance().setContents(StringSelection(installCommand))
    })

    notification.notify(project)
  }

  private fun installLanguageServer(project: Project) {
    ApplicationManager.getApplication().executeOnPooledThread {
      val (message, details, type) = try {
        val output = ExecUtil.execAndGetOutput(buildInstallCommandLine())
        if (output.exitCode == 0) {
          Triple("LikeC4 language server installed.", output.stdout, NotificationType.INFORMATION)
        } else {
          Triple(
            "Failed to install LikeC4 language server (exit code ${output.exitCode}).",
            output.stderr.ifBlank { output.stdout },
            NotificationType.ERROR
          )
        }
      } catch (exception: ExecutionException) {
        Triple(
          "Failed to install LikeC4 language server.",
          exception.localizedMessage ?: "npm is not available or failed to run.",
          NotificationType.ERROR
        )
      }

      NotificationGroupManager.getInstance()
        .getNotificationGroup("LikeC4")
        .createNotification(message, details, type)
        .setIcon(LikeC4Icons.LikeC4)
        .notify(project)
    }
  }

  private fun buildInstallCommandLine(): GeneralCommandLine {
    val baseCommand = listOf("npm", "install", "-g", "@likec4/lsp")
    val commandLine = if (SystemInfo.isWindows) {
      GeneralCommandLine("cmd.exe", "/c").withParameters(baseCommand)
    } else {
      GeneralCommandLine(baseCommand)
    }
    return commandLine.withParentEnvironmentType(ParentEnvironmentType.CONSOLE)
  }
}
