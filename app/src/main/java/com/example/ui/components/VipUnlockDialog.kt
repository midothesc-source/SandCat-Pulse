package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.ArabicMicroStyle
import com.example.ui.theme.SandcatTheme

@Composable
fun VipUnlockDialog(
    isVipUnlocked: Boolean,
    isError: Boolean,
    onCodeChanged: () -> Unit,
    onSubmitCode: (String) -> Unit,
    onLockVipReset: () -> Unit,
    onDismiss: () -> Unit,
) {
    var codeInput by rememberSaveable { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(24.dp),
        icon = {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (isVipUnlocked) {
                    SandcatTheme.extended.successBg
                } else {
                    MaterialTheme.colorScheme.primaryContainer
                },
                border = BorderStroke(
                    width = 1.dp,
                    color = if (isVipUnlocked) {
                        SandcatTheme.extended.successAccent.copy(alpha = 0.7f)
                    } else {
                        SandcatTheme.extended.accentBorder
                    },
                ),
            ) {
                Icon(
                    imageVector = if (isVipUnlocked) Icons.Rounded.CheckCircle else Icons.Rounded.WorkspacePremium,
                    contentDescription = null,
                    tint = if (isVipUnlocked) {
                        SandcatTheme.extended.successAccent
                    } else {
                        MaterialTheme.colorScheme.primary
                    },
                    modifier = Modifier
                        .padding(12.dp)
                        .size(28.dp),
                )
            }
        },
        title = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = stringResource(
                        if (isVipUnlocked) R.string.vip_modal_active_title else R.string.vip_modal_title
                    ),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                ArabicSubtitle(
                    text = stringResource(
                        if (isVipUnlocked) R.string.vip_modal_active_ar else R.string.vip_modal_subtitle_ar
                    ),
                    color = if (isVipUnlocked) {
                        SandcatTheme.extended.successAccent
                    } else {
                        MaterialTheme.colorScheme.primary
                    },
                    style = ArabicMicroStyle,
                    maxLines = 2,
                )
            }
        },
        text = {
            if (isVipUnlocked) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(
                        text = stringResource(R.string.vip_modal_active_desc),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    OutlinedButton(
                        onClick = {
                            codeInput = ""
                            onLockVipReset()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("vip_reset_lock_button"),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, SandcatTheme.extended.dangerAccent.copy(alpha = 0.55f)),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = SandcatTheme.extended.dangerAccent,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.vip_reset_lock_cta),
                            style = MaterialTheme.typography.labelLarge,
                            color = SandcatTheme.extended.dangerAccent,
                        )
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = stringResource(R.string.vip_modal_desc),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    OutlinedTextField(
                        value = codeInput,
                        onValueChange = {
                            codeInput = it
                            if (isError) onCodeChanged()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("vip_code_input"),
                        singleLine = true,
                        isError = isError,
                        label = { Text(stringResource(R.string.vip_code_label)) },
                        placeholder = { Text(stringResource(R.string.vip_code_placeholder)) },
                        supportingText = {
                            Text(
                                text = if (isError) {
                                    stringResource(R.string.vip_code_invalid)
                                } else {
                                    stringResource(R.string.vip_code_hint)
                                },
                                color = if (isError) {
                                    SandcatTheme.extended.dangerAccent
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                            )
                        },
                        shape = RoundedCornerShape(14.dp),
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Characters,
                            imeAction = ImeAction.Done,
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = { onSubmitCode(codeInput) }
                        ),
                    )
                }
            }
        },
        confirmButton = {
            if (isVipUnlocked) {
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("vip_done_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                ) {
                    Text(
                        text = stringResource(R.string.vip_done_cta),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    )
                }
            } else {
                Button(
                    onClick = { onSubmitCode(codeInput) },
                    modifier = Modifier.testTag("vip_confirm_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LockOpen,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = stringResource(R.string.vip_confirm_cta),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        )
                    }
                }
            }
        },
        dismissButton = {
            if (!isVipUnlocked) {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("vip_cancel_button"),
                ) {
                    Text(stringResource(R.string.vip_cancel_cta))
                }
            }
        },
    )
}
