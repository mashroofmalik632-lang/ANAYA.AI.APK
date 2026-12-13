package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Shop
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.device.DeviceBridge
import com.example.model.CreatorPaymentConfig
import com.example.model.PaymentMethod
import com.example.model.PlanTier
import com.example.model.safeEnum
import com.example.ui.theme.CyanPulse
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianBase
import com.example.ui.theme.RoseGold
import com.example.viewmodel.AnayaViewModel
import com.example.viewmodel.StreamUiState

@Composable
fun PlansScreen(
    viewModel: AnayaViewModel,
    userEmail: String?,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val profile = (profileState as? StreamUiState.Success)?.data
    val activePlan = safeEnum(profile?.activePlan, PlanTier.FREE)
    val preferredPayment = safeEnum(profile?.preferredPayment, PaymentMethod.FREE_TIER)

    var checkoutPlan by remember { mutableStateOf<PlanTier?>(null) }
    var copiedBanner by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Text(
                text = "Plans & Payment Rails",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Choose Free Forever or set up EasyPaisa (03195198684), JazzCash, NayaPay, SadaPay, Pakistani Banks, Card, or Google Play.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Google Account Summary
        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(14.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(CyanPulse.copy(alpha = 0.16f))
                    ) {
                        Icon(Icons.Rounded.Person, contentDescription = null, tint = CyanPulse)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = profile?.displayName ?: "Signed-in User",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (!userEmail.isNullOrBlank()) {
                            Text(
                                text = userEmail,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Plan: ${activePlan.title} • Method: ${preferredPayment.label}",
                            style = MaterialTheme.typography.labelMedium,
                            color = EmeraldOnline
                        )
                    }
                    OutlinedButton(
                        onClick = onSignOut,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("sign_out_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Logout,
                            contentDescription = stringResource(R.string.sign_out),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.sign_out))
                    }
                }
            }
        }

        // Featured Creator EasyPaisa Account Card
        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.5.dp, EmeraldOnline.copy(alpha = 0.65f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("easypaisa_account_card")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(EmeraldOnline.copy(alpha = 0.18f))
                        ) {
                            Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = null, tint = EmeraldOnline)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "EasyPaisa Official Account",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldOnline
                            )
                            Text(
                                text = CreatorPaymentConfig.EASYPAISA_ACCOUNT,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Holder: ${CreatorPaymentConfig.ACCOUNT_HOLDER}",
                                style = MaterialTheme.typography.bodySmall,
                                color = CyanPulse
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            DeviceBridge.copyToClipboard(
                                context,
                                "EasyPaisa Account",
                                CreatorPaymentConfig.EASYPAISA_ACCOUNT
                            )
                            copiedBanner = true
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("copy_easypaisa_button")
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy EasyPaisa number", modifier = Modifier.size(16.dp), tint = EmeraldOnline)
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(if (copiedBanner) "Copied!" else "Copy", color = EmeraldOnline)
                    }
                }
            }
        }

        // Membership Plans
        items(PlanTier.entries, key = { it.name }) { plan ->
            val isCurrent = plan == activePlan
            val accent = when (plan) {
                PlanTier.FREE -> CyanPulse
                PlanTier.PLUS -> RoseGold
                PlanTier.PRO -> MaterialTheme.colorScheme.tertiary
            }
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(if (isCurrent) 1.5.dp else 1.dp, accent.copy(alpha = if (isCurrent) 0.85f else 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            Text(
                                text = plan.title,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = plan.priceDisplay,
                                style = MaterialTheme.typography.titleMedium,
                                color = accent
                            )
                        }
                        Surface(
                            color = accent.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = if (isCurrent) "Active" else plan.badge,
                                style = MaterialTheme.typography.labelMedium,
                                color = accent,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    plan.features.forEach { feat ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = feat,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = {
                            if (plan == PlanTier.FREE) {
                                viewModel.selectPlanAndPayment(PlanTier.FREE, PaymentMethod.FREE_TIER)
                            } else {
                                checkoutPlan = plan
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = accent,
                            contentColor = ObsidianBase
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("select_plan_${plan.name.lowercase()}")
                    ) {
                        Text(
                            text = if (plan == PlanTier.FREE) "Activate Starter Free" else "Subscribe via Wallets / Banks",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Supported Payment Methods Overview
        item {
            Text(
                text = "Supported Payment Rails",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    PaymentRailRow(Icons.Rounded.AccountBalanceWallet, "EasyPaisa", "${CreatorPaymentConfig.EASYPAISA_ACCOUNT} (${CreatorPaymentConfig.ACCOUNT_HOLDER}) • Instant Pakistani wallet")
                    PaymentRailRow(Icons.Rounded.AccountBalanceWallet, "JazzCash", "Mobile wallet & MPIN checkout (Pakistan)")
                    PaymentRailRow(Icons.Rounded.AccountBalanceWallet, "NayaPay", "Instant NayaPay wallet & Raast ID payments")
                    PaymentRailRow(Icons.Rounded.AccountBalanceWallet, "SadaPay", "Zero-fee SadaPay mobile wallet & IBAN")
                    PaymentRailRow(Icons.Rounded.AccountBalance, "Pakistani Banks & Raast", "HBL, Meezan Bank, UBL, Bank Alfalah, MCB & Raast IBAN")
                    PaymentRailRow(Icons.Rounded.CreditCard, "International Card", "Visa, Mastercard & global debit/credit cards")
                    PaymentRailRow(Icons.Rounded.Shop, "Google Play Billing", "Native Play Store subscription management")
                }
            }
        }
    }

    checkoutPlan?.let { targetPlan ->
        PaymentCheckoutDialog(
            plan = targetPlan,
            initialMethod = if (preferredPayment == PaymentMethod.FREE_TIER) PaymentMethod.EASYPAISA else preferredPayment,
            onDismiss = { checkoutPlan = null },
            onConfirm = { method, ref ->
                viewModel.selectPlanAndPayment(targetPlan, method, ref)
                checkoutPlan = null
            }
        )
    }
}

@Composable
private fun PaymentRailRow(icon: ImageVector, title: String, subtitle: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = RoseGold, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun PaymentCheckoutDialog(
    plan: PlanTier,
    initialMethod: PaymentMethod,
    onDismiss: () -> Unit,
    onConfirm: (PaymentMethod, String) -> Unit
) {
    val context = LocalContext.current
    val methods = listOf(
        PaymentMethod.EASYPAISA,
        PaymentMethod.JAZZCASH,
        PaymentMethod.NAYAPAY,
        PaymentMethod.SADAPAY,
        PaymentMethod.BANK_TRANSFER,
        PaymentMethod.INTERNATIONAL_CARD,
        PaymentMethod.GOOGLE_PLAY
    )
    var selected by remember { mutableStateOf(initialMethod) }
    var accountReference by remember { mutableStateOf("") }
    var tidReference by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Verified, contentDescription = null, tint = CyanPulse)
                Spacer(modifier = Modifier.width(8.dp))
                Text("${plan.title} Checkout", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "Plan Price: ${plan.priceDisplay}",
                    style = MaterialTheme.typography.titleMedium,
                    color = RoseGold
                )

                if (selected == PaymentMethod.EASYPAISA) {
                    Surface(
                        color = ObsidianBase,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, EmeraldOnline.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.padding(10.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Send EasyPaisa To:", style = MaterialTheme.typography.labelSmall, color = EmeraldOnline)
                                Text(
                                    text = "${CreatorPaymentConfig.EASYPAISA_ACCOUNT} (${CreatorPaymentConfig.ACCOUNT_HOLDER})",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = CyanPulse
                                )
                            }
                            TextButton(
                                onClick = {
                                    DeviceBridge.copyToClipboard(
                                        context,
                                        "EasyPaisa Account",
                                        CreatorPaymentConfig.EASYPAISA_ACCOUNT
                                    )
                                }
                            ) {
                                Text("Copy", color = EmeraldOnline, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                methods.forEach { method ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selected = method }
                            .padding(vertical = 2.dp)
                    ) {
                        RadioButton(selected = selected == method, onClick = { selected = method })
                        Column {
                            Text(method.label, style = MaterialTheme.typography.bodyLarge)
                            Text(
                                method.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                val isPakistaniRail = selected == PaymentMethod.EASYPAISA ||
                    selected == PaymentMethod.JAZZCASH ||
                    selected == PaymentMethod.NAYAPAY ||
                    selected == PaymentMethod.SADAPAY ||
                    selected == PaymentMethod.BANK_TRANSFER

                if (isPakistaniRail) {
                    OutlinedTextField(
                        value = accountReference,
                        onValueChange = { accountReference = it },
                        label = {
                            Text(
                                if (selected == PaymentMethod.BANK_TRANSFER) {
                                    "Your Bank Name & IBAN / Account"
                                } else {
                                    "Your ${selected.label} Mobile (03XX-...)"
                                }
                            )
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = tidReference,
                        onValueChange = { tidReference = it },
                        label = { Text("Transaction ID / TID (Optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Text(
                    text = "Note: Saving stores your payment preference & TID reference. Live merchant API verification or Play Billing confirmation activates paid tier entitlements.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val combinedRef = listOf(accountReference.trim(), tidReference.trim())
                        .filter { it.isNotEmpty() }
                        .joinToString(" • TID: ")
                    onConfirm(selected, combinedRef)
                }
            ) {
                Text("Save Method", color = CyanPulse, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
