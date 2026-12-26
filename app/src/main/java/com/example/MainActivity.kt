package com.example

import android.Manifest
import android.app.role.RoleManager
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Telephony
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sms.SmsNotificationHelper
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.ContactInfoScreen
import com.example.ui.screens.ConversationsScreen
import com.example.ui.screens.FiltersScreen
import com.example.ui.screens.NewMessageScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.TOMessagesTheme
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.MessagesViewModel

class MainActivity : ComponentActivity() {
    private var vmRef: MessagesViewModel? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as TOMessagesApp
        val factory = MessagesViewModel.Factory(app.container)

        setContent {
            val vm: MessagesViewModel = viewModel(factory = factory)
            vmRef = vm

            val context = LocalContext.current
            val prefs by vm.preferences.collectAsStateWithLifecycle()
            val screen by vm.currentScreen.collectAsStateWithLifecycle()
            val conversations by vm.conversations.collectAsStateWithLifecycle()
            val activeMessages by vm.activeMessages.collectAsStateWithLifecycle()
            val activeThreadMeta by vm.activeThreadMeta.collectAsStateWithLifecycle()
            val searchQuery by vm.searchQuery.collectAsStateWithLifecycle()
            val filter by vm.filter.collectAsStateWithLifecycle()
            val hasSmsPerms by vm.hasSmsPermissions.collectAsStateWithLifecycle()
            val hasContactsPerm by vm.hasContactsPermission.collectAsStateWithLifecycle()
            val isDefaultSms by vm.isDefaultSmsApp.collectAsStateWithLifecycle()
            val activeSims by vm.activeSims.collectAsStateWithLifecycle()
            val defaultSmsSubId by vm.defaultSmsSubId.collectAsStateWithLifecycle()
            val contactResults by vm.contactSearchResults.collectAsStateWithLifecycle()
            val activeEffect by vm.activeEffect.collectAsStateWithLifecycle()
            val sendError by vm.sendError.collectAsStateWithLifecycle()
            val isConversationsLoaded by vm.isConversationsLoaded.collectAsStateWithLifecycle()
            val isMessagesLoaded by vm.isMessagesLoaded.collectAsStateWithLifecycle()

            val permissionsLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestMultiplePermissions()
            ) {
                vm.refreshPermissionsAndRole()
            }

            val roleLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.StartActivityForResult()
            ) {
                vm.refreshPermissionsAndRole()
            }

            val requestAllPermissions = {
                val list = mutableListOf(
                    Manifest.permission.READ_SMS,
                    Manifest.permission.SEND_SMS,
                    Manifest.permission.RECEIVE_SMS,
                    Manifest.permission.READ_CONTACTS,
                    Manifest.permission.READ_PHONE_STATE,
                )
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    list.add(Manifest.permission.POST_NOTIFICATIONS)
                }
                permissionsLauncher.launch(list.toTypedArray())
            }

            val requestDefaultSmsRole = {
                try {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        val rm = getSystemService(RoleManager::class.java)
                        if (rm != null && rm.isRoleAvailable(RoleManager.ROLE_SMS) && !rm.isRoleHeld(RoleManager.ROLE_SMS)) {
                            roleLauncher.launch(rm.createRequestRoleIntent(RoleManager.ROLE_SMS))
                        }
                    } else {
                        val intent = Intent(Telephony.Sms.Intents.ACTION_CHANGE_DEFAULT).apply {
                            putExtra(Telephony.Sms.Intents.EXTRA_PACKAGE_NAME, packageName)
                        }
                        roleLauncher.launch(intent)
                    }
                } catch (_: Exception) {
                }
            }

            LaunchedEffect(Unit) {
                handleIncomingIntent(intent, vm)
            }

            LaunchedEffect(sendError) {
                sendError?.let {
                    Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
                    vm.clearSendError()
                }
            }

            TOMessagesTheme(
                themeMode = prefs.themeMode,
                language = prefs.language,
            ) {
                Crossfade(
                    targetState = screen,
                    animationSpec = tween(180),
                    label = "screen_crossfade",
                ) { current ->
                    when (current) {
                        is AppScreen.Conversations -> {
                            ConversationsScreen(
                                conversations = conversations,
                                isLoaded = isConversationsLoaded,
                                searchQuery = searchQuery,
                                filter = filter,
                                hasSmsPermissions = hasSmsPerms,
                                isDefaultSmsApp = isDefaultSms,
                                onSearchChange = vm::setSearchQuery,
                                onFilterChange = vm::setFilter,
                                onOpenFilters = vm::openFilters,
                                onConversationClick = { item ->
                                    vm.openConversation(item.threadId, item.address, item.displayName, context)
                                },
                                onNewMessage = vm::openNewMessage,
                                onOpenSettings = vm::openSettings,
                                onRequestPermissions = requestAllPermissions,
                                onRequestDefaultSms = requestDefaultSmsRole,
                                onTogglePin = { vm.togglePin(it.threadId, it.address) },
                                onToggleMute = { vm.toggleMute(it.threadId, it.address) },
                                onDeleteThread = { vm.deleteThread(it.threadId) },
                                onDeleteMultiple = vm::deleteThreads,
                                onMarkRead = vm::markThreadRead,
                            )
                        }

                        is AppScreen.Filters -> {
                            FiltersScreen(
                                conversations = conversations,
                                onSelectFilter = vm::selectFilterFromHub,
                                onOpenSettings = vm::openSettings,
                                onBack = vm::navigateBack,
                            )
                        }

                        is AppScreen.Chat -> {
                            val convo = conversations.firstOrNull { it.threadId == current.threadId }
                            ChatScreen(
                                threadId = current.threadId,
                                address = current.address,
                                displayName = convo?.displayName ?: current.initialName ?: current.address,
                                photoUri = convo?.photoUri,
                                colorIndex = convo?.colorIndex ?: kotlin.math.abs(current.address.hashCode()),
                                messages = activeMessages,
                                isLoaded = isMessagesLoaded,
                                initialDraft = activeThreadMeta?.draftText ?: convo?.draftText.orEmpty(),
                                globalBubbleStyle = prefs.bubbleStyle,
                                threadBubbleOverride = activeThreadMeta?.bubbleStyleOverride ?: convo?.bubbleStyleOverride,
                                activeSims = activeSims,
                                defaultSmsSubId = defaultSmsSubId,
                                preferredSubId = activeThreadMeta?.preferredSubId ?: convo?.preferredSubId ?: -1,
                                activeEffect = activeEffect,
                                onClearEffect = vm::clearActiveEffect,
                                onBack = vm::navigateBack,
                                onOpenContactInfo = {
                                    vm.openContactInfo(current.threadId, current.address)
                                },
                                onSendMessage = { body, subId, replyTo, effect ->
                                    vm.sendMessage(
                                        address = current.address,
                                        body = body,
                                        threadId = current.threadId,
                                        subId = subId,
                                        replyToMessageId = replyTo?.id,
                                        replyToPreview = replyTo?.body,
                                        effect = effect,
                                    )
                                },
                                onSaveDraft = { draft -> vm.saveDraft(current.threadId, current.address, draft) },
                                onSelectSim = { subId -> vm.setPreferredSim(current.threadId, current.address, subId) },
                                onReactMessage = { msg, emoji -> vm.toggleReaction(msg.id, current.threadId, emoji) },
                                onDeleteMessage = { msg -> vm.deleteMessage(msg.id) },
                            )
                        }

                        is AppScreen.NewMessage -> {
                            NewMessageScreen(
                                contacts = contactResults,
                                hasContactsPermission = hasContactsPerm,
                                onQueryChange = vm::searchContacts,
                                onSelectRecipient = { addr, name ->
                                    vm.openConversationByAddress(addr, name, context)
                                },
                                onBack = vm::navigateBack,
                            )
                        }

                        is AppScreen.ContactInfoView -> {
                            val convo = conversations.firstOrNull { it.threadId == current.threadId }
                            ContactInfoScreen(
                                displayName = convo?.displayName ?: current.address,
                                address = current.address,
                                photoUri = convo?.photoUri,
                                colorIndex = convo?.colorIndex ?: kotlin.math.abs(current.address.hashCode()),
                                isPinned = convo?.isPinned ?: false,
                                isMuted = convo?.isMuted ?: false,
                                globalBubbleStyle = prefs.bubbleStyle,
                                bubbleStyleOverride = activeThreadMeta?.bubbleStyleOverride ?: convo?.bubbleStyleOverride,
                                onBack = vm::navigateBack,
                                onTogglePin = { vm.togglePin(current.threadId, current.address) },
                                onToggleMute = { vm.toggleMute(current.threadId, current.address) },
                                onSetBubbleOverride = { style ->
                                    vm.setThreadBubbleOverride(current.threadId, current.address, style)
                                },
                                onDeleteThread = { vm.deleteThread(current.threadId, returnHome = true) },
                            )
                        }

                        is AppScreen.Settings -> {
                            SettingsScreen(
                                preferences = prefs,
                                isDefaultSmsApp = isDefaultSms,
                                onRequestDefaultSms = requestDefaultSmsRole,
                                onLanguageChange = vm::setLanguage,
                                onThemeModeChange = vm::setThemeMode,
                                onBubbleStyleChange = vm::setBubbleStyle,
                                onSoundsEnabledChange = vm::setSoundsEnabled,
                                onHapticsEnabledChange = vm::setHapticsEnabled,
                                onReceiveChimeChange = vm::setReceiveChime,
                                onCustomSendSoundPicked = vm::setCustomSendSound,
                                onCustomReceiveSoundPicked = vm::setCustomReceiveSound,
                                onPreviewSendSound = { vm.soundManager.playSendSound() },
                                onPreviewReceiveSound = { vm.soundManager.playReceiveSound() },
                                onResetCustomSounds = vm::resetCustomSounds,
                                onDeliveryReportsChange = vm::setDeliveryReportsEnabled,
                                onBack = vm::navigateBack,
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        com.example.sms.ActiveChatTracker.isAppInForeground = true
        vmRef?.refreshPermissionsAndRole()
    }

    override fun onPause() {
        super.onPause()
        com.example.sms.ActiveChatTracker.isAppInForeground = false
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        vmRef?.let { handleIncomingIntent(intent, it) }
    }

    private fun handleIncomingIntent(intent: Intent?, vm: MessagesViewModel) {
        if (intent == null) return
        val threadId = intent.getLongExtra(SmsNotificationHelper.EXTRA_THREAD_ID, -1L)
        val extraAddr = intent.getStringExtra(SmsNotificationHelper.EXTRA_ADDRESS)
        if (threadId >= 0L && !extraAddr.isNullOrBlank()) {
            vm.openConversation(threadId, extraAddr, context = this)
            return
        }
        val scheme = intent.data?.scheme?.lowercase()
        if (scheme == "sms" || scheme == "smsto" || scheme == "mms" || scheme == "mmsto") {
            val rawPart = intent.data?.schemeSpecificPart.orEmpty()
            val number = rawPart.substringBefore("?").trim()
            val prefillBody = intent.getStringExtra("sms_body")
                ?: intent.getStringExtra(Intent.EXTRA_TEXT)
                ?: rawPart.substringAfter("body=", "").takeIf { it.isNotBlank() }?.let { android.net.Uri.decode(it) }
            if (number.isNotBlank()) {
                if (!prefillBody.isNullOrBlank()) {
                    val existing = vm.conversations.value.firstOrNull { it.address == number }
                    if (existing != null) vm.saveDraft(existing.threadId, number, prefillBody)
                }
                vm.openConversationByAddress(number, context = this)
            }
        }
    }
}
