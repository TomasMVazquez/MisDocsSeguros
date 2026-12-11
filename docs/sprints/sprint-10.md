# Sprint 10 · 2026-12-11

- Estado: CERRADO el 2026-12-11 en `sprint/10`: HU-27 y HU-28 fusionadas, prueba manual conjunta sobre `b195be5` todo PASA (Toms, 2026-12-11), DEF-9 a DEF-13 cerrados. Pendiente: PR `sprint/10` → `develop` (ok de Toms).
- Objetivo: cerrar INI-2 (cifrado de la base de datos y bienvenida con el desbloqueo).
- Capacidad: 4 h por semana · Compromiso: 5 puntos más la tarea del framework (HU-27 3, HU-28 2).
- Velocidad de referencia: sprints 1 a 9 = 3, 8, 4, 6, 9, 7, 9, 6 y 7 puntos.

## Trabajo comprometido

| Orden | Trabajo | Puntos | Rama | Paralelo | Estado |
| --- | --- | --- | --- | --- | --- |
| 1 | Revisar el framework Android (General Framework IA, desde v1.3.6). Necesita el PC de Toms conectado | Tarea | `chore-revisar-framework-4` | Primero, sola | Hecha (sin cambios que adoptar: v1.3.6 ya adoptada) |
| 2 | HU-28 · Bienvenida y activar el desbloqueo, con Ajustes para activarlo más tarde | 2 | `HU-28-bienvenida-y-ajustes` | En paralelo con HU-27 | Hecho (PR 56; DEF-9, PR 57) |
| 2 | HU-27 · Cifrar la base de datos con SQLCipher | 3 | `HU-27-sqlcipher` | En paralelo con HU-28 | Hecho (PR 55; DEF-10 a DEF-13, PR 58 a 61) |
| | **Total** | **5** | | | |

## Zona YELLOW prevista

- HU-27: dependencia nueva de SQLCipher (`net.zetetic:sqlcipher-android`, la librería oficial de Zetetic en Maven Central) y, si hace falta, migración de Room. Cada cambio pide aprobación antes del push.
- HU-27: versión de la librería verificada en Maven Central el 2026-12-11: `net.zetetic:sqlcipher-android` 4.21.0 (la más reciente publicada).
- HU-28: sin cambios de manifiesto ni de Gradle previstos.

## Preguntas abiertas para Toms

- Respondidas por Toms (2026-12-11): mockup de HU-28 aprobado; `net.zetetic:sqlcipher-android` aprobada (YELLOW); el desbloqueo se puede activar más tarde desde Ajustes.
- Confirmada por Toms: la entrada a Ajustes va en el ⋮ de la biblioteca, junto a «Categorías». Mockup nuevo de Ajustes pendiente de aprobación: `docs/design/mockups/HU-28-ajustes.html`.
- Revisión del framework: la última versión publicada es v1.3.6 (`FRAMEWORK_STATE.md`, commit 7886045 en develop del framework), la misma que ya adoptamos. Nada que adoptar.

## Pruebas

- Cloud: lo que sea JVM puro (migración de la clave, lógica de la bienvenida en ViewModels).
- Local (Toms, obligatorio antes del merge de HU-27): `./gradlew testDebugUnitTest koverVerify lintDebug assembleDebug` y migración de una base de datos con 10 documentos y 3 categorías.
- Prueba manual conjunta de INI-2 al final del sprint.

## Estado

2026-12-11: sprint 9 cerrado (PR 54 → develop, `8c0090a`). Planning del sprint 10 propuesta y confirmada por Toms.

## Cierre (2026-12-11)

- Entregado: HU-27 · cifrar la base de datos con SQLCipher (PR 55) y HU-28 · bienvenida y Ajustes con el desbloqueo (PR 56). Total 5 puntos (revisión del framework sin cambios que adoptar).
- Prueba manual conjunta en `b195be5` (HU-27 5 casos, HU-28 8 casos, DEF-11 selector e idiomas): todos PASA (Toms, 2026-12-11). Registros: `docs/pruebas/HU-27.md`, `HU-28.md` y `DEF-9.md` a `DEF-13.md`.
- Defectos, todos cerrados en `sprint/10`: DEF-9 (revisión del Reviewer sobre HU-28, PR 57), DEF-10 (biblioteca nativa de SQLCipher sin cargar, PR 58), DEF-11 (el selector de archivos volvía a pedir la huella, PR 59), DEF-12 (`when` de `LibraryScreen` sin llaves, PR 60) y DEF-13 (ATTACH sin `CREATE_IF_NECESSARY`, clave en logcat y cobertura global 69,86 %, PR 61).
- Decisiones de Toms durante el sprint: la clave de la base no viaja en SQL (copia tabla a tabla, DEF-13); al volver de un selector que abre la propia app no se pide huella (DEF-11).
- QA (b) del sprint: CI del PR a `develop` (pendiente de abrir).
- Esquema de Room sin cambios (versión 3). Dependencias nuevas aprobadas: `net.zetetic:sqlcipher-android` 4.21.0 y `androidx.sqlite` 2.7.0 (necesaria en compilación; el POM de SQLCipher la declara solo en tiempo de ejecución).
- Velocidad: 5 puntos. Sprints 1 a 10 = 3, 8, 4, 6, 9, 7, 9, 6, 7 y 5.

### Retro (acordada por Toms el 2026-12-11)

Bien:
- Cada defecto tuvo su rama DEF-n, su PR y su registro; los cuatro ciclos de la prueba conjunta se resolvieron el mismo día.
- La decisión de copiar tabla a tabla evitó que la clave quedara en logcat.

A mejorar:
- DEF-12: un Composable con sintaxis rota (`when` con dos sentencias sin llaves) llegó a `sprint/10` desde DEF-11, porque la nube no compila Composables.
- DEF-10 y DEF-13: el comportamiento nativo y en runtime (JNI, banderas de SQLite) no se ve sin dispositivo; la migración falló dos veces en el móvil.
- La caché de KSP (`Number of loaded files in snapshots differs`) falló tres veces en el build local y hubo que limpiar a mano.
- En HU-28 el Reviewer en contexto limpio se ejecutó después del merge (DEF-9), no antes.

Acciones acordadas por Toms (2026-12-11), aplicadas en `AGENTS.md`, `docs/dod.md`, `docs/prompts/reviewer.md` y `gradle.properties`:
1. Revisar a mano, antes de pedir el merge, cada `when` y cada lambda de los Composables que la nube no compila (llaves, ramas, exhaustividad, imports).
2. Las historias con librerías nativas (JNI, SQLite, SQLCipher) se prueban en el móvil antes de fusionarlas en `sprint/NN`, no solo al final en la prueba conjunta.
3. Solución permanente a la caché de KSP: `ksp.incremental=false` en `gradle.properties` (YELLOW, aprobado por Toms); si persiste, subir KSP a la versión siguiente.
4. Ejecutar el Reviewer en contexto limpio siempre antes de pedir la fusión de una historia.

## Checklist de cierre

- [x] Review hecha con lo terminado según el DOD
- [x] QA de cada historia registrado (`docs/pruebas/HU-27.md`, `HU-28.md`, `DEF-9.md` a `DEF-13.md`)
- [ ] QA del sprint sobre `sprint/10` (regresión ligera con CI en verde): pendiente del PR a `develop`
- [ ] PR `sprint/10` → `develop` aprobado y fusionado
- [x] Retrospectiva registrada (acordada por Toms, 2026-12-11)
- [ ] Trello y PROJECT_STATE.md al día: PROJECT_STATE hecho; Trello lo cierra Toms
