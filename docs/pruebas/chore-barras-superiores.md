# QA (a): chore-barras-superiores

| AC | Caso | Evidencia | Estado |
| :-- | :-- | :-- | :-- |
| AC1 | Visor con PDF/foto clara: flecha, título y compartir se leen; el degradado cubre el título | Revisión de código (`ViewerBar`: degradado con paradas, sombra de texto) | PENDIENTE (manual, Toms) |
| AC2 | Título largo en el visor: una línea con «…»; nombre completo en «Datos» | Revisión de código (`maxLines = 1`, `Ellipsis`) | PENDIENTE (manual, Toms) |
| AC3 | Las 11 pantallas muestran `surfaceContainer` + línea fina, en claro y oscuro | Revisión de código: las 11 usan `AppTopBar` | PENDIENTE (manual, Toms) |
| AC4 | Ninguna `TopAppBar(` fuera de `AppTopBar` | `ArchitectureBoundaryTest`: test añadido antes (RED: 11 usos), 0 usos tras el cambio (`grep`) | OK en cloud; Gradle PENDIENTE (local) |
| AC5 | Sin cambios de comportamiento | Solo cambia el contenedor de la barra; tests de pantalla sin tocar | PENDIENTE (`testDebugUnitTest`, local) |
