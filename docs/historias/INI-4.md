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

## EP-10 · Generación de PDF multipágina (borradores del 2026-12-14, pendientes de la decisión de Toms sobre la librería)

Los criterios dependen de una decisión: **opción A**, el escáner de documentos de ML Kit (detección automática de bordes, varias páginas, filtros; la interfaz y los modelos los entrega Google Play services; el procesamiento es en el móvil) u **opción B**, escáner propio (esquinas marcadas a mano con corrección de perspectiva, PDF con `android.graphics.pdf.PdfDocument`; sin dependencias, sin Play services, sin detección automática). Ver la pregunta en el hilo del sprint 13.

### HU-30: Escanear un documento y guardarlo como PDF (épicas EP-9 y EP-10)
Como usuario, quiero escanear un documento de una o varias páginas con la cámara y guardarlo como PDF, sin salir de la app.
Criterios de aceptación (borrador):
- Dado que estoy en la biblioteca, cuando toco «Añadir» y elijo «Escanear», entonces se abre el escáner con la cámara (la opción se oculta sin cámara).
- Dado que escaneo una o varias páginas y confirmo, cuando vuelvo a la app, entonces veo «Datos del documento» con la primera página como vista previa y el nombre «Escaneo <fecha>».
- Dado que guardo, cuando termina, entonces el PDF (todas las páginas, en orden) está cifrado en la app como los demás documentos y su tarjeta muestra la primera página.
- Dado que cancelo el escáner, cuando vuelvo, entonces sigo en la biblioteca sin cambios y sin archivos sobrantes.
- Dado que guardo, cancelo o abandono, entonces no queda ningún archivo temporal sin cifrar de las páginas (como HU-23).
- Opción A: el escáner de ML Kit hace la captura, los bordes y las páginas. Opción B: captura con la cámara, cuatro esquinas ajustables con corrección de perspectiva y «Añadir otra página».
Estimación: A 3 puntos · B 8 puntos (habría que partirla en HU-30 una página y HU-31 varias páginas, 5 + 3) · Diseño: «Escanear» en la hoja «Añadir» (mockup en el refinamiento)
Dependencias: HU-23. Notas: la opción A añade una dependencia (YELLOW); `ThirdPartySdkPolicyTest` no la prohíbe (solo Firebase, analítica y anuncios) pero se revisa. La opción A no necesita permiso de cámara propio (lo pide Google Play services); la B usa el que ya tenemos de HU-23.

### HU-32: Convertir imágenes ya guardadas a PDF (épica EP-10)
Como usuario, quiero convertir una o varias imágenes que ya tengo en la biblioteca en un solo PDF, para tener un documento de varias páginas sin volver a escanear.
Criterios de aceptación (borrador):
- Dado que tengo una imagen guardada, cuando abro su menú (⋮) y elijo «Convertir a PDF», entonces se crea un PDF con esa imagen y se pasa a «Datos del documento» con el nombre propuesto.
- Dado que elijo varias imágenes, cuando confirmo el orden, entonces el PDF las contiene en ese orden.
- Dado que guardo el PDF, cuando termina, entonces aparece en la biblioteca cifrado; la imagen original se conserva salvo que el usuario elija lo contrario (pregunta abierta).
Estimación: 3 puntos (propuesta; misma con A o B, usa `PdfDocument`) · Diseño: opción en el menú del documento y selector de imágenes (mockup en el refinamiento)
Dependencias: HU-10, HU-14. Preguntas abiertas: ¿una imagen o varias? ¿se conserva la original? ¿el tamaño de página es el de la imagen o A4?
DOR: [x] redactada [ ] criterios (borrador) [ ] estimada [ ] sin bloqueos [ ] diseño [x] datos

