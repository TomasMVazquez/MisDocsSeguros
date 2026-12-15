# Pruebas de DEF-12: compilación de `LibraryScreen` tras DEF-11

- Origen: el build local de `sprint/10` (`6510897`) fallaba en `:feature:library:presentation:compileDebugKotlin` con errores de exhaustividad del `when` y de sintaxis en `LibraryScreen.kt`.
- Causa: la rama `LaunchPhotoPicker` quedó con dos sentencias sin llaves tras `->`.
- Rama `DEF-12-compilar-selector` → `sprint/10` (PR 60, fusionado en `ea7abf0`).
- Fix: llaves en esa rama, como la de `LaunchFilePicker`.

| Caso | Criterio | Resultado obtenido |
| --- | --- | --- |
| TC-1 | `./gradlew testDebugUnitTest koverVerify lintDebug assembleDebug` compila el módulo de presentación | PASA (build local de Toms sobre `ea7abf0`) |

Resultado: 1/1 PASA.
