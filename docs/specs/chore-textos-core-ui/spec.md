# Feature Spec: chore · Todos los textos en `core:ui`

- **Status**: `APPROVED` (Toms, 2026-12-13: todos los textos, un archivo por área)
- **User Story & Branch**: `N/A` → `chore-textos-core-ui` (sale de `sprint/11`, PR hacia `sprint/11`). En paralelo con HU-23.
- **Slug**: `chore-textos-core-ui`
- **Feature Footprint**: `UI_ONLY` (reorganización, sin comportamiento nuevo)
- **Target Modules**: `:core:ui`, `:feature:library:presentation`, `:app`
- **Last Updated**: `2026-12-13`

## 1. Problema y objetivos
Hoy los textos están repartidos: 113 en la biblioteca, 9 en `:app` (bloqueo y migración) y 6 en `:core:ui`. Toms quiere todos en un solo sitio: `:core:ui`.

### Criterios de aceptación
- [ ] AC1: los 133 textos (es y en) viven en `core/ui/src/main/res/values*/`; no queda ningún `strings.xml` en `:app` ni en `:feature:library:presentation`.
- [ ] AC2: ningún cambio visible: mismos textos, mismas claves, misma traducción.
- [ ] AC3: `TranslationsPolicyTest` y `HardcodedTextPolicyTest` siguen verificando todos los módulos y fallan si vuelve a aparecer un texto fuera de `core:ui` (regla nueva: «los textos solo en `:core:ui`»).
- [ ] AC4: `./gradlew testDebugUnitTest koverVerify lintDebug assembleDebug` en verde.

### Fuera de alcance
- Renombrar claves, cambiar textos o añadir idiomas.
- Mover `app_name`: ya está en `core:ui`.

## 2. YELLOW
- Gradle: ninguno previsto. Hay que comprobar que `:app` y `:feature:library:presentation` ya dependen de `:core:ui` (sí). Sin manifiesto ni Room.

## 3. Diseño técnico
- Los `<string>` pasan tal cual a `core/ui/.../values/` y `values-es/`. Propuesta: un archivo por área (`strings_library.xml`, `strings_security.xml`, `strings_errors.xml`, `strings.xml` el actual) para no tener un archivo de 133 líneas. Es decisión tuya (abajo).
- Referencias `R.string.x` en 56 archivos de código: pasan al `R` de `com.applications.toms.misdocsseguros.core.ui`. Cambio mecánico por búsqueda y reemplazo; el compilador local lo valida.
- Con R no transitivo hay que importar el `R` de `core:ui` en cada archivo; hasta que Toms compile, la nube solo puede revisar los imports a mano (no hay SDK de Android). Riesgo: nombres duplicados entre módulos (se comprueba con un script sobre las claves antes de mover).
- Las pruebas de política recorren `core/ui` como único módulo con textos.

## 4. Pruebas
- Cloud: script que compara el conjunto de claves antes y después (idéntico), `TranslationsPolicyTest` y `HardcodedTextPolicyTest` adaptadas (RED primero: fallan con textos fuera de `core:ui`, luego verde).
- Local (Toms, obligatorio antes de fusionar): compilación completa y recorrer la app en es y en: cualquier texto roto sale como error de compilación o de lint (`MissingTranslation`).
