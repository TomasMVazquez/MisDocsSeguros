# Feature Spec: HU-8 · Aplicar los ajustes de arquitectura al proyecto

- **Status**: `APPROVED` (aprobado por Toms el 2026-12-07)
- **Slug**: `HU-8-ajustes-arquitectura`
- **Historia**: HU-8 (épica EP-1, iniciativa INI-1) — `docs/historias/INI-1.md`
- **Target Modules**: `:core:security` (nuevo), `:core:data`, `:app`, `settings.gradle.kts`
- **Rama**: `claude/project-thread-z7sx2x`
- **Last Updated**: `2026-12-07`

---

## 1. Problem Statement & Goals

HU-1 creó el proyecto con el bootstrap del framework y dejó fuera los ajustes que piden las decisiones del sprint 0 (ADR-0002, ADR-0003, ADR-0007). HU-8 los aplica para que la app cumpla la privacidad y la seguridad aprobadas desde el principio.

### Acceptance Criteria (copiados de HU-8)
- [ ] Dado el proyecto, cuando se revisan dependencias y código, entonces no hay Retrofit, OkHttp, WorkManager ni tabla Outbox, y el manifiesto no declara el permiso INTERNET (ADR-0002).
- [ ] Dado el proyecto, cuando se revisan los módulos, entonces existe :core:security y las dependencias entre módulos coinciden con el diagrama D1 de docs/architecture.md (ADR-0003).
- [ ] Dado el manifiesto, cuando se revisa, entonces allowBackup es false y las reglas de extracción de datos excluyen todo (ADR-0007).
- [ ] Dado el proyecto ajustado, cuando se compila y se ejecutan las pruebas, entonces todo pasa.

Verificación:
- `grep` sin resultados de `retrofit|okhttp|work-runtime|workmanager|Outbox` en `*.kts`, `*.toml` y `*.kt` (salvo comentarios que citan ADR-0002).
- `ManifestPolicyTest` (`:app`, JVM): sin `INTERNET`; `allowBackup="false"`; `dataExtractionRules` y `fullBackupContent` excluyen los 9 dominios en `cloud-backup`, `device-transfer` y `full-backup-content`.
- Manifiesto fusionado (`app/build/intermediates/merged_manifest/debug/.../AndroidManifest.xml`) sin `INTERNET`: ninguna dependencia lo añade.
- `./gradlew :app:dependencies` / `build.gradle.kts`: dependencias entre módulos = D1 (ver §6).
- `./gradlew testDebugUnitTest assembleDebug lintDebug` en verde.

### Explicit Non-Goals (YAGNI)
- **Implementación criptográfica** (clave maestra en Keystore, cifrado AES-256-GCM de archivos, clave de SQLCipher, `BiometricPrompt`): llega con INI-2. `:core:security` se crea vacío, solo con su `AGENTS.md`, su `build.gradle.kts` y un `coreSecurityModule` de Koin vacío ya conectado en `:app`.
- **SQLCipher y `androidx.biometric`**: no se añaden dependencias nuevas (se verificarán versiones en INI-2, zona YELLOW).
- **`FLAG_SECURE`** (ADR-0007): no figura en los criterios de HU-8; va con el bloqueo de INI-2. Se puede incluir aquí si Toms lo prefiere (una línea en `MainActivity`).
- **Módulos `:feature:*`** de D1: se crean con sus historias.

---

## 2. YELLOW-Zone Approvals Required

- [ ] Dependencies in `gradle/libs.versions.toml`: `None`
- [ ] **Nuevo módulo y archivos raíz de Gradle**: `include(":core:security")` en `settings.gradle.kts`; `core/security/build.gradle.kts` con `convention.android.library`; `:core:data` y `:app` dependen de `:core:security`. Sin cambios en `build-logic/`.
- [ ] Room database schema changes / migrations: `None`
- [ ] **`AndroidManifest.xml`** de `:app`: `android:allowBackup="false"`, `android:dataExtractionRules="@xml/data_extraction_rules"`, `android:fullBackupContent="@xml/backup_rules"`. Sin permisos ni componentes nuevos.

---

## 3. `:domain` Contracts

Sin cambios en `:core:domain`.

## 4. `:data` Storage

Sin cambios de almacenamiento. `:core:data` solo declara la dependencia `implementation(projects.core.security)` que pide D1 (`data --> security`), para que INI-2 use la clave de la base de datos y el cifrado de archivos.

## 5. `:presentation`

Sin cambios de UI ni navegación.

---

## 6. Dependencias entre módulos frente a D1

| Módulo | D1 | Tras HU-8 |
| :--- | :--- | :--- |
| `:app` | ui, data, security (+ features) | domain, data, ui, **security** |
| `:core:data` | security, domain | domain (api), **security** |
| `:core:security` | domain | domain (api) |
| `:core:ui` | domain | domain (api) |
| `:core:domain` | — | — |

`:app` también depende de `:core:domain` directamente (Composition Root, permitido por la tabla de `AGENTS.md` §5).

## 7. Copia de seguridad (ADR-0007)

- `allowBackup="false"` desactiva Auto Backup y adb backup en todas las versiones.
- En Android 12+ la transferencia entre dispositivos (D2D) ignora `allowBackup`; por eso `data_extraction_rules.xml` excluye los 9 dominios (`root`, `file`, `database`, `sharedpref`, `external` y sus `device_*`) en `cloud-backup` y en `device-transfer`.
- `backup_rules.xml` (`fullBackupContent`, API 26–30) excluye lo mismo como defensa en profundidad y evita el aviso de lint.
