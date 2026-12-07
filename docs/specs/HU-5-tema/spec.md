# Feature Spec: HU-5 · Tema visual claro y oscuro

- **Status**: `APPROVED` (aprobado por Toms el 2026-12-07)
- **Slug**: `HU-5-tema`
- **Historia**: HU-5 (épica EP-3, iniciativa INI-1) — `docs/historias/INI-1.md`
- **Target Modules**: `:core:ui` (designsystem), `:app` (manifiesto y recursos del tema de ventana)
- **Rama**: `claude/project-thread-2cthon` (sale de `sprint/02`, PR hacia `sprint/02`)
- **Last Updated**: `2026-12-07`

---

## 1. Problem Statement & Goals

Hoy `AppTheme` usa los colores, formas y tipografía de base de Material 3 (violeta), no los aprobados en `docs/design/design-system.md`. Además el manifiesto declara `@android:style/Theme.Material.Light.NoActionBar`: en modo oscuro la ventana se pinta blanca durante el arranque, antes de que Compose dibuje (deuda técnica anotada en `PROJECT_STATE.md`). HU-5 aplica el sistema de diseño y quita ese destello.

### Acceptance Criteria (copiados de HU-5)
- [ ] Dado el móvil en modo claro, cuando abro la app, entonces se muestra el tema claro; y en modo oscuro, el tema oscuro.
- [ ] Dado el código, cuando se revisan las pantallas, entonces no hay colores ni tamaños escritos a mano: todo sale del tema.

Verificación:
- Manual (Toms, emulador o móvil): arrancar la app en frío en modo claro y en modo oscuro; el fondo es crema `#FBF8F1` / casi negro `#141512` desde el primer fotograma (sin destello blanco), y la pantalla provisional usa la paleta verde salvia.
- `ColorSchemesTest` (`:core:ui`, JVM): los roles de la tabla de la paleta coinciden con el diseño y todos los pares texto/fondo cumplen contraste ≥ 4,5:1 (WCAG AA) en claro y oscuro.
- `ThemeTokensPolicyTest` (`:app`, JVM): ningún `.kt` de `src/main` fuera de `core/ui/.../designsystem/` contiene `Color(0x…)`, `Color.Red` y similares, ni literales `N.dp` / `N.sp`.
- `ManifestPolicyTest` (`:app`, JVM): la aplicación usa `@style/Theme.MisDocsSeguros`, definido en `values/` y `values-night/` con `android:windowBackground` del color de superficie de cada modo.
- `./gradlew testDebugUnitTest lintDebug assembleDebug` en verde (en local, antes del PR).

### Explicit Non-Goals (YAGNI)
- **Color dinámico** (Material You): descartado por el diseño (la marca usa siempre su paleta).
- **Selector de tema dentro de la app** (claro/oscuro/sistema): no lo pide la historia; se sigue el modo del sistema.
- **Fuentes descargadas**: la tipografía es Roboto del sistema con la escala Material 3, que ya coincide con el diseño (`displaySmall` 36 sp … `labelLarge` 14 sp). `AppTypography` no cambia.
- **Icono de la app y splash con icono**: INI-6. El splash del sistema (Android 12+) toma el color de `windowBackground`, suficiente para quitar el destello.
- **Componentes base** (tarjeta de documento, chips, botón flotante, hoja de compartir): llegan con sus historias. Allí se aplican las formas concretas (botón flotante 16 dp con `shapes.medium`, hoja inferior 24 dp con `shapes.large`).
- **`androidx.core:core-splashscreen` o AppCompat/MDC**: no se añaden dependencias; el tema de ventana hereda de los temas de la plataforma.

---

## 2. YELLOW-Zone Approvals Required

- [ ] Dependencies in `gradle/libs.versions.toml`: `None`
- [ ] New/modified Gradle modules or `build-logic` plugins: `None`
- [ ] Room database schema changes / migrations: `None`
- [ ] **`AndroidManifest.xml`** de `:app`: solo cambia `android:theme` a `@style/Theme.MisDocsSeguros`. Sin permisos ni componentes nuevos.

---

## 3. `:domain` Contracts

Sin cambios.

## 4. `:data` Storage

Sin cambios.

## 5. `:presentation` / Design system

### 5.1 Colores (`core/ui/.../designsystem/color/`)
- `Palette.kt` (internal): los valores hex de `design-system.md` como `Color(0xFF…)`. Es el único sitio del código con colores escritos a mano.
- `ColorSchemes.kt`: `LightColors` y `DarkColors` con `lightColorScheme(...)` / `darkColorScheme(...)` con todos los roles de la tabla. `background = surface`, `onBackground = onSurface`, `surfaceTint = primary`.
- Roles de Material 3 que la tabla del diseño no define. Si no se dan, Material usa los de base (violeta) en componentes como `Card`, `Snackbar` o `NavigationBar`. **Propuesta derivada de la paleta, a aprobar con esta spec:**

| Rol | Claro | Oscuro | Criterio |
| --- | --- | --- | --- |
| onSecondary | #FFFFFF | #3A2F1B | Texto sobre secondary (≥ 4,5:1) |
| tertiary / onTertiary / tertiaryContainer / onTertiaryContainer | = secondary y sus `on`/`container` | = secondary y sus `on`/`container` | El diseño no tiene terciario: se reutiliza el acento cálido |
| errorContainer / onErrorContainer | #F9DEDC / #410E0B | #8C1D18 / #F9DEDC | Valores de base de Material 3 |
| outlineVariant | #CAC6BA | #45473F | Divisores suaves |
| inverseSurface / inverseOnSurface / inversePrimary | #32312C / #F4F0E7 / #A6D1B3 | #E6E2D9 / #31302B / #3F6B50 | Snackbars |
| surfaceDim / surfaceBright | #DCD9D0 / #FBF8F1 | #141512 / #3A3B36 | Escala de superficies en la gama crema |
| surfaceContainerLowest → Highest | #FFFFFF, #F5F2EA, #F0EDE4, #EAE7DE, #E6E2D6 | #0F100D, #1C1D19, #20211D, #2A2B27, #353631 | `surfaceContainerHighest` claro = surfaceVariant (fondo de tarjetas) |

### 5.2 Formas (`theme/AppShapes.kt`)
`Shapes(small = 8 dp, medium = 16 dp, large = 24 dp)`; `extraSmall` (4 dp) y `extraLarge` (28 dp) quedan los de Material 3.

### 5.3 Espaciados (`theme/AppSpacing.kt`)
El diseño pide 4, 8, 12, 16, 24 y 32 dp; falta 12. Se añade `mediumSmall = 12.dp` entre `small` y `medium` (los demás nombres no cambian).

### 5.4 Tipografía
Sin cambios (ver Non-Goals). Se actualiza el comentario de `AppTypography`.

### 5.5 Tema de ventana (`:app`, quita el destello)
- `res/values/colors.xml`: `window_background = #FBF8F1`. `res/values-night/colors.xml`: `window_background = #141512`.
- `res/values/themes.xml`: `Theme.MisDocsSeguros` con padre `android:Theme.Material.Light.NoActionBar`, `android:windowBackground` y `android:colorBackground` = `@color/window_background`.
- `res/values-night/themes.xml`: mismo estilo con padre `android:Theme.Material.NoActionBar`.
- Los iconos de las barras del sistema los ajusta `enableEdgeToEdge()` según el modo; no hace falta nada más en el tema.
- Los dos hex del XML repiten `surface` de `Palette.kt`: `ManifestPolicyTest` comprueba que coinciden con el diseño para que no se desincronicen.

### 5.6 Pantallas
`StartScreen` ya usa solo `MaterialTheme` (colores, tipografía, `spacing`). Sin cambios salvo lo que detecte `ThemeTokensPolicyTest`.

### Screen States & Accessibility
- Contraste AA comprobado por prueba (5.1). Sin cambios de semántica ni de textos.
