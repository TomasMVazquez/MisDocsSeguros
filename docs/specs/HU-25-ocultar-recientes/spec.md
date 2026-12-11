# Feature Spec: HU-25 · Ocultar la app en recientes y excluir la copia de seguridad

- **Status**: `PENDIENTE DE APROBACIÓN` (borrador del 2026-12-11)
- **Slug**: `HU-25-ocultar-recientes`
- **Historia**: HU-25 (épica EP-5, iniciativa INI-2) — `docs/historias/INI-2.md`
- **Feature Footprint**: `UI_ONLY` (solo `:app`: ventana y manifiesto). **Data Archetype**: `N/A`
- **Target Modules**: `:app` (`MainActivity`, manifiesto, reglas de extracción de datos). Sin módulo nuevo.
- **Rama**: `HU-25-ocultar-recientes` (sale de `sprint/09`, que ya incluye HU-24 por PR #47)
- **ADR**: ADR-0007 (FLAG_SECURE y sin copia de seguridad del sistema, aceptado el 2026-12-05)
- **Skills**: `spec-driven-development`, `android-security`, `android-testing`
- **Last Updated**: `2026-12-11`

---

## 1. Problema y objetivos

La vista de apps recientes muestra una miniatura de la app con el último documento abierto. La copia de seguridad del sistema puede llevar los datos a otro sitio. HU-25 evita las dos cosas.

## 2. Criterios de aceptación (de HU-25)

- [ ] AC1: Con la app abierta, la vista de apps recientes muestra su contenido en blanco (FLAG_SECURE).
- [ ] AC2: Con la app abierta, no se puede hacer una captura de pantalla (efecto de FLAG_SECURE, aceptado en ADR-0007).
- [ ] AC3: La copia de seguridad del sistema no incluye los datos de la app (`allowBackup="false"` y reglas de extracción).

## 3. Decisiones de la spec

- **FLAG_SECURE**: se aplica en `MainActivity.onCreate` con `window.setFlags(WindowManager.LayoutParams.FLAG_SECURE, ...)`, antes de `setContent`. Va en la ventana principal, no en cada pantalla, porque las pantallas comparten la ventana.
- **Alcance de la protección**: también cubre la pantalla de desbloqueo de HU-24 (es la misma ventana).
- **Manifiesto**: `android:allowBackup="false"` y `android:dataExtractionRules="@xml/data_extraction_rules"` en `<application>`. Las reglas excluyen `cloud-backup` y `device-transfer` para todo el contenido (`<exclude domain="root" path="." />`), coherente con ADR-0007: los datos no se copian a Google Drive ni a un móvil nuevo.
- **Clave del Keystore**: tampoco se transfiere (coherente con ADR-0007 y ADR-0003).
- **Reglas**: se usan las dos reglas (`cloud-backup` y `device-transfer`) porque `dataExtractionRules` las necesita en Android 12 o superior; `allowBackup="false"` cubre Android 11 o inferior.

## 4. Otras pantallas con el mismo control

- FLAG_SECURE es de la ventana. Ninguna pantalla nueva la reimplementa. Visor de imagen y PDF (HU-18, HU-19) quedan igual de protegidas, y el temporal de descifrado de HU-26 también.

## 5. Arquitectura y cambios

- `app/src/main/AndroidManifest.xml`: `allowBackup` y `dataExtractionRules`. **Zona YELLOW**: cambio de manifiesto, pedir ok antes del push.
- `app/src/main/res/xml/data_extraction_rules.xml`: nuevo recurso.
- `MainActivity.kt`: una línea de `window.setFlags`.
- Sin dependencias ni Room.

## 6. Pruebas

- Automáticas en la nube: `ManifestPolicyTest` (ya existe en `:app`) se amplía para exigir `allowBackup="false"` y `dataExtractionRules`. Se ejecuta en JVM sin Android (texto del manifiesto).
- Manual (sprint 9, conjunto): abrir la app y ver la vista de recientes (contenido en blanco); intentar una captura (bloqueada); la copia de seguridad del sistema no incluye datos (comprobar en ajustes de copia del móvil de Toms).

## 7. Fuera de alcance

- Cifrado de la base de datos y de los archivos (HU-26, HU-27).
- Bienvenida (HU-28).
