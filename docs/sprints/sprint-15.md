# Sprint 15 · 2026-12-14

- Estado: EN CIERRE. Todo fusionado en `sprint/15` (1defdf5); prueba manual: casos 1, 18 y 27 OK y 3 defectos (DEF-15 a DEF-17) arreglados en PR #81, pendiente de reprueba de Toms. Antes: EN CURSO. Specs y mockups de HU-34, HU-35, HU-36 y el chore de barras aprobados por Toms (2026-12-14); 13 puntos aceptados.
- Objetivo: compartir con marca de agua de texto (INI-5) y corregir el punto de entrada del compartir varios.
- Capacidad: 4 h por semana · Compromiso: **13 puntos** por decisión de Toms (todo junto): HU-34 6, HU-36 3, HU-35 2, chore de barras 2. Supera en 4 su máximo (9); riesgo alto de no cerrar.
- Si no cabe, el orden de recorte propuesto es: 1) capa de seguridad (la mitad de HU-36, 1 punto), 2) el resto de HU-36, 3) unificar las otras barras del chore. Se decide a mitad de sprint según avance.
- Velocidad de referencia: sprints 1 a 14 = 3, 8, 4, 6, 9, 7, 9, 6, 7, 5, 3, 6, 8 y 8 puntos.

## Trabajo comprometido

| Orden | Trabajo | Puntos | Rama | Paralelo | Estado |
| --- | --- | --- | --- | --- | --- |
| 1 | Revisar el framework Android (v1.3.7) | Tarea | `chore-revisar-framework-9` | Primero, sola | Hecha (sin cambios que adoptar: v1.3.7) |
| 2 | HU-34 · Marca de agua de texto en uno o varios documentos (tamaño ajustable) | 6 | `HU-34-marca-de-agua` | En paralelo con HU-35 y el chore | Hecha |
| 2 | HU-35 · Compartir varios desde el menú de la biblioteca | 2 | `HU-35-compartir-varios-menu` | En paralelo | Hecha |
| 2 | Chore · Barras superiores legibles y unificadas | 2 | `chore-barras-superiores` | En paralelo | Hecha |
| 3 | HU-36 · Giro, color y opacidad de la marca y capa de seguridad opcional | 3 | `HU-36-estilo-marca` | Tras integrar HU-34 (misma pantalla) | Hecha |
| | **Total** | **13** | | | |

## Alcance extra durante el sprint
(Se anota aquí en el momento, con puntos o «sin puntos» y el motivo.)
- 2026-12-15 · Defectos de la prueba manual sobre `9a4a49f` (Toms), sin puntos (arreglos de lo ya entregado, Tier S): DEF-15 al preparar el archivo para compartir se puede seguir tocando (debe bloquear todo); DEF-16 tras compartir con marca de agua se queda en la pantalla de la marca (debe volver atrás); DEF-17 tras compartir no se vuelve a la app (debe volver; causa por investigar). Casos 1, 18 y 27 PASAN. Rama única propuesta: `DEF-15-flujo-compartir` → `sprint/15`.
- HU-34 (2026-12-14, sin puntos): iconos nuevos `ic_watermark`, `ic_chevron_left` e `ic_chevron_right` y el token `watermarkPreviewMaxHeight` en `:core:ui`, necesarios para la hoja y la pantalla de marca.
- HU-36 (2026-12-14, sin puntos): token `colorSwatch` en `:core:ui` para los círculos de color. Decisión mía a confirmar: el blanco lleva el fondo gris oscuro de HU-34 y los otros cuatro colores un fondo claro, para que se lean sobre cualquier documento.

## Zona YELLOW prevista
- Ninguna: sin dependencias nuevas (PdfRenderer y PdfDocument son de la plataforma), sin permisos ni manifiesto, sin Room.
- Compilación local de Toms antes de fusionar cada historia.

## Decisiones de Toms
- Marca de agua: texto libre, fecha opcional, posición arrastrando, tamaño ajustable, igual en todas las páginas y en todos los documentos que se comparten, sin recordar el texto; PDF rasterizado sin librería (2026-12-14).
- Capa de seguridad opcional sobre el documento, y giro, color y opacidad de la marca: sí, en este sprint (HU-36, 2026-12-14).
- Alcance de 13 puntos aceptado por Toms (2026-12-14, «Todo junto»).
- El compartir varios va en el menú ⋮ de la biblioteca; el «Compartir» de cada tarjeta comparte solo esa tarjeta (2026-12-14).

## Pruebas
- Cloud: JVM puro. Local (Toms): `./gradlew testDebugUnitTest koverVerify lintDebug assembleDebug` y prueba manual conjunta al final.

## Cierre

- Entregado: 13 puntos (HU-34 6, HU-36 3, HU-35 2, chore de barras 2) más la revisión del framework (sin cambios, v1.3.7). Fusionados: chore #76, HU-35 #77, HU-34 #78, DEF-14 #79 (anuncio del título del visor), HU-36 #80 y DEF-15/16 #81.
- Prueba manual conjunta sobre `sprint/15` 9a4a49f: casos 1, 18 y 27 OK; Toms encontró tres defectos del flujo de compartir. DEF-15 (bloquear todo mientras se prepara) y DEF-16 (volver atrás tras compartir con marca) arreglados en #81. DEF-17 (no vuelve a la app tras enviar con Teams): sin cambio de código, lo decide la app destino; el selector se lanza sin `NEW_TASK` y `MainActivity` no declara `launchMode`.
- Reprueba de DEF-15 y DEF-16 sobre `1defdf5`: pendiente de Toms.

### Retro

Acordada por Toms el 2026-12-15 («Retro OK»).

Bien:
- Tres historias en paralelo y una cuarta encadenada (HU-36 tras HU-34) se integraron sin choques; el Reviewer encontró DEF-14 antes de cerrar.
- Los defectos se arreglaron el mismo día en un solo PR y con la causa de DEF-17 explicada en vez de maquillada.

A mejorar:
- Las specs de HU-33 y HU-34 pedían «botones inactivos mientras se prepara» y no decían qué pasa en la pantalla al volver del menú de compartir: de ahí DEF-15, 16 y 17. Tres defectos del mismo flujo salieron en la prueba de Toms y no en la spec.
- El sprint se aceptó con 13 puntos, por encima de los 9 máximos previos; se completó, pero la velocidad real de referencia sube a 13 con un solo dato.

Acciones acordadas:
1. Toda spec que lance una app externa lleva dos criterios fijos: la pantalla queda bloqueada del todo mientras se prepara (capa modal, Atrás ignorado) y se dice a dónde vuelve el usuario al regresar; y se avisa a Toms de lo que decide la app destino.
2. Mantener la velocidad de referencia con los 14 sprints (media 6,4) y tratar los 13 puntos como un pico, no como capacidad nueva.

## Checklist de cierre

- [x] Review hecha con lo terminado según el DOD
- [x] QA de cada historia registrado (`docs/pruebas/HU-34.md`, `HU-35.md`, `HU-36.md`, `chore-barras-superiores.md`, `DEF-15.md`)
- [ ] QA del sprint sobre `sprint/15` (regresión ligera con CI en verde): pendiente del PR a `develop`
- [ ] PR `sprint/15` → `develop` aprobado y fusionado
- [x] Retrospectiva registrada (acordada por Toms, 2026-12-15)
- [ ] Trello y PROJECT_STATE.md al día: PROJECT_STATE hecho; Trello lo muevo yo desde el coordinador
