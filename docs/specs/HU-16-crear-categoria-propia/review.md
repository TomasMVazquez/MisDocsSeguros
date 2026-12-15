# Revisión: HU-16 · Crear una categoría propia

- Fecha: 2026-12-09
- Rama: `HU-16-crear-categoria-propia` → `sprint/07` (cabeza revisada: 7b8b961, base f1cd9bb).
- Reviewer: subagente de contexto limpio. Revisión estática del diff `origin/sprint/07...HEAD`, pruebas JVM en la nube y contraste de las APIs nuevas con el código de androidx (`androidx-main`).
- Veredicto: **SIN BLOQUEANTES** (0 bloqueantes y 9 mejoras)
- Pruebas: dominio 38/38, presentación 63/63, Konsist 5/5, políticas (tema, a11y, textos, traducciones) 19/19. Datos 38/38 tras excluir `Migrations.kt` del script de la nube (Android puro, M1).

## Puertas del framework
1. Fidelidad al spec: OK (AC1–AC4, decisiones y fuera de alcance respetados; M3).
2. Pureza Onion: OK. 3. UseCases obligatorios: OK. 4. `LOCAL_ONLY`: OK.
5. Migración de Room 1→2: correcta (`ALTER TABLE categories ADD COLUMN icon_key TEXT`, nullable y sin `DEFAULT`, coincide con la entidad). Falta el `2.json` (tarea 2b, de Toms).
6. Errores: OK (`safeLocalCall`, errores traducidos a `UiText` en `mappers/`).
7. Compose, tema y accesibilidad: OK. 8. Koin: OK (`KoinGraphVerificationTest` queda para la compilación local).
9. TDD y given-when-then: OK (RED antes de GREEN en dominio, datos y presentación).
10. Seguridad: OK.

## APIs verificadas contra androidx-main
`ExtendedFloatingActionButton(text, icon, onClick)`, `ListItem`, `Modifier.selectable`, `selectableGroup`, `FlowRow`, `PaddingValues.calculateStartPadding/EndPadding` (y su import), `liveRegion`/`LiveRegionMode`, `KeyboardOptions`/`KeyboardActions`, `OutlinedTextField(supportingText…)`, `AlertDialog`, `TopAppBar(actions)`, `DropdownMenu`/`DropdownMenuItem`, `LazyListScope.items/item(key)`.
**No verificado:** `androidx.room.migration.Migration` con `override fun migrate(db: SupportSQLiteDatabase)`: la fuente de room-runtime no es accesible desde la nube. Es la API clásica y estable; la compilación local de Toms (Room 2.8.5) la confirmará.

## Hallazgos (todas MEJORA)
| # | Hallazgo | Estado |
| --- | --- | --- |
| M1 | `run-data.sh` (herramienta de la nube) no excluía `Migrations.kt` | Corregido en la herramienta |
| M2 | «Atrás»/tocar fuera cerraba el diálogo con el guardado en curso | Corregido con TDD (RED `test(HU-16): RED cerrar el diálogo…` → GREEN) |
| M3 | La «ñ» no se normaliza y no estaba en el spec | Anotado en el spec §1 (decisión 3) |
| M4 | `observeCategories().first()` fuera de `safeLocalCall` en `CreateCategoryUseCase` | Aceptado: lectura local, riesgo muy bajo; sin cambio |
| M5 | Imports sin uso en `CategoryRow.kt` | Corregido |
| M6, M7 | Comentarios que repiten el código (`LibraryUiState`, `CategoriesUiState`, `CategoriesList`) | Quitados |
| M8 | Comentario de `LibraryDatabase` desfasado tras la migración | Reescrito |
| M9 | Posible salto del cursor al escribir (texto desde el `StateFlow`, como en HU-10) | A observar en TC-2/TC-5 en el móvil |
