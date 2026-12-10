# Tasks: HU-21 · Renombrar y eliminar cualquier categoría

Cada bloque es RED (commit de pruebas) → GREEN → REFACTOR. Compilación en la nube módulo a módulo (retro del sprint 7).

- [x] 1. `:domain`: `Category.Predefined.renamedTo`, `DeleteCategoryError` (`NotFound`, `LastCategory`, `OthersHasDocuments`), nombres reservados como mapa, `UpdateCategoryUseCase` para cualquier categoría y `DeleteCategoryUseCase` con dos repositorios (RED `fdc6095` → GREEN `36dba8b`).
- [x] 2. `:data`: `updateName`, `updateNameAndIcon`, `deleteById`, `countInCategory`; recrear «Otros» al final; mapper con `renamedTo` (RED `40eebf2` → GREEN `80c2065`). Sin cambios de Room: versión 2, sin `3.json`.
- [x] 3. `:presentation`: lista única, motivo de bloqueo de «Eliminar», renombrar predefinida sin selector de icono, destino del aviso con recreación, `defaultCategoryId` con respaldo, textos es/en (RED `edd5581` → GREEN `666d56a`).
- [x] 4. UI sin prueba en la nube: `CategoryRow`, `CategoryMenu`, `CategoryDialog`, `DeleteCategoryDialog`, `CategoriesList`.
- [x] 5. Verificación de las APIs de Compose contra androidx (`DropdownMenuItem(enabled)` y contenido libre dentro de `DropdownMenu`).
- [ ] 6. Reviewer en contexto limpio y QA (a) (`docs/pruebas/HU-21.md`).
- [ ] 7. PR contra `sprint/08`.
