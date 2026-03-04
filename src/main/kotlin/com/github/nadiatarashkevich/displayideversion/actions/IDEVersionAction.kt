package com.github.nadiatarashkevich.displayideversion.actions

import com.github.nadiatarashkevich.displayideversion.MyBundle
import com.github.nadiatarashkevich.displayideversion.widgets.IDEVersionStatusBarWidget
import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.Presentation
import com.intellij.openapi.actionSystem.ex.CustomComponentAction
import com.intellij.openapi.application.ApplicationInfo
import com.intellij.ui.components.JBLabel
import com.intellij.util.ui.JBUI
import javax.swing.JComponent
import com.intellij.openapi.ide.CopyPasteManager
import java.awt.datatransfer.StringSelection
import com.intellij.notification.NotificationGroupManager
import com.intellij.notification.NotificationType
import java.awt.event.MouseAdapter
import java.awt.event.MouseEvent

class IDEVersionAction : AnAction(), CustomComponentAction {
    override fun getActionUpdateThread(): ActionUpdateThread = ActionUpdateThread.BGT

    override fun actionPerformed(e: AnActionEvent) {
        copyToClipboard(e.project)
    }

    override fun update(e: AnActionEvent) {
        val appInfo = ApplicationInfo.getInstance()
        e.presentation.text = "${appInfo.versionName} ${appInfo.fullVersion}"
        e.presentation.description = IDEVersionStatusBarWidget().getTooltipText()
    }

    override fun createCustomComponent(presentation: Presentation, place: String): JComponent {
        @Suppress("DialogTitleCapitalization")
        val label = JBLabel(presentation.text)
        return label.apply {
            border = JBUI.Borders.empty(0, 4)
            toolTipText = presentation.description
            addMouseListener(object : MouseAdapter() {
                override fun mouseClicked(e: MouseEvent) {
                    copyToClipboard(null)
                }
            })
        }
    }

    private fun copyToClipboard(project: com.intellij.openapi.project.Project?) {
        val appInfo = ApplicationInfo.getInstance()
        val textToCopy = "${appInfo.versionName} ${appInfo.fullVersion}"
        CopyPasteManager.getInstance().setContents(StringSelection(textToCopy))
        NotificationGroupManager.getInstance()
            .getNotificationGroup("IDE Version Notifications")
            .createNotification(MyBundle.message("notification.title.version.copied"), textToCopy, NotificationType.INFORMATION)
            .notify(project ?: com.intellij.openapi.project.ProjectManager.getInstance().openProjects.firstOrNull())
    }
}
