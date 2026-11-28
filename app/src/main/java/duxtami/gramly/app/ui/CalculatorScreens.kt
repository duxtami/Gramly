package duxtami.gramly.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import duxtami.gramly.app.domain.CalcResult
import duxtami.gramly.app.domain.Calculator
import duxtami.gramly.app.ui.theme.GroupedItemShapes

private data class QuickWeightPreset(val label: String, val kilos: String, val grams: String)

private val QuickWeights = listOf(
    QuickWeightPreset("100 g", "", "100"),
    QuickWeightPreset("250 g", "", "250"),
    QuickWeightPreset("500 g", "", "500"),
    QuickWeightPreset("750 g", "", "750"),
    QuickWeightPreset("1 kg", "1", ""),
)

/** Weight tab: money in, weight out. */
@Composable
fun WeightTab(
    vm: ScaleViewModel,
    animationsEnabled: Boolean,
    onCopy: (String) -> Unit,
    onImeNext: () -> Unit,
) {
    val strings = LocalStrings.current
    val result = vm.weightResult
    CalculatorScaffold(
        result = result,
        resultLabel = strings.resultWeight,
        emptyHint = strings.hintWeight,
        onClear = { vm.clearWeightTab() },
        animationsEnabled = animationsEnabled,
        onCopy = onCopy,
    ) {
        Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceContainer,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                PricePresetRow(
                    presets = vm.pricePresets,
                    currentPrice = vm.pricePerKg,
                    onSelect = vm::applyPricePreset,
                    onAdd = vm::addPricePreset,
                    onRemove = vm::removePricePreset,
                )
                NumberField(
                    value = vm.pricePerKg,
                    onValueChange = vm::onPriceChange,
                    label = strings.fieldPrice,
                    prefix = "₹",
                    isError = result is CalcResult.Error,
                )
                NumberField(
                    value = vm.amount,
                    onValueChange = vm::onAmountChange,
                    label = strings.fieldAmount,
                    prefix = "₹",
                    imeAction = ImeAction.Next,
                    onImeAction = onImeNext,
                )
            }
        }
    }
}

/** Rate tab: weight in, money out — plus quick weights, custom amount, and running bill. */
@Composable
fun RateTab(
    vm: ScaleViewModel,
    animationsEnabled: Boolean,
    onCopy: (String) -> Unit,
    onImeNext: () -> Unit,
) {
    val strings = LocalStrings.current
    val result = vm.rateResult
    CalculatorScaffold(
        result = result,
        resultLabel = strings.resultAmount,
        emptyHint = strings.hintAmount,
        onClear = { vm.clearRateTab() },
        animationsEnabled = animationsEnabled,
        onCopy = onCopy,
        onAdd = { vm.addRateItem() },
        addEnabled = result is CalcResult.Success,
        belowButtons = {
            CustomAmountCard(
                amount = vm.customItemAmount,
                onAmountChange = vm::onCustomItemAmountChange,
                onAdd = { vm.addCustomRateItem() },
            )

            if (vm.rateItems.isNotEmpty()) {
                RateBillSection(
                    items = vm.rateItems,
                    total = vm.rateItemsTotal,
                    onRemove = vm::removeRateItem,
                    onClearAll = vm::clearRateItems,
                    onCopy = onCopy,
                )
            }
        },
    ) {
        Surface(
            shape = GroupedItemShapes.Top,
            color = MaterialTheme.colorScheme.surfaceContainer,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                PricePresetRow(
                    presets = vm.pricePresets,
                    currentPrice = vm.pricePerKg,
                    onSelect = vm::applyPricePreset,
                    onAdd = vm::addPricePreset,
                    onRemove = vm::removePricePreset,
                )
                NumberField(
                    value = vm.pricePerKg,
                    onValueChange = vm::onPriceChange,
                    label = strings.fieldPrice,
                    prefix = "₹",
                )
            }
        }

        Spacer(Modifier.size(3.dp))

        Surface(
            shape = GroupedItemShapes.Bottom,
            color = MaterialTheme.colorScheme.surfaceContainer,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                NameField(
                    value = vm.itemName,
                    onValueChange = vm::onItemNameChange,
                    label = strings.fieldItemName,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    NumberField(
                        value = vm.rateKilos,
                        onValueChange = vm::onRateKilosChange,
                        label = strings.fieldKilo,
                        suffix = "kg",
                        modifier = Modifier.weight(1f),
                    )
                    NumberField(
                        value = vm.rateGrams,
                        onValueChange = vm::onRateGramsChange,
                        label = strings.fieldGram,
                        suffix = "g",
                        imeAction = ImeAction.Next,
                        onImeAction = onImeNext,
                        modifier = Modifier.weight(1f),
                    )
                }

                // One-tap quick weights for faster bazaar entry
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    QuickWeights.forEach { preset ->
                        val selected = vm.rateKilos == preset.kilos && vm.rateGrams == preset.grams
                        Surface(
                            shape = CircleShape,
                            color = if (selected) {
                                MaterialTheme.colorScheme.secondaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHighest
                            },
                            contentColor = if (selected) {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            onClick = { vm.applyQuickWeight(preset.kilos, preset.grams) },
                        ) {
                            Text(
                                text = preset.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalculatorScaffold(
    result: CalcResult,
    resultLabel: String,
    emptyHint: String,
    onClear: () -> Unit,
    animationsEnabled: Boolean,
    onCopy: (String) -> Unit,
    onAdd: (() -> Unit)? = null,
    addEnabled: Boolean = false,
    belowButtons: (@Composable () -> Unit)? = null,
    inputs: @Composable () -> Unit,
) {
    val strings = LocalStrings.current
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                inputs()
            }

            ResultHeroCard(
                label = resultLabel,
                result = result,
                emptyHint = emptyHint,
                animationsEnabled = animationsEnabled,
                onCopy = onCopy,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                val clearSource = remember { MutableInteractionSource() }
                OutlinedButton(
                    onClick = onClear,
                    interactionSource = clearSource,
                    contentPadding = PaddingValues(vertical = 14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .expressivePress(clearSource),
                ) {
                    Text(strings.clear, fontWeight = FontWeight.SemiBold)
                }
                if (onAdd != null) {
                    val addSource = remember { MutableInteractionSource() }
                    Button(
                        onClick = onAdd,
                        enabled = addEnabled,
                        interactionSource = addSource,
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                        modifier = Modifier
                            .weight(1.25f)
                            .expressivePress(addSource),
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.add, fontWeight = FontWeight.Bold)
                    }
                }
            }

            belowButtons?.invoke()

            Text(
                text = strings.tipSharedPrice,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
            )
        }
    }
}

@Composable
private fun CustomAmountCard(
    amount: String,
    onAmountChange: (String) -> Unit,
    onAdd: () -> Unit,
) {
    val strings = LocalStrings.current
    val addSource = remember { MutableInteractionSource() }

    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            NumberField(
                value = amount,
                onValueChange = onAmountChange,
                label = strings.fieldCustomAmount,
                prefix = "₹",
                imeAction = ImeAction.Done,
                onImeAction = onAdd,
                modifier = Modifier.weight(1f),
            )
            Button(
                onClick = onAdd,
                enabled = amount.isNotBlank() && (Calculator.parse(amount) ?: 0.0) > 0.0,
                interactionSource = addSource,
                shape = RoundedCornerShape(18.dp),
                contentPadding = ButtonDefaults.ButtonWithIconContentPadding,
                modifier = Modifier
                    .heightIn(min = 56.dp)
                    .expressivePress(addSource),
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(strings.add, fontWeight = FontWeight.Bold)
            }
        }
    }
}

/** The running bill using LastTrack-style GroupedItemShapes for every line item. */
@Composable
private fun RateBillSection(
    items: List<RateItem>,
    total: Double,
    onRemove: (Long) -> Unit,
    onClearAll: () -> Unit,
    onCopy: (String) -> Unit,
) {
    val strings = LocalStrings.current
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    Icons.Filled.ReceiptLong,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = "${strings.billHeader} (${items.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
            TextButton(onClick = onClearAll) {
                Text(strings.billClearAll)
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            items.forEachIndexed { idx, item ->
                Surface(
                    shape = GroupedItemShapes.forIndex(idx, items.size),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            val titleText = item.name.ifBlank {
                                item.weightLabel.ifBlank { strings.customItemDefaultLabel }
                            }
                            Text(
                                text = titleText,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (item.name.isNotBlank() && item.weightLabel.isNotBlank()) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    modifier = Modifier.padding(top = 4.dp),
                                ) {
                                    Text(
                                        text = item.weightLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    )
                                }
                            }
                        }

                        Text(
                            text = Calculator.formatRupees(item.amount),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        IconButton(
                            onClick = { onRemove(item.id) },
                            modifier = Modifier.size(32.dp),
                        ) {
                            Icon(
                                Icons.Filled.Close,
                                contentDescription = strings.billClearAll,
                                modifier = Modifier.size(18.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }

        Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onCopy(Calculator.formatRupeesPlain(total)) },
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = strings.billTotal,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            Icons.Filled.ContentCopy,
                            contentDescription = null,
                            modifier = Modifier.size(12.dp),
                            tint = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.72f),
                        )
                        Text(
                            text = strings.tapToCopy,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.72f),
                        )
                    }
                }
                Text(
                    text = Calculator.formatRupees(total),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Black,
                )
            }
        }
    }
}
