# Tasks: HU-7 · Accesibilidad base

Spec: `docs/specs/HU-7-accesibilidad/spec.md` (aprobada por Toms el 2026-12-08). Rama `HU-7-accesibilidad-base`.
Skills: `compose-accessibility`, `android-compose-ui`, `android-testing`.

## Slice 1 · `:app` prueba de política (TDD)
- [x] RED: casos del detector en `AccessibilityPolicyTest` con `TODO("TDD RED")`; fallan con `NotImplementedError` (nube, kotlinc + JUnit, 5/5 en rojo) — commit 4d064a3
- [x] GREEN: detector mínimo y recorrido de `src/main`; 5/5 en verde en la nube
- [x] REFACTOR: regex de descripción vacía más legible

## Slice 2 · `:core:ui` (Compose, sin prueba JVM)
- [x] `EmptyState` agrupa título y mensaje con `accessibilityBlock()` (una parada de TalkBack)
- [x] `accessibilityClick` añade `minimumInteractiveComponentSize()` (48 dp)

## Verificación
- [x] Compilación local de Toms (2026-12-08, BUILD SUCCESSFUL): `./gradlew testDebugUnitTest koverVerify lintDebug assembleDebug`
- [ ] QA manual (`docs/pruebas/HU-7.md`): letra 100/150/200 % en vertical PASA (título completo, cambio 4 no necesario); horizontal PASA (se desplaza); falta TalkBack
