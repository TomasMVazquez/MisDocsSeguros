# Feature Spec: chore · Textos e iconos en `core:ui` (framework v1.3.7)

- **Status**: `APPROVED` (Toms, 2026-12-13); implementado, pendiente de compilación local (AC5)
- **Branch**: `chore-iconos-core-ui` (sale de `sprint/12`, PR hacia `sprint/12`). Tier M. 1 punto (acordado por Toms, 2026-12-13).
- **Feature Footprint**: `UI_ONLY` · **Target Modules**: `:core:ui`, `:feature:library:presentation`, `:app`
- **Last Updated**: `2026-12-13`

## 1. Objetivo
Cumplir la regla nueva del framework v1.3.7 (`docs/framework/revision-v1.3.7.md`): textos e iconos solo en `:core:ui`.

### Criterios de aceptación
- [x] AC1: los 30 drawables de `feature/library/presentation/src/main/res/drawable/` están en `core/ui/src/main/res/drawable/` y no queda ningún `res/drawable*` fuera de `:core:ui` (salvo los `mipmap` del lanzador en `:app`).
- [x] AC2: `strings.xml` pasa a `strings_core.xml`, y `strings_errors.xml` y `strings_security.xml` se fusionan en él; queda `strings_library.xml` como `strings_<feature>.xml`. El conjunto de claves (es y en) no cambia.
- [x] AC3: las features usan `import …core.ui.R as CoreUiR` para textos e iconos; `R.drawable.x` y `R.string.x` de la feature se sustituyen. Sin cambio visible.
- [x] AC4: nueva comprobación de vigilancia (dentro de `ArchitectureBoundaryTest` o `HardcodedTextPolicyTest` en `:app`): falla si `feature/**`, `:core:data` o `:app` contienen `res/drawable*` o etiquetas `<string>`, `<plurals>`, `<string-array>` (ignora `res/xml`, `res/raw`, `mipmap`). RED primero: falla con los 30 iconos en la feature; luego verde.
- [ ] AC5: `./gradlew testDebugUnitTest koverVerify lintDebug assembleDebug` en verde, y recorrido de la app con todos los iconos visibles (biblioteca, categorías, datos, visor).

### Fuera de alcance
- Cambiar o rediseñar iconos; iconos de categoría ya existentes en base de datos (las claves de icono no cambian).

## 2. YELLOW
- Ninguno (sin Gradle, manifiesto ni Room). Compilación local de Toms obligatoria antes de fusionar (muchos `R`).

## 3. Diseño técnico y pruebas
- Mover con `git mv` (conserva historia) y sustituir por búsqueda; script en la nube que compara los nombres de recursos antes y después (idénticos). Revisión a mano de imports por la falta de compilación Android en la nube.
- Verificar que los iconos de categoría que se resuelven por nombre (`ic_category_*`) siguen encontrándose (`TranslationsPolicyTest` y un test del mapeo de iconos).
- Choques con HU-29: la pantalla nueva de recorte debe usar `CoreUiR` desde el principio; el segundo en fusionar integra `sprint/12`.
