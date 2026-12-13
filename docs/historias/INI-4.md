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
