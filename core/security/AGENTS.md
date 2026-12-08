# Security Module Rules (`:core:security`)

> **Scope**: Android Keystore master key, file cipher, database key and device unlock (ADR-0003, ADR-0004).
> **Permission Reminder**: Adding crypto libraries (e.g. SQLCipher, `androidx.biometric`) to `gradle/libs.versions.toml` is a **YELLOW-zone action**.

---

## 1. Dependencies (D1, `docs/architecture.md`)

- Depends **only** on `:core:domain`. Consumers: `:core:data`, `:feature:lock`, `:app`.
- Never depend on `:core:data`, `:core:ui` or any feature module.

## 2. Crypto Rules

- Master key: AES-256 in **Android Keystore**, non-exportable. Never write raw key material to disk, DataStore, logs or exceptions.
- Files: AES-256-GCM with `javax.crypto`, a fresh random IV per encryption, IV stored with the ciphertext. No ECB, no fixed IVs, no hand-rolled crypto.
- Database: SQLCipher passphrase generated randomly, stored only encrypted by the Keystore key; zero `ByteArray` copies after use.
- Never log keys, passphrases, IVs, plaintext, file names or document metadata (PII).
- Expose failures as `DataError.Local` (or a module `Error` sealed interface) — never raw `GeneralSecurityException` / `KeyPermanentlyInvalidatedException` to `:presentation`.

## 3. DI & Testing

- Expose a single `coreSecurityModule` (Koin); keep concrete classes `internal`.
- Hide the Keystore behind small interfaces so JVM unit tests use deterministic **Fakes**; Keystore itself is verified with instrumented tests.
- Build behavior via `RED → GREEN → REFACTOR` with `GIVEN - WHEN - THEN` tests (`.agents/skills/android-testing/SKILL.md`).
- **Definition of Done**: `./gradlew :core:security:testDebugUnitTest` and `:app:testDebugUnitTest` (Koin graph) pass.
