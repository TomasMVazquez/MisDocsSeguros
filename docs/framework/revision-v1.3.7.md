# Revisión del framework v1.3.7 (sprint 12)

- Fecha: 2026-12-13 · Estado: APROBADA por Toms (2026-12-13, «Adoptar y migrar»)
- Origen: General Framework IA en el PC de Toms (`FRAMEWORK_STATE.md`, v1.3.7 del 2026-12-13, rama `feat/core-ui-centralized-resources`). Versión actual del proyecto: v1.3.6.
- Tarea: `chore-revisar-framework-6` (sprint 12, primera en orden).

## Cambio en el framework (v1.3.7)

`:core:ui` pasa a ser el dueño exclusivo de **textos e iconos**:

1. Todos los `<string>`, `<plurals>` y `<string-array>` viven en `:core:ui/src/main/res/values/` en `strings_core.xml` y `strings_<feature>.xml` (y sus `values-es/`).
2. Todos los iconos y drawables de interfaz (`res/drawable*/`) viven en `:core:ui/src/main/res/`. Excepción: los `mipmap` del lanzador en `:app`.
3. Las features consumen los recursos con `import <paquete>.core.ui.R as CoreUiR`.
4. Otros recursos técnicos (`res/xml/`, `res/raw/`) siguen pudiendo estar en cada módulo (no se bloquea `androidResources`).
5. Vigilancia: una comprobación nueva en `ArchitectureBoundaryTest` (`:app`) falla si `feature/**` o `core/data/**` contienen `res/drawable*` o etiquetas `<string>`, `<plurals>`, `<string-array>`; más la puerta 6 del Reviewer.

## Impacto en el proyecto

- **Textos**: ya están todos en `:core:ui` desde el sprint 11 (PR 64), en `strings.xml`, `strings_errors.xml`, `strings_library.xml` y `strings_security.xml`. El framework nombra `strings_core.xml` y `strings_<feature>.xml`: habría que renombrar `strings.xml` → `strings_core.xml` y fusionar `strings_errors.xml` y `strings_security.xml` en `strings_core.xml`. Cambio mecánico, sin cambio visible.
- **Iconos**: 30 drawables siguen en `feature/library/presentation/src/main/res/drawable/` (`ic_add`, `ic_camera`, `ic_category_*`…) y 1 ya está en `:core:ui` (`ic_empty_folder`). Hay que moverlos a `:core:ui` y cambiar las referencias `R.drawable.x` por `CoreUiR.drawable.x`.
- **Imports**: el código que usa `R` de `:core:ui` hoy lo importa sin alias; el framework pide el alias `CoreUiR`. Cambio mecánico.
- **Vigilancia**: ampliar nuestro `ArchitectureBoundaryTest`/`HardcodedTextPolicyTest` con la comprobación de que no hay drawables ni textos fuera de `:core:ui` (hoy solo comprobamos los textos).
- Sin cambios de Gradle, manifiesto, Room ni dependencias. La cobertura Kover no cambia.
- Riesgo: 31 archivos de iconos y unas decenas de referencias cambian; en la nube no se compila Android, así que Toms debe compilar en local antes de fusionar (como el chore de textos).

## Decisión propuesta

1. Adoptar v1.3.7: reglas en `AGENTS.md`, `docs/dod.md` y puerta 6 del Reviewer.
2. Hacer la migración de iconos, el renombrado de archivos de textos y el alias `CoreUiR` en una rama `chore-iconos-core-ui` (Tier M), con spec y compilación local de Toms. Propuesta de puntos: 1.
3. Ampliar el test de vigilancia dentro de la misma rama (RED primero: falla con los 30 iconos en la feature, luego verde).

Aprobada. Reglas adoptadas en `AGENTS.md`, `docs/dod.md` y `PROJECT_STATE.md`; la migración va en `chore-iconos-core-ui`.
