# Sistema de diseño: MisDocsSeguros

- Estado: APROBADO por Toms el 2026-12-05
- Dirección elegida: "Cercana y familiar" (decisión de Toms, 2026-12-05)
- Base: Material 3 (Jetpack Compose `MaterialTheme`), sin color dinámico: la app usa siempre su propia paleta para que la marca sea reconocible.
- Vista previa: docs/design/preview.html

## Identidad

- Tono: cálido, tranquilo y de confianza; una carpeta familiar bien ordenada, no una caja fuerte de banco.
- Icono (concepto): carpeta de esquinas redondeadas en verde salvia con una pequeña hoja o marca de verificación en crema. Sin texto. El icono definitivo (adaptive icon de Android) se produce en INI-6.
- Logo: no existe; se usa el nombre "MisDocsSeguros" escrito con la tipografía de la app junto al icono.

## Paleta

| Rol (Material 3) | Modo claro | Modo oscuro | Uso |
| --- | --- | --- | --- |
| primary | #3F6B50 | #A6D1B3 | Botones principales, elementos activos |
| onPrimary | #FFFFFF | #0F3720 | Texto e iconos sobre primary |
| primaryContainer | #CFE6D5 | #27503A | Tarjetas destacadas, chips seleccionados |
| onPrimaryContainer | #0F2A1A | #CFE6D5 | Texto sobre primaryContainer |
| secondary | #6B5E46 | #D7C6A6 | Acentos cálidos, iconos de categoría |
| secondaryContainer | #F1E3C8 | #4F4632 | Fondos de categoría |
| onSecondaryContainer | #2B2210 | #F1E3C8 | Texto sobre secondaryContainer |
| surface / background | #FBF8F1 | #141512 | Fondo de pantallas (crema en claro) |
| onSurface | #1D1C18 | #E6E2D9 | Texto principal |
| surfaceVariant | #E6E2D6 | #45473F | Tarjetas de documento, campos |
| onSurfaceVariant | #4A473E | #C6C4B9 | Texto secundario |
| outline | #7A776D | #908F86 | Bordes y divisores |
| error | #B3261E | #F2B8B5 | Errores |
| onError | #FFFFFF | #601410 | Texto sobre error |

Contraste comprobado (WCAG 2.1): texto principal 16,1:1 (claro) y 14,2:1 (oscuro); botón principal 6,1:1 (claro) y 7,8:1 (oscuro); texto secundario ≥ 5,4:1; todos los pares de texto ≥ 4,5:1 (nivel AA). Bordes ≥ 3:1.

## Marca de agua (INI-5)

- Capa: banda gris oscuro semitransparente (#000000 al 55 %) en diagonal, repetida sobre todo el documento.
- Texto: blanco, tipografía de la app en negrita, tamaño proporcional al documento; texto escrito por el usuario y, si marca la casilla, la fecha.
- Motivo: el texto blanco sobre la banda oscura se lee sobre cualquier fondo (4,7:1 sobre un documento blanco).

## Tipografía

- Familia: Roboto del sistema (Material 3 por defecto); sin fuentes descargadas, para no añadir dependencias ni tráfico de red.
- Escala Material 3: displaySmall 36 sp, headlineSmall 24 sp, titleLarge 22 sp, titleMedium 16 sp, bodyLarge 16 sp, bodyMedium 14 sp, labelLarge 14 sp.
- Los tamaños siempre en sp para respetar el tamaño de letra del sistema.

## Espaciados y formas

- Espaciado: 4, 8, 12, 16, 24 y 32 dp (margen de pantalla 16 dp).
- Formas: esquinas redondeadas generosas para el tono amable: pequeño 8 dp, medio 16 dp (tarjetas), grande 24 dp (hojas inferiores), botón flotante 16 dp.

## Componentes base

- Tarjeta de documento: miniatura, nombre, categoría y fecha; esquinas de 16 dp, fondo surfaceVariant.
- Chips de categoría: Identidad, Trabajo, Vehículo, Salud, Otros y las creadas por el usuario; icono + texto.
- Botón flotante "Añadir" con menú: Escanear, Importar de la galería, Importar archivo.
- Hoja inferior de compartir: interruptor "Añadir marca de agua", campo de texto, casilla "Incluir fecha" y vista previa.
- Pantalla de bloqueo: icono de la app y botón «Desbloquear» que abre el diálogo de huella del sistema, con el PIN del móvil como respaldo (ADR-0004).
- Estados vacíos con ilustración sencilla en verde salvia y un único botón de acción.

## Accesibilidad

- Texto al 150 % y 200 % sin cortes ni superposiciones; ningún texto en una sola línea forzada.
- Zonas táctiles ≥ 48 dp.
- Descripciones para TalkBack en iconos, miniaturas y botones.
- El color nunca es el único indicador (las categorías llevan icono y nombre).

## Idiomas

- Todos los textos en recursos, en español e inglés; inglés por defecto para el resto de idiomas.
- Los diseños dejan margen para textos un 30 % más largos.
