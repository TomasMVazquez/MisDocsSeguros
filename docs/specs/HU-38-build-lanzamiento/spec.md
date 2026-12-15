# Feature Spec: HU-38 · Compilación de lanzamiento firmada

- **Status**: `DRAFT` (pendiente de aprobación de Toms) · **YELLOW**: Gradle y manifiesto
- **Branch**: `HU-38-build-lanzamiento` (sale de `sprint/16`, PR hacia `sprint/16`)
- **Feature Footprint**: `BUILD` · **Data Archetype**: `LOCAL_ONLY`
- **Target Modules**: `build-logic`, `:app`, `.github/workflows/`
- **Last Updated**: `2026-12-15`

## 1. Problema y objetivos
No existe un buildType `release` ni firma, y la revisión v1.3.4 dejó el `debug` explícito para después de INI-2 (ya toca). Hace falta generar un AAB firmado y que las capturas de la ficha se puedan hacer: Toms aprobó (2026-12-15) que la versión de depuración no use `FLAG_SECURE` y la de lanzamiento sí. El `applicationId` `com.applications.toms.misdocsseguros` queda fijado (aprobado).

### Criterios de aceptación
- [ ] AC1: `buildTypes.debug` explícito: depurable, sin minificar, con sufijo `.debug` en el `applicationId` y `-debug` en el `versionName` (así se instalan las dos a la vez).
- [ ] AC2: `buildTypes.release` explícito: `isDebuggable = false`, R8 en modo completo con reducción de recursos, reglas de R8 por módulo (Koin, Room, SQLCipher, Navigation 3 y Compose).
- [ ] AC3: `FLAG_SECURE` se activa solo fuera de depuración; `WindowSecurityPolicyTest` se actualiza para exigir las dos cosas: en `release` se pone antes de `setContent` y en `debug` no (comprobado sobre el código, y ADR-0007 recoge la excepción).
- [ ] AC4: La firma de lanzamiento lee la clave de subida de `local.properties` o de variables de entorno (`UPLOAD_STORE_FILE`, `UPLOAD_STORE_PASSWORD`, `UPLOAD_KEY_ALIAS`, `UPLOAD_KEY_PASSWORD`); **nunca** hay claves en el repositorio ni en los registros; sin claves el build `release` falla con un mensaje claro y el CI no firma.
- [ ] AC5: `versionCode = 1` y `versionName = "1.0.0"` para el primer lanzamiento; el código de versión se define en un solo sitio (`libs.versions.toml` o `gradle.properties`).
- [ ] AC6: `./gradlew bundleRelease` genera `app-release.aab`; `./gradlew assembleDebug` sigue siendo la comprobación del CI. El CI añade un paso `bundleRelease` **sin firma** (`-PskipSigning`) para detectar roturas de R8 en cada PR.
- [ ] AC7: La autoridad del `FileProvider` y todo lo que dependa del `applicationId` funciona con el sufijo `.debug` (la autoridad usa `${applicationId}`).
- [ ] AC8: Documentado en `docs/store/guia-publicacion.md` cómo crear la clave de subida con `keytool` y dónde guardarla (fuera del repositorio, con copia).

## 2. Aprobaciones YELLOW y decisiones para Toms
- **YELLOW**: tocar `build-logic` (convention plugin), `app/build.gradle.kts`, `libs.versions.toml` si el código de versión va ahí, y `ci.yml`. Sin dependencias nuevas.
- **Clave de subida**: la creas tú una vez (la guía lleva el comando) y la guardas fuera del repositorio; Play App Signing custodia la clave final. ¿De acuerdo?
- **Riesgo**: R8 puede quitar código que Koin, Room o SQLCipher usan por reflexión; el hilo lo prueba compilando `bundleRelease` y tú lo pruebas instalando el AAB en el móvil (casos de la lista manual).

## 3. Pruebas
- Cloud (JVM): `WindowSecurityPolicyTest`, `ManifestPolicyTest`, Konsist; el paso `bundleRelease` solo corre en el CI (Gradle). Local (Toms): `bundleRelease` firmado, instalar el AAB con `bundletool` o desde la prueba interna y recorrer biblioteca, bloqueo, escaneo, marca y compartir.
