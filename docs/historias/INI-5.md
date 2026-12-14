# Historias de INI-5 · Compartir con marca de agua

- Iniciativa: `docs/iniciativas/INI-5.md` (MVP, después de INI-4).
- Estado: borradores del 2026-12-14 refinados con las respuestas de Toms. HU-33 va en el sprint 14; HU-34, en el sprint 15.

## EP-12 · Exportar y compartir

### HU-33: Compartir un documento tal cual (épica EP-12)
Como usuario, quiero compartir un documento de la biblioteca con otras apps desde el menú de Android, para enviarlo sin salir de MisDocsSeguros.
Criterios de aceptación (borrador):
- Dado un documento en la biblioteca, cuando toco «Compartir» en la barra del visor, entonces se abre el menú de compartir de Android con ese documento (imagen o PDF) descifrado como copia temporal.
- Dado el menú ⋮ de una tarjeta, cuando elijo «Compartir», entonces la biblioteca pasa a modo selección con ese documento ya marcado; puedo marcar más y «Compartir (N)» los envía todos juntos (`ACTION_SEND_MULTIPLE`). Pregunta a Toms: ¿esta es la lectura correcta de «en el menú permite compartir más de uno»?
- Dado que elijo una app y se envía, o cancelo, cuando vuelvo a MisDocsSeguros, entonces sigo donde estaba y no se pide el desbloqueo.
- Dado que la copia temporal es en claro (decisión de Toms, 2026-12-14: aceptada), cuando termina el compartir, entonces se borra al volver a la app y, por si acaso, al abrir la biblioteca; el documento guardado no cambia y sigue cifrado.
Estimación: 5 puntos (3 compartir uno + 2 selección múltiple; propuesta) · Diseño: «Compartir» en la barra del visor, en el ⋮ de la tarjeta y modo selección (mockup en el refinamiento)
Dependencias: HU-18, HU-19, HU-26. Notas: necesita ampliar `res/xml/camera_paths.xml` del `FileProvider` con una carpeta `cache/share/` (cambio de recursos XML, sin componente nuevo en el manifiesto; se confirma en la spec). Aquí la copia sale de la app en claro por decisión del usuario.
DOR: [x] redactada [ ] criterios (borrador) [ ] estimada [ ] sin bloqueos (preguntas abiertas) [ ] diseño [x] datos

## EP-11 · Editor y previsualización de la marca

### HU-34: Compartir con marca de agua de texto (épica EP-11 y EP-12)
Como usuario, quiero añadir una marca de agua con un texto mío (y la fecha si quiero) antes de compartir, para que la copia no se pueda reutilizar para otro fin; el original guardado no cambia.
Criterios de aceptación (borrador):
- Dado «Compartir», cuando elijo «Con marca de agua», entonces escribo el texto libremente, una casilla decide si se incluye la fecha de hoy y yo elijo dónde va la marca en la página. La misma marca, en la misma posición, se pone en cada página del documento (decisión de Toms, 2026-12-14).
- Dado la previsualización, cuando arrastro la marca, entonces cambia de posición y esa posición se aplica a todas las páginas.
- Dado el texto, cuando lo cambio, entonces la previsualización muestra la marca (capa gris semitransparente con el texto) sobre el documento.
- Dado que confirmo, cuando se genera la copia, entonces se crea una copia con la marca (imagen o PDF) y se abre el menú de compartir; el original no se toca.
- Dado que no escribo texto, entonces «Compartir» queda desactivado.
Estimación: 5 puntos (propuesta) · Diseño: pantalla de marca con previsualización (mockup en el refinamiento)
Dependencias: HU-33. Decisiones de Toms (2026-12-14): la marca se pone en cada página en la posición que elige el usuario; no se recuerda el último texto; las páginas del PDF no deberían pasar a imagen (se acepta perder el texto seleccionable si no hay otra opción). Decididas (2026-12-14): para PDF se rasteriza con `PdfRenderer` y se arma un PDF nuevo con `PdfDocument` (sin librería; se pierde el texto seleccionable), y la posición se elige arrastrando la marca sobre la previsualización.
DOR: [x] redactada [ ] criterios (borrador) [ ] estimada [ ] sin bloqueos (preguntas abiertas) [ ] diseño [x] datos
