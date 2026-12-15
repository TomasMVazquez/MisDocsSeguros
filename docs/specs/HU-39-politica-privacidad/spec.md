# Feature Spec: HU-39 · Política de privacidad y seguridad de los datos

- **Status**: `DRAFT` (pendiente de aprobación de Toms) · **YELLOW**: CI (`pages.yml`) y ajuste de GitHub Pages
- **Branch**: `HU-39-politica-privacidad` (sale de `sprint/16`, PR hacia `sprint/16`)
- **Feature Footprint**: `UI_ONLY` + sitio estático · **Data Archetype**: `LOCAL_ONLY`
- **Target Modules**: `:feature:library:presentation` (Ajustes), `:core:ui` (textos), `site/`, `.github/workflows/`
- **Diseño**: `docs/design/mockups/HU-39.html` (pendiente de aprobación)
- **Last Updated**: `2026-12-15`

## 1. Problema y objetivos
Google exige una política de privacidad pública y la sección «Seguridad de los datos». Decisión de Toms (2026-12-15): alojarla gratis en GitHub Pages en el mismo repositorio.

### Criterios de aceptación
- [ ] AC1: `site/` contiene `index.html` (español e inglés en una página con selector de idioma por enlace) con: qué datos hay (documentos que el usuario guarda, categorías), dónde (solo en el móvil, cifrados con AES-GCM y base SQLCipher), qué permisos usa (cámara, solo para escanear y fotografiar), que no hay red ni anuncios ni analítica, que al compartir el usuario envía una copia y se queda fuera de la app, cómo se borra todo (desinstalar) y un contacto.
- [ ] AC2: Un workflow `pages.yml` publica **solo** `site/` en GitHub Pages (no `docs/`, que tiene material interno), al fusionar en `main`.
- [ ] AC3: En Ajustes hay una fila «Política de privacidad» que abre la dirección en el navegador del sistema.
- [ ] AC4: **Al volver del navegador no se pide el desbloqueo** (mismo trato que los selectores y compartir) y se vuelve a Ajustes tal como estaba; al abrir no se bloquea la pantalla (es un lanzamiento instantáneo). Si no hay navegador, aviso «No se pudo abrir la política de privacidad».
- [ ] AC5: `docs/store/seguridad-datos.md` lleva las respuestas exactas para «Seguridad de los datos» de la Play Console (no se recogen ni comparten datos; cifrado en reposo; el usuario puede borrar todo desinstalando).
- [ ] AC6: La app sigue sin permiso de red (`ManifestPolicyTest`): abrir un enlace con `ACTION_VIEW` no lo necesita.
- [ ] AC7: Accesibilidad: la fila anuncia «Política de privacidad, se abre en el navegador»; zona táctil de 48 dp.

## 2. Aprobaciones YELLOW y preguntas para Toms
- **YELLOW**: un workflow nuevo de GitHub Actions y activar GitHub Pages (Settings > Pages > Source: GitHub Actions). El enlace público quedará como `https://tomasmvazquez.github.io/MisDocsSeguros/` (nombre de tu usuario visible; lo ve cualquiera). ¿Lo aceptas?
- **Contacto**: ¿qué correo pongo en la política y en la ficha? (será público).
- **Nombre del titular**: la política debe nombrar a quien publica la app. ¿Tu nombre real o un nombre de desarrollador?
- **Control de patrón nuevo**: otras pantallas con enlaces externos: ninguna hoy.

## 3. Diseño técnico
`SettingsUiAction.OnPrivacyPolicyClick`, efecto `OpenPrivacyPolicy` y `externalLaunches.beforeLaunch()` en `SettingsScreen`, con el `Intent.ACTION_VIEW` dentro de `rememberSettingsState`. La dirección va en `core:ui` como constante de recursos no traducible. Textos en `:core:ui` con `CoreUiR`.

## 4. Pruebas
Cloud (JVM): `SettingsViewModelTest`, `ManifestPolicyTest`, Konsist. Local (Toms): abrir la política desde Ajustes, volver sin pedir huella; ver la página publicada en el móvil.
