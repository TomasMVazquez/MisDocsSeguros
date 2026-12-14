# Sprint 13 · 2026-12-14

- Estado: CERRADO el 2026-12-14 en `sprint/13` (5b07444): HU-32 y HU-30 fusionadas, prueba manual conjunta todo PASA (Toms, 2026-12-14). Pendiente: PR `sprint/13` → `develop` (ok de Toms).
- Objetivo: escanear un documento con la cámara y guardarlo como PDF, y juntar imágenes de la biblioteca en un PDF (INI-4, EP-9 y EP-10), con escáner propio y sin librerías.
- Capacidad: 4 h por semana · Compromiso propuesto: 8 puntos (HU-30 5, HU-32 3) más la tarea del framework.
- Velocidad de referencia: sprints 1 a 12 = 3, 8, 4, 6, 9, 7, 9, 6, 7, 5, 3 y 6 puntos.

## Trabajo comprometido

| Orden | Trabajo | Puntos | Rama | Paralelo | Estado |
| --- | --- | --- | --- | --- | --- |
| 1 | Revisar el framework Android (v1.3.7) | Tarea | `chore-revisar-framework-7` | Primero, sola | Hecha (sin cambios que adoptar: v1.3.7) |
| 2 | HU-32 · Juntar imágenes de la biblioteca en un PDF (trae el `PdfComposer`) | 3 | `HU-32-imagenes-a-pdf` | En paralelo con HU-30 | Hecho (PR 70) |
| 2 | HU-30 · Escanear una página y guardarla como PDF | 5 | `HU-30-escanear-documento` | En paralelo con HU-32; usa el `PdfComposer` al fusionarse HU-32 | Hecho (PR 71) |
| | **Total** | **8** | | | |

HU-31 (varias páginas, 3 puntos) va en el sprint 14, después de HU-30.

## Zona YELLOW prevista
- Ninguna: sin dependencias, manifiesto, Gradle ni Room (`PdfDocument`, `Matrix` y `Bitmap` son de la plataforma; cámara y `FileProvider` ya existen).
- Compilación local de Toms antes de fusionar cada historia (gestos, píxeles, PDF real).

## Decisiones de Toms (2026-12-14)
- Escáner propio, sin ML Kit ni Play services.
- Varias páginas solo añadiendo en el MVP; reordenar y borrar, fase 2 con el código preparado.
- HU-32: varias imágenes en un PDF, páginas A4, las originales se conservan.
- «Escanear» en la hoja «Añadir» como «Hacer foto» (oculta sin cámara).
- Pendiente de confirmar: privacidad (PDF y foto en claro en caché hasta guardar), imágenes enteras con bordes blancos.

## Pruebas
- Cloud: JVM puro (`QuadMath`, `PdfPageLayout`, `SelectionOrder`, casos de uso, ViewModels, Konsist).
- Local (Toms): `./gradlew testDebugUnitTest koverVerify lintDebug assembleDebug` y prueba manual conjunta al final.

## Cierre (2026-12-14)

- Entregado: HU-32 · juntar imágenes de la biblioteca en un PDF (PR 70, 3 puntos) y HU-30 · escanear una página y guardarla como PDF (PR 71, 5 puntos). Total 8 puntos.
- Alcance extra aprobado por Toms durante el sprint, sin puntos: bloque gris de carga (esqueleto) en todas las miniaturas (selección, tarjetas de la biblioteca, vista previa de «Datos» y «Editar») y correcciones de cobertura (interfaces para separar la plataforma Android: `PdfPlatform` y `ScanPlatform`, con sus pruebas).
- Prueba manual conjunta en `5b07444` (21 casos: HU-32 9, HU-30 10, extras 2): todos PASA (Toms, 2026-12-14). Registros: `docs/pruebas/HU-32.md` y `HU-30.md`. Sin defectos. Tamaño del PDF (TC-7), medido por Toms con el explorador de archivos de Android Studio: el PDF creado el 2026-12-14 16:26 ocupa 1,5 MB cifrado (`.pdf.enc`); los PDF importados de antes, 218 KB y 687 KB. No se indicó cuántas páginas tenía; el tamaño es razonable y no se fija una resolución máxima por ahora.
- Un fallo se corrigió antes del merge de HU-30: `decodeStream` con `inJustDecodeBounds` devuelve `null` y se tomaba como foto ilegible.
- Sin YELLOW: sin dependencias, manifiesto, Gradle ni Room (versión 3).
- Decisiones de Toms: escáner propio (sin ML Kit ni Play services); varias páginas solo añadiendo en el MVP (reordenar y borrar, fase 2, con el modelo ya en forma de lista); páginas A4; originales conservadas; PDF y foto en claro en caché hasta guardar.
- QA (b) del sprint: CI del PR a `develop` (pendiente de abrir).
- Velocidad: 8 puntos. Sprints 1 a 13 = 3, 8, 4, 6, 9, 7, 9, 6, 7, 5, 3, 6 y 8.

### Retro

Acordada por Toms el 2026-12-14 («Retro OK»).

Bien:
- HU-32 entregó el `PdfComposer` y HU-30 lo integró después sin choques: la dependencia entre historias en paralelo funcionó.
- La prueba manual de 21 casos salió a la primera, sin defectos.
- Separar la plataforma Android detrás de interfaces permitió probar en la nube el PDF y la perspectiva.

A mejorar:
- Los extras (esqueleto de carga y cobertura) se aprobaron a mitad de sprint sin puntos ni anotación en el plan; la velocidad real queda subestimada.
- El tamaño del PDF era el riesgo principal y no está medido todavía.

Acciones acordadas:
1. Todo extra aprobado a mitad de sprint se anota en `sprint-NN.md` en el momento, con puntos o con «sin puntos» y el motivo.
2. Medir el tamaño del PDF (TC-7): hecho, 1,5 MB, sin cambios necesarios. Si más adelante un PDF de muchas páginas resulta excesivo, se fija una resolución máxima en un DEF.

## Checklist de cierre

- [x] Review hecha con lo terminado según el DOD
- [x] QA de cada historia registrado (`docs/pruebas/HU-30.md` y `HU-32.md`)
- [ ] QA del sprint sobre `sprint/13` (regresión ligera con CI en verde): pendiente del PR a `develop`
- [ ] PR `sprint/13` → `develop` aprobado y fusionado
- [x] Retrospectiva registrada (acordada por Toms, 2026-12-14)
- [ ] Trello y PROJECT_STATE.md al día: PROJECT_STATE hecho; Trello lo muevo yo desde el coordinador
