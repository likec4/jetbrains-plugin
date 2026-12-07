package likec4.plugin.lsp

import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.platform.lsp.api.LspClient
import com.intellij.platform.lsp.api.LspIntegrationProvider
import com.intellij.platform.lsp.api.LspIntegrationProvider.LspClientStarter
import com.intellij.platform.lsp.api.lsWidget.LspClientWidgetItem
import likec4.plugin.icon.LikeC4Icons

class LikeC4LspIntegrationProvider : LspIntegrationProvider {
  override fun fileOpened(project: Project, file: VirtualFile, clientStarter: LspClientStarter) {
    if (!LikeC4LspClientDescriptor.isSupportedFile(file)) return

    try {
      if (!LikeC4LanguageServerInstaller.ensureAvailable(project)) return
    } catch (e: Exception) {
      e.printStackTrace()
    }

    clientStarter.ensureClientStarted(LikeC4LspClientDescriptor(project))
  }

  override fun createWidgetItem(lspClient: LspClient, currentFile: VirtualFile?) =
    LspClientWidgetItem(lspClient, currentFile, LikeC4Icons.LikeC4)
}
