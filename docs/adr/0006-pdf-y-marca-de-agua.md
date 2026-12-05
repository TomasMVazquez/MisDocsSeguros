# ADR-0006: PDF y marca de agua con APIs de la plataforma
- Estado: Aceptado — arquitectura aprobada por Toms el 2026-12-05
- Contexto: hay que convertir fotos a PDF (INI-4), ver PDF (INI-3) y añadir marca de agua al compartir (INI-5).
- Opciones: (a) APIs de Android (`PdfDocument`, `PdfRenderer`, `Canvas`); (b) una librería PDF de terceros.
- Decisión: (a). Fotos → `PdfDocument`; visor → `PdfRenderer`; marca de agua → se dibujan las páginas como imagen, se aplica la banda del sistema de diseño con `Canvas` y se genera una copia nueva.
- Consecuencias: sin dependencias extra ni licencias. La copia con marca de agua es un PDF de imágenes (sin texto seleccionable), aceptable para su fin.
