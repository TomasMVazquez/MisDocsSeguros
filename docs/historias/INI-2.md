# Historias de INI-2 · Bloqueo con huella o PIN y cifrado

- Iniciativa: `docs/iniciativas/INI-2.md` (MVP, después de INI-3; dos sprints, 9 y 10).
- Estado: PROPUESTAS el 2026-12-11 para la planning del sprint 9. Pendientes de aprobación de Toms.
- ADR de referencia: ADR-0003 (cifrado local), ADR-0004 (desbloqueo con la credencial del móvil), ADR-0007 (FLAG_SECURE y sin copia de seguridad).

## EP-4 · Desbloqueo biométrico y PIN

### HU-24: Bloquear la app al abrirla y al volver (épica EP-4, EP-5)
Como usuario, quiero que la app me pida la huella o la credencial del móvil al abrirla y al volver de otra app, para que nadie vea mis documentos con el móvil desbloqueado.
Criterios de aceptación (borrador):
- Dado que abro la app, cuando no está desbloqueada, entonces veo la pantalla de desbloqueo y no el contenido.
- Dado que vuelvo de segundo plano, cuando la app se reanuda, entonces vuelve a pedir el desbloqueo (respuesta de Toms, 2026-12-11: siempre, sin plazo de gracia).
- Dado que cancelo o fallo la huella, cuando sale el aviso, entonces sigo en la pantalla de desbloqueo sin ver nada.
- Dado que el móvil no tiene bloqueo de pantalla, cuando abro la app, entonces entro igual y veo en la primera pantalla un banner que avisa del posible riesgo de seguridad (respuesta de Toms, 2026-12-11).
Estimación: 3 puntos (propuesta) · Diseño: `docs/design/mockups/HU-24.html` · Datos de prueba: móvil con huella y otro con solo PIN; móvil sin bloqueo.
Dependencias: ninguna dentro de INI-2. Toca `MainActivity` y el ciclo de vida: va antes que HU-25. Usa `BiometricPrompt` con `DEVICE_CREDENTIAL` (ADR-0004); la nueva dependencia de AndroidX Biometric es zona YELLOW.
Notas: la pantalla de desbloqueo y el aviso son UI nueva: otras pantallas con el mismo control se listan en la spec (regla de la retro del sprint 8).
DOR: [x] redactada [x] criterios [ ] estimada [x] sin bloqueos [ ] diseño (borrador, con el banner) [x] datos

### HU-25: Ocultar la app en recientes y excluir la copia de seguridad (épica EP-5)
Como usuario, quiero que el contenido de mis documentos no aparezca en la vista de apps recientes ni se copie al sistema, para que nadie lo vea al mirar las apps abiertas.
Criterios de aceptación (borrador):
- Dado que la app está abierta, cuando miro la vista de apps recientes, entonces su contenido aparece en blanco (FLAG_SECURE).
- Dado que la app está abierta, cuando intento hacer una captura, entonces el sistema no la permite (efecto de FLAG_SECURE, aceptado en ADR-0007).
- Dado que el móvil hace una copia de seguridad del sistema, cuando se ejecuta, entonces no incluye los datos de la app (`allowBackup="false"` y reglas de extracción).
Estimación: 1 punto (propuesta) · Diseño: no aplica · Datos de prueba: móvil con la app abierta y una captura de pantalla.
Dependencias: HU-24 (ambas tocan `MainActivity`). Cambio de manifiesto: zona YELLOW.
DOR: [x] redactada [x] criterios [x] estimada [x] sin bloqueos [x] diseño [x] datos

### HU-26: Cifrar los archivos de los documentos (épica EP-17)
Como usuario, quiero que los archivos de mis documentos estén cifrados en el móvil, para que no se puedan leer fuera de la app.
Criterios de aceptación (borrador):
- Dado que guardo un documento nuevo, cuando se escribe el archivo, entonces queda cifrado con AES-256-GCM y la clave maestra del Android Keystore.
- Dado que abro un documento, cuando la app lo lee, entonces lo descifra en memoria y lo muestra igual que hoy.
- Dado que se copia el archivo cifrado a otro sitio, cuando se intenta abrir fuera de la app, entonces no se puede leer.
- Dado que hay documentos ya guardados sin cifrar, cuando se actualiza la app, entonces se cifran solos al primer arranque, con progreso y sin perder ninguno; si se corta, se reanuda donde se quedó (opción A, Toms 2026-12-11).
Estimación: 3 puntos (propuesta) · Diseño: no aplica · Datos de prueba: un JPG y un PDF de 3 páginas guardados antes del cambio.
Dependencias: ninguna dentro de INI-2. Nuevo módulo `:core:security` (creado vacío en HU-8). Sin librería extra (ADR-0003).
Notas: en la nube no se puede compilar Android: la lógica de cifrado se prueba con JUnit y el Keystore se comprueba en el móvil de Toms.
DOR: [x] redactada [x] criterios [x] estimada [x] sin bloqueos [x] diseño [x] datos

### HU-27: Cifrar la base de datos con SQLCipher (épica EP-17)
Como usuario, quiero que los nombres, las categorías y la lista de mis documentos también estén cifrados, para que nadie los lea desde el archivo de la base de datos.
Criterios de aceptación (borrador):
- Dado que la app arranca, cuando abre Room, entonces la base de datos usa SQLCipher con una clave guardada cifrada por el Keystore.
- Dado que la base de datos ya existe sin cifrar, cuando se actualiza la app, entonces se migra a cifrada sin perder datos.
- Dado que miro el archivo de la base de datos fuera de la app, cuando lo abro, entonces no se lee.
Estimación: 3 puntos (propuesta) · Diseño: no aplica · Datos de prueba: biblioteca con 10 documentos y 3 categorías creadas antes de la actualización.
Dependencias: HU-26 (la clave del Keystore). SQLCipher es una dependencia nueva: zona YELLOW. Puede necesitar migración de Room: el build local de Toms es obligatorio antes del merge.
DOR: [x] redactada [x] criterios [x] estimada [x] sin bloqueos [ ] diseño (no aplica) [x] datos

## EP-4 · Bienvenida

### HU-28: Bienvenida y activar el desbloqueo (épica EP-4)
Como usuario nuevo, quiero una pantalla de bienvenida que me explique cómo se protege la app y me deje activar el desbloqueo, para empezar sabiendo qué pasa si pierdo el acceso.
Criterios de aceptación (borrador):
- Dado que abro la app por primera vez, cuando aparece la bienvenida, entonces puedo activar el desbloqueo o saltarlo con «Ahora no» (respuesta de Toms, 2026-12-11).
- Dado que voy a activarlo, cuando veo el aviso, entonces leo que los documentos no se recuperan si se borra el bloqueo de pantalla o se restablece el móvil.
- Dado que lo activo, cuando vuelvo a la app, entonces se entra con el desbloqueo.
- Dado que «Ahora no» saltó la bienvenida, cuando quiero activar el desbloqueo más tarde, entonces lo puedo hacer desde Ajustes con el mismo aviso y el mismo interruptor (decisión de Toms, 2026-12-11).
Estimación: 2 puntos (propuesta; antes 1, sube por la pantalla de Ajustes) · Diseño: `docs/design/mockups/HU-28.html` (aprobado por Toms, 2026-12-11) · Datos de prueba: instalación limpia.
Dependencias: HU-24 y HU-26. Sustituye al «Crear PIN» del flujo F1 (ADR-0004). Ajustes (mapa de pantallas de `docs/design/flujos.md`) aún no existe en la app: la historia la crea con un solo interruptor «Activar desbloqueo» y la entrada desde el ⋮ de la barra de la biblioteca, junto a «Categorías» (confirmado por Toms, 2026-12-11). Mockup: `docs/design/mockups/HU-28-ajustes.html` (borrador pendiente de aprobación). Pantallas con el mismo control (retro del sprint 8): la bienvenida (botón «Activar desbloqueo») y Ajustes (interruptor); no hay más en el mapa.
DOR: [x] redactada [x] criterios [x] estimada [x] sin bloqueos [ ] diseño (borrador, pendiente de aprobación) [x] datos

## Decisiones de Toms (2026-12-11)

1. **Al volver de segundo plano**: siempre pide el desbloqueo. Aprobado.
2. **Móvil sin bloqueo de pantalla**: la app deja entrar y muestra un banner en la primera pantalla sobre el posible riesgo de seguridad. No bloquea. Aprobado.
3. **Bienvenida**: «Ahora no» salta la bienvenida. Aprobado.
4. **Documentos ya guardados**: APROBADA la opción A (Toms, 2026-12-11). Opciones consideradas:
   - **A · Migración automática al primer arranque tras actualizar** (elegida): cifra todos los archivos y la base de datos, con progreso y reanudable. Cada archivo se escribe cifrado en un archivo nuevo, se verifica y solo entonces se borra el original, para no perder nada si se corta. Necesita espacio libre temporal, aproximadamente el tamaño de la biblioteca (ver HU-10 M4).
   - **B · Cifrado perezoso**: cada documento se cifra la primera vez que se abre. Hasta entonces, los no abiertos quedan en claro en el móvil. Es el punto más débil.
   - **C · Botón «Cifrar ahora»**: el usuario decide cuándo. Lo que no pulse se queda sin cifrar.

## Plan de entrega

- Sprint 9: HU-24 ∥ HU-26 en paralelo; después HU-25 (toca `MainActivity` como HU-24).
- Sprint 10: HU-27 (después de HU-26) y HU-28 (después de HU-24), y la prueba conjunta de INI-2.
