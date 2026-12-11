# Feature Spec: HU-24 · Bloquear la app al abrirla y al volver

- **Status**: `PENDIENTE DE APROBACIÓN` (borrador del 2026-12-11)
- **Slug**: `HU-24-bloqueo-al-abrir`
- **Historia**: HU-24 (épicas EP-4 y EP-5, iniciativa INI-2) — `docs/historias/INI-2.md`
- **Feature Footprint**: `UI_ONLY` (no añade datos ni `:data`; toca `:app` y la presentación de biblioteca). **Data Archetype**: `N/A`
- **Target Modules**: `:app` (`MainActivity`, bloqueo), `:feature:library:presentation` (pantalla de desbloqueo y banner). Sin módulo nuevo.
- **Rama**: `HU-24-bloqueo-al-abrir` (sale de `sprint/09` tras la fusión de los PR 45 y 46)
- **Diseño**: `docs/design/mockups/HU-24.html` (tres estados; el tercero con el banner)
- **ADR**: ADR-0004 (credencial del móvil como respaldo), ADR-0007 (FLAG_SECURE: va en HU-25)
- **Skills**: `spec-driven-development`, `android-presentation-mvi`, `android-compose-ui`, `compose-accessibility`, `android-error-handling`, `android-security`, `android-testing`
- **Last Updated**: `2026-12-11`

---

## 1. Problema y objetivos

Cualquiera con el móvil desbloqueado puede abrir la app y ver el DNI o las nóminas. HU-24 pide la huella o la credencial del móvil (PIN, patrón o contraseña) al abrir la app y al volver de segundo plano. No hay PIN propio de la app (ADR-0004).

## 2. Criterios de aceptación (de HU-24)

- [ ] AC1: Al abrir la app sin desbloquear, se ve la pantalla de desbloqueo y no el contenido.
- [ ] AC2: Al volver de segundo plano, se pide el desbloqueo otra vez, siempre (respuesta de Toms, 2026-12-11).
- [ ] AC3: Si la huella falla o se cancela, se queda en la pantalla de desbloqueo con un aviso; no se ve contenido.
- [ ] AC4: Si el móvil no tiene bloqueo de pantalla, la app deja entrar y muestra un banner en la primera pantalla sobre el riesgo de seguridad (respuesta de Toms, 2026-12-11). No bloquea.

## 3. Decisiones de la spec (ambigüedades resueltas)

- **Sin plazo de gracia**: cada reanudación desde segundo plano pide el desbloqueo. Confirmado por Toms.
- **Autenticación**: `BiometricPrompt` con `Authenticators.BIOMETRIC_STRONG or Authenticators.DEVICE_CREDENTIAL`, que acepta huella o la credencial del móvil (ADR-0004). Si el dispositivo no puede autenticar (`BiometricManager.canAuthenticate` distinto de `BIOMETRIC_SUCCESS` ni de `BIOMETRIC_ERROR_NONE_ENROLLED`), se trata como AC4.
- **Sin bloqueo de pantalla (AC4)**: `canAuthenticate(DEVICE_CREDENTIAL)` devuelve `ERROR_NONE_ENROLLED`. La app entra, muestra el banner y no pide nada. Confirmado por Toms.
- **Estado**: `LockState` en `MainActivity` (o un holder de ciclo de vida en `:app`), no en el ViewModel: el bloqueo es de la app entera. Se marca como bloqueado en `onStop`, y se pide el desbloqueo en `onStart`/`onResume` si está bloqueado.
- **Cancelar**: el aviso de error sale como `UiText`; el botón «Desbloquear» vuelve a lanzar el prompt.
- **Banner**: solo en la primera pantalla de la biblioteca, cerrable. Se muestra en cada arranque sin bloqueo de pantalla (no se guarda que se ha cerrado). Pendiente de confirmar por Toms si el banner se repite o se recuerda (ver §7).

## 4. Otras pantallas con el mismo control

Según la retro del sprint 8 (regla nueva): el banner y la pantalla de desbloqueo son controles nuevos. Otras pantallas que podrían mostrar un aviso parecido:
- **HU-28** (bienvenida, sprint 10): usa su propio aviso del riesgo de la clave; no reutiliza el banner.
- **Visor de documentos** (HU-18/HU-19): hereda el bloqueo de la app; no tiene control nuevo.
- **Pregunta a Toms**: ¿el banner va también en la pantalla de bienvenida (HU-28) o solo en la biblioteca?

## 5. Arquitectura y cambios

- `:app`: `MainActivity` observa el ciclo de vida y el estado de bloqueo; sin cambios de manifiesto en esta historia (el manifiesto lo toca HU-25).
- `:feature:library:presentation`: `screens/lock/` con `LockScreen`/`LockContent`, `interactions/`, `components/`; banner en `screens/library/components/`.
- Dependencia nueva: `androidx.biometric:biometric` (zona YELLOW, pedir aprobación antes de añadirla).
- Reutilización (v1.3.6): antes de crear el banner, revisar `core.ui.designsystem.components` (hay `EmptyState`, sin banner) y `feature/library/presentation/components/`.

## 6. Pruebas

- RED en la nube: `LockStateTest` (dominio o presentación) y `LockViewModelTest` con fake de autenticación. Given/When/Then.
- Compose (pantalla y banner): no se compila en la nube; se valida en el build local de Toms y en la prueba manual.
- Manual conjunto (sprint 9): desbloqueo con huella, con PIN del móvil, cancelado, al volver de otra app, móvil sin bloqueo (banner).

## 7. Preguntas abiertas para Toms (antes de la aprobación)

1. ¿El banner de «sin bloqueo de pantalla» se repite en cada arranque o se puede cerrar y no vuelve a salir? (propuesta: se repite en cada arranque mientras no haya bloqueo, porque el riesgo sigue).
2. ¿El banner también va en la bienvenida de HU-28? (propuesta: no, la bienvenida tiene su propio aviso).

## 8. Fuera de alcance

- PIN propio de la app (ADR-0004 lo descarta).
- Ocultar en recientes y copia de seguridad (HU-25).
- Cifrado (HU-26, HU-27).
