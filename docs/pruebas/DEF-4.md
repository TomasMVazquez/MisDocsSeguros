# Pruebas de DEF-4: «✕» para borrar el nombre de una categoría

- Origen: mejora de Toms en la prueba conjunta del sprint 8 (2026-12-10): el campo de nombre al crear o renombrar una categoría también tiene que tener la «✕» de HU-20. Aprobada para el sprint 8 (Tier S).
- Rama `DEF-4-borrar-nombre-categoria` → `sprint/08`. Mismo patrón que HU-20 (`DocumentDetailsForm`): mismas APIs de Compose (`trailingIcon`, `FocusRequester`), ya compiladas en el build local de HU-20.
- Comportamiento: la «✕» aparece en cuanto hay texto (también solo espacios) y desaparece con el campo vacío. Al tocarla, el nombre queda vacío y el campo toma el foco con el teclado. Como el resto del diálogo, el aviso «El nombre es obligatorio» sale al pulsar «Crear»/«Guardar», no antes.
- Evidencias (nube, kotlinc + JUnit): `:feature:library:presentation` (ViewModels, interactions y mappers) 213/213, con `CategoryDialogUiTest` nuevo (3) y un caso nuevo en `CategoriesViewModelTest`; Konsist 5/5.

| Caso | Criterio | Pasos | Resultado esperado | Resultado obtenido |
| --- | --- | --- | --- | --- |
| TC-1 | «✕» con texto | «Categorías» > «+» y escribir un nombre. Repetir con ⋮ > «Renombrar» | Aparece un «✕» al final del campo «Nombre» en los dos casos | Automático: PASA (`CategoryDialogUiTest`). Manual: PASA (`9ae64fd`, Toms, 2026-12-10) |
| TC-2 | Borrar de una vez | Tocar «✕» | El nombre queda vacío, el campo tiene el foco y el teclado abierto; el icono, si se había elegido, no cambia | Automático: PASA (`CategoriesViewModelTest`: nombre vacío, icono intacto). Manual: PASA (`9ae64fd`, Toms, 2026-12-10) |
| TC-3 | Sin «✕» vacío | Con el campo vacío, mirar el final del campo; escribir una letra | No hay «✕»; aparece al escribir | Automático: PASA (`CategoryDialogUiTest`). Manual: PASA (`9ae64fd`, Toms, 2026-12-10) |
| TC-4 | TalkBack e idioma | Con TalkBack, llegar al «✕»; repetir en inglés | Anuncia «Borrar nombre» («Clear name») | Manual: PASA (`9ae64fd`, Toms, 2026-12-10) |
