@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package duxtami.gramly.app.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Numbers
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.Sell
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import duxtami.gramly.app.domain.Calculator
import duxtami.gramly.app.ui.theme.GroupedItemShapes

/**
 * Landing hub inspired by LastTrack's expressive HomeScreen:
 * - TopAppBar with scalloped brand mark, quick language switcher, and settings button
 * - Hero card with quick launch actions
 * - Live active bill summary banner when customers have saved items
 * - Grouped calculator cards using LastTrack's GroupedItemShapes + scalloped icon badges
 * - Quick presets & settings section
 */
@Composable
fun HomeScreen(
    vm: ScaleViewModel,
    onOpenRateWeight: () -> Unit,
    onOpenPiece: () -> Unit,
    onOpenConvert: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val strings = LocalStrings.current

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        GramlyLogoBadge(
                            size = 34.dp,
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            iconTint = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                        Text(
                            text = "Gramly",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                },
                actions = {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        onClick = {
                            val next = if (vm.language == Language.HINGLISH) Language.ENGLISH else Language.HINGLISH
                            vm.changeLanguage(next)
                        },
                        modifier = Modifier.padding(end = 4.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(Icons.Filled.Translate, contentDescription = null, modifier = Modifier.size(15.dp))
                            Text(
                                text = if (vm.language == Language.HINGLISH) "HI" else "EN",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Filled.Settings, contentDescription = strings.settingsTitle)
                    }
                },
            )
        },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                item {
                    HeroSection(
                        badgeText = strings.homeHeroBadge,
                        title = strings.homeHeroTitle,
                        subtitle = strings.homeHeroSubtitle,
                        primaryLabel = strings.homeRateWeightTitle,
                        secondaryLabel = strings.navPiece,
                        onPrimaryClick = onOpenRateWeight,
                        onSecondaryClick = onOpenPiece,
                    )
                }

                item {
                    AnimatedVisibility(visible = vm.allSessionsItemCount > 0) {
                        ActiveBillBanner(
                            title = strings.homeActiveBillBanner,
                            subtitle = strings.homeActiveCustomersFormat.format(
                                vm.sessions.size,
                                Calculator.formatRupees(vm.allSessionsTotal),
                            ),
                            itemCount = vm.allSessionsItemCount,
                            onClick = onOpenRateWeight,
                            modifier = Modifier.padding(top = 14.dp),
                        )
                    }
                }

                item {
                    Text(
                        text = strings.homeCalculatorsSection,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(start = 12.dp, top = 20.dp, bottom = 6.dp),
                    )
                }

                item {
                    ExpressiveToolRow(
                        title = strings.homeRateWeightTitle,
                        subtitle = strings.homeRateWeightSubtitle,
                        icon = Icons.Filled.Calculate,
                        badgeContainer = MaterialTheme.colorScheme.primaryContainer,
                        badgeContent = MaterialTheme.colorScheme.onPrimaryContainer,
                        shape = GroupedItemShapes.Top,
                        onClick = onOpenRateWeight,
                    )
                }

                item {
                    ExpressiveToolRow(
                        title = strings.homePieceTitle,
                        subtitle = strings.homePieceSubtitle,
                        icon = Icons.Filled.Numbers,
                        badgeContainer = MaterialTheme.colorScheme.secondaryContainer,
                        badgeContent = MaterialTheme.colorScheme.onSecondaryContainer,
                        shape = GroupedItemShapes.Middle,
                        onClick = onOpenPiece,
                    )
                }

                item {
                    ExpressiveToolRow(
                        title = strings.homeConvertTitle,
                        subtitle = strings.homeConvertSubtitle,
                        icon = Icons.Filled.Scale,
                        badgeContainer = MaterialTheme.colorScheme.tertiaryContainer,
                        badgeContent = MaterialTheme.colorScheme.onTertiaryContainer,
                        shape = GroupedItemShapes.Bottom,
                        onClick = onOpenConvert,
                    )
                }

                item {
                    Text(
                        text = strings.homeQuickSetupSection,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(start = 12.dp, top = 20.dp, bottom = 6.dp),
                    )
                }

                item {
                    QuickPresetsCard(
                        presets = vm.pricePresets,
                        shape = GroupedItemShapes.Top,
                        onPresetClick = { preset ->
                            vm.applyPricePreset(preset)
                            onOpenRateWeight()
                        },
                    )
                }

                item {
                    Surface(
                        shape = GroupedItemShapes.Bottom,
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(role = Role.Button, onClick = onOpenSettings),
                    ) {
                        ListItem(
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                            leadingContent = {
                                ExpressiveIconBadge(
                                    icon = Icons.Filled.Settings,
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                    contentColor = MaterialTheme.colorScheme.onSurface,
                                    shape = CookieBadgeShape,
                                    size = 46.dp,
                                )
                            },
                            headlineContent = {
                                Text(strings.homeSettingsTitle, fontWeight = FontWeight.Bold)
                            },
                            supportingContent = {
                                Text(strings.homeSettingsSubtitle, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            },
                            trailingContent = {
                                Icon(Icons.Filled.ChevronRight, contentDescription = null)
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroSection(
    badgeText: String,
    title: String,
    subtitle: String,
    primaryLabel: String,
    secondaryLabel: String,
    onPrimaryClick: () -> Unit,
    onSecondaryClick: () -> Unit,
) {
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Icon(
                imageVector = Icons.Filled.Scale,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.07f),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(168.dp)
                    .offset(x = 34.dp, y = (-20).dp)
                    .rotate(-14f),
            )

            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    GramlyLogoBadge(
                        size = 54.dp,
                        containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                        iconTint = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                    ) {
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                }

                Spacer(Modifier.height(2.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.displaySmall,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.84f),
                )
                Spacer(Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    val primarySource = remember { MutableInteractionSource() }
                    Button(
                        onClick = onPrimaryClick,
                        interactionSource = primarySource,
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        modifier = Modifier
                            .weight(1.2f)
                            .expressivePress(primarySource),
                    ) {
                        Icon(Icons.Filled.Calculate, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.size(6.dp))
                        Text(primaryLabel, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }

                    val secondarySource = remember { MutableInteractionSource() }
                    FilledTonalButton(
                        onClick = onSecondaryClick,
                        interactionSource = secondarySource,
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .expressivePress(secondarySource),
                    ) {
                        Icon(Icons.Filled.Numbers, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.size(6.dp))
                        Text(secondaryLabel, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}

@Composable
private fun ActiveBillBanner(
    title: String,
    subtitle: String,
    itemCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val source = remember { MutableInteractionSource() }
    Surface(
        shape = GroupedItemShapes.Single,
        color = MaterialTheme.colorScheme.tertiaryContainer,
        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
        modifier = modifier
            .fillMaxWidth()
            .clickable(interactionSource = source, indication = null, onClick = onClick)
            .expressivePress(source),
    ) {
        ListItem(
            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
            leadingContent = {
                ExpressiveIconBadge(
                    icon = Icons.Filled.ReceiptLong,
                    containerColor = MaterialTheme.colorScheme.tertiary,
                    contentColor = MaterialTheme.colorScheme.onTertiary,
                )
            },
            headlineContent = {
                Text("$title ($itemCount)", fontWeight = FontWeight.Bold)
            },
            supportingContent = {
                Text(subtitle, color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f))
            },
            trailingContent = {
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
            },
        )
    }
}

@Composable
private fun ExpressiveToolRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    badgeContainer: Color,
    badgeContent: Color,
    shape: Shape,
    onClick: () -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    Surface(
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(interactionSource = source, indication = null, role = Role.Button, onClick = onClick)
            .expressivePress(source, pressedScale = 0.98f),
    ) {
        ListItem(
            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
            leadingContent = {
                ExpressiveIconBadge(
                    icon = icon,
                    containerColor = badgeContainer,
                    contentColor = badgeContent,
                    shape = CookieBadgeShape,
                    size = 48.dp,
                    iconSize = 24.dp,
                )
            },
            headlineContent = {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            },
            supportingContent = {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            },
            trailingContent = {
                Icon(
                    Icons.Filled.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            },
        )
    }
}

@Composable
private fun QuickPresetsCard(
    presets: List<String>,
    shape: Shape,
    onPresetClick: (String) -> Unit,
) {
    val strings = LocalStrings.current
    Surface(
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                ExpressiveIconBadge(
                    icon = Icons.Filled.Sell,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    size = 40.dp,
                    iconSize = 20.dp,
                )
                Column {
                    Text(
                        text = strings.presetsLabel,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = strings.settingsPresetsDesc,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (presets.isEmpty()) {
                Text(
                    text = strings.presetsEmpty,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    presets.forEach { preset ->
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHighest,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            onClick = { onPresetClick(preset) },
                        ) {
                            Text(
                                text = "₹$preset /kg",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
