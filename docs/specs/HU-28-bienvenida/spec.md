# Feature Spec: HU-28 · Bienvenida y activar el desbloqueo

- **Status**: `PENDIENTE DE APROBACIÓN` (borrador del 2026-12-11; mockups aprobados por Toms el 2026-12-11)
- **Slug**: `HU-28-bienvenida`
- **Historia**: HU-28 (épica EP-4, iniciativa INI-2) — `docs/historias/INI-2.md`
- **Feature Footprint**: `FULL_STACK` (pantalla de bienvenida, Ajustes y preferencia) · **Data Archetype**: `LOCAL_ONLY`
- **Target Modules**: `:feature:library:presentation` (bienvenida, Ajustes, entrada del ⋮), `:core:security` (preferencia de desbloqueo), `:core:data` (preferencias en DataStore). Sin cambios de Gradle.
- **Rama**: `HU-28-bienvenida` (sale de `sprint/10`)
- **Mockups aprobados**: `docs/design/mockups/HU-28.html` (bienvenida, 2 estados) · `docs/design/mockups/HU-28-ajustes.html` (menú ⋮ con «Ajustes» y pantalla de Ajustes, borrador aprobado por Toms el 2026-12-11)
- **Skills**: `spec-driven-development`, `android-security`, `android-accessibility`, `android-testing`
- **Last Updated**: `2026-12-11`

---

## 1. Problema y objetivos

Hoy la primera vez no pide nada: la app entra sin bloqueo. Esta historia añade una bienvenida que explica qué pasa con los documentos si se pierde el acceso, y deja activar el desbloqueo ahí o más tarde en Ajustes. Sustituye al «Crear PIN» del flujo F1 (ADR-0004), que nunca se llegó a construir.

## 2. Criterios de aceptación (de HU-28)

- Dado que abro la app por primera vez, cuando aparece la bienvenida, entonces puedo activar el desbloqueo o saltarlo con «Ahora no».
- Dado que voy a activarlo, cuando veo el aviso, entonces leo que los documentos no se recuperan si se borra el bloqueo de pantalla o se restablece el móvil.
- Dado que lo activo, cuando vuelvo a la app, entonces se entra con el desbloqueo.
- Dado que «Ahora no» saltó la bienvenida, cuando quiero activar el desbloqueo más tarde, entonces lo puedo hacer desde Ajustes con el mismo aviso y el mismo interruptor (decisión de Toms, 2026-12-11).

## 3. Decisiones de la spec

- **Primera vez**: la bienvenida aparece cuando la preferencia «bienvenida vista» no existe en DataStore. Cualquiera de los dos botones la marca como vista.
- **«Ahora no»**: deja el desbloqueo desactivado y entra a la biblioteca (decisión de Toms, 2026-12-11).
- **«Activar desbloqueo»**: muestra el estado 2 («Antes de empezar»). «Volver» regresa al estado 1. «Entendido, activar» guarda la preferencia activada y entra a la biblioteca con el desbloqueo.
- **Texto del aviso**: «Los documentos se cifran en este móvil. Si borras el bloqueo de pantalla o restableces el móvil, no podrás recuperarlos. Próximamente tendremos copia en la nube.» (aprobado en el mockup).
- **Ajustes**: entrada «Ajustes» en el ⋮ de la biblioteca, junto a «Categorías» (confirmado por Toms, 2026-12-11). Pantalla con un único interruptor «Activar desbloqueo» y el mismo aviso. Si se activa, se muestra el mismo aviso antes de guardar.
- **Título y descripciones centrados**, como en el mockup aprobado.
- **Sin bloqueo de pantalla en el móvil**: la activación no se puede completar porque el prompt no tiene credencial; ver preguntas.
- **Sin texto nuevo fuera de `strings.xml`**: todo el texto nuevo va en `values/` y `values-es/`.

## 4. Otras pantallas con el mismo control

El interruptor/botón «Activar desbloqueo» aparece en:
- Bienvenida (botón, estado 1).
- Ajustes (interruptor, estado 4 del mockup de Ajustes).

No hay más pantallas en el mapa de `docs/design/flujos.md` con este control. Aviso de bloqueo de HU-24 (banner) no cambia.

## 5. Arquitectura y cambios

- `:core:data`: preferencia `appLockEnabled` y `welcomeSeen` en DataStore.
- `:core:security`: `AppLock` lee la preferencia al arrancar; `isLocked` sigue empezando en `true` solo si la preferencia está activada.
- `:feature:library:presentation`: `WelcomeScreen` (stateful + `WelcomeContent`), `SettingsScreen` (stateful + `SettingsContent`), `WelcomeState` y `SettingsState` con el contexto y los recursos dentro del holder (regla de Toms, framework v1.3.6). Entrada en el menú ⋮ de la biblioteca.
- `:app`: la navegación muestra la bienvenida la primera vez, antes de la biblioteca.

## 6. Pruebas

- RED → GREEN en la nube (ViewModels y casos de uso con fakes): `WelcomeViewModelTest` (cada botón marca la bienvenida; «Activar» guarda la preferencia; «Ahora no» no la activa), `SettingsViewModelTest` (interruptor encendido y apagado guardan la preferencia).
- Konsist: la regla de tema y la de texto fijo siguen pasando.
- Compilación local de Toms: composables y navegación (no se compilan en la nube).
- Manual (QA a, con su build): instalación limpia → bienvenida; «Ahora no» entra sin bloqueo; activar desde Ajustes pide el desbloqueo al volver; el aviso se lee completo en español e inglés.

## 7. Fuera de alcance

- Copia de seguridad en la nube (solo el texto «próximamente»).
- Cambiar el PIN o la clave de la base de datos (HU-27).

## Preguntas abiertas para Toms (antes de aprobar esta spec)

1. Móvil sin bloqueo de pantalla: si pulsa «Activar desbloqueo» (bienvenida o Ajustes), ¿lo dejamos activar igualmente (el desbloqueo pediría el bloqueo al volver, y no habría prompt), mostramos un aviso que dice que hay que configurar el bloqueo primero, o desactivamos el botón?
2. «Ahora no»: con el desbloqueo desactivado, ¿debe mostrarse el banner de HU-24 («Tu móvil no tiene bloqueo de pantalla…») o solo cuando el móvil no tiene bloqueo? Hoy la spec de HU-24 lo muestra solo si el móvil no tiene bloqueo de pantalla.
3. Desactivar el interruptor en Ajustes: ¿pedimos el desbloqueo antes de apagarlo (para que alguien con el móvil desbloqueado no apague la protección), o se apaga sin pedir nada?
