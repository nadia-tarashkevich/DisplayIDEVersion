package com.github.nadiatarashkevich.displayideversion.widgets

import com.github.nadiatarashkevich.displayideversion.MyBundle
import com.intellij.openapi.application.ApplicationInfo
import com.intellij.openapi.project.Project
import com.intellij.openapi.wm.StatusBarWidget
import com.intellij.openapi.wm.StatusBarWidgetFactory
import com.intellij.openapi.util.Disposer
import com.intellij.openapi.ide.CopyPasteManager
import java.awt.datatransfer.StringSelection
import com.intellij.util.Consumer
import java.awt.event.MouseEvent
import com.intellij.notification.NotificationGroupManager
import com.intellij.notification.NotificationType

class IDEVersionStatusBarWidgetFactory : StatusBarWidgetFactory {
    override fun getId(): String = "IDEVersionStatusBarWidget"

    override fun getDisplayName(): String = MyBundle.message("widget.display.name")

    override fun isAvailable(project: Project): Boolean = true

    override fun createWidget(project: Project): StatusBarWidget = IDEVersionStatusBarWidget()

    override fun disposeWidget(widget: StatusBarWidget) {
        Disposer.dispose(widget)
    }

    override fun canBeEnabledOn(statusBar: com.intellij.openapi.wm.StatusBar): Boolean = true
}

class IDEVersionStatusBarWidget : StatusBarWidget, StatusBarWidget.TextPresentation {
    override fun ID(): String = "IDEVersionStatusBarWidget"

    override fun getPresentation(): StatusBarWidget.WidgetPresentation = this

    override fun install(statusBar: com.intellij.openapi.wm.StatusBar) {}

    override fun dispose() {}

    override fun getText(): String {
        val appInfo = ApplicationInfo.getInstance()
        return "${appInfo.versionName} ${appInfo.fullVersion}"
    }

    override fun getClickConsumer(): Consumer<MouseEvent> {
        return Consumer {
            val textToCopy = getText()
            CopyPasteManager.getInstance().setContents(StringSelection(textToCopy))
            NotificationGroupManager.getInstance()
                .getNotificationGroup("IDE Version Notifications")
                .createNotification(MyBundle.message("notification.title.version.copied"), textToCopy, NotificationType.INFORMATION)
                .notify(null)
        }
    }

    override fun getTooltipText(): String {
        val appInfo = ApplicationInfo.getInstance()
        return MyBundle.message("tooltip.build.info", appInfo.build.asString(), System.getProperty("java.runtime.version"))
    }

    override fun getAlignment(): Float = 0.5f
}
