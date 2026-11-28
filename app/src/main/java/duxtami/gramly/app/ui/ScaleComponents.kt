package duxtami.gramly.app.ui

import android.provider.Settings
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import duxtami.gramly.app.domain.CalcResult
import duxtami.gramly.app.domain.ResultLine
import duxtami.gramly.app.ui.theme.GroupedItemShapes

/** True unless the user has disabled animations system-wide (accessibility). */
@Composable
fun rememberAnimationsEnabled(): Boolean {
    val context = LocalContext.current
    return remember {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f,
        ) != 0f
    }
}

/**
 * A large, number-only expressive input with a unit prefix/suffix and clear button.
 */
@Composable
fun NumberField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    prefix: String? = null,
    suffix: String? = null,
    imeAction: ImeAction = ImeAction.Next,
    onImeAction: () -> Unit = {},
    isError: Boolean = false,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        singleLine = true,
        isError = isError,
        textStyle = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
        prefix = prefix?.let {
            {
                Text(
                    text = it,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        },
        suffix = suffix?.let {
            {
                Text(
                    text = it,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Decimal,
            imeAction = imeAction,
        ),
        keyboardActions = KeyboardActions(
            onNext = { onImeAction() },
            onDone = { onImeAction() },
        ),
        trailingIcon = {
            if (value.isNotEmpty()) {
                IconButton(onClick = { onValueChange("") }) {
                    Icon(Icons.Filled.Clear, contentDescription = LocalStrings.current.clear)
                }
            }
        },
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
        ),
        shape = RoundedCornerShape(18.dp),
    )
}

/**
 * A free-text input styled to match [NumberField] — used for optional item names.
 */
@Composable
fun NameField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    imeAction: ImeAction = ImeAction.Next,
    onImeAction: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        singleLine = true,
        textStyle = MaterialTheme.typography.titleMedium,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Text,
            capitalization = KeyboardCapitalization.Words,
            imeAction = imeAction,
        ),
        keyboardActions = KeyboardActions(
            onNext = { onImeAction() },
            onDone = { onImeAction() },
        ),
        trailingIcon = {
            if (value.isNotEmpty()) {
                IconButton(onClick = { onValueChange("") }) {
                    Icon(Icons.Filled.Clear, contentDescription = LocalStrings.current.clear)
                }
            }
        },
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
        ),
        shape = RoundedCornerShape(18.dp),
    )
}

/**
 * A scrollable row of saved price pills above the price field.
 */
@Composable
fun PricePresetRow(
    presets: List<String>,
    currentPrice: String,
    onSelect: (String) -> Unit,
    onAdd: (String) -> Unit,
    onRemove: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalStrings.current
    var editing by rememberSaveable { mutableStateOf(false) }
    var draft by rememberSaveable { mutableStateOf("") }

    val commitDraft = {
        onAdd(draft)
        draft = ""
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .horizontalScroll(rememberScrollState())
                .padding(vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            presets.forEach { preset ->
                PresetPill(
                    value = preset,
                    selected = preset == currentPrice,
                    editing = editing,
                    onClick = { onSelect(preset) },
                    onRemove = { onRemove(preset) },
                )
            }
            AnimatedVisibility(visible = editing) {
                PresetDraftField(
                    value = draft,
                    onValueChange = { draft = it.filter(Char::isDigit).take(6) },
                    onCommit = commitDraft,
                )
            }
            if (!editing && presets.isEmpty()) {
                Text(
                    text = strings.presetsEmpty,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Surface(
            shape = CircleShape,
            color = if (editing) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = if (editing) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(40.dp),
            onClick = {
                if (editing) commitDraft()
                editing = !editing
            },
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (editing) Icons.Filled.Done else Icons.Filled.Edit,
                    contentDescription = if (editing) strings.presetsDone else strings.presetsEdit,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

/** One saved price pill. Shows a × instead of acting as a shortcut while editing. */
@Composable
private fun PresetPill(
    value: String,
    selected: Boolean,
    editing: Boolean,
    onClick: () -> Unit,
    onRemove: () -> Unit,
) {
    val strings = LocalStrings.current
    val source = remember { MutableInteractionSource() }
    val bg by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerHighest
        },
        label = "presetBg",
    )
    val fg by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            MaterialTheme.colorScheme.onSurface
        },
        label = "presetFg",
    )

    Surface(
        shape = CircleShape,
        color = bg,
        contentColor = fg,
        border = if (selected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
        modifier = Modifier
            .heightIn(min = 40.dp)
            .clickable(enabled = !editing, interactionSource = source, indication = null) { onClick() }
            .expressivePress(source),
    ) {
        Row(
            modifier = Modifier.padding(
                start = if (selected && !editing) 10.dp else 14.dp,
                end = if (editing) 6.dp else 14.dp,
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (selected && !editing) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    modifier = Modifier.size(15.dp),
                )
            }
            Text(
                text = "₹$value",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
            )
            if (editing) {
                IconButton(onClick = onRemove, modifier = Modifier.size(28.dp)) {
                    Icon(
                        Icons.Filled.Close,
                        contentDescription = strings.presetsRemove,
                        modifier = Modifier.size(15.dp),
                    )
                }
            }
        }
    }
}

/** The inline "type a new preset" pill, only present in edit mode. */
@Composable
private fun PresetDraftField(
    value: String,
    onValueChange: (String) -> Unit,
    onCommit: () -> Unit,
) {
    val strings = LocalStrings.current
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
        modifier = Modifier.heightIn(min = 40.dp),
    ) {
        Row(
            modifier = Modifier.padding(start = 14.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(contentAlignment = Alignment.CenterStart) {
                if (value.isEmpty()) {
                    Text(
                        text = strings.presetsNew,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.labelLarge.copy(
                        color = LocalContentColor.current,
                        fontWeight = FontWeight.Bold,
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done,
                    ),
                    keyboardActions = KeyboardActions(onDone = { onCommit() }),
                    modifier = Modifier.widthIn(min = 48.dp, max = 80.dp),
                )
            }
            IconButton(
                onClick = onCommit,
                enabled = value.isNotEmpty(),
                modifier = Modifier.size(28.dp),
            ) {
                Icon(
                    Icons.Filled.Add,
                    contentDescription = strings.presetsAdd,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

/**
 * The hero result card that morphs between empty hint, error, and computed result.
 */
@Composable
fun ResultHeroCard(
    label: String,
    result: CalcResult,
    emptyHint: String,
    animationsEnabled: Boolean,
    onCopy: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalStrings.current
    val targetContainer = when (result) {
        is CalcResult.Success -> MaterialTheme.colorScheme.primaryContainer
        CalcResult.Error -> MaterialTheme.colorScheme.errorContainer
        CalcResult.Empty -> MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val targetContent = when (result) {
        is CalcResult.Success -> MaterialTheme.colorScheme.onPrimaryContainer
        CalcResult.Error -> MaterialTheme.colorScheme.onErrorContainer
        CalcResult.Empty -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val containerColor by animateColorAsState(targetContainer, label = "heroBg")
    val contentColor by animateColorAsState(targetContent, label = "heroFg")

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(
            containerColor = containerColor,
            contentColor = contentColor,
        ),
        onClick = {
            if (result is CalcResult.Success) onCopy(result.plain)
        },
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            if (result is CalcResult.Success) {
                Icon(
                    imageVector = Icons.Filled.Scale,
                    contentDescription = null,
                    tint = contentColor.copy(alpha = 0.08f),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(132.dp)
                        .offset(x = 24.dp, y = 26.dp)
                        .rotate(-14f),
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = label.uppercase(),
                    style = MaterialTheme.typography.labelLarge,
                    color = contentColor.copy(alpha = 0.72f),
                )

                when (result) {
                    is CalcResult.Success -> HeroNumeral(
                        text = result.display,
                        style = MaterialTheme.typography.displayMedium,
                        color = contentColor,
                    )

                    else -> {
                        val target = if (result is CalcResult.Error) strings.errorPriceZero else emptyHint
                        AnimatedContent(
                            targetState = target,
                            transitionSpec = {
                                if (animationsEnabled) {
                                    (slideInVertically { it / 2 } + fadeIn())
                                        .togetherWith(slideOutVertically { -it / 2 } + fadeOut())
                                } else {
                                    EnterTransition.None togetherWith ExitTransition.None
                                }
                            },
                            label = "result",
                        ) { text ->
                            Text(
                                text = text,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }

                if (result is CalcResult.Success) {
                    Surface(
                        shape = CircleShape,
                        color = contentColor.copy(alpha = 0.12f),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                Icons.Filled.ContentCopy,
                                contentDescription = null,
                                modifier = Modifier.size(13.dp),
                            )
                            Text(
                                text = strings.tapToCopy,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }
        }
    }
}

/** A single labelled output value for [MultiResultCard]. */
data class LabeledValue(val label: String, val line: ResultLine)

/**
 * A hero card for calculations with more than one answer (Piece, Converter).
 */
@Composable
fun MultiResultCard(
    headerLabel: String,
    isError: Boolean,
    emptyHint: String,
    errorText: String,
    values: List<LabeledValue>,
    animationsEnabled: Boolean,
    onCopy: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalStrings.current
    val isSuccess = values.isNotEmpty()
    val targetContainer = when {
        isSuccess -> MaterialTheme.colorScheme.primaryContainer
        isError -> MaterialTheme.colorScheme.errorContainer
        else -> MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val targetContent = when {
        isSuccess -> MaterialTheme.colorScheme.onPrimaryContainer
        isError -> MaterialTheme.colorScheme.onErrorContainer
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val containerColor by animateColorAsState(targetContainer, label = "multiBg")
    val contentColor by animateColorAsState(targetContent, label = "multiFg")

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(
            containerColor = containerColor,
            contentColor = contentColor,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (isSuccess) {
                val hero = values.first()
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onCopy(hero.line.plain) },
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = hero.label.uppercase(),
                        style = MaterialTheme.typography.labelLarge,
                        color = contentColor.copy(alpha = 0.72f),
                    )
                    HeroNumeral(
                        text = hero.line.display,
                        style = MaterialTheme.typography.displayMedium,
                        color = contentColor,
                    )
                }

                val secondary = values.drop(1)
                if (secondary.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        secondary.forEachIndexed { idx, value ->
                            Surface(
                                shape = GroupedItemShapes.forIndex(idx, secondary.size),
                                color = contentColor.copy(alpha = 0.10f),
                                contentColor = contentColor,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onCopy(value.line.plain) },
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = value.label,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = contentColor.copy(alpha = 0.88f),
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Text(
                                            text = value.line.display,
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Bold,
                                        )
                                        Icon(
                                            Icons.Filled.ContentCopy,
                                            contentDescription = strings.tapToCopy,
                                            modifier = Modifier.size(15.dp),
                                            tint = contentColor.copy(alpha = 0.65f),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = contentColor.copy(alpha = 0.12f),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(13.dp))
                        Text(
                            text = strings.tapToCopy,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            } else {
                Text(
                    text = headerLabel.uppercase(),
                    style = MaterialTheme.typography.labelLarge,
                    color = contentColor.copy(alpha = 0.72f),
                )
                AnimatedContent(
                    targetState = if (isError) errorText else emptyHint,
                    transitionSpec = {
                        if (animationsEnabled) {
                            (slideInVertically { it / 2 } + fadeIn())
                                .togetherWith(slideOutVertically { -it / 2 } + fadeOut())
                        } else {
                            EnterTransition.None togetherWith ExitTransition.None
                        }
                    },
                    label = "multiResult",
                ) { text ->
                    Text(
                        text = text,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}
