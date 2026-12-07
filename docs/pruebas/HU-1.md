# Pruebas de HU-1: Crear el proyecto con el General Framework IA

- Historia: docs/historias/INI-1.md (HU-1) · PR #1 (rama feat/HU-1-bootstrap, commit 44ea56f)
- Ejecutado por: QA, 2026-12-05
- Evidencias: docs/specs/HU-1-bootstrap/review.md, revisión de código del PR #1 y confirmación de Toms en Android Studio

| Caso | Criterio | Pasos | Resultado esperado | Resultado obtenido |
| --- | --- | --- | --- | --- |
| TC-1 | 1 · Módulos y compilación | Revisar settings.gradle.kts y ejecutar `./gradlew clean assembleDebug assembleRelease` | Existen :core:domain, :core:data, :core:ui y :app; ambas builds terminan bien | PASA (settings incluye los 4 módulos; BUILD SUCCESSFUL en debug y release, según review.md) |
| TC-2 | 2 · Pruebas unitarias | `./gradlew testDebugUnitTest` | Todas pasan | PASA (19/19, incluido KoinGraphVerificationTest) |
| TC-3 | 3 · Secretos fuera de Git | Revisar .gitignore y `git check-ignore` | local.properties, *.jks, *.keystore, .env* y keystore.properties ignorados | PASA (.gitignore revisado en el PR; check-ignore en review.md) |
| TC-4 | 4 · Android Studio | Abrir el proyecto en Android Studio, sincronizar, ejecutar «app» y poner un punto de interrupción en MainActivity.onCreate con Debug | Sincroniza sin pasos extra, la app arranca y el depurador se detiene en el punto de interrupción | PASA (Toms, 2026-12-05: sincroniza, ejecuta y el depurador se detiene en MainActivity.onCreate) |
| TC-5 | 5 · Paquete | Revisar app/build.gradle.kts y los namespaces de los módulos | applicationId y namespace = com.applications.toms.misdocsseguros | PASA (app/build.gradle.kts; módulos en com.applications.toms.misdocsseguros.core.*) |
| TC-6 | 6 · Zona YELLOW | Revisar el orden de los commits del PR | Ningún archivo de Gradle antes de aprobar las versiones | PASA (aprobación en df735ab; primer commit con Gradle en a4f9459, posterior) |

## Defectos

Ninguno crítico ni alto. Observaciones de la revisión de código, ninguna bloqueante:

- allowBackup por defecto hasta HU-8: ninguna build pública antes de HU-8.
- Escritura no atómica en FileStorage.write: deuda para INI-2 e INI-3.
- isReturnDefaultValues = true en los tests unitarios: revisar más adelante.

## Resultado

HU-1 APROBADA en QA: 6/6 casos pasan. El DOD «CI en verde» se cubre con la verificación local hasta HU-3.
