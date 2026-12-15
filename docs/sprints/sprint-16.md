# Sprint 16 · 2026-12-15

- Estado: EN CURSO. Specs y mockups aprobados por Toms (2026-12-15), 12 puntos; HU-39 y HU-40 esperan sus datos (correo, titular, categoría, lema).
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

## Zona YELLOW prevista
- HU-38: Gradle (buildTypes, firma, R8) y `ci.yml`.
- HU-37: manifiesto (`android:icon`).
- HU-39: workflow nuevo `pages.yml` y activar GitHub Pages.
- Compilación local de Toms antes de fusionar cada historia; HU-38 se prueba como AAB en un móvil.

## Retro del sprint 15 (acciones vigentes)
- Toda spec que lance una app externa lleva dos criterios fijos: bloqueo total mientras se prepara y a dónde vuelve el usuario. Aquí aplica a HU-39 (abrir la política en el navegador).

## Pruebas
- Cloud: JVM puro. Local (Toms): `./gradlew testDebugUnitTest koverVerify lintDebug assembleDebug`, AAB de lanzamiento en un móvil y prueba manual conjunta al final.
