# Sprint 09 · 2026-12-11 → 2026-12-17

- Estado: PROPUESTO el 2026-12-11. Preguntas 1 a 4 respondidas por Toms el 2026-12-11. Pendiente: «todo ok» de la planning y de los mockups, y aprobación de la revisión del framework (`docs/framework/revision-v1.3.6.md`). Rama `sprint/09` sin subir hasta su «todo ok».
- Objetivo del sprint: el proyecto sigue la última versión del framework, y la app pide tu huella o el bloqueo del móvil al abrirla y al volver, oculta su contenido en recientes y cifra los archivos de los documentos (INI-2, parte 1 de 2).
- Capacidad: 4 h por semana (más horas extra si Toms las suma) · Compromiso propuesto: 7 puntos más la tarea del framework (HU-24 3, HU-26 3, HU-25 1).
- Velocidad de referencia: sprints 1 a 8 = 3, 8, 4, 6, 9, 7, 9 y 6 puntos (media 6,5).
- Rama del sprint: `sprint/09`, creada desde `develop` (2b75f2a).

## Trabajo comprometido

| Orden | Trabajo | Puntos | Rama | Paralelo | Estado |
| --- | --- | --- | --- | --- | --- |
| 1 | Revisar el framework Android actualizado (General Framework IA, desde v1.3.5) y adoptar lo que Toms apruebe. Necesita el PC de Toms conectado | Tarea | `chore-revisar-framework-3` | Primero, sola | Pendiente |
| 2 | HU-24 · Bloquear la app al abrirla y al volver | 3 | `HU-24-bloqueo-al-abrir` | En paralelo con HU-26 | Pendiente |
| 2 | HU-26 · Cifrar los archivos de los documentos | 3 | `HU-26-cifrar-archivos` | En paralelo con HU-24 | Pendiente |
| 3 | HU-25 · Ocultar en recientes y sin copia de seguridad | 1 | `HU-25-ocultar-recientes` | Después de HU-24 (ambas tocan `MainActivity`) | Pendiente |
| | **Total** | **7** | | | |

- Sprint 10 (INI-2, parte 2): HU-27 (3 pts, cifrar la base de datos; después de HU-26) y HU-28 (1 pt, bienvenida; después de HU-24). Con la prueba manual conjunta de INI-2 al final.
- Si la planning ve el sprint 9 demasiado cargado, HU-25 (1 pt) pasa al sprint 10 sin afectar al resto.
- HU-26, excepción aceptada por Toms (2026-12-11): la miniatura de un PDF escribe una copia en claro en la caché de Coil mientras carga y la borra al cerrarla. El visor de PDF borra su temporal al cerrarse. Riesgo conocido: los `.part` de la versión 2 a medias siguen en claro hasta borrarlos a mano.
- Zona YELLOW prevista: HU-24 (dependencia AndroidX Biometric), HU-25 (manifiesto: `FLAG_SECURE` y `allowBackup`, reglas de extracción) y HU-26 (nuevo módulo de cifrado en `:core:security`). Cada cambio pide aprobación antes del push.
- Pruebas (retro del sprint 5): cada historia se fusiona con su revisión y el QA (a) automático; la compilación local y las pruebas manuales se hacen juntas en `sprint/09`.
- Retro del sprint 8: al añadir un control nuevo, la spec lista las otras pantallas con el mismo tipo de control y pregunta a Toms si también va allí. Aplica a HU-24 (pantalla de desbloqueo) y HU-28 (aviso de bienvenida).
- Mockups (Diseñador): `docs/design/mockups/HU-24.html` (desbloqueo: tres estados, el tercero con el banner en la primera pantalla) y `HU-28.html` (bienvenida: dos estados), pendientes de aprobación.

## Preguntas para Toms (antes de las specs)

Están en `docs/historias/INI-2.md`. Respondidas por Toms el 2026-12-11:
1. **HU-24 · Al volver de segundo plano**: siempre pide el desbloqueo. Sí.
2. **HU-24 · Móvil sin bloqueo de pantalla**: deja entrar con un banner de riesgo en la primera pantalla. No bloquea.
3. **HU-28 · Bienvenida**: «Ahora no» salta la bienvenida. Sí.
4. **HU-26 · Documentos ya guardados**: opción A, migración automática al primer arranque con progreso y reanudable (Toms, 2026-12-11).

## Tablero (Trello «MisDocsSeguros»)

Cuando se confirme la planning: la tarea del framework se crea como tarjeta nueva en «En curso», y las tarjetas de HU-24, HU-25 y HU-26 encabezan «Listo (DOR)» en este orden, con el comentario «Sprint 9». Tarjetas de HU-27 y HU-28 en «Backlog» hasta el sprint 10.

## Estado

2026-12-11: Toms abre el sprint 9 («Comencemos el siguiente sprint»). Planning, mockups y preguntas propuestos desde develop (2b75f2a). Historias de INI-2 escritas en `docs/historias/INI-2.md`.
