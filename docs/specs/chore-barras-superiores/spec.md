# Chore Spec: Barras superiores legibles y unificadas

- **Status**: `DRAFT` (pendiente de aprobación de Toms)
- **Branch**: `chore-barras-superiores` (sale de `sprint/15`, PR hacia `sprint/15`)
- **Footprint**: `UI_ONLY` · **Target Modules**: `:core:ui`, `:feature:library:presentation`
- **Diseño**: `docs/design/mockups/chore-barras.html` (pendiente de aprobación)
- **Last Updated**: `2026-12-14`

## 1. Problema
Captura de Toms (2026-12-14): en el visor de un PDF la flecha, el título (en dos líneas) y el icono de compartir quedan sobre el contenido de la página y casi no se leen. La barra del visor (`ViewerBar`) solo tiene un degradado negro al 80 % → transparente en su alto, que sobre una página clara con texto grande deja de proteger a mitad del título de dos líneas. Las otras once pantallas usan la `TopAppBar` estándar, con el mismo color que el fondo y sin separación.

### Criterios de aceptación
- [ ] AC1: La barra del visor mantiene el degradado, pero llega al menos hasta el final del título (mide su alto real, también con dos líneas) y añade sombra al título y a los iconos, de modo que se leen sobre fondo blanco y negro.
- [ ] AC2: El título del visor se limita a **una línea con puntos suspensivos**; el nombre completo sigue visible en «Datos» (pregunta 1).
- [ ] AC3: Una sola barra `AppTopBar` en `:core:ui` sustituye a la `TopAppBar` directa en las once pantallas (biblioteca, selección, búsqueda, categorías, ajustes, datos, recorte, escaneo, páginas, selección de imágenes y error del visor): mismo color de contenedor (`surfaceContainer`) y una línea divisoria fina inferior, de modo que se distingue del cuerpo.
- [ ] AC4: Un test de Konsist impide usar `TopAppBar` fuera de `AppTopBar` (regla del framework de componentes compartidos en `:core:ui`).
- [ ] AC5: Sin cambios de comportamiento; las pruebas de pantalla existentes siguen en verde.

## 2. Preguntas para Toms
1. ¿Título del visor en **una línea con «…»**, o prefieres que siga en dos líneas con una barra más alta?
2. ¿Vale la barra unificada (color `surfaceContainer` + línea fina) en las demás pantallas, o prefieres cambiar solo el visor?

## 3. Diseño técnico
`AppTopBar(title, navigationIcon, actions)` sobre `TopAppBar` con `colors` del tema y `HorizontalDivider` al pie; `ViewerBar` calcula su alto con `onSizeChanged` para el degradado y usa `Shadow` en el estilo del texto y `Modifier.shadow` o un `graphicsLayer` en los iconos (a verificar en el código de androidx: los iconos no admiten `Shadow`, se pinta un halo con la capa del degradado). Textos sin cambio.

## 4. Pruebas
Cloud (JVM): Konsist; los cálculos de alto del degradado como función pura. Local (Toms): PDF y foto claras con título largo, modo oscuro.
