package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sms.ContactInfo
import com.example.ui.components.IosAvatar
import com.example.ui.components.IosInsetDivider
import com.example.ui.theme.LocalAppStrings
import com.example.ui.theme.LocalIosColors
import kotlin.math.abs

@Composable
fun NewMessageScreen(
    contacts: List<ContactInfo>,
    hasContactsPermission: Boolean,
    onQueryChange: (String) -> Unit,
    onSelectRecipient: (address: String, name: String?) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler { onBack() }

    val colors = LocalIosColors.current
    val strings = LocalAppStrings.current
    var recipientInput by remember { mutableStateOf("") }

    val looksLikePhone = remember(recipientInput) {
        val stripped = recipientInput.trim().replace(Regex("[\\s\\-()+]"), "")
        stripped.length >= 3 && stripped.all { it.isDigit() }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter)
                .navigationBarsPadding(),
        ) {
            // Top Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.barBackground)
                    .windowInsetsPadding(WindowInsets.statusBars),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Spacer(Modifier.width(56.dp))
                    Text(
                        text = strings.newMessage,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.label,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(onClick = onBack, modifier = Modifier.testTag("new_message_cancel")) {
                        Text(strings.cancel, color = colors.accentBlue, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Normal))
                    }
                }
                HorizontalDivider(thickness = 0.5.dp, color = colors.separator)
            }

            // "To:" field
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.background)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = strings.toLabel,
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.secondaryLabel,
                )
                Spacer(Modifier.width(8.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (recipientInput.isEmpty()) {
                        Text(
                            text = strings.enterPhoneOrContact,
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.tertiaryLabel,
                        )
                    }
                    BasicTextField(
                        value = recipientInput,
                        onValueChange = {
                            recipientInput = it
                            onQueryChange(it)
                        },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = colors.label),
                        cursorBrush = SolidColor(colors.accentBlue),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                        keyboardActions = KeyboardActions(
                            onGo = {
                                if (recipientInput.isNotBlank()) {
                                    onSelectRecipient(recipientInput.trim(), null)
                                }
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("new_message_to_input"),
                    )
                }
            }
            HorizontalDivider(thickness = 0.5.dp, color = colors.separator)

            LazyColumn(modifier = Modifier.weight(1f)) {
                if (looksLikePhone) {
                    item(key = "direct_number") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectRecipient(recipientInput.trim(), null) }
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(colors.accentBlue),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Rounded.Send, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = "${strings.useNumberPrefix} ${recipientInput.trim()}",
                                style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp),
                                color = colors.accentBlue,
                            )
                        }
                        IosInsetDivider(startPadding = 68.dp)
                    }
                }

                if (!hasContactsPermission && contacts.isEmpty()) {
                    item(key = "hint") {
                        Text(
                            text = strings.contactsPermissionHint,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.secondaryLabel,
                            modifier = Modifier.padding(20.dp),
                        )
                    }
                }

                items(
                    items = contacts,
                    key = { "${it.name}_${it.phoneNumber}" },
                ) { contact ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectRecipient(contact.phoneNumber, contact.name) }
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IosAvatar(
                            name = contact.name.ifBlank { contact.phoneNumber },
                            photoUri = contact.photoUri,
                            colorIndex = abs(contact.phoneNumber.hashCode()),
                            size = 42.dp,
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = contact.name.ifBlank { contact.phoneNumber },
                                style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp),
                                color = colors.label,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = if (contact.label.isNotBlank()) "${contact.label} · ${contact.phoneNumber}" else contact.phoneNumber,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.secondaryLabel,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    IosInsetDivider(startPadding = 70.dp)
                }
            }
        }
    }
}
