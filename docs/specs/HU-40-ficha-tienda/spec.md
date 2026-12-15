# Feature Spec: HU-40 · Ficha de la tienda

- **Status**: `APPROVED` (Toms, 2026-12-15)
- **Branch**: `HU-40-ficha-tienda` (sale de `sprint/16` tras HU-37 y HU-38, PR hacia `sprint/16`)
- **Feature Footprint**: `DOCS` · **Data Archetype**: `LOCAL_ONLY`
- **Target Modules**: `docs/store/`
- **Last Updated**: `2026-12-15`

## 1. Problema y objetivos
Dejar escritos y generados todos los materiales de la ficha en español e inglés para pegarlos en la Play Console, que solo rellena Toms.

### Criterios de aceptación
- [ ] AC1: `docs/store/ficha-es.md` y `ficha-en.md`: título (30 caracteres como máximo), descripción corta (80) y descripción larga (4000), cada una dentro de su límite (lo comprueba Toms al pegar en la Play Console; sin prueba automática, decisión de Toms 2026-12-15).
- [ ] AC2: `docs/store/clasificacion-y-declaraciones.md`: respuestas del cuestionario de clasificación de contenido, público objetivo (adultos), anuncios (no), acceso a la app (sin cuenta; con bloqueo del móvil), categoría (Herramientas o Productividad: se propone), datos de contacto.
- [ ] AC3: `docs/store/grafico-funciones-es.png` y `-en.png` (1024 × 500 px, PNG 24 bits sin transparencia), generados con Playwright desde una plantilla HTML con el icono y el lema; sin texto fuera de la zona central.
- [ ] AC4: Lista de capturas en `docs/store/capturas.md`: al menos 4 por idioma (biblioteca, escanear, marca de agua, compartir), de 1080 × 1920 como mínimo, con el orden y qué mostrar; las hace Toms con la versión de depuración (sin `FLAG_SECURE`), con documentos de ejemplo sin datos reales.
- [ ] AC5: Ningún texto promete lo que la app no hace (no «copia en la nube», no «reconocimiento de texto»).

## 2. Preguntas para Toms
1. **Categoría**: Herramientas (decidido por Toms, 2026-12-15).
2. **Lema**: «Escanea, guarda y comparte tus documentos con total privacidad» (elegido por Toms, 2026-12-15; 62 caracteres, cabe en la descripción corta de 80). La versión inglesa la propongo yo: «Scan, store and share your documents with total privacy».
3. **Capturas**: las haces tú con documentos de ejemplo. Te dejo la lista de qué fotografiar. ¿De acuerdo?

## 3. Pruebas
Sin pruebas automáticas (Toms, 2026-12-15: no compensan para documentos); la revisión del texto y de las imágenes la haces tú.
