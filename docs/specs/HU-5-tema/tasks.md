# Implementation Tasks: HU-5 · Tema visual claro y oscuro

- **Spec**: `docs/specs/HU-5-tema/spec.md`
- **Execution Order**: `:core:ui` (design system) → `:app` (tema de ventana y manifiesto)

---

## Pre-Flight Gate
- [x] `spec.md` aprobado por Toms (2026-12-07).
- [x] YELLOW aprobado: `android:theme` del manifiesto de `:app` (sin permisos ni componentes nuevos).

## Slice 1: `:core:ui` design system
- [x] `Palette.kt` con los hex del diseño y los roles derivados (spec §5.1).
- [x] `ColorSchemes.kt`: `LightColors` / `DarkColors` con todos los roles.
- [x] `AppShapes` 8 / 16 / 24 dp; `AppSpacing.mediumSmall = 12.dp`; comentario de `AppTypography`.
- [x] `ColorSchemesTest`: paleta aprobada + contraste ≥ 4,5:1 en claro y oscuro.
- [x] **Verify**: `./gradlew :core:ui:testDebugUnitTest` (en local, Toms).

## Slice 2: `:app` tema de ventana
- [x] `values/` y `values-night/`: `colors.xml` (`window_background`) y `themes.xml` (`Theme.MisDocsSeguros`).
- [x] Manifiesto: `android:theme="@style/Theme.MisDocsSeguros"`.
- [x] `ManifestPolicyTest`: tema y color de ventana por modo.
- [x] `ThemeTokensPolicyTest`: sin colores ni `dp`/`sp` escritos a mano fuera del design system.
- [x] **Verify**: `./gradlew testDebugUnitTest lintDebug assembleDebug` (en local, Toms).
- [x] **Manual**: arranque en frío en modo claro y oscuro, sin destello blanco.
