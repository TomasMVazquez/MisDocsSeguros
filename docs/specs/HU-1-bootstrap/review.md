# Auditoría Reviewer/QA: HU-1 bootstrap

- Fecha: 2026-12-05
- Rama: `feat/HU-1-bootstrap`
- Checklist: `.agents/skills/multi-agent-workflow/SKILL.md` §4 (8 puertas)
- Resultado: **APROBADA**, con un hallazgo corregido y deuda registrada

## Verificación ejecutada

| Comando | Resultado |
| --- | --- |
| `./gradlew clean testDebugUnitTest assembleDebug` con el JBR de Android Studio | BUILD SUCCESSFUL, sin avisos de Kotlin ni de AGP |
| `./gradlew testDebugUnitTest` | 19 tests, 0 fallos (`:core:domain` 7, `:core:data` 10, `:core:ui` 1, `:app` 1) |
| `./gradlew assembleRelease` (R8 + reducción de recursos) | BUILD SUCCESSFUL |
| Instalar y abrir en el emulador `Medium_Phone_API_37.0` | Arranca en frío sin crashes y muestra «MisDocsSeguros» |
| `git check-ignore` | `local.properties`, `*.jks`, `*.keystore`, `.env*`, `keystore.properties` y `build/` ignorados; `AGENTS.md`, `gradle/wrapper/` y `schemas/` versionados |

## Criterios de aceptación

| Criterio | Estado |
| --- | --- |
| Módulos del núcleo y `:app` existen y compilan | Cumplido |
| Las pruebas unitarias pasan | Cumplido (19/19) |
| `.gitignore` sin secretos, keystores ni `local.properties` | Cumplido |
| Android Studio sincroniza sin errores ni pasos extra y ejecuta y depura «app» | Simulado con el JDK de Android Studio e instalación en el emulador. **Toms lo confirma al abrir el proyecto en Android Studio** |
| `applicationId` y `namespace` = `com.applications.toms.misdocsseguros` | Cumplido en `app/build.gradle.kts` |
| Sin tocar Gradle antes de aprobar las versiones | Cumplido: el primer commit con archivos de Gradle (`a4f9459`) es posterior a la aprobación |

## Las 8 puertas

1. **Fidelidad al spec**: cumplida. Se añadió una variación aprobada durante la ejecución: `compileSdk` 37.2.
2. **Pureza Onion**: `:core:domain` es un módulo JVM puro, sin imports `android.*`, `androidx.*` ni Koin.
3. **UseCases obligatorios**: no aplica (no hay ViewModels en HU-1).
4. **Local-first y sync**: no aplica por ADR-0002. No hay Retrofit, OkHttp, WorkManager ni Outbox, y el manifiesto no declara `INTERNET`. El único permiso fusionado es `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`, un permiso de firma interno que añade `androidx.core`.
5. **Errores**: `safeLocalCall` relanza `CancellationException` de forma explícita y tiene un test que lo comprueba. `LogErrorReporter` solo registra la etiqueta y el tipo de excepción, nunca el mensaje, que podría incluir nombres de documentos. Todos los `DataError.Local` se traducen a `UiText` con un `when` exhaustivo.
6. **Compose, tema y accesibilidad**: no hay `Color(0x…)`, `sp`, textos literales ni `maxLines = 1`. La pantalla provisional usa los tokens de `MaterialTheme` y `spacing`, `heading()`, `@PreviewLightDark` y `@FontScalePreviews`.
7. **Grafo de Koin**: se usa la DSL de constructores y `KoinGraphVerificationTest` pasa.
8. **Calidad de tests**: los tests usan Fakes (`FakeErrorReporter`) y `TemporaryFolder`, sin mocks, y cubren la escritura y lectura de archivos, los errores, los archivos inexistentes y el intento de salir de la carpeta raíz con `../`.

## Hallazgos

| # | Severidad | Hallazgo | Acción |
| --- | --- | --- | --- |
| 1 | Media | `convention.kotlin.domain` declaraba las coroutines como `implementation`, aunque `AppDispatchers` expone `CoroutineDispatcher` en su API pública | Corregido: ahora son `api` |
| 2 | Baja (deuda) | Gradle avisa de que el JDK 21 se usa «auto-provisionado sin repositorios de toolchain». En este equipo funciona, pero en otro equipo o en CI sin JDK 21 la sincronización falla, y en Gradle 10 será un error | Añadir el plugin `org.gradle.toolchains.foojay-resolver-convention` en `settings.gradle.kts` (YELLOW). Propuesto para HU-3 |
| 3 | Baja (deuda) | El tema de la ventana es `Theme.Material.Light.NoActionBar`: en modo oscuro hay un destello claro antes de que Compose dibuje | HU-5 (tema claro y oscuro) |
| 4 | Info | `FileStorage.delete` devuelve éxito aunque el archivo no exista | Comportamiento idempotente aceptable; revisar en INI-3 |
| 5 | Info | Sin icono de la app | INI-6 |
