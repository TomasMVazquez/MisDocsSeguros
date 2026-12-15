# Feature Spec: HU-7 · Accesibilidad base

- **Status**: `IMPLEMENTED` (aprobada por Toms el 2026-12-08; PR #19, revisión sin bloqueantes, QA 4/4; el cambio 4 no hizo falta)
- **Slug**: `HU-7-accesibilidad`
- **Historia**: HU-7 (épica EP-3, iniciativa INI-1) — `docs/historias/INI-1.md`
- **Target Modules**: `:core:ui` (componentes y extensiones de accesibilidad), `:app` (prueba de política)
- **Rama**: `HU-7-accesibilidad-base` (sale de `sprint/04`, PR hacia `sprint/04`)
- **Skills**: `compose-accessibility`, `android-compose-ui`, `android-testing` (AGENTS.md §6)
- **Last Updated**: `2026-12-08`

---

## 1. Problema y objetivos

Hoy la app tiene una sola pantalla: la biblioteca vacía (HU-2), que ya se hizo con accesibilidad en mente. Tiene desplazamiento vertical para que la letra grande no corte texto, los títulos están marcados como encabezado y la ilustración es decorativa (`contentDescription = null`). HU-7 lo comprueba contra los criterios, corrige lo que falte y deja reglas automáticas para que las pantallas futuras no se salten la accesibilidad.

### Criterios de aceptación (de HU-7)
- [ ] Con la letra del sistema al 150 %, ningún texto de ninguna pantalla se corta ni se superpone.
- [ ] Con TalkBack, al recorrer la pantalla de inicio, todos los elementos se anuncian con una descripción comprensible.
- [ ] Todo botón tiene una zona táctil de al menos 48 dp.

Datos de prueba: letra al 100 %, 150 % y 200 %.

### Fuera de alcance
- Pruebas de interfaz de Compose (Robolectric o instrumentadas): necesitan dependencias nuevas (zona YELLOW). Ver §5.
- Contraste de colores: ya está aprobado en el sistema de diseño (HU-5).
- Botones nuevos: hoy la pantalla no tiene ninguno (decisión de HU-2).

## 2. Cambios propuestos

| # | Cambio | Criterio |
| --- | --- | --- |
| 1 | `EmptyState` (`:core:ui`) agrupa el título y el mensaje con `Modifier.accessibilityBlock()`. TalkBack los lee en una sola parada («No tienes documentos todavía, Escanea o importa…»), y el título sigue marcado como encabezado. | TalkBack |
| 2 | `Modifier.accessibilityClick(...)` (`:core:ui`) añade `minimumInteractiveComponentSize()`. Así, cualquier elemento pulsable propio que use el helper tiene al menos 48 dp, como ya hacen los componentes de Material 3. | 48 dp |
| 3 | Nueva prueba JVM `AccessibilityPolicyTest` en `:app`, del mismo estilo que `HardcodedTextPolicyTest`. Revisa todo el código de `src/main` y falla si encuentra: (a) `maxLines = 1` o `TextOverflow.Ellipsis`, que cortan texto con letra grande; (b) que se desactive el tamaño táctil mínimo (`LocalMinimumInteractiveComponentSize provides`); (c) `contentDescription = ""` (una descripción vacía esconde el elemento a TalkBack; lo decorativo usa `null`). Excepción: una línea con el comentario `// a11y: <motivo>`, para un caso que apruebe una spec. | 150 %, 48 dp, TalkBack |
| 4 | Si la prueba manual a 200 % muestra que el título de la barra superior (`MisDocsSeguros`) se corta, se corrige en esta historia (por ejemplo, con una barra superior que permita dos líneas). Si no se corta, no se toca. | 150 % / 200 % |

Sin cambios en Gradle, el manifiesto, dependencias ni Room: **ninguna aprobación YELLOW**.

## 3. TDD

- **RED**: primero se escriben las pruebas del detector de `AccessibilityPolicyTest`, con nombres `given …, when …, then …`, contra un detector vacío. Deben fallar: líneas con `maxLines = 1`, `TextOverflow.Ellipsis`, `LocalMinimumInteractiveComponentSize provides` o `contentDescription = ""` tienen que salir marcadas, y las líneas con `null`, `maxLines = 3` o `// a11y:` no. Se suben en un commit anterior al detector.
- **GREEN**: el detector mínimo que las hace pasar, más la prueba que recorre `src/main`.
- **REFACTOR**: los cambios 1 y 2. Son de Compose y no tienen prueba JVM; los cubren las previews `@FontScalePreviews` y la QA manual.
- La parte JVM pura del detector se puede ejecutar en la nube con kotlinc; la confirmación final es la compilación local de Toms.

## 4. QA (a) prevista (`docs/pruebas/HU-7.md`, en el móvil de Toms)

| Caso | Pasos |
| --- | --- |
| TC-1 | Letra al 150 % (Ajustes > Pantalla > Tamaño de fuente): abrir la app, en vertical y en horizontal. No se corta ni se superpone ningún texto. |
| TC-2 | Lo mismo con la letra al 200 % (dato de prueba) y al 100 % como referencia. |
| TC-3 | TalkBack activado: recorrer la pantalla deslizando. Se anuncia «MisDocsSeguros, encabezado» y luego el bloque del estado vacío en una sola parada. Nada queda mudo ni se anuncia como «sin etiqueta». |
| TC-4 | 48 dp: hoy no hay botones, así que pasa por la prueba de política y por el helper `accessibilityClick`. Opcional: pasar la app de Google «Accessibility Scanner». |

## 5. Decisión opcional para más adelante

Se pueden añadir pruebas de interfaz de Compose que comprueben la semántica y los 48 dp de forma automática (Robolectric en JVM, o pruebas instrumentadas en el móvil). Necesitan dependencias nuevas (YELLOW) y tienen más sentido cuando haya pantallas con botones (INI-3). Propuesta: no hacerlas en HU-7.
