# Historias de INI-4 · Escanear a PDF

- Iniciativa: `docs/iniciativas/INI-4.md` (MVP, después de INI-2).
- Estado: las historias de escaneo a PDF (EP-9 y EP-10) se escriben al planificar INI-4. HU-23 se añadió antes, a petición de Toms (2026-12-10).

## EP-9 · Captura y recorte

### HU-23: Hacer una foto a un documento y guardarla (épica EP-9)
Como usuario, quiero sacar una foto a un documento con la cámara desde la app y guardarla como imagen, para no tener que hacerla antes con otra app e importarla.
Criterios de aceptación (borrador):
- Dado que estoy en la biblioteca, cuando toco «Añadir» y elijo «Hacer foto», entonces se abre la cámara del sistema.
- Dado que hago la foto y la acepto, cuando vuelvo a la app, entonces veo «Datos del documento» con la vista previa y la guardo como imagen, igual que al importar de la galería (HU-10).
- Dado que cancelo la cámara, cuando vuelvo, entonces sigo en la biblioteca sin cambios.
- Dado que hago la foto, cuando se guarda, entonces solo queda dentro de la app, no en la galería del móvil.
Estimación: 2 puntos (propuesta) · Diseño: nueva opción en la hoja «Añadir», junto a «Escanear» (mockup en su refinamiento) · Datos de prueba: un documento en papel
Dependencias: HU-10. Diferencia con el escaneo: foto normal guardada como imagen, sin recorte de bordes ni PDF. Origen: petición de Toms (2026-12-10), junto con el escaneo a PDF.
Notas: la cámara del sistema necesita un `FileProvider` para escribir la foto en el almacenamiento privado (cambio de manifiesto, zona YELLOW); sin permiso de cámara propio. Se confirma en la spec.
DOR: [x] redactada [ ] criterios (borrador) [ ] estimada [x] sin bloqueos [ ] diseño [x] datos

### HU-29: Recortar la foto antes de guardarla (épica EP-9)
Como usuario, quiero recortar la foto que acabo de hacer antes de guardarla, para que solo se guarde exactamente lo que quiero.
Criterios de aceptación: ver `docs/specs/HU-29-recortar-foto/spec.md` (AC1 a AC10). Decisiones de Toms (2026-12-13): solo con fotos de la cámara; marco libre; sin girar; pantalla de recorte propia, sin librería; el escaneo va al sprint 13.
Estimación: 5 puntos (propuesta) · Diseño: `docs/design/mockups/HU-29.html` · Datos de prueba: una foto de un documento en papel, también apaisada
Dependencias: HU-23.
Origen: petición de Toms (negocio), 2026-12-13.
DOR: [x] redactada [x] criterios [x] estimada [x] sin bloqueos [x] diseño (mockup pendiente de aprobación) [x] datos

## EP-10 · Generación de PDF multipágina

Decisiones de Toms (2026-12-14): escáner **propio** (sin ML Kit ni Play services; esquinas marcadas a mano con corrección de perspectiva; PDF con `android.graphics.pdf.PdfDocument`); varias páginas solo añadiéndolas en el MVP (reordenar y borrar, en fase 2, con el código preparado para ello); «Escanear» en la hoja «Añadir» igual que «Hacer foto»; páginas A4.

### HU-30: Escanear una página y guardarla como PDF (épicas EP-9 y EP-10)
Como usuario, quiero escanear un documento con la cámara, marcar sus cuatro esquinas y guardarlo como PDF de una página, sin salir de la app.
Criterios de aceptación: ver `docs/specs/HU-30-escanear-documento/spec.md`.
Estimación: 5 puntos · Diseño: `docs/design/mockups/HU-30.html` · Datos de prueba: un documento en papel, también apaisado y fotografiado en ángulo
Dependencias: HU-23 (cámara y permiso), HU-29 (pantalla de recorte como base de gestos).
DOR: [x] redactada [x] criterios [x] estimada [x] sin bloqueos [x] diseño (pendiente de aprobación) [x] datos

### HU-31: Escanear varias páginas en un mismo PDF (épica EP-10)
Como usuario, quiero añadir más páginas a un escaneo, para guardar un documento de varias páginas en un solo PDF.
Criterios de aceptación (borrador): tras confirmar una página, una pantalla «Páginas» muestra las miniaturas en el orden de captura con «Añadir otra página» (vuelve a la cámara) y «Terminar» (PDF con todas las páginas, A4, en ese orden); cancelar descarta todas las páginas y sus temporales. El modelo de sesión es una lista ordenada para que reordenar y borrar páginas (fase 2) se añadan sin rehacer nada.
Estimación: 3 puntos (propuesta) · Diseño: pantalla «Páginas» (mockup en su refinamiento)
Dependencias: HU-30. Va en el sprint 14.
DOR: [x] redactada [ ] criterios (borrador) [ ] estimada [x] sin bloqueos [ ] diseño [x] datos

### HU-32: Juntar imágenes de la biblioteca en un PDF (épica EP-10)
Como usuario, quiero elegir varias imágenes que ya tengo en la biblioteca y juntarlas en un PDF, para tener un documento de varias páginas sin volver a escanear.
Criterios de aceptación: ver `docs/specs/HU-32-imagenes-a-pdf/spec.md`.
Estimación: 3 puntos · Diseño: `docs/design/mockups/HU-32.html`
Dependencias: HU-10, HU-26.
DOR: [x] redactada [x] criterios [x] estimada [x] sin bloqueos [x] diseño (pendiente de aprobación) [x] datos
