# Revisión (Reviewer) · `chore-revisar-framework-actualizado` → `sprint/06`

Fecha: 2026-12-09 · Reviewer: subagente con contexto limpio · Commits revisados: 3ccb00a…8162c31.

## Resumen
El refactor a `screens/{library,details,viewer}` conserva el comportamiento: efectos, snackbars con «Reintentar», `BackHandler`, semántica de accesibilidad, comentarios del porqué, parámetros por defecto y previews intactos. Los mappers son idénticos a las antiguas funciones privadas. Paquetes y directorios coinciden, no quedan referencias a `*Route` ni a los paquetes antiguos, y no hay `Color(0x…)` ni excepciones tragadas.

## Bloqueantes
Ninguno detectable sin compilar. Falta el build local de Toms.

## Mejoras y cómo se resolvieron (39f9241)
- **M1** Plantillas `docs/templates/module-rules/` seguían en v1.2.1 → copiadas las v1.3.4.
- **M2** `LibraryState` y `DocumentDetailsState` sin prueba (Kover) → aceptado y documentado en `revision-v1.3.4.md`; si `koverVerify` baja del 70 %, se añade su prueba.
- **M3** Componentes y mappers públicos → pasan a `internal`.
- **M4** Los skills hablan de ramas desde `develop` → nueva regla 1d en `AGENTS.md`: mandan las reglas 1a–1c.

## Menores
- Tier M remite a la nota de la regla 2 para la nube → hecho.
- `build-logic/AGENTS.md`: `debug` explícito anotado como pendiente (punto 8) → hecho.
- `ORCHESTRATOR.md` y `docs/dod.md` no necesitan cambios (la DoD ya exige `testDebugUnitTest`).
- Frase de las 44 pruebas ajustada; líneas en blanco finales eliminadas.

## Veredicto
Aprobado con cambios menores, ya aplicados. El merge depende del build local: `./gradlew testDebugUnitTest koverVerify lintDebug assembleDebug`.
