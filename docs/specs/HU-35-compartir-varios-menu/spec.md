# Feature Spec: HU-35 · Compartir varios desde el menú de la biblioteca

- **Status**: `DRAFT` (pendiente de aprobación de Toms)
- **Branch**: `HU-35-compartir-varios-menu` (sale de `sprint/15`, PR hacia `sprint/15`)
- **Feature Footprint**: `UI_ONLY` · **Data Archetype**: `LOCAL_ONLY`
- **Target Modules**: `:feature:library:presentation`, `:core:ui` (textos)
- **Diseño**: `docs/design/mockups/HU-35.html` (pendiente de aprobación)
- **Last Updated**: `2026-12-14`

## 1. Problema y objetivos
Cambio pedido por Toms (2026-12-14): el compartir varios documentos va en el menú ⋮ de la biblioteca, junto a Categorías, Crear PDF y Ajustes. El «Compartir» del ⋮ de cada tarjeta comparte solo ese documento. Corrige HU-33, donde el ⋮ de la tarjeta abría el modo selección.

### Criterios de aceptación *(siembran las pruebas RED)*
- [ ] AC1: El menú ⋮ de la barra de la biblioteca tiene «Compartir varios» entre «Categorías» y «Crear PDF de imágenes». Con la biblioteca vacía aparece desactivado con el texto «No tienes documentos».
- [ ] AC2: «Compartir varios» abre el modo selección **sin ningún documento marcado**: barra «0 seleccionados», ✕ y «Compartir (0)» desactivado; las tarjetas tienen casilla (todo lo demás del modo selección de HU-33 queda igual: AC3 a AC11 de HU-33).
- [ ] AC3: El «Compartir» del ⋮ de una tarjeta comparte solo ese documento, sin modo selección: abre el menú de compartir de Android (o, cuando exista HU-34, la hoja «tal cual / con marca de agua»).
- [ ] AC4: El visor no cambia (comparte el documento que se ve).
- [ ] AC5: Con el desbloqueo activado, ni compartir uno ni salir del modo selección piden el desbloqueo al cancelar y volver (DEF-11).

### Fuera de alcance
- «Seleccionar todo»; compartir por categoría; marca de agua con varios.

## 2. Preguntas para Toms
1. **Cero marcados al entrar**: ¿correcto, o prefieres que «Compartir varios» ofrezca «Seleccionar todo»? Propongo no añadirlo ahora.
2. **Orden del menú**: Categorías, Compartir varios, Crear PDF de imágenes, Ajustes. ¿Bien?

## 3. `:presentation`
- `LibraryTopMenu`: nuevo ítem `OnShareManyClick` con su texto (`library_menu_share_many`, `library_menu_share_many_disabled`).
- `LibraryViewModel`: `OnShareManyClick` abre `selection = emptySet()`; `OnShareClick(id)` del ⋮ de la tarjeta prepara un solo documento con `PrepareShareUseCase` (sin tocar `selection`).
- `DocumentMenu` (⋮ de la tarjeta) no cambia de aspecto.
- Textos en `:core:ui` con `CoreUiR` (es y en).

## 4. Pruebas
- Cloud (JVM): `LibraryViewModelTest` (modo selección vacío, compartir uno sin selección), pruebas del menú, Konsist.
- Local (Toms): los casos de HU-33 repetidos con el nuevo punto de entrada.
