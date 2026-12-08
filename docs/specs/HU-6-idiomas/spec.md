# Feature Spec: HU-6 · App en español e inglés

- **Status**: `IMPLEMENTED` (PR #14 fusionado en `sprint/03` el 2026-12-08; aprobado por Toms el 2026-12-08, incluidos `localeFilters` en `:app` y la aclaración del criterio 3)
- **Slug**: `HU-6-idiomas`
- **Historia**: HU-6 (épica EP-3, iniciativa INI-1) — `docs/historias/INI-1.md`
- **Target Modules**: `:app` (build y pruebas de política), `:core:ui` (recursos existentes, sin cambios de código)
- **Rama**: `HU-6-espanol-e-ingles` (sale de `sprint/03`, PR hacia `sprint/03`)
- **Last Updated**: `2026-12-08`

---

## 1. Problem Statement & Goals

La app ya guarda sus textos en recursos: `:core:ui` tiene `values/` (inglés, por defecto) y `values-es/` (español) con los mensajes de error, y `:app` solo tiene `app_name` (`MisDocsSeguros`, marca, `translatable="false"`). Lo que falta para cumplir HU-6 es **garantizarlo** y cerrar dos huecos:

1. **Textos de las librerías en un tercer idioma.** Compose, Material 3 y AndroidX traen sus propias traducciones a decenas de idiomas (por ejemplo las descripciones de accesibilidad de los componentes, «Navigate up», «Close sheet»). Con el móvil en francés, la app se vería en inglés pero esos textos saldrían en francés: mezcla de idiomas. Se limita el APK a `en` y `es`.
2. **Nada impide hoy que una historia nueva añada un texto escrito a mano en Kotlin o se olvide de su traducción.** Se añaden dos pruebas de política (como `ThemeTokensPolicyTest` de HU-5) que fallan en `testDebugUnitTest`, y por tanto en la compilación local y en la CI.

### Acceptance Criteria (copiados de HU-6)
- [ ] Dado el móvil en español, cuando abro la app, entonces todos los textos aparecen en español.
- [ ] Dado el móvil en inglés, cuando abro la app, entonces todos los textos aparecen en inglés.
- [ ] Dado el móvil en otro idioma, cuando abro la app, entonces se muestra en inglés, el idioma por defecto (decisión de Toms, 2026-12-05).
- [ ] Dado el código, cuando se revisan las pantallas, entonces no hay textos escritos a mano: todos están en recursos.

**Aclaración del criterio 3 (confirmada por Toms con la spec, 2026-12-08):** Android (7+) recorre la lista de idiomas del móvil por orden de preferencia. Si el móvil tiene solo francés, la app sale en inglés. Si tiene «francés, español», la app sale en **español**, porque es el primer idioma de la lista que la app soporta. Se acepta este comportamiento (respeta lo que el usuario configuró) y se prueba el criterio 3 con un único idioma no soportado. Cualquier variante regional de español (`es-ES`, `es-AR`, `es-MX`, `es-419`…) usa `values-es`.

### Verificación
- `TranslationsPolicyTest` (`:app`, JVM): en cada módulo con `src/main/res/values/`, todo `<string>`, `<plurals>` y `<string-array>` traducible de sus XML tiene su entrada en `values-es/` y viceversa (sin claves huérfanas). Las cadenas `translatable="false"` no pueden aparecer en `values-es`. Hoy pasa con `:core:ui` y `:app`.
- `HardcodedTextPolicyTest` (`:app`, JVM): ningún `.kt` de `src/main` contiene un literal de texto pasado a la UI: `Text("…")`, `BasicText("…")`, `text = "…"`, `contentDescription = "…"`, `onClickLabel = "…"`, `stateDescription = "…"`, `label = "…"`, `placeholder = "…"`, `title = "…"`. Se excluyen las funciones de `@Preview` (no van en el APK de usuario como pantalla), las cadenas vacías y el `label` de las APIs de animación de Compose (`animate…AsState`, `updateTransition`, `Crossfade`, `AnimatedContent`), que es solo un nombre de depuración (ajuste tras la revisión del PR #14). Límite conocido: no detecta un literal en una línea distinta de su `Text(`.
- Configuración de build: `androidResources.localeFilters` = `en`, `es` en `:app` (ver sección 2).
- Manual (Toms, emulador o móvil), registrado en `docs/pruebas/HU-6.md`: abrir la app con el móvil en español, en inglés y en un tercer idioma (por ejemplo francés), y comprobar el idioma de los textos visibles. Hoy la única pantalla muestra la marca, así que la prueba manual completa (con textos traducibles) se repite al terminar HU-2 dentro del QA del sprint.
- `./gradlew testDebugUnitTest lintDebug assembleDebug` en verde en local antes del PR. `MissingTranslation` ya es error en el lint de Android por defecto; no se cambia su configuración.

### Explicit Non-Goals (YAGNI)
- **Selector de idioma dentro de la app** y **idioma por app de Android 13+** (`generateLocaleConfig`, `LocaleManager`): la historia pide el idioma del móvil. Se puede pedir como historia nueva.
- **Más idiomas** (portugués, catalán…): fuera de INI-1.
- **Formato de fechas, números o tamaños de archivo por idioma**: aún no hay ninguno en pantalla; llegan con las historias que los muestren (usando las APIs de formato de la plataforma con el `Locale` actual).
- **Traducir la marca** `MisDocsSeguros`: es nombre propio y sigue `translatable="false"`.
- **Textos de HU-2** («Aún no tienes documentos», etc.): los añade HU-2, ya en inglés y español, y las pruebas de esta historia los vigilan.
- **Textos de los registros (Logcat) y mensajes de excepciones internas**: no son textos de pantalla.

---

## 2. YELLOW-Zone Approvals Required

- [ ] Dependencies in `gradle/libs.versions.toml`: `None`
- [x] **Gradle del módulo `:app`** (aprobado con la spec) (`app/build.gradle.kts`): añadir
  ```kotlin
  android {
      androidResources {
          localeFilters += setOf("en", "es")
      }
  }
  ```
  `localeFilters` sustituye a la antigua `resourceConfigurations` en las versiones recientes del Android Gradle Plugin. Si AGP 9.5.3 no la reconoce, se usa la alternativa equivalente que indique la compilación de Toms, sin otros cambios. Sin cambios en `build-logic/` ni en archivos raíz.
- [ ] Room database schema changes / migrations: `None`
- [ ] `AndroidManifest.xml`: `None`

---

## 3. `:domain` Contracts

Sin cambios.

## 4. `:data` Storage

Sin cambios.

## 5. `:presentation` / Recursos

### 5.1 Convención de recursos (ya fijada en `docs/architecture.md`; se añade un apartado corto al README)
- `values/strings.xml` = **inglés** (idioma por defecto para cualquier idioma no soportado).
- `values-es/strings.xml` = **español**, en el registro ya usado («móvil», tuteo).
- Cada módulo guarda sus propios textos (`:core:ui` los comunes y de errores; cada `:feature:*:presentation`, los suyos). Toda cadena nueva se añade a la vez en los dos archivos.
- En Kotlin, los textos solo llegan a la UI por `stringResource(R.string.…)`, `pluralStringResource` o `UiText` (ya existente en `:core:ui`).

### 5.2 Pruebas de política (`app/src/test/kotlin/.../i18n/`)
- `TranslationsPolicyTest` y `HardcodedTextPolicyTest`, descritas en la sección 1. Recorren el proyecto desde la raíz igual que `ThemeTokensPolicyTest` (directorio de trabajo `:app`, se saltan `build`, `.git`, `.gradle` y `build-logic`). Parseo de XML con `javax.xml` del JDK, sin dependencias nuevas.

### 5.3 Pantallas
`StartScreen` (provisional) solo muestra `app_name`. Sin cambios; HU-2 la sustituye.

### Screen States & Accessibility
- Las descripciones de accesibilidad (`contentDescription`) también son textos de pantalla y caen bajo `HardcodedTextPolicyTest`.
