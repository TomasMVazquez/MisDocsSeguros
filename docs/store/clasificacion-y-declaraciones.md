# Clasificación y declaraciones de la Play Console

Respuestas para «Contenido de la app» y la ficha. Cada una refleja lo que la app hace hoy.

## Ficha
| Campo | Valor |
| --- | --- |
| Nombre de la app | ver `ficha-es.md` / `ficha-en.md` |
| Idioma predeterminado | Español (España) – es-ES; traducción: English (United States) – en-US |
| Tipo | Aplicación (no juego) |
| Gratis o de pago | Gratis |
| Categoría | **Herramientas** (decidido por Toms, 2026-12-15) |
| Etiquetas | Escáner de documentos; Gestión de archivos / Documentos (las que ofrezca la consola) |
| Correo de contacto (público) | mi.contacto.cliente@gmail.com |
| Sitio web | https://tomasmvazquez.github.io/MisDocsSeguros/ |
| Teléfono | No |
| Política de privacidad | https://tomasmvazquez.github.io/MisDocsSeguros/privacy.html |
| Países | Todos |

## Contenido de la app
| Declaración | Respuesta |
| --- | --- |
| Anuncios | **No** contiene anuncios |
| Acceso a la app | Sin restricciones: no hay cuenta ni inicio de sesión. El desbloqueo con el bloqueo de pantalla del móvil es opcional (Ajustes); un revisor sin bloqueo de pantalla entra igualmente (con un aviso). No hace falta dar credenciales |
| Público objetivo | **18 años o más** (solo adultos). No está dirigida a niños |
| Aplicación de noticias | No |
| Apps de seguimiento de contactos / salud / gobierno / finanzas | No |
| ID de publicidad | No lo usa (no hay SDK de publicidad ni analítica) |
| Seguridad de los datos | Ver `seguridad-datos.md` (HU-39): no recoge ni comparte datos; cifrado en reposo |
| Permisos sensibles | Cámara (solo para escanear y fotografiar documentos; la app funciona sin ella, se puede importar de galería o archivos) |

## Cuestionario de clasificación de contenido (IARC)
Categoría del cuestionario: **Utilidad, productividad, comunicación u otra**. Todas las preguntas, **No**:
- Violencia, sangre, miedo: No
- Contenido sexual o desnudez: No
- Lenguaje soez: No
- Sustancias controladas (drogas, alcohol, tabaco): No
- Juegos de azar o apuestas simuladas: No
- Contenido generado por usuarios visible para otros: **No** (todo queda en el móvil; no hay interacción entre usuarios)
- Comparte la ubicación con otros usuarios: No
- Permite compras digitales: No
- Acceso sin restricciones a internet: No (la app no tiene permiso de red)

Resultado esperado: clasificación para todos los públicos (PEGI 3 / ESRB Everyone), aunque el público objetivo declarado sea adulto.

## Otras
- Compras dentro de la app: No.
- Cumple la política de SDK de terceros: la app no incluye SDK de publicidad, analítica ni Play services (`ThirdPartySdkPolicyTest`).
- Exportación de EE. UU.: la app usa cifrado estándar (AES-GCM, SQLCipher) solo para proteger datos locales; confirmar como exención de uso estándar.
