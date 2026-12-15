# Sprint 16 · 2026-12-15

- Estado: EN CIERRE. Todo fusionado en `sprint/16` (29eed3b); prueba manual conjunta todo OK (Toms, 2026-12-15) y capturas de la ficha hechas. Antes: EN CURSO. Specs y mockups aprobados por Toms (2026-12-15), 12 puntos; HU-39 y HU-40 esperan sus datos (correo, titular, categoría, lema).
- Objetivo: dejar la app lista para subir a la Play Console (INI-6) y cerrar el MVP.
- Capacidad: 4 h por semana · Compromiso propuesto: **13 puntos** (HU-37 2, HU-38 3, HU-39 3, HU-40 3, HU-41 1, chore README 1).
- Velocidad de referencia: sprints 1 a 15 = 3, 8, 4, 6, 9, 7, 9, 6, 7, 5, 3, 6, 8, 8 y 13 puntos.
- **Punto de control tras este sprint** (Toms, 2026-12-15): reunión con negocio y POs para validar las pruebas del MVP y decidir qué arreglar o cambiar antes de la fase 2. La publicación puede correr a la vez.

## Trabajo comprometido

| Orden | Trabajo | Puntos | Rama | Paralelo | Estado |
| --- | --- | --- | --- | --- | --- |
| 1 | Revisar el framework Android (v1.3.7) | Tarea | `chore-revisar-framework-10` | Primero, sola | Hecha (sin cambios que adoptar: v1.3.7) |
| 2 | HU-37 · Icono de la app (adaptable, monocromo y 512 px) | 2 | `HU-37-icono-app` | En paralelo | Aprobada |
| 2 | HU-38 · Compilación de lanzamiento firmada y `debug` sin `FLAG_SECURE` | 3 | `HU-38-build-lanzamiento` | En paralelo | Aprobada |
| 2 | HU-39 · Política de privacidad y términos de uso (GitHub Pages) y seguridad de los datos | 3 | `HU-39-politica-privacidad` | En paralelo | Aprobada |
| 3 | HU-40 · Ficha de la tienda en español e inglés | 3 | `HU-40-ficha-tienda` | Tras HU-37 y HU-38 | Aprobada |
| 4 | HU-41 · Guía de publicación en la Play Console | 1 | `HU-41-guia-publicacion` | Al final | Borrador |
| 4 | Chore · README y ADR al día con el MVP (ADR-0009 escáner propio) | 1 | `chore-readme-y-adr` | En paralelo; el cierre del README espera a HU-38 y HU-39 | Aprobada |
| | **Total** | **13** | | | |

Fuera de los puntos: la publicación en sí (subir el AAB, rellenar la Play Console y esperar la revisión de Google): la haces tú con la guía de HU-41; su duración depende de Google.

## Decisiones de Toms (2026-12-15)
- Cuenta personal antigua, creada y verificada: **no** hace falta la prueba cerrada de 12 testers y 14 días.
- `applicationId` `com.applications.toms.misdocsseguros` definitivo; política en GitHub Pages; versión de depuración sin `FLAG_SECURE`; publicar en todos los países.
- El icono lo aporta Toms (imagen en `docs/design/`); se redibuja en vectores para el icono adaptable.

## Alcance extra durante el sprint
(Se anota aquí en el momento, con puntos o «sin puntos» y el motivo.)
- 2026-12-15 · DEF-20: volver de la cámara pedía el desbloqueo (petición del permiso sin avisar a `AppLock`). Sin puntos: defecto de HU-23, ver `docs/pruebas/DEF-20.md`.
- 2026-12-15 · DEF-18 (#91): la firma de lanzamiento solo se exige al empaquetar `release`, no al compilar `debug`; sin puntos, defecto de HU-38.
- 2026-12-15 · DEF-19 (#92): se restauraron ramas de `Result` en pruebas del dominio para que `koverVerify` volviera a pasar tras la limpieza de pruebas; sin puntos.
- 2026-12-15 · Chore de limpieza de pruebas (#88, aprobado por Toms): regla nueva en AGENTS.md, no se escriben pruebas de documentación, páginas ni textos de la ficha (se borró `FichaLimitsTest`); sin puntos.
- 2026-12-15 · HU-40: el título de la ficha pasó a «MisDocsSeguros: escáner y PDF» (decisión de Toms durante el sprint); sin puntos.

## Zona YELLOW prevista
- HU-38: Gradle (buildTypes, firma, R8) y `ci.yml`.
- HU-37: manifiesto (`android:icon`).
- HU-39: workflow nuevo `pages.yml` y activar GitHub Pages.
- Compilación local de Toms antes de fusionar cada historia; HU-38 se prueba como AAB en un móvil.

## Retro del sprint 15 (acciones vigentes)
- Toda spec que lance una app externa lleva dos criterios fijos: bloqueo total mientras se prepara y a dónde vuelve el usuario. Aquí aplica a HU-39 (abrir la política en el navegador).

## Pruebas
- Cloud: JVM puro. Local (Toms): `./gradlew testDebugUnitTest koverVerify lintDebug assembleDebug`, AAB de lanzamiento en un móvil y prueba manual conjunta al final.

## Cierre

- Entregado: **13 puntos** (HU-37 icono 2, HU-38 AAB firmado y `debug` sin `FLAG_SECURE` 3, HU-39 política, términos y seguridad de datos 3, HU-40 ficha 3, HU-41 guía 1, README y ADR 1) más la revisión del framework (sin cambios, v1.3.7). Fusionados: #83 a #90 y los defectos DEF-18, DEF-19 y DEF-20 (#91 a #93).
- Prueba manual conjunta sobre `sprint/16` 29eed3b: todo OK (Toms). Capturas de la ficha hechas por Toms.
- **MVP cerrado en código.** Queda lo que solo hace Toms: publicar la web en `main` (GitHub Pages solo publica desde ahí), activar Pages, generar el AAB con su clave y publicar con `docs/store/guia-publicacion-play-console.md`.
- **Punto de control (Toms, 2026-12-15):** reunión con negocio y POs para validar las pruebas del MVP y decidir qué arreglar o cambiar antes de la fase 2 (INI-7 e INI-8). No hay historias planificadas hasta entonces.

### Retro

Acordada por Toms el 2026-12-15 («Retro OK»).

Bien:
- Seis trabajos en paralelo (icono, build, política, ficha, guía y README) sin choques, y los materiales de la ficha salieron completos y listos para copiar.
- La prueba manual no encontró defectos de las historias; los tres DEF salieron del propio trabajo del sprint y se arreglaron el mismo día.

A mejorar:
- DEF-20 volvió a ser un lanzador de una app externa que no avisaba a `AppLock` (la petición del permiso de cámara); ya había pasado con DEF-11. Se revisaron a mano todos los lanzadores.
- La nota de DEF-20 deja una limitación conocida sin reproducir en la nube.

Acciones acordadas:
1. Una prueba de política mecánica (Konsist) obliga a que todo `startActivity`, petición de permiso o selector de las pantallas llame antes a `externalLaunches.beforeLaunch()`, para que no dependa de la revisión humana.
2. Antes de la reunión con negocio y POs preparo un resumen de una página del MVP (qué hace, cómo se probó, defectos hallados y arreglados, límites conocidos como el borrado de datos al desinstalar) para decidir con datos.

## Checklist de cierre

- [x] Review hecha con lo terminado según el DOD
- [x] QA de cada historia registrado (`docs/pruebas/`)
- [ ] QA del sprint sobre `sprint/16` (regresión ligera con CI en verde): pendiente del PR a `develop`
- [ ] PR `sprint/16` → `develop` aprobado y fusionado
- [x] Retrospectiva registrada (acordada por Toms, 2026-12-15)
- [ ] Trello y PROJECT_STATE.md al día: PROJECT_STATE hecho; Trello lo muevo yo desde el coordinador
- [ ] Publicación: `develop` → `main` (YELLOW), activar GitHub Pages y subir el AAB a la Play Console (Toms)
