# Revisión · chore-textos-core-ui

Revisor en contexto limpio. Diff: `git diff origin/sprint/11` (2 commits: `af6af74` RED, `6482675` GREEN; 63 archivos). Sin compilación posible en la nube: auditoría a mano y con scripts.

## Veredicto
Sin BLOQUEANTES. Recomiendo pasar a QA (queda la compilación y lint locales de Toms, obligatoria antes de fusionar).

## Comprobaciones

1. Referencias: ningún `R.string.` en `.kt` de `:app` ni `:feature` (solo quedan literales de política en `app/src/test/.../a11y/AccessibilityPolicyTest.kt:72` y `i18n/HardcodedTextPolicyTest.kt:38`, y `core/ui` en su propio paquete). Los 48 archivos `.kt` tocados con texto tienen `import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR` y lo usan; todas las claves `CoreUiR.string.*` existen en `values/`. Único `@string/` del repo: `app/src/main/AndroidManifest.xml:11` (`app_name`), que se resuelve desde `:core:ui` (se fusiona en `:app`).
2. Imports: ningún archivo usa `R.drawable` sin su `import ...feature.library.presentation.R` (17 archivos lo conservan y lo usan); ninguno conserva el `R` antiguo sin usarlo (script: importa R <=> usa `R.x`). `MainActivity`, `LockContent` y `EncryptionMigrationGate` ya no usan el `R` de `:app` (el implícito del paquete en `MainActivity`), correcto. Alias al final del bloque de imports en todos. Hay 9 archivos con imports no ordenados alfabéticamente, pero ya venían así en `origin/sprint/11` (no es regresión).
3. Recursos: claves y valores de `values/` (128 = 127 + `app_name`) y `values-es/` (127) son idénticos a la unión de los tres módulos de origen (script con `git show`, 255 entradas, sin duplicados; única diferencia: espacio en blanco tras `app_name`). XML bien formados; apóstrofos escapados.
4. Carpetas: no queda ningún `strings.xml` en `:app` ni en `:feature:library:presentation`; `:app` conserva `values/` y `values-night/` (colors, themes) y `xml/`; la feature conserva `drawable/`. No hay `values*` vacíos.
5. Lint: es y en tienen el mismo conjunto de claves, `app_name` es el único `translatable="false"` y vive solo en `values/` (como antes): sin `MissingTranslation`. No hay claves duplicadas entre archivos ni módulos.
6. Dependencias: `:feature:library:presentation` depende de `:core:ui` por el convention plugin (`AndroidFeaturePresentationConventionPlugin.kt:18`); `:app` por `app/build.gradle.kts:24`. `nonTransitiveRClass=true` ya obliga al alias, y está aplicado.
7. `:app` sigue necesitando su `R` solo para el manifiesto (generado, sin import).

## Hallazgos

- **MEJORA** `app/src/test/kotlin/com/applications/toms/misdocsseguros/i18n/TranslationsPolicyTest.kt:43-57`: la prueba nueva lleva nombre `given…, when…, then…` pero no tiene los bloques `// Given`, `// When`, `// Then` que exige el framework.
- **MEJORA** `app/src/test/kotlin/com/applications/toms/misdocsseguros/i18n/HardcodedTextPolicyTest.kt:26`: el mensaje sigue diciendo «Move these texts to strings.xml (values + values-es)»; mejor «a `:core:ui` (`strings_<área>.xml`, values + values-es)». El AC3 menciona esta prueba, aunque su lógica no necesita cambios.
- **MEJORA** `app/src/test/.../i18n/TranslationsPolicyTest.kt:47`: el filtro `onEnter` duplica el de `HardcodedTextPolicyTest` y de la prueba anterior; `File("..").canonicalFile` también se repite. Se puede extraer a un helper privado (opcional).
- **MEJORA** (menor, deuda previa) `core/ui/.../values/strings_library.xml`: `document_details_cancel` y `action_cancel` (y `document_details_name_clear`/`category_name_clear`) tienen el mismo texto; ya señalado en la revisión de HU-15 (M5). Fuera de alcance de este chore.
- Comentarios nuevos: el único nuevo es el KDoc de `TranslationsPolicyTest` («All texts live in `:core:ui`»), explica el porqué; correcto.
- README y `PROJECT_STATE.md` actualizados de forma coherente.

## Pendiente de Toms (local)
`./gradlew testDebugUnitTest koverVerify lintDebug assembleDebug` y recorrer la app en es y en. Nota: la prueba nueva se comprobó solo por lectura (RED en `af6af74` se declaró por el desarrollador, no ejecutable aquí).
