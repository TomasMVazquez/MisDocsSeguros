# Feature Spec: HU-39 · Política de privacidad, términos de uso y seguridad de los datos

- **Status**: `APPROVED` (Toms, 2026-12-15) · **YELLOW**: CI (`pages.yml`) y ajuste de GitHub Pages
- **Branch**: `HU-39-politica-privacidad` (sale de `sprint/16`, PR hacia `sprint/16`)
- **Feature Footprint**: `UI_ONLY` + sitio estático · **Data Archetype**: `LOCAL_ONLY`
- **Target Modules**: `:feature:library:presentation` (Ajustes), `:core:ui` (textos), `site/`, `.github/workflows/`
- **Diseño**: `docs/design/mockups/HU-39.html` (pendiente de aprobación)
- **Last Updated**: `2026-12-15`

## 1. Problema y objetivos
Google exige una política de privacidad pública y la sección «Seguridad de los datos». Decisión de Toms (2026-12-15): alojarla gratis en GitHub Pages en el mismo repositorio, basarla en la de su otra aplicación (My Pet Agenda) y añadir una página de **términos de uso** con el mismo modelo. Contacto: `mi.contacto.cliente@gmail.com`. Titular: como en su otra app, la política no nombra a una persona; el pie dice «CountDownLooper» (a confirmar).

### Criterios de aceptación
- [ ] AC0: Dos páginas en `site/`: `privacy.html` y `terms.html`, cada una en español e inglés (selector de idioma por enlace), con la misma estructura de secciones que las de My Pet Agenda: la política con introducción, recogida de información, menores, uso y tratamiento (RGPD), divulgación, conservación, transferencia, derechos RGPD y cómo ejercerlos, enlaces a otros recursos, seguridad, brecha, cambios, aceptación y contacto; los términos con aceptación, descargo, elegibilidad y edad, uso permitido, licencia limitada, uso bajo propio riesgo, garantía, limitación de responsabilidad, comentarios, cambios en la app, indemnización y contacto. Se adaptan a esta app (ver AC0b); `index.html` enlaza a las dos.
- [ ] AC0b: Los textos dicen la verdad de MisDocsSeguros: no recoge ni envía datos, no tiene red, ni anuncios ni analítica; los documentos viven cifrados en el móvil; **sin copia de seguridad ni nube**, así que desinstalar la app o perder el móvil borra los documentos; la marca de agua dificulta reutilizar una copia pero no garantiza que no se use mal; el usuario es responsable de lo que comparte y de conservar los originales; la app no sustituye a los documentos originales ni tiene valor legal. Sin referencias a mascotas, a registro de usuario ni a plazos de 60 meses (aquí no se conserva nada fuera del móvil). Ley aplicable: la española y tribunales del domicilio del consumidor (propuesta, Toms puede cambiarla).
- [ ] AC1: La política (`privacy.html`) contiene: qué datos hay (documentos que el usuario guarda, categorías), dónde (solo en el móvil, cifrados con AES-GCM y base SQLCipher), qué permisos usa (cámara, solo para escanear y fotografiar), que no hay red ni anuncios ni analítica, que al compartir el usuario envía una copia y se queda fuera de la app, cómo se borra todo (desinstalar) y un contacto.
- [ ] AC2: Un workflow `pages.yml` publica **solo** `site/` en GitHub Pages (no `docs/`, que tiene material interno), al fusionar en `main`.
- [ ] AC3: En Ajustes hay dos filas, «Política de privacidad» y «Términos de uso», que abren su dirección en el navegador del sistema.
- [ ] AC4: **Al volver del navegador no se pide el desbloqueo** (mismo trato que los selectores y compartir) y se vuelve a Ajustes tal como estaba; al abrir no se bloquea la pantalla (es un lanzamiento instantáneo). Si no hay navegador, aviso «No se pudo abrir la política de privacidad».
- [ ] AC5: `docs/store/seguridad-datos.md` lleva las respuestas exactas para «Seguridad de los datos» de la Play Console (no se recogen ni comparten datos; cifrado en reposo; el usuario puede borrar todo desinstalando).
- [ ] AC6: La app sigue sin permiso de red (`ManifestPolicyTest`): abrir un enlace con `ACTION_VIEW` no lo necesita.
- [ ] AC7: Accesibilidad: cada fila anuncia «Política de privacidad, se abre en el navegador»; zona táctil de 48 dp.

## 2. Aprobaciones YELLOW y preguntas para Toms
- **YELLOW**: un workflow nuevo de GitHub Actions y activar GitHub Pages (Settings > Pages > Source: GitHub Actions). El enlace público quedará como `https://tomasmvazquez.github.io/MisDocsSeguros/` (nombre de tu usuario visible; lo ve cualquiera). ¿Lo aceptas?
- **Contacto**: - **Nombre del titular**: la política debe nombrar a quien publica la app. ¿Tu nombre real o un nombre de desarrollador?
- **Control de patrón nuevo**: otras pantallas con enlaces externos: ninguna hoy.

## 3. Diseño técnico
`SettingsUiAction.OnPrivacyPolicyClick`, efecto `OpenPrivacyPolicy` y `externalLaunches.beforeLaunch()` en `SettingsScreen`, con el `Intent.ACTION_VIEW` dentro de `rememberSettingsState`. La dirección va en `core:ui` como constante de recursos no traducible. Textos en `:core:ui` con `CoreUiR`.

## 4. Pruebas
Cloud (JVM): `SettingsViewModelTest`, `ManifestPolicyTest`, Konsist. Local (Toms): abrir la política desde Ajustes, volver sin pedir huella; ver la página publicada en el móvil.
