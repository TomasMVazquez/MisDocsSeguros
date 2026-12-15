# ADR-0009: Escáner propio con APIs de la plataforma
- Estado: Aceptado — decidido por Toms el 2026-12-14 (sprint 13). Sustituye a ADR-0005.
- Contexto: ADR-0005 eligió ML Kit Document Scanner, que depende de Google Play services. Al planificar INI-4, Toms prefirió no depender de librerías externas ni de Play services.
- Opciones: (a) ML Kit Document Scanner; (b) escáner propio: foto con la cámara del sistema, recorte manual con las 4 esquinas (perspectiva con `Canvas` y `Matrix`) y PDF con `PdfDocument`.
- Decisión: (b). HU-30 escanea una página y HU-31 varias páginas en un solo PDF; HU-32 convierte imágenes guardadas a PDF A4.
- Consecuencias: sin dependencias extra ni Play services, así que funciona en cualquier Android 8.0 o superior. No hay detección automática de bordes: el usuario ajusta las esquinas. Los originales se conservan y la foto queda en caché privada hasta guardar. Reordenar y borrar páginas queda para la fase 2.
