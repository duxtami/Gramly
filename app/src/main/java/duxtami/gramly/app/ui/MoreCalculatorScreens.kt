@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)

package duxtami.gramly.app.ui

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import duxtami.gramly.app.domain.ConvertResult
import duxtami.gramly.app.domain.MassUnit
import duxtami.gramly.app.domain.PieceResult
import kotlinx.coroutines.launch

/**
 * Piece Calculator: "3 bananas = ₹20, how much for 5?"
 */
@Composable
fun PieceScreen(
    vm: ScaleViewModel,
    animationsEnabled: Boolean,
    onOpenSettings: () -> Unit,
) {
    val strings = LocalStrings.current
    val result = vm.pieceResult
    val values = when (result) {
        is PieceResult.Success -> listOf(
            LabeledValue(strings.resultTotalPrice, result.totalPrice),
            LabeledValue(strings.resultPerPiece, result.pricePerPiece),
        )
        else -> emptyList()
    }

    CalculatorPageScaffold(
        title = strings.pieceTitle,
        subtitle = strings.pieceSubtitle,
        onOpenSettings = onOpenSettings,
    ) { onCopy ->
        Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceContainer,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                NumberField(
                    value = vm.pieceKnownQty,
                    onValueChange = vm::onPieceKnownQtyChange,
                    label = strings.fieldKnownQty,
                    isError = result is PieceResult.Error,
                )
                NumberField(
                    value = vm.pieceKnownPrice,
                    onValueChange = vm::onPieceKnownPriceChange,
                    label = strings.fieldKnownPrice,
                    prefix = "₹",
                )
                NumberField(
                    value = vm.pieceDesiredQty,
                    onValueChange = vm::onPieceDesiredQtyChange,
                    label = strings.fieldDesiredQty,
                    imeAction = ImeAction.Done,
                )
            }
        }

        MultiResultCard(
            headerLabel = strings.resultLabel,
            isError = result is PieceResult.Error,
            emptyHint = strings.hintPiece,
            errorText = strings.errorQtyZero,
            values = values,
            animationsEnabled = animationsEnabled,
            onCopy = onCopy,
        )

        ClearButton(onClear = vm::clearPiece)
    }
}

/**
 * Quantity Price Converter: "2.5 kg = ₹100, what's the real per-kg price?"
 */
@Composable
fun ConvertScreen(
    vm: ScaleViewModel,
    animationsEnabled: Boolean,
    onOpenSettings: () -> Unit,
) {
    val strings = LocalStrings.current
    val result = vm.convertResult
    val values = when (result) {
        is ConvertResult.Success -> listOf(
            LabeledValue(strings.resultPerKg, result.perKg),
            LabeledValue(strings.resultPer100g, result.per100g),
            LabeledValue(strings.resultPerGram, result.perGram),
        )
        else -> emptyList()
    }
    val unitLabel = if (vm.convertUnit == MassUnit.KG) strings.unitKg else strings.unitGram

    CalculatorPageScaffold(
        title = strings.convertTitle,
        subtitle = strings.convertSubtitle,
        onOpenSettings = onOpenSettings,
    ) { onCopy ->
        Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceContainer,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                UnitSelector(
                    current = vm.convertUnit,
                    onSelect = vm::onConvertUnitChange,
                )
                NumberField(
                    value = vm.convertQuantity,
                    onValueChange = vm::onConvertQuantityChange,
                    label = strings.fieldQuantity,
                    suffix = unitLabel,
                    isError = result is ConvertResult.Error,
                )
                NumberField(
                    value = vm.convertPrice,
                    onValueChange = vm::onConvertPriceChange,
                    label = strings.fieldConvertPrice,
                    prefix = "₹",
                    imeAction = ImeAction.Done,
                )
            }
        }

        MultiResultCard(
            headerLabel = strings.resultLabel,
            isError = result is ConvertResult.Error,
            emptyHint = strings.hintConvert,
            errorText = strings.errorQtyZero,
            values = values,
            animationsEnabled = animationsEnabled,
            onCopy = onCopy,
        )

        ClearButton(onClear = vm::clearConvert)
    }
}

@Composable
private fun CalculatorPageScaffold(
    title: String,
    subtitle: String,
    onOpenSettings: () -> Unit,
    content: @Composable (onCopy: (String) -> Unit) -> Unit,
) {
    val strings = LocalStrings.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val clipboard = LocalClipboardManager.current
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    val onCopy: (String) -> Unit = { value ->
        clipboard.setText(AnnotatedString(value))
        scope.launch { snackbarHostState.showSnackbar(strings.copiedPrefix + value) }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        contentWindowInsets = WindowInsets(0),
        topBar = {
            LargeFlexibleTopAppBar(
                title = { Text(title, fontWeight = FontWeight.Bold) },
                subtitle = { Text(subtitle) },
                actions = {
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Filled.Settings, contentDescription = strings.settingsTitle)
                    }
                },
                scrollBehavior = scrollBehavior,
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxSize()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                content(onCopy)
            }
        }
    }
}

@Composable
private fun ClearButton(onClear: () -> Unit) {
    val strings = LocalStrings.current
    val source = remember { MutableInteractionSource() }
    OutlinedButton(
        onClick = onClear,
        interactionSource = source,
        contentPadding = PaddingValues(vertical = 14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .expressivePress(source),
    ) {
        Text(strings.clear, fontWeight = FontWeight.SemiBold)
    }
}

/** Connected two-button kg / g selector styled like LastTrack's ToggleButton groups. */
@Composable
private fun UnitSelector(
    current: MassUnit,
    onSelect: (MassUnit) -> Unit,
) {
    val strings = LocalStrings.current
    val options = listOf(MassUnit.KG to strings.unitKg, MassUnit.G to strings.unitGram)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
    ) {
        options.forEachIndexed { index, (unit, label) ->
            ToggleButton(
                checked = current == unit,
                onCheckedChange = { onSelect(unit) },
                shapes = if (index == 0) {
                    ButtonGroupDefaults.connectedLeadingButtonShapes()
                } else {
                    ButtonGroupDefaults.connectedTrailingButtonShapes()
                },
                colors = ToggleButtonDefaults.toggleButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    checkedContainerColor = MaterialTheme.colorScheme.primary,
                    checkedContentColor = MaterialTheme.colorScheme.onPrimary,
                ),
                modifier = Modifier.weight(1f),
            ) {
                Text(label, fontWeight = FontWeight.Bold)
            }
        }
    }
}
