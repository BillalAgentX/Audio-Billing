package com.bextorstudio.audiobilling.ui.billing.bill

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicNone
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bextorstudio.audiobilling.data.billing.BillItem
import com.bextorstudio.audiobilling.data.billing.Product
import com.bextorstudio.audiobilling.speech.SpeechRecognizerManager
import com.bextorstudio.audiobilling.ui.billing.BillingViewModel
import com.bextorstudio.audiobilling.ui.billing.formatMoney
import com.bextorstudio.audiobilling.ui.billing.formatQuantity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BillScreen(
    viewModel: BillingViewModel,
    onManageProducts: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val speechManager = remember(context) { SpeechRecognizerManager(context) }
    val isListening by speechManager.isListening.collectAsStateWithLifecycle()
    val recognizedText by speechManager.recognizedText.collectAsStateWithLifecycle()
    val speechError by speechManager.errorMessage.collectAsStateWithLifecycle()

    DisposableEffect(speechManager) {
        onDispose {
            speechManager.destroy()
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            speechManager.startListening()
        }
    }

    fun toggleListening() {
        if (isListening) {
            speechManager.stopListening()
        } else {
            val hasPermission = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED

            if (hasPermission) {
                speechManager.startListening()
            } else {
                permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Column {
                    Text("Quick Bill", fontWeight = FontWeight.SemiBold)
                    Text(
                        text = if (state.itemCount == 0) "Add items to start" else "${state.itemCount} line items",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            actions = {
                AnimatedVisibility(visible = state.billItems.isNotEmpty()) {
                    TextButton(onClick = viewModel::clearBill) {
                        Text("Clear")
                    }
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
        )

        SpeechControlBanner(
            isListening = isListening,
            recognizedText = recognizedText,
            speechError = speechError,
            onToggleListening = { toggleListening() }
        )

        if (state.products.isEmpty()) {
            EmptyCatalog(onManageProducts)
        } else {
            ProductPicker(
                products = state.products,
                onAdd = viewModel::addToBill
            )
        }

        if (state.billItems.isEmpty()) {
            EmptyBill(modifier = Modifier.weight(1f))
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(state.billItems, key = { it.id }) { item ->
                    BillLineCard(
                        item = item,
                        onQuantityChange = { viewModel.setQuantity(item.id, it) },
                        onRemove = { viewModel.removeFromBill(item.id) }
                    )
                }
                item { Spacer(Modifier.height(8.dp)) }
            }
        }

        TotalBar(itemCount = state.itemCount, grandTotal = state.grandTotal)
    }
}

@Composable
private fun SpeechControlBanner(
    isListening: Boolean,
    recognizedText: String,
    speechError: String?,
    onToggleListening: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isListening) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.secondaryContainer
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (isListening) Icons.Filled.Mic else Icons.Filled.MicNone,
                contentDescription = null,
                tint = if (isListening) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSecondaryContainer
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isListening) "Listening..." else "GenAI Speech Recognizer",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isListening) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSecondaryContainer
                )
                if (recognizedText.isNotEmpty()) {
                    Text(
                        text = "Text: \"$recognizedText\"",
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 2,
                        color = if (isListening) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSecondaryContainer
                    )
                } else if (speechError != null) {
                    Text(
                        text = "Error: $speechError",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                } else {
                    Text(
                        text = "Tap Start Listening to speak. Text is logged to console.",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isListening) MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = onToggleListening,
                colors = if (isListening) {
                    ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                } else {
                    ButtonDefaults.buttonColors()
                }
            ) {
                Icon(
                    imageVector = if (isListening) Icons.Filled.Stop else Icons.Filled.Mic,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(if (isListening) "Stop" else "Start")
            }
        }
    }
}

@Composable
private fun ProductPicker(
    products: List<Product>,
    onAdd: (Product) -> Unit
) {
    Column(modifier = Modifier.padding(bottom = 4.dp)) {
        Text(
            text = "Tap a product to add",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
        )
        Row(
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            products.forEach { product ->
                AssistChip(
                    onClick = { onAdd(product) },
                    label = {
                        Text("${product.name} · ${formatMoney(product.unitPrice)}/${product.quantityType.shortLabel}")
                    },
                    leadingIcon = {
                        Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                )
            }
        }
    }
}

@Composable
private fun BillLineCard(
    item: BillItem,
    onQuantityChange: (Double) -> Unit,
    onRemove: () -> Unit
) {
    var quantityText by remember(item.id, item.quantity) {
        mutableStateOf(
            if (item.quantityType.step < 1.0) item.quantity.toString()
            else item.quantity.toInt().toString()
        )
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(item.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(
                        "${formatMoney(item.unitPrice)} / ${item.quantityType.label.lowercase()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onRemove) {
                    Icon(Icons.Outlined.DeleteOutline, contentDescription = "Remove")
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                QuantityStepper(
                    quantityText = quantityText,
                    onQuantityTextChange = { raw ->
                        quantityText = raw
                        raw.toDoubleOrNull()?.let(onQuantityChange)
                    },
                    onStep = { delta ->
                        val next = (item.quantity + delta).coerceAtLeast(0.0)
                        onQuantityChange(next)
                    },
                    step = item.quantityType.step
                )
                Spacer(Modifier.weight(1f))
                Column(horizontalAlignment = Alignment.End) {
                    Text("Line total", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        formatMoney(item.lineTotal),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(formatQuantity(item.quantity, item.quantityType), style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
private fun QuantityStepper(
    quantityText: String,
    onQuantityTextChange: (String) -> Unit,
    onStep: (Double) -> Unit,
    step: Double
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(4.dp)) {
            FilledTonalIconButton(
                onClick = { onStep(-step) },
                modifier = Modifier.size(36.dp)
            ) {
                Icon(Icons.Outlined.Remove, contentDescription = "Decrease")
            }
            BasicTextField(
                value = quantityText,
                onValueChange = { value ->
                    if (value.isEmpty() || value.matches(Regex("^\\d*\\.?\\d*$"))) {
                        onQuantityTextChange(value)
                    }
                },
                singleLine = true,
                textStyle = TextStyle(
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                ),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.width(56.dp)
            )
            FilledTonalIconButton(
                onClick = { onStep(step) },
                modifier = Modifier.size(36.dp)
            ) {
                Icon(Icons.Outlined.Add, contentDescription = "Increase")
            }
        }
    }
}

@Composable
private fun TotalBar(itemCount: Int, grandTotal: Double) {
    Surface(
        tonalElevation = 6.dp,
        shadowElevation = 8.dp,
        color = MaterialTheme.colorScheme.primary
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Grand total", color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f))
                Text(
                    if (itemCount == 0) "No items yet" else "$itemCount product${if (itemCount == 1) "" else "s"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.75f)
                )
            }
            Text(
                formatMoney(grandTotal),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimary
            )
        }
    }
}

@Composable
private fun EmptyBill(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(32.dp)) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Outlined.Inventory2, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            }
            Spacer(Modifier.height(16.dp))
            Text("Bill is empty", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(
                "Tap products above. Quantity updates the line price automatically.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun EmptyCatalog(onManageProducts: () -> Unit) {
    Card(
        modifier = Modifier.padding(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("No products yet", fontWeight = FontWeight.SemiBold)
            Text(
                "Create a catalog first — name, price, and unit type (kilo, dozen, or unit).",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            Button(onClick = onManageProducts) { Text("Add products") }
        }
    }
}
