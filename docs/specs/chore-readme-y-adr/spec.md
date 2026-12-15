# Chore Spec: README y ADR al día con el MVP

- **Status**: `DRAFT` (pendiente de aprobación de Toms)
- **Branch**: `chore-readme-y-adr` (sale de `sprint/16`, PR hacia `sprint/16`)
- **Footprint**: `DOCS` · **Last Updated**: `2026-12-15`

## 1. Problema
Toms preguntó (2026-12-15) si el README está al día. Revisado contra `develop` (último cambio 2026-12-13): **no**.

### Criterios de aceptación
- [ ] AC1: La nota de estado ya no dice «sprint 4 en curso»; resume el MVP hecho (hasta el sprint 15: biblioteca, bloqueo y cifrado, importar, foto con recorte, escaneo de varias páginas a PDF, compartir con marca de agua, icono y publicación en preparación) y el framework **v1.3.7**.
- [ ] AC2: «Características del MVP» describe lo real: marca de agua con texto, fecha, tamaño, giro, color y opacidad, capa de seguridad opcional, uno o varios documentos; escaneo propio con 4 esquinas y varias páginas; compartir tal cual.
- [ ] AC3: «Stack» quita **ML Kit** (se descartó en el sprint 13: escáner propio con `PdfDocument` y `PdfRenderer`) y «Google Play services (para el escáner)» de Requisitos; añade SQLCipher, AES-GCM y Coil si se usa.
- [ ] AC4: «Estructura» lista los módulos reales (`core/domain`, `core/data`, `core/ui`, `core/security`, `feature/library/{domain,data,presentation}`) y borra los «planificados» que no existen (`feature/lock`, `feature/scanner`, `feature/share`).
- [ ] AC5: Comandos: añadir `./gradlew bundleRelease` (tras HU-38) y cómo crear la clave de subida; enlazar la política de privacidad (tras HU-39).
- [ ] AC6: Una prueba de documentación comprueba que cada módulo `include`d en `settings.gradle.kts` aparece en el README (Konsist o prueba de texto).
- [ ] AC7: Un ADR nuevo **ADR-0009: escáner propio** sustituye a ADR-0005 (que queda «Sustituido por ADR-0009»), y ADR-0006 recoge que la marca de agua se hace sobre `PdfRenderer` con la capa y el giro actuales.
- [ ] AC8: `docs/architecture.md` y `PROJECT_STATE.md` no contradicen el README.

## 2. Pruebas
JVM: prueba de documentación (AC6). Revisión de Toms del texto.
