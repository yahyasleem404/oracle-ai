package com.yahyasleem.oracle.app

import android.content.Context
import android.os.Build
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.yahyasleem.oracle.AppIdentity
import androidx.room.Room
import com.yahyasleem.oracle.data.ai.AndroidAiSettingsStore
import com.yahyasleem.oracle.data.ai.OpenRouterProvider
import com.yahyasleem.oracle.data.conversation.ConversationRepositoryImpl
import com.yahyasleem.oracle.data.conversation.MIGRATION_1_2
import com.yahyasleem.oracle.data.conversation.MIGRATION_2_3
import com.yahyasleem.oracle.data.memory.MemoryRepositoryImpl
import com.yahyasleem.oracle.data.conversation.OracleDatabase
import com.yahyasleem.oracle.domain.ai.AiProvider
import com.yahyasleem.oracle.domain.ai.ApiKeyStore
import com.yahyasleem.oracle.domain.ai.SelectedModelStore
import com.yahyasleem.oracle.domain.conversation.ConversationRepository
import com.yahyasleem.oracle.domain.memory.MemoryRepository
import com.yahyasleem.oracle.domain.terminal.TerminalEngine
import com.yahyasleem.oracle.domain.terminal.TerminalRegistry
import com.yahyasleem.oracle.domain.terminal.TerminalRuntimeInfo
import com.yahyasleem.oracle.feature.screens.CoreViewModel
import com.yahyasleem.oracle.feature.screens.SystemsViewModel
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
    val aiProvider: AiProvider,
    val apiKeyStore: ApiKeyStore,
    val selectedModelStore: SelectedModelStore,
    val conversationRepository: ConversationRepository,
    val memoryRepository: MemoryRepository,
) {
    val terminalEngine: TerminalEngine = TerminalEngine(TerminalRegistry(terminalRuntimeInfo))

    val coreViewModelFactory: ViewModelProvider.Factory = viewModelFactory {
        initializer {
            CoreViewModel(
                provider = aiProvider,
                apiKeyStore = apiKeyStore,
                selectedModelStore = selectedModelStore,
                conversationRepository = conversationRepository,
                savedStateHandle = createSavedStateHandle(),
                approvedMemories = { memoryRepository.retrieveApproved(limit = 20) },
                saveMemoryCandidate = { content, category, conversationId, messageId ->
                    memoryRepository.saveCandidate(
                        content = content,
                        category = category,
                        origin = com.yahyasleem.oracle.domain.memory.MemoryOrigin.USER_SUBMITTED,
                        sourceConversationId = conversationId,
                        sourceMessageId = messageId,
                    )
                },
            )
        }
    }

    val systemsViewModelFactory: ViewModelProvider.Factory = viewModelFactory {
        initializer {
            SystemsViewModel(
                provider = aiProvider,
                apiKeyStore = apiKeyStore,
                selectedModelStore = selectedModelStore,
                memoryRepository = memoryRepository,
            )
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
            val settingsStore = AndroidAiSettingsStore(context.applicationContext)
            val database = Room.databaseBuilder(
                context.applicationContext,
                OracleDatabase::class.java,
                OracleDatabase.DATABASE_NAME,
            )
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                .build()
            return OracleAppContainer(
                terminalRuntimeInfo = runtime,
                aiProvider = OpenRouterProvider(),
                apiKeyStore = settingsStore,
                selectedModelStore = settingsStore,
                conversationRepository = ConversationRepositoryImpl(database.conversationDao()),
                memoryRepository = MemoryRepositoryImpl(database.memoryDao()),
            )
        }
    }
}
