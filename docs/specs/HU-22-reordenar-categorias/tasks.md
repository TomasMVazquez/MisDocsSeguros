# Tasks: HU-22 · Reordenar las categorías

Cada bloque es RED (commit de pruebas) → GREEN → REFACTOR. Compilación en la nube módulo a módulo (retro del sprint 7).

- [x] 1. `:domain`: `CategoryRepository.reorderCategories`, `ReorderCategoryError` y `MoveCategoryUseCase` (RED `fb9a4d9` → GREEN `a4fdbed`).
- [x] 2. `:data`: `CategoryDao.findAll`/`updateAll` y `RoomCategoryRepository.reorderCategories` con posiciones 0…n-1 en una sola operación (RED `8a28d5a` → GREEN `bfa6598`). Sin cambios de Room: versión 2, sin `3.json`.
- [x] 3. `:presentation` (lógica): `OnCategoryMoved` con orden optimista y cola de guardados, `canReorder`, `moveUp/DownAvailable`, `DragReorderMath` (RED `6718876` → GREEN `9a4ac52`); posición y total de cada fila (RED `21d96b8` → GREEN `5e7d7ae`).
- [x] 4. UI sin prueba en la nube: `CategoryDragState`, `CategoryDragHandle`, `CategoryRow` (acciones de TalkBack y descripción de estado), `CategoriesList` (arrastre y desplazamiento en los bordes), textos es/en e icono `ic_drag_handle`.
- [x] 5. Verificación de las APIs de Compose contra androidx-main (ver el PR).
- [x] 6. Reviewer en contexto limpio (1 bloqueante corregido) y QA (a) (`docs/pruebas/HU-22.md`).
- [ ] 7. PR contra `sprint/08`.
