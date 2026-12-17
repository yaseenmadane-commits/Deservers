package com.example.ui.components

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.DocumentReadinessState
import com.example.ui.theme.BlockedCoral
import com.example.ui.theme.BlockedCoralBg
import com.example.ui.theme.EligibleGreen
import com.example.ui.theme.EligibleGreenBg
import com.example.ui.theme.RenewalAmber
import com.example.ui.theme.RenewalAmberBg
import java.util.Calendar

@Composable
fun ReadinessVaultCard(
    state: DocumentReadinessState,
    onUpdateState: (DocumentReadinessState) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    var showEditIdsDialog by remember { mutableStateOf(false) }

    val currentYear = Calendar.getInstance().get(Calendar.YEAR)
    val percent = state.readinessPercent()
    val completed = state.completedCheckpointsCount()
    val expired = state.isIncomeExpired(currentYear)
    val expiringSoon = state.isIncomeExpiringSoon(currentYear)
    val savedIds = state.savedIdEntries()

    ElevatedCard(
        shape = MaterialTheme.shapes.large,
        modifier = modifier
            .fillMaxWidth()
            .testTag("readiness_vault_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.VerifiedUser,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Column {
                        Text(
                            text = "Document Readiness Vault",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "$completed / 5 core Karnataka & NSP checks ready",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = when {
                        percent == 100 && !expired -> EligibleGreenBg
                        expired -> BlockedCoralBg
                        else -> MaterialTheme.colorScheme.primaryContainer
                    }
                ) {
                    Text(
                        text = "$percent%",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = when {
                            percent == 100 && !expired -> EligibleGreen
                            expired -> BlockedCoral
                            else -> MaterialTheme.colorScheme.primary
                        },
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            LinearProgressIndicator(
                progress = { (percent / 100f).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50))
            )

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = when {
                    expired -> BlockedCoralBg
                    expiringSoon -> RenewalAmberBg
                    percent == 100 -> EligibleGreenBg
                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                },
                border = BorderStroke(
                    1.dp,
                    when {
                        expired -> BlockedCoral.copy(alpha = 0.35f)
                        expiringSoon -> RenewalAmber.copy(alpha = 0.35f)
                        else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                    }
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = state.nextActionHint(currentYear),
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                    color = when {
                        expired -> BlockedCoral
                        expiringSoon -> RenewalAmber
                        percent == 100 -> EligibleGreen
                        else -> MaterialTheme.colorScheme.onSurface
                    },
                    modifier = Modifier.padding(10.dp)
                )
            }

            VaultCheckRow(
                label = "RD Caste Certificate (Permanent on Kutumba/SSP)",
                checked = state.rdCasteReady,
                tag = "vault_rd_caste",
                onCheckedChange = { onUpdateState(state.copy(rdCasteReady = it)) }
            )

            VaultCheckRow(
                label = "RD Income Certificate (Valid 5 Years from Issue)",
                checked = state.rdIncomeReady,
                tag = "vault_rd_income",
                onCheckedChange = { onUpdateState(state.copy(rdIncomeReady = it)) }
            )

            if (state.rdIncomeReady) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "RD Income Issued Year (Expires ${state.incomeExpiryYear()}):",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (expired) BlockedCoral else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        (2020..currentYear).forEach { yr ->
                            FilterChip(
                                selected = state.rdIncomeIssuedYear == yr,
                                onClick = { onUpdateState(state.copy(rdIncomeIssuedYear = yr)) },
                                label = { Text("$yr") }
                            )
                        }
                    }
                }
            }

            VaultCheckRow(
                label = "Aadhaar-NPCI Bank Seeding Active (Required for DBT)",
                checked = state.aadhaarNpciSeeded,
                tag = "vault_npci_seeding",
                onCheckedChange = { onUpdateState(state.copy(aadhaarNpciSeeded = it)) }
            )

            VaultCheckRow(
                label = "College e-Attestation / Nodal Officer Verification",
                checked = state.collegeEAttestationDone,
                tag = "vault_eattest",
                onCheckedChange = { onUpdateState(state.copy(collegeEAttestationDone = it)) }
            )

            VaultCheckRow(
                label = "NSP One-Time Registration (OTR) & Face Auth Done",
                checked = state.nspOtrDone,
                tag = "vault_nsp_otr",
                onCheckedChange = { onUpdateState(state.copy(nspOtrDone = it)) }
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "1-Tap Copy Portal & App IDs",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = if (savedIds.isEmpty()) {
                            "Save SSP, OTR & RD numbers locally for instant form fill"
                        } else {
                            "Tap any chip below to copy directly to clipboard"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                TextButton(
                    onClick = { showEditIdsDialog = true },
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("vault_edit_ids_button")
                ) {
                    Icon(
                        imageVector = if (savedIds.isEmpty()) Icons.Filled.Add else Icons.Filled.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (savedIds.isEmpty()) "Add IDs" else "Edit IDs")
                }
            }

            if (savedIds.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    savedIds.forEach { (label, value) ->
                        AssistChip(
                            onClick = {
                                clipboardManager.setText(AnnotatedString(value))
                                Toast.makeText(context, "Copied $label", Toast.LENGTH_SHORT).show()
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.ContentCopy,
                                    contentDescription = "Copy $label",
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = {
                                Text("$label: $value")
                            },
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                        )
                    }
                }
            }
        }
    }

    if (showEditIdsDialog) {
        EditPortalIdsDialog(
            state = state,
            onDismiss = { showEditIdsDialog = false },
            onSave = { updated ->
                onUpdateState(updated)
                showEditIdsDialog = false
            }
        )
    }
}

@Composable
private fun EditPortalIdsDialog(
    state: DocumentReadinessState,
    onDismiss: () -> Unit,
    onSave: (DocumentReadinessState) -> Unit
) {
    var sspId by remember(state) { mutableStateOf(state.sspStudentId) }
    var nspOtr by remember(state) { mutableStateOf(state.nspOtrId) }
    var rdCert by remember(state) { mutableStateOf(state.rdCertNumber) }
    var bankInfo by remember(state) { mutableStateOf(state.bankIfscLast4) }
    var collegeId by remember(state) { mutableStateOf(state.collegeEAttestId) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Saved Portal & Application IDs") },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 380.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Stored only on your device for 1-tap copying onto SSP, NSP, and KMDC portals.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = sspId,
                    onValueChange = { if (it.length <= 48) sspId = it },
                    label = { Text("SSP Student ID") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = nspOtr,
                    onValueChange = { if (it.length <= 48) nspOtr = it },
                    label = { Text("NSP OTR ID") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = rdCert,
                    onValueChange = { if (it.length <= 48) rdCert = it },
                    label = { Text("RD Caste / Income Cert No.") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = collegeId,
                    onValueChange = { if (it.length <= 48) collegeId = it },
                    label = { Text("College e-Attestation / AISHE ID") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = bankInfo,
                    onValueChange = { if (it.length <= 48) bankInfo = it },
                    label = { Text("Bank IFSC + Last 4 Digits") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        state.copy(
                            sspStudentId = sspId.trim(),
                            nspOtrId = nspOtr.trim(),
                            rdCertNumber = rdCert.trim(),
                            collegeEAttestId = collegeId.trim(),
                            bankIfscLast4 = bankInfo.trim()
                        )
                    )
                }
            ) {
                Text("Save IDs")
            }
        }
    )
}

@Composable
private fun VaultCheckRow(
    label: String,
    checked: Boolean,
    tag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .testTag(tag),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier
                .weight(1f)
                .padding(end = 8.dp)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}
