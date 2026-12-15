# Revisión: HU-20 · Borrar de una vez el nombre del documento

- Revisor: subagente de contexto limpio, 2026-12-10, sobre `HU-20-borrar-nombre-documento` (db0b237).
- Resultado: **sin BLOQUEANTES**. Recomienda pasar a QA.

## Verificado
- Importar y editar comparten `DocumentDetailsForm`; sin código duplicado.
- `document_details_name_clear` existe en `values` y `values-es`; `ic_close` existe; zona táctil de 48 dp.
- Firma del `@Composable` sin datos ni lambdas nuevos; sin cambios en `UiAction`, `UiEffect`, ViewModel, dominio, datos ni Room.
- Sin comentarios nuevos; pruebas en formato `given …, when …, then …`.

## MEJORAS
1. Los nombres de las dos pruebas de ViewModel hablaban del botón en lugar de `OnNameChange("")`. **Corregida** (`when the name changes to empty`).
2. Faltaba este `review.md`. **Corregida.**

## No comprobado por el revisor
Ejecución de pruebas, Konsist y compilación: se hacen en la prueba conjunta local de `sprint/08`.
