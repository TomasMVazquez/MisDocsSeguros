# Pruebas de DEF-8: grafo Koin y tema en `:app`

- Origen: en `0442d53`, `KoinGraphVerificationTest` no encontraba `SecretKey` para `FileCipher` y `ThemeTokensPolicyTest` rechazaba `24.dp` en `EncryptionMigrationGate.kt`.
- Rama `DEF-8-koin-theme-policy` → `sprint/09` (PR 53, fusionado en `689a673`).
- Fix: `SecretKey` es una definición propia (`single<SecretKey>`) y `FileCipher` se registra con `singleOf`; la pantalla de migración usa `MaterialTheme.spacing`.

| Caso | Criterio | Resultado obtenido |
| --- | --- | --- |
| TC-1 | `KoinGraphVerificationTest` pasa | PASA (build local de Toms en `689a673`) |
| TC-2 | `ThemeTokensPolicyTest` pasa | PASA (nube: 25/25 pruebas de política de `:app`; antes fallaba 1) |

Resultado: 2/2 PASA.
