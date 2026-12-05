---
name: compose-accessibility
description: >-
  Enforces Android Jetpack Compose accessibility (a11y) best practices — 1.5x+ font
  scaling with zero text truncation, TalkBack semantics & AccessibilityExtensions
  (:core:ui), 48.dp minimum touch targets, WCAG MaterialTheme contrast pairing,
  and @FontScalePreviews verification. Use whenever creating, redesigning, or
  reviewing Compose UI components, cards, lists, dialogs, or screens.
---

# Jetpack Compose Accessibility (a11y) Standards

Whenever creating, modifying, or reviewing Jetpack Compose components, cards, lists, dialogs, or screens in `:core:ui` or `:feature:*:presentation`, you **MUST** enforce all rules below.

---

## 1. Text Scaling & Zero-Truncation Policy (`1.15x` – `1.5x+`)

Users with low vision frequently run system font scaling at **`1.15x`, `1.3x`, or `1.5x+`**. Truncating text hides critical data (titles, user names, amounts, dates, or statuses) with no way to read the clipped content.

### Mandatory Rules
1. **NEVER use `maxLines = 1` or `overflow = TextOverflow.Ellipsis`** on `Text` composables unless explicitly requested in the approved feature `spec.md`.
2. **Allow natural multi-line wrapping** when font scale increases or on narrow viewports.
3. **NEVER hardcode fixed heights** (`Modifier.height(...)` or `Modifier.size(...)`) on containers holding `Text` (cards, chips, badges, list rows, buttons). Use `Modifier.heightIn(min = ...)` and padding so containers expand vertically with scaled text.
4. **Use Proportional `Row` Weights or `FlowRow`**:
   - When placing primary text beside trailing status badges/metadata in a `Row`, assign proportional weights (e.g., `Modifier.weight(0.7f)` for main text and `Modifier.weight(0.3f)` for trailing status) or switch to `FlowRow` so neither column clips at `1.5f` font scale.

### Canonical Layout Pattern

```kotlin
// RIGHT — Scales cleanly up to 1.5x+ font size without truncation
Row(
    modifier = Modifier
        .fillMaxWidth()
        .padding(MaterialTheme.spacing.medium),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium)
) {
    Column(
        modifier = Modifier.weight(0.7f),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraSmall)
    ) {
        Text(
            text = item.title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = item.subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    Row(
        modifier = Modifier.weight(0.3f),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.End
    ) {
        Text(
            text = item.statusLabel,
            style = MaterialTheme.typography.labelSmall,
            textAlign = TextAlign.End
        )
    }
}

// WRONG — Clips critical text at 1.15x - 1.5x font scale
Text(
    text = item.title,
    style = MaterialTheme.typography.titleSmall,
    maxLines = 1,
    overflow = TextOverflow.Ellipsis
)
```

---

## 2. TalkBack, Screen Readers & Semantics

Screen readers rely on the Compose semantics tree to announce UI elements in a logical, non-repetitive sequence.

### Mandatory Rules
1. **Decorative Icons & Images**: Set `contentDescription = null` when an icon is purely decorative OR when adjacent `Text` inside the same merged container already conveys its meaning.
2. **Standalone Interactive / Status Icons**: Always supply a localized `stringResource(R.string.*)` for `contentDescription` on standalone `IconButton`s or icon-only indicators.
3. **Merge Related Descendants**:
   - `Card(onClick = ...)`, `Button(...)`, and `Modifier.clickable(...)` automatically merge descendants.
   - For non-clickable composite blocks (e.g., a summary header, metric tile, or avatar + label row), merge descendants with `Modifier.accessibilityBlock()` so TalkBack reads them as one coherent announcement instead of separate swipes.
4. **Explicit Click Labels & Logical Traversal Order**:
   - Supply an explicit action label (`onClickLabel`) on clickable containers so TalkBack announces *"Double tap to <action>"*.
   - When visual placement differs from logical reading order (e.g., a top-right Close icon in a dialog that visually precedes or interrupts title reading), control order via `Modifier.accessibilityGroup()` and `Modifier.accessibilityGroupIndex(index)`.

### Canonical `AccessibilityExtensions.kt` (`:core:ui`)

Provide and use these standard modifier helpers from `:core:ui`:

```kotlin
package com.app.core.ui.accessibility

import androidx.compose.foundation.clickable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex

fun Modifier.accessibilityBlock(): Modifier =
    semantics(mergeDescendants = true) {}

fun Modifier.accessibilityClick(
    label: String,
    role: Role = Role.Button,
    onClick: () -> Unit
): Modifier = clickable(
    role = role,
    onClickLabel = label,
    onClick = onClick
)

fun Modifier.accessibilityClickLabel(label: String): Modifier =
    semantics {
        onClick(label = label, action = null)
    }

fun Modifier.accessibilityGroup(): Modifier =
    semantics { isTraversalGroup = true }

fun Modifier.accessibilityGroupIndex(index: Float): Modifier =
    semantics { traversalIndex = index }
```

---

## 3. Touch Targets & Interactive Roles

1. **Minimum `48.dp × 48.dp` Touch Target**:
   - Every interactive element (`IconButton`, clickable `Card`, chip, custom control) **MUST** maintain at least a `48.dp × 48.dp` touch target.
   - Prefer Material 3 interactive components (`Card(onClick = ...)`, `IconButton`, `FilterChip`, `Button`), which enforce `LocalMinimumInteractiveComponentSize` automatically.
   - On custom `Modifier.clickable` elements, apply `Modifier.minimumInteractiveComponentSize()` or `Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)`.
2. **Semantic `Role`**:
   - Always specify `role = Role.Button` (or `Role.Checkbox`, `Role.Switch`, `Role.Tab`) and `onClickLabel = stringResource(...)` when attaching `clickable` / `toggleable` to custom containers.

---

## 4. WCAG Color Contrast & Visual Clarity

1. **Strict Container ↔ `on*` Token Pairing**:
   - Always pair `MaterialTheme.colorScheme` containers with their matching `on*` foreground token:
     - `primaryContainer` ↔ `onPrimaryContainer`
     - `secondaryContainer` ↔ `onSecondaryContainer`
     - `tertiaryContainer` ↔ `onTertiaryContainer`
     - `errorContainer` ↔ `onErrorContainer`
     - `surface` / `surfaceContainer*` ↔ `onSurface` (primary text) or `onSurfaceVariant` (secondary text)
2. **No Low-Alpha Readable Text**:
   - **NEVER** drop active text alpha below `0.7f` (`color.copy(alpha = ...)`). Use `MaterialTheme.colorScheme.onSurfaceVariant` for secondary emphasis; reserve `0.38f` alpha strictly for disabled controls.
3. **Never Convey State by Color Alone**:
   - Always pair semantic status colors (success, warning, sync-conflict, error) with explicit text labels or distinct icons for color-blind accessibility.

---

## 5. Multi-Scale Previews (`@FontScalePreviews` in `:core:ui`) & Audit Checklist

Define `@FontScalePreviews` in `:core:ui` and apply it alongside `@PreviewLightDark` on screens and reusable cards:

```kotlin
package com.app.core.ui.preview

import android.content.res.Configuration
import androidx.compose.ui.tooling.preview.Preview

@Preview(name = "0.85x Small", fontScale = 0.85f, showBackground = true)
@Preview(name = "1.0x Default", fontScale = 1.0f, showBackground = true)
@Preview(name = "1.15x Large", fontScale = 1.15f, showBackground = true)
@Preview(name = "1.5x Extra Large", fontScale = 1.5f, showBackground = true)
@Preview(
    name = "1.5x Extra Large Dark",
    fontScale = 1.5f,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    showBackground = true
)
annotation class FontScalePreviews
```

### Pre-Completion Accessibility Checklist
- [ ] Zero `maxLines = 1` or `TextOverflow.Ellipsis` calls hiding content at `1.5f` font scale.
- [ ] Zero fixed `Modifier.height(...)` on containers holding `Text`.
- [ ] Multi-column `Row`s use proportional `Modifier.weight(...)` or `FlowRow` so text wraps without clipping.
- [ ] Decorative icons use `contentDescription = null`; standalone icons use localized `stringResource(...)`.
- [ ] Non-clickable composite info blocks use `Modifier.accessibilityBlock()`, and clickable elements have `>= 48.dp` touch targets + `onClickLabel`.
- [ ] All `MaterialTheme.colorScheme` containers pair with matching `on*` tokens, and `@FontScalePreviews` is present.
