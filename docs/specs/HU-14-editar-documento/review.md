# Revisión HU-14 (editar documento), rama HU-14-editar-documento vs origin/sprint/07

Resultado: 1 BLOQUEANTE (recurso en inglés). Devolver a «En curso»; tras corregirlo, pasar a QA.

## BLOQUEANTE
1. feature/library/presentation/src/main/res/values/strings.xml:52 — `The change couldn't be saved` lleva el apóstrofo sin escapar. El resto del archivo usa `\'` (líneas 3, 25, 26, 27, 37, 49, 51). aapt2 rechaza el apóstrofo sin escapar en recursos de cadena ("Apostrophe not preceded by \\"): rompe `assembleDebug`/`processDebugResources`. No se detecta en la nube con kotlinc. Corregir a `couldn\'t`.

## MEJORA
1. docs/specs/HU-14-editar-documento/spec.md:3 — Status sigue `DRAFT (pendiente de aprobación)` y la línea 13 (Rama) también, pero tasks.md:3 dice `APPROVED, Toms 2026-12-09`. Actualizar el estado del spec.
2. spec.md:58 (y 5, EditDocumentState) — el spec dice que el state holder lleva `Locale`; EditDocumentState.kt:13-17 solo tiene Context (correcto, no hace falta Locale). Ajustar el spec para que no contradiga el código.
3. Coil `file://` (EditDocumentViewModel.kt:93): no pude contrastar Coil 3.7.0 (StringMapper → Uri → FileUriFetcher) porque el código fuente/JAR no está en el sandbox ni hay evidencia en el diff; la afirmación de tasks.md:36 queda sin verificar por mí. Además la prueba solo comprueba la cadena. Las tarjetas usan `File` como model (DocumentCard.kt:73), que es el camino ya probado; si no se puede contrastar, valorar mantener `File`/path en lugar de `"file://$it"` (sin codificar: una ruta con `#`, `%` o `?` se truncaría). Hoy la ruta es filesDir/documents/<id>.<ext>, así que en la práctica es seguro. Verificar en la prueba manual con PDF e imagen (TC-1).
4. EditDocumentViewModel.kt:389-403 — solo se toma `observeDocuments().first()` una vez: si el documento se borra mientras se edita, guardar da NOT_FOUND → snackbar «No se pudo guardar» con «Reintentar» que falla en bucle. Está dentro del alcance del spec (riesgo ya aceptado), pero conviene anotarlo en la sección de riesgos o mapear NOT_FOUND a NavigateBack.
5. EditDocumentViewModel.kt:413-416 / 355-362 — tras un giro con el nombre guardado en SavedStateHandle vacío (""), el nombre queda en blanco pero `nameError` es null (se reconstruye sin error); «Guardar» está desactivado pero sin el mensaje «El nombre es obligatorio». Inicializar `nameError` con `nameErrorFor` si el nombre restaurado está en blanco.
6. EditDocumentViewModel.kt:421-440 — `save()` repite la lógica de DocumentDetailsViewModel (nameError duplicado: `nameErrorFor("")`). Aceptable por la decisión de diseño del spec; sin cambios requeridos. Nota: `UpdateDocumentError.EmptyName` es prácticamente inalcanzable (canSave ya lo filtra); la rama es defensiva pero cubierta solo por el UseCase.
7. Tests: falta una prueba de EditDocumentViewModel para `EmptyName` devuelto por el caso de uso y para el reintento tras fallo (`isSaving=false` permite volver a guardar). El spec no las exige; MEJORA opcional.
8. EditDocumentScreen.kt:249 — `BackHandler(enabled = state.isSaving) {}` sin el porqué; en DocumentDetailsScreen.kt:30 sí lleva el comentario («Leaving mid-save would cancel the copy…»). Aquí el motivo es distinto (evitar doble salida / perder el resultado) y no está explicado: añadir un comentario breve de porqué o quitar el bloqueo si no aporta (el guardado es una sola escritura en Room y viewModelScope no se cancela hasta salir).

## NIT
1. LibraryPresentationModule.kt:13 — import `...screens.edit.EditDocumentViewModel` va antes de `...image.documentImageLoader`; orden lexicográfico (ktlint/spotless) pide `image` antes que `screens`.
2. EditDocumentScreen.kt:249 — nombre de la prueba/archivo ok; la línea 261 supera ~120 columnas (`DocumentDetailsContent(...)` en una línea); partir como en DocumentDetailsScreen.kt.
3. docs/pruebas/HU-14.md:3 — «Ejecutado por: QA» aunque los manuales siguen PENDIENTE; coherente con la regla del sprint, solo aclarar.

## Verificación por puntos pedidos
1. Spec/AC: AC1 (menú Editar → pantalla con nombre y categoría actuales: LibraryViewModelTest + EditDocumentViewModelTest), AC2 (UpdateDocumentUseCase + `UPDATE` solo nombre/categoría, archivo intacto, NOT_FOUND con 0 filas), AC3 (nombre en blanco: nameError + canSave=false + EmptyName en dominio). Fuera de alcance respetado: sin detección de «sin cambios», sin pruebas Compose, sin cambios de esquema Room/dependencias. Doble guardado cubierto (`save()` usa `canSave`/isSaving en el hilo principal inmediato). OK.
2. TDD: historial correcto: b6d8aee spec → e87a21a RED (dominio+datos, esqueleto TODO) → 94b2062 RED (presentación) → 317bde1 GREEN → 2b48e2c UI → 1d67328 docs. Pruebas en `given …, when …, then …` con // Given // When // Then (EditDocumentViewModelTest, UpdateDocumentUseCaseTest, RoomDocumentRepositoryTest y LibraryViewModelTest los revisé en el diff/estructura). Nota: el esqueleto con `TODO()` de EditDocumentViewModel se creó en 94b2062 junto a las pruebas: correcto.
3. Onion/Konsist: ViewModel inyecta solo UseCases; repositorio solo en data/domain; dominio sin Android. `EditDocumentScreen` (1 dato + onNavigation + screenState + viewModel) y `DocumentMenu` (2 datos, 1 lambda) cumplen. `DocumentMenu` pasó correctamente a `onAction`. Context en EditDocumentState (no en el Screen). Un @Composable por archivo; `OnEditDocumentNavigation` en interactions/. OK. (`EditDocumentViewModel` reutiliza `DocumentDetailsUi*` de otro paquete de la misma feature: permitido.)
4. Comentarios: el diff no añade comentarios de código innecesarios; se elimina el KDoc obsoleto de DocumentMenu. Solo MEJORA 8 (comentario ausente donde sí hace falta el porqué).
5. Coil/Compose: ver MEJORA 3. `DropdownMenuItem` con `leadingIcon` y `MenuDefaults.itemColors` ya estaban en uso; `ic_edit.xml` es el lápiz de Material.
6. Rama no-op OnNameSuggested/OnCategorySuggested (EditDocumentViewModel.kt:385): decisión aprobada, no se marca.
7. Carreras: SavedStateHandle: nombre y categoría restaurados con `?:` frente al documento; si el usuario escribe antes de que cargue el documento no se pisa. Giro de pantalla cubierto por prueba. CancellationException: no hay `try/catch` en el diff (safeLocalCall en RoomDocumentRepository ya existente; no revisé si re-lanza CancellationException porque no forma parte del diff). Strings es/en presentes: `document_menu_edit`, `edit_document_title`, `edit_document_error` (en: ver BLOQUEANTE 1).
8. Accesibilidad: «Editar» con texto visible, icono `contentDescription = null` (decorativo, correcto); título con `heading()`; sin maxLines. Pendiente solo TalkBack manual (TC-6).



---
## Resolución (2026-12-09)
- BLOQUEANTE (apóstrofo sin escapar en `values/strings.xml`): corregido.
- MEJORA 1, 2, 8 y NIT 1-3: corregidos (spec `APPROVED` y sin `Locale`, comentario del porqué en `BackHandler`, orden de imports, llamada partida, redacción de QA).
- MEJORA 3: Coil 3.7.0 contrastado con su código fuente (`StringMapper` → `Uri`, `FileUriFetcher` con `isFileUri` para `file`, tipo MIME por extensión); la vista previa se confirma además en TC-1.
- MEJORA 4: `NOT_FOUND` al guardar vuelve atrás (RED y GREEN con prueba nueva).
- MEJORA 5: nombre en blanco restaurado muestra el error (RED y GREEN con prueba nueva).
- MEJORA 6 y 7: aceptadas sin cambio (duplicación asumida en la decisión de diseño aprobada; `EmptyName` queda cubierto en `UpdateDocumentUseCaseTest`).
