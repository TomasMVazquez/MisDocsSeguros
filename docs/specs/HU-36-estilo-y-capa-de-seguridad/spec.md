# Feature Spec: HU-36 · Estilo de la marca y capa de seguridad

- **Status**: `DRAFT` (pendiente de aprobación de Toms)
- **Branch**: `HU-36-estilo-marca` (sale de `sprint/15` **después** de integrar HU-34; PR hacia `sprint/15`)
- **Feature Footprint**: `FULL_STACK` · **Data Archetype**: `LOCAL_ONLY`
- **Target Modules**: `:feature:library:domain`, `:feature:library:data`, `:feature:library:presentation`, `:core:ui`
- **Diseño**: `docs/design/mockups/HU-36.html` (pendiente de aprobación)
- **Last Updated**: `2026-12-14`

## 1. Problema y objetivos
Amplía la pantalla de marca de HU-34 (decisión de Toms, 2026-12-14): el usuario puede girar la marca, elegir su color y su opacidad, y activar una capa de seguridad opcional sobre todo el documento.

### Criterios de aceptación *(siembran las pruebas RED)*
- [ ] AC1: La pantalla de marca gana tres controles: **giro** (−90° a 90°, paso de 5°, 0° por defecto), **color** (blanco, negro, rojo, azul y gris; blanco por defecto) y **opacidad** del texto (20 % a 100 %, 100 % por defecto).
- [ ] AC2: La previsualización refleja al instante los tres controles; el arrastre y el tamaño de HU-34 siguen igual.
- [ ] AC3: La marca sale girada alrededor de su centro; la posición guardada es la del centro y no puede salirse de la página aunque esté girada (el cuadro girado se mantiene dentro).
- [ ] AC4: Casilla opcional **«Capa de seguridad»** (apagada por defecto) con su intensidad (10 % a 50 %, 25 % por defecto): oscurece todo el documento con una capa gris semitransparente y la previsualización la muestra.
- [ ] AC5: Con la capa activa, cada página o imagen compartida lleva la capa debajo de la marca, en todos los documentos.
- [ ] AC6: Con la capa activa y texto vacío, «Compartir» sigue desactivado (la marca es obligatoria; la capa no sustituye a la marca).
- [ ] AC7: Las copias y su borrado, los errores, el «Preparando…», el giro del móvil y el desbloqueo funcionan como en HU-34; el estilo y la capa se conservan al girar el móvil.
- [ ] AC8: Accesibilidad: cada control anuncia su valor («Giro 15 grados», «Opacidad 60 por ciento»); los colores se anuncian por nombre; zonas de 48 dp.

### Fuera de alcance
- Colores personalizados con selector libre; recordar el estilo; capa de otro color.

## 2. Preguntas para Toms
1. **Colores**: cinco colores predefinidos (blanco, negro, rojo, azul, gris), ¿o quieres un selector libre? El libre cuesta más y es más difícil de usar con TalkBack.
2. **Capa de seguridad**: ¿«capa gris que oscurece todo» es lo que imaginas, o prefieres un patrón (rayas finas) que estorbe más a quien quiera recortarla? Propongo gris liso por ser lo previsto en INI-5.

## 3. `:domain`
`Watermark` gana `rotation: Float`, `color: WatermarkColor`, `textOpacity: Float`, `securityLayer: Float?` (null = sin capa). `WatermarkPosition.clamp` considera el cuadro girado. `WatermarkRenderer` pinta la capa antes de la marca (imagen y PDF).

## 4. `:data`
`AndroidWatermarkRenderer`: `Canvas.rotate` alrededor del centro de la marca, `Paint.color`/`alpha`, y `drawColor`/`drawRect` con la capa antes del texto.

## 5. `:presentation`
Nuevos composables en `screens/watermark/components/`: `WatermarkRotationSlider`, `WatermarkColorRow`, `WatermarkOpacitySlider`, `SecurityLayerSection` (uno por archivo). Textos en `:core:ui` con `CoreUiR`.

## 6. Pruebas
Cloud (JVM): `WatermarkPositionTest` (caja girada), `WatermarkViewModelTest`, `PrepareWatermarkedShareUseCaseTest` (con capa), Konsist. Local (Toms): marca girada con cada color sobre una imagen clara y otra oscura; capa activa sobre un PDF.
