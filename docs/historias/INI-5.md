# Historias de INI-5 · Compartir con marca de agua

- Iniciativa: `docs/iniciativas/INI-5.md` (MVP, después de INI-4).
- Estado: borradores del 2026-12-14 para refinar con Toms. Las preguntas abiertas están en cada historia y en el hilo del sprint 14.

## EP-12 · Exportar y compartir

### HU-33: Compartir un documento tal cual (épica EP-12)
Como usuario, quiero compartir un documento de la biblioteca con otras apps desde el menú de Android, para enviarlo sin salir de MisDocsSeguros.
Criterios de aceptación (borrador):
- Dado un documento en la biblioteca, cuando toco «Compartir» en su menú (⋮) o en el visor, entonces se abre el menú de compartir de Android con el documento (imagen o PDF) descifrado como copia temporal.
- Dado que elijo una app y se envía, o cancelo, cuando vuelvo a MisDocsSeguros, entonces sigo donde estaba y no se pide el desbloqueo.
- Dado que la copia temporal es en claro, cuando termina el compartir, entonces se borra al volver a la app y, por si acaso, al abrir la biblioteca; el documento guardado no cambia y sigue cifrado.
Estimación: 3 puntos (propuesta) · Diseño: opción «Compartir» en el menú del documento y en la barra del visor (mockup en el refinamiento)
Dependencias: HU-18, HU-19, HU-26. Notas: necesita ampliar `res/xml/camera_paths.xml` del `FileProvider` con una carpeta `cache/share/` (cambio de recursos XML, sin componente nuevo en el manifiesto; se confirma en la spec). Aquí la copia sale de la app en claro por decisión del usuario.
DOR: [x] redactada [ ] criterios (borrador) [ ] estimada [ ] sin bloqueos (preguntas abiertas) [ ] diseño [x] datos

## EP-11 · Editor y previsualización de la marca

### HU-34: Compartir con marca de agua de texto (épica EP-11 y EP-12)
Como usuario, quiero añadir una marca de agua con un texto mío (y la fecha si quiero) antes de compartir, para que la copia no se pueda reutilizar para otro fin; el original guardado no cambia.
Criterios de aceptación (borrador):
- Dado «Compartir», cuando elijo «Con marca de agua», entonces escribo el texto libremente y una casilla decide si se incluye la fecha de hoy.
- Dado el texto, cuando lo cambio, entonces la previsualización muestra la marca (capa gris semitransparente con el texto) sobre el documento.
- Dado que confirmo, cuando se genera la copia, entonces se crea una copia con la marca (imagen o PDF) y se abre el menú de compartir; el original no se toca.
- Dado que no escribo texto, entonces «Compartir» queda desactivado.
Estimación: 5 puntos (propuesta) · Diseño: pantalla de marca con previsualización (mockup en el refinamiento)
Dependencias: HU-33. Preguntas abiertas para Toms: ¿la marca va repetida en diagonal por toda la página, o una sola? ¿en PDF se acepta que cada página pase a imagen (se pierde el texto seleccionable y el archivo pesa más)? ¿se recuerda el último texto usado?
DOR: [x] redactada [ ] criterios (borrador) [ ] estimada [ ] sin bloqueos (preguntas abiertas) [ ] diseño [x] datos
