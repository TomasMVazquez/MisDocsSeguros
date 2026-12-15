# Feature Spec: HU-40 · Ficha de la tienda

- **Status**: `DRAFT` (pendiente de aprobación de Toms)
- **Branch**: `HU-40-ficha-tienda` (sale de `sprint/16` tras HU-37 y HU-38, PR hacia `sprint/16`)
- **Feature Footprint**: `DOCS` · **Data Archetype**: `LOCAL_ONLY`
- **Target Modules**: `docs/store/`
- **Last Updated**: `2026-12-15`

## 1. Problema y objetivos
Dejar escritos y generados todos los materiales de la ficha en español e inglés para pegarlos en la Play Console, que solo rellena Toms.

### Criterios de aceptación
- [ ] AC1: `docs/store/ficha-es.md` y `ficha-en.md`: título (30 caracteres como máximo), descripción corta (80) y descripción larga (4000), cada una dentro de su límite (comprobado por una prueba de texto).
- [ ] AC2: `docs/store/clasificacion-y-declaraciones.md`: respuestas del cuestionario de clasificación de contenido, público objetivo (adultos), anuncios (no), acceso a la app (sin cuenta; con bloqueo del móvil), categoría (Herramientas o Productividad: se propone), datos de contacto.
- [ ] AC3: `docs/store/grafico-funciones-es.png` y `-en.png` (1024 × 500 px, PNG 24 bits sin transparencia), generados con Playwright desde una plantilla HTML con el icono y el lema; sin texto fuera de la zona central.
- [ ] AC4: Lista de capturas en `docs/store/capturas.md`: al menos 4 por idioma (biblioteca, escanear, marca de agua, compartir), de 1080 × 1920 como mínimo, con el orden y qué mostrar; las hace Toms con la versión de depuración (sin `FLAG_SECURE`), con documentos de ejemplo sin datos reales.
- [ ] AC5: Ningún texto promete lo que la app no hace (no «copia en la nube», no «reconocimiento de texto»).

## 2. Preguntas para Toms
1. **Categoría** de la ficha: «Productividad» o «Herramientas». Propongo Productividad.
2. **Lema**: propongo «Tus documentos importantes, cifrados y en tu móvil» / «Your important documents, encrypted on your phone». ¿Te gusta?
3. **Capturas**: las haces tú con documentos de ejemplo. Te dejo la lista de qué fotografiar. ¿De acuerdo?

## 3. Pruebas
`FichaLimitsTest` (JVM) comprueba los límites de caracteres; la revisión del texto y de las imágenes la haces tú.
