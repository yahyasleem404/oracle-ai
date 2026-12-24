package com.yahyasleem.oracle.app

import android.content.Context
import android.os.Build
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.yahyasleem.oracle.AppIdentity
import com.yahyasleem.oracle.domain.terminal.TerminalEngine
import com.yahyasleem.oracle.domain.terminal.TerminalRegistry
import com.yahyasleem.oracle.domain.terminal.TerminalRuntimeInfo
import com.yahyasleem.oracle.feature.screens.CoreViewModel
import com.yahyasleem.oracle.feature.screens.TerminalViewModel

/**
 * Explicit application-level dependency graph.
 *
 * Application-scoped values are constructed here rather than in composables.
 * ViewModels receive their dependencies through the factories below and own
 * only screen state; no mutable global service locator is used.
 */
class OracleAppContainer(
    val terminalRuntimeInfo: TerminalRuntimeInfo,
) {
    val terminalEngine: TerminalEngine = TerminalEngine(TerminalRegistry(terminalRuntimeInfo))

    val coreViewModelFactory: ViewModelProvider.Factory = viewModelFactory {
        initializer {
            CoreViewModel(savedStateHandle = createSavedStateHandle())
        }
    }

    val terminalViewModelFactory: ViewModelProvider.Factory = viewModelFactory {
        initializer {
            TerminalViewModel(
                engine = terminalEngine,
                savedStateHandle = createSavedStateHandle(),
            )
        }
    }

    companion object {
        fun fromContext(context: Context): OracleAppContainer {
            val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
            val runtime = TerminalRuntimeInfo(
                appName = AppIdentity.APP_NAME,
                applicationId = context.packageName,
                versionName = packageInfo.versionName ?: "unknown",
                versionCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    packageInfo.longVersionCode.toInt()
                } else {
                    @Suppress("DEPRECATION") packageInfo.versionCode
                },
            )
            return OracleAppContainer(runtime)
        }
    }
}
