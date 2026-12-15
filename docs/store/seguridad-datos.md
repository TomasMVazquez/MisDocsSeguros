# Play Console · Seguridad de los datos (HU-39)

Respuestas para el formulario «Seguridad de los datos». Verdaderas a fecha de 2026-12-15; revisar si cambia el manifiesto (`ManifestPolicyTest`) o si se añade red, anuncios o copia en la nube.

| Pregunta | Respuesta | Por qué es cierta |
| :-- | :-- | :-- |
| ¿Tu app recoge o comparte alguno de los tipos de datos de usuario obligatorios? | **No** | Sin permiso `INTERNET`, sin anuncios, sin analítica, sin SDK de terceros. Los documentos nunca salen del móvil salvo cuando el usuario pulsa Compartir. |
| ¿Se cifran los datos en tránsito? | No aplica | No hay tránsito: la app no tiene red. |
| ¿Puede el usuario pedir que se borren sus datos? | No aplica (no se recogen) | El usuario borra todo desde la app o desinstalándola; no hay datos en servidores. |
| Prácticas de seguridad | No es obligatorio declararlas si no se recogen datos. Hecho cierto: datos cifrados en reposo (AES-GCM para archivos, SQLCipher para la base) | Cifrado de archivos y base (HU-26, HU-27). |
| URL de la política de privacidad | `https://tomasmvazquez.github.io/MisDocsSeguros/privacy.html` | Publicada desde `site/` por `pages.yml`. |

## Permisos declarados

- `CAMERA` (opcional: `uses-feature camera.any required=false`): solo para fotografiar y escanear; la imagen se guarda en la app.

## Compartir

Compartir abre el selector del sistema con una copia del documento; no es una recogida ni un envío por parte de la app. La declaración de Play lo considera una acción del usuario.
