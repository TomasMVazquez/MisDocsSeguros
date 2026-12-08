# Feature Spec: HU-4 · Medir la estabilidad sin enviar datos a terceros

- **Status**: `IMPLEMENTED` (aprobada por Toms el 2026-12-08; PR #20, revisión sin bloqueantes; TC-2 pendiente hasta INI-6 por decisión de Toms)
- **Slug**: `HU-4-estabilidad`
- **Historia**: HU-4 (épica EP-2, iniciativa INI-1) — `docs/historias/INI-1.md`
- **Target Modules**: `:app` (prueba de política), `README.md`
- **Rama**: `HU-4-medir-estabilidad` (sale de `sprint/04`, PR hacia `sprint/04`)
- **Skills**: `android-testing`, `dependency-management` (solo lectura)
- **Last Updated**: `2026-12-08`

---

## 1. Problema y objetivos

OBJ-1 pide al menos un 99,5 % de sesiones sin crashes, y la app no puede enviar datos a terceros (ADR-0002: sin red). La medición se hace con Android vitals de Google Play, que no necesita ningún SDK en la app. HU-4 deja documentado dónde mirarla y añade una regla automática que impide meter SDK de analítica, de crash reporting o de publicidad.

### Criterios de aceptación (de HU-4)
- [ ] Al revisar las dependencias, no hay SDK de analítica, de crash reporting ni de publicidad.
- [ ] Con la app subida a la pista de prueba interna, Android vitals de la Play Console muestra la tasa de crashes. **Queda PENDIENTE hasta la primera subida (INI-6)**, como se acordó en la planning.
- [ ] El README explica dónde consultar la tasa y que el objetivo es ≥ 99,5 % de sesiones sin crashes.

### Fuera de alcance
- Registrar crashes dentro de la app (por ejemplo, un registro local): no lo pide la historia, y Android vitals ya lo cubre.
- Subir la app a Google Play: es INI-6.

## 2. Cambios propuestos

| # | Cambio | Criterio |
| --- | --- | --- |
| 1 | Nueva prueba JVM `ThirdPartySdkPolicyTest` en `:app`, del mismo estilo que `ManifestPolicyTest`. Lee `gradle/libs.versions.toml` y todos los `*.gradle.kts` (sin `build/`) y falla si encuentra un SDK prohibido: Firebase (`com.google.firebase`, Crashlytics, Analytics), el plugin `com.google.gms.google-services`, `play-services-ads`, `play-services-analytics` o `play-services-measurement`, Sentry, Bugsnag, Instabug, App Center, Datadog, New Relic, Embrace, AppsFlyer, Adjust, Branch, Mixpanel, Amplitude, Segment, Facebook SDK, AdMob/Unity Ads/AppLovin/ironSource. | 1 |
| 2 | Sección «Estabilidad» del README: objetivo ≥ 99,5 % de sesiones sin crashes (OBJ-1), es decir, como mucho un 0,5 % con crash. Dónde se mira: Play Console → *Supervisar y mejorar* → *Android vitals* → *Resumen* (y *Fallos y ANR* para el detalle). Qué mide Google (tasa de crashes percibida por el usuario: % de usuarios activos diarios con al menos un crash; Google penaliza desde el 1,09 %). De dónde salen los datos: usuarios que aceptan compartir datos de uso y diagnóstico y que instalaron la app desde Google Play; no hace falta ningún SDK. Por qué no hay SDK de terceros (ADR-0002) y que lo vigila la prueba del cambio 1. | 3 |
| 3 | El bloque «Estado» del README, que se quedó en el sprint 2, se actualiza al sprint 4. | — |

Sin cambios en Gradle, el manifiesto ni las dependencias: **ninguna aprobación YELLOW**.

Nota sobre la métrica: Android vitals mide usuarios con crashes, no sesiones. El README lo explica y usa la tasa de Android vitals como aproximación de OBJ-1.

## 3. TDD

- **RED**: primero se escriben los casos del detector en `ThirdPartySdkPolicyTest`, con nombres `given …, when …, then …`, contra un detector vacío (`TODO("TDD RED")`). Por ejemplo, `firebase-crashlytics` y `io.sentry` salen marcados, y `androidx.core` o `koin` no. Se ejecutan en la nube con kotlinc + JUnit y se suben en un commit anterior al detector.
- **GREEN**: el detector mínimo, más la prueba que lee los archivos reales del proyecto.
- **REFACTOR**: dejar la lista de SDK prohibidos legible, agrupada por tipo.

## 4. QA (a) prevista (`docs/pruebas/HU-4.md`)

| Caso | Criterio | Cómo |
| --- | --- | --- |
| TC-1 | 1 | `ThirdPartySdkPolicyTest` en verde, más la revisión de `libs.versions.toml` |
| TC-2 | 2 | PENDIENTE hasta INI-6: con la app en la pista de prueba interna, abrir Android vitals y ver la tasa de crashes |
| TC-3 | 3 | Leer la sección «Estabilidad» del README |

Con TC-2 pendiente, HU-4 se fusiona en `sprint/04` con 2 de 3 casos, y TC-2 queda anotado para INI-6. **A decidir por Toms al aprobar:** si HU-4 cuenta como «Hecha» en el sprint 4 con ese caso pendiente (lo que propongo), o si se queda abierta hasta INI-6.
