# Tasks: HU-17 · Renombrar y eliminar categorías propias

Cada bloque es RED (commit de pruebas) → GREEN → REFACTOR.

- [x] 1. `:domain`: `SaveCategoryError`, `DeleteCategoryError`, `UpdateCategoryUseCase`, `DeleteCategoryUseCase`, repositorio (RED → GREEN).
- [x] 2. `:data`: consultas del `CategoryDao`, `RoomCategoryRepository.updateCategory/deleteCategory` (RED → GREEN).
- [x] 3. `:presentation`: `CategoriesViewModel` (menú, renombrar, eliminar), textos es/en (RED → GREEN).
- [x] 4. UI sin prueba en la nube: ⋮ y pulsación larga en `CategoryRow`, `CategoryDialog`, `DeleteCategoryDialog`, Koin.
- [x] 5. Verificación de APIs nuevas contra androidx.
- [x] 6. Reviewer en contexto limpio y QA (a) (`docs/pruebas/HU-17.md`).
- [ ] 7. PR contra `sprint/07`.
