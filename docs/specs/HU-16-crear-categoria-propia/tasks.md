# Tasks: HU-16 · Crear una categoría propia

Orden de abajo arriba; cada bloque es RED (commit de pruebas) → GREEN → REFACTOR.

- [x] 1. `:domain`: `Category.Custom`, `CategoryIcon`, `CreateCategoryError`, `categoryNameKey`, `CreateCategoryUseCase` (RED `test(HU-16): RED dominio` → GREEN `feat(HU-16): GREEN dominio`).
- [x] 2. `:data`: columna `icon_key`, `CategoryDao.insert/lastPosition`, mapper de filas propias, `RoomCategoryRepository.createCategory`, `MIGRATION_1_2` y `LibraryDatabase` versión 2 (RED → GREEN).
- [ ] 2b. **Toms**: compilación local y commit de `feature/library/data/schemas/.../2.json` (versión 2). Sin esto no se fusiona.
- [x] 3. `:presentation`: `CategoriesViewModel`, acciones del menú ⋮ de la biblioteca, etiqueta de las propias, textos es/en (RED → GREEN).
- [x] 4. UI sin prueba en la nube: `CategoriesScreen`/`State`/`Content`, `CategoriesList`, `CategoryRow`, `CreateCategoryDialog`, `CategoryIconGrid`, `LibraryTopMenu`, 17 vectores `ic_category_*`, `CategoriesKey`, `libraryEntries` y `AppNavigationHost`, Koin.
- [x] 5. Verificación de APIs nuevas contra el código de androidx (ver `review.md` / PR).
- [ ] 6. Reviewer en contexto limpio → QA (a) → PR contra `sprint/07`.
