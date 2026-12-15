# Pruebas de HU-5: Tema visual claro y oscuro

- Historia: docs/historias/INI-1.md (HU-5) · PR #9 (rama claude/project-thread-2cthon, commit 7a5b7ef, head 16782f6, fusionado en sprint/02 con df8bc60 sin CI, como establece el flujo del sprint)
- Ejecutado por: QA, 2026-12-07
- Evidencias: docs/specs/HU-5-tema/spec.md y tasks.md (verificación local y manual de Toms registrada en 3f7dc99), revisión de código del PR #9 contra docs/design/design-system.md y check run «Test, Lint & Assemble Debug» en 7db8898 (PR #11 sprint/02 → develop): `success`, con `:core:ui:testDebugUnitTest` y `:app:testDebugUnitTest` ejecutados sin caché
- Re-ejecución: 2026-12-07 sobre `sprint/02` (247419a): búsqueda de `Color(0x…)`, `N.dp` y `N.sp` fuera de designsystem sin resultados; mismos resultados. Registro retroactivo: HU-5 se fusionó en `sprint/02` antes de fijar el QA (a) en AGENTS.md (regla 1b).

| Caso | Criterio | Pasos | Resultado esperado | Resultado obtenido |
| --- | --- | --- | --- | --- |
| TC-1 | 1 · Sigue el modo del sistema | Arrancar la app en frío con el móvil en modo claro y en modo oscuro; revisar AppTheme.kt, values/ y values-night/ | Tema claro en modo claro y oscuro en modo oscuro, sin destello blanco al arrancar | PASA (Toms, 2026-12-07: arranque en frío en claro y oscuro sin destello, tasks.md «Manual» marcado en 3f7dc99. Código: `AppTheme(darkTheme = isSystemInDarkTheme())` elige `DarkColors`/`LightColors`; `Theme.MisDocsSeguros` en values (`#FBF8F1`) y values-night (`#141512`) como `windowBackground`; manifiesto con `@style/Theme.MisDocsSeguros`; `ManifestPolicyTest` lo comprueba) |
| TC-2 | 2 · Nada escrito a mano | Revisar los `.kt` de `src/main` fuera de `designsystem/`; ejecutar `ThemeTokensPolicyTest` y `ColorSchemesTest` | Sin colores ni tamaños escritos a mano: todo sale del tema | PASA (los únicos `Color(0x…)` están en designsystem/color/Palette.kt; StartScreen usa `MaterialTheme.colorScheme`, `typography`, `spacing` y `stringResource`; la búsqueda de `Color(`, `.dp`, `.sp` y literales de texto fuera de designsystem solo encuentra `MaterialTheme.spacing.medium`. Los hex de Palette.kt coinciden con la tabla de design-system.md; `ColorSchemesTest` (paleta + contraste ≥ 4,5:1) y `ThemeTokensPolicyTest` pasan en CI del PR #11 y en local según Toms) |

Comprobaciones adicionales (checklist §4 del SKILL.md, puertas 1, 6 y 9):

- Fidelidad a la spec: roles derivados (§5.1), formas 8/16/24 dp (§5.2), `AppSpacing.mediumSmall = 12.dp` (§5.3) y tema de ventana (§5.5) implementados tal cual; sin dependencias nuevas ni color dinámico (YAGNI).
- Compose: `StartScreen` con `@PreviewLightDark` y `@FontScalePreviews`; sin `maxLines = 1` ni `Ellipsis`; texto en recursos.
- Manifiesto: solo cambia `android:theme`; sin permisos ni componentes nuevos.

## Defectos

Ninguno crítico, alto ni medio. Observaciones de prioridad baja, ninguna bloqueante:

- Bajo · `ThemeTokensPolicyTest` solo detecta `Color(0x…)`, colores con nombre y literales `N.dp`/`N.sp`; no detecta `Color(r, g, b)`, `Dp(…)` ni `TextUnit(…)`. Hoy no hay ninguno, pero la regla es más estricta que la prueba.
- Bajo · `ColorSchemesTest` verifica los 15 roles de la tabla del diseño, pero no los valores de los roles derivados (spec §5.1, por ejemplo `outlineVariant`, `surfaceContainer*`, `inverseSurface`), aunque sí su contraste. Revisados a mano: coinciden con la spec.
- Bajo · Trazabilidad: spec.md sigue en `APPROVED` con los criterios sin marcar, aunque la historia está hecha (sprint-02.md).

## Resultado

HU-5 APROBADA en QA: 2/2 casos pasan (0 pendientes, 0 fallos). La CI no corrió en el PR #9 (por diseño), pero sí en el PR #11, en verde.
