# Pruebas de HU-8: Aplicar los ajustes de arquitectura al proyecto

- Historia: docs/historias/INI-1.md (HU-8) · PR #6 (rama claude/project-thread-z7sx2x, head 8750b91, fusionado en develop con d63ae16)
- Ejecutado por: QA, 2026-12-07
- Evidencias: docs/specs/HU-8-ajustes-arquitectura/spec.md y tasks.md, revisión de código en origin/sprint/02 (`git diff 1f77d48 d63ae16`), check runs «Test, Lint & Assemble Debug» en 8750b91 (PR #6), d63ae16 (push a develop) y 7db8898 (PR #11), todos `success`
- Re-ejecución: 2026-12-07 sobre `sprint/02` (247419a): búsqueda de red/sync, manifiesto, reglas de backup y settings.gradle.kts revisados de nuevo; mismos resultados. Registro retroactivo: HU-8 se fusionó en develop antes de fijar el QA (a) en AGENTS.md (regla 1b).

| Caso | Criterio | Pasos | Resultado esperado | Resultado obtenido |
| --- | --- | --- | --- | --- |
| TC-1 | 1 · Sin red ni sincronización (ADR-0002) | `grep -riE "retrofit\|okhttp\|work-runtime\|workmanager\|outbox\|INTERNET"` en *.kts, *.toml, *.kt y *.xml; revisar app/src/main/AndroidManifest.xml | Sin Retrofit, OkHttp, WorkManager ni tabla Outbox; el manifiesto no declara INTERNET | PASA (solo aparecen comentarios que citan ADR-0002 en AndroidFeatureDataConventionPlugin.kt, MisDocsSegurosApp.kt y el manifiesto, más la propia prueba; gradle/libs.versions.toml sin esas librerías; manifiesto sin `uses-permission`; `ManifestPolicyTest` lo comprueba y pasó en CI) |
| TC-2 | 2 · :core:security y D1 (ADR-0003) | Revisar settings.gradle.kts, los build.gradle.kts de cada módulo y el diagrama D1 de docs/architecture.md | Existe :core:security y las dependencias coinciden con D1 | PASA (`include(":core:security")`; :core:security → domain (api); :core:data → domain (api) + security; :core:ui → domain (api); :app → domain, data, ui, security (domain directo permitido como raíz de composición, spec §6); :core:domain sin dependencias ni imports de android/Koin/Room. `coreSecurityModule` vacío conectado en AppModules.kt y cubierto por KoinGraphVerificationTest) |
| TC-3 | 3 · Sin copia de seguridad (ADR-0007) | Revisar el manifiesto, res/xml/data_extraction_rules.xml y res/xml/backup_rules.xml | allowBackup=false y las reglas excluyen todo | PASA (`allowBackup="false"`, `dataExtractionRules` y `fullBackupContent` apuntan a reglas que excluyen los 9 dominios en `cloud-backup`, `device-transfer` y `full-backup-content`, sin ningún `include`; `ManifestPolicyTest` lo comprueba) |
| TC-4 | 4 · Compila y pasan las pruebas | Check runs de GitHub en el PR #6 y en el PR #11 | Compilación, pruebas y lint en verde | PASA (`success` en 8750b91 y d63ae16; en el PR #11 (7db8898) `:app:testDebugUnitTest` se ejecuta sin caché y pasan testDebugUnitTest, lintDebug y assembleDebug) |

Comprobaciones adicionales (checklist §4 del SKILL.md, puertas 2, 7 y 9):

- Onion: :core:domain es Kotlin puro (convention.kotlin.domain, sin dependencias).
- Koin: `coreSecurityModule` en `appModules`; `KoinGraphVerificationTest` pasa en CI.
- Manifiesto: solo `MainActivity` exportada (necesario por el LAUNCHER); sin permisos, sin tráfico en claro, sin PendingIntent.

## Defectos

Ninguno crítico, alto ni medio. Observaciones de prioridad baja, ninguna bloqueante:

- Bajo · Documentación desactualizada: README.md sigue listando `core/security` en «Módulos planificados» (línea 70) y no en los módulos que ya existen.
- Bajo · Trazabilidad: spec.md sigue en `APPROVED` con los criterios sin marcar y tasks.md tiene sin marcar las tareas **Verify** de los slices 1 y 2 y la verificación final. La CI del PR #6 cubre la compilación y las pruebas, pero el manifiesto fusionado (`processDebugMainManifest`) no se revisó: `ManifestPolicyTest` solo mira el manifiesto fuente. Ninguna dependencia actual añade INTERNET (AndroidX, Compose, Koin, DataStore), así que el riesgo es bajo.
- FLAG_SECURE (ADR-0007) queda para INI-2 por decisión documentada en la spec: no es un defecto de HU-8.

## Resultado

HU-8 APROBADA en QA: 4/4 casos pasan (0 pendientes, 0 fallos).
