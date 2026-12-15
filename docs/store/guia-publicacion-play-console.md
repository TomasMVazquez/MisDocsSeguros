# Guía de publicación en la Play Console (HU-41)

Sigue los pasos en orden. Cada dato sale de un archivo de `docs/store/`; los textos van entre bloques de código para copiarlos tal cual. Los nombres de los menús de la consola cambian con frecuencia: si uno no coincide, busca el equivalente por su sentido.

Datos fijos:

| Dato | Valor |
| --- | --- |
| Nombre de la app | `MisDocsSeguros: escáner y PDF` (en inglés: `MisDocsSeguros: Scanner & PDF`) |
| ID de la app | `com.applications.toms.misdocsseguros` (no se puede cambiar después) |
| Versión | código `1`, nombre `1.0.0` |
| Correo de contacto | mi.contacto.cliente@gmail.com |
| Sitio web | https://tomasmvazquez.github.io/MisDocsSeguros/ |
| Política de privacidad | https://tomasmvazquez.github.io/MisDocsSeguros/privacy.html |
| Términos de uso | https://tomasmvazquez.github.io/MisDocsSeguros/terms.html |

## 0. Antes de entrar en la consola

1. **Publica la web (política de privacidad).** La política tiene que abrir sin iniciar sesión antes de enviar a revisión.
   - Haz merge de `sprint/16` en `develop` y de `develop` en `main` (el flujo `pages.yml` solo publica desde `main`).
   - En GitHub: Settings > Pages > Build and deployment > Source: **GitHub Actions**.
   - Si no se lanzó solo, en Actions ejecuta «Publish site» (Run workflow).
   - Comprueba en el navegador, **sin sesión**, que abren `…/privacy.html` y `…/terms.html`.
2. **Genera el AAB firmado** con tu clave de subida: ver `guia-publicacion.md` (`./gradlew bundleRelease`). Resultado: `app/build/outputs/bundle/release/app-release.aab`.
3. **Instala el AAB en tu móvil** (con `bundletool`, o sube el AAB a prueba interna en el paso 7 y descárgalo desde ahí) y repasa biblioteca, bloqueo, escaneo y marca de agua. R8 puede romper algo que la versión de depuración no muestra.
4. **Haz las capturas** con la versión de depuración: lista y reglas en `capturas.md`. Necesitas al menos 4 por idioma (es y en).
5. **Verificación de la cuenta de desarrollador**: debe estar completa (identidad, correo y dirección de contacto). Si Google la pide, la consola no deja publicar hasta terminarla. Comprueba qué datos se muestran públicamente en la ficha.
6. **Ten a mano** estos archivos: `docs/store/icono-512.png`, `grafico-funciones-es.png`, `grafico-funciones-en.png`.

## 1. Crear la app

Play Console > **Crear aplicación**.

| Campo | Valor |
| --- | --- |
| Nombre de la aplicación | `MisDocsSeguros: escáner y PDF` |
| Idioma predeterminado | Español (España) – es-ES |
| Aplicación o juego | **Aplicación** |
| Gratuita o de pago | **Gratuita** (no se puede cambiar a de pago después) |
| Declaraciones | Marca las casillas de políticas para desarrolladores y de leyes de exportación de EE. UU. (el cifrado es estándar y solo protege datos locales; basta con marcar la casilla) |

## 2. Play App Signing

Es obligatorio para apps nuevas con AAB: Google custodia la clave final y tú firmas cada AAB con la clave de subida (`upload-keystore.jks`). No hay un paso previo: la consola te pide confirmarlo al subir el primer AAB (paso 7).

## 3. Configurar la app (panel «Configura tu aplicación» / Contenido de la app)

Todas las respuestas están en `clasificacion-y-declaraciones.md` y `seguridad-datos.md`.

### 3.1 Política de privacidad
Pega: `https://tomasmvazquez.github.io/MisDocsSeguros/privacy.html`

### 3.2 Acceso a la aplicación
Elige **Todas las funciones están disponibles sin ninguna restricción de acceso** (no hay cuenta ni inicio de sesión). Si la consola pide instrucciones, pega esto:

```
La app no tiene cuentas ni inicio de sesión: no hace falta ninguna credencial. Abre directamente en la biblioteca.
Opcionalmente, el usuario puede activar el desbloqueo con el bloqueo de pantalla del móvil en Ajustes. Si el dispositivo de pruebas no tiene bloqueo de pantalla, la app entra igualmente y muestra un aviso en la biblioteca. Si lo tiene y está activado, se pide al volver a la app (huella, rostro, PIN o patrón).
Las capturas de pantalla están bloqueadas a propósito para proteger los documentos.
```

### 3.3 Anuncios
**No**, la app no contiene anuncios.

### 3.4 Clasificación de contenido
Inicia el cuestionario con el correo de contacto. Categoría: **Utilidad, productividad, comunicación u otra**. Responde **No** a todo (violencia, sexo, lenguaje, drogas, juego, contenido generado por usuarios visible para otros, ubicación, compras, acceso libre a internet). Resultado esperado: apta para todos los públicos. Detalle en `clasificacion-y-declaraciones.md`.

### 3.5 Público objetivo y contenido
- Grupo de edad: **solo 18 años o más**. No marques ningún grupo infantil.
- «¿Podría atraer a niños?»: **No**.
- La app no es de noticias, ni de seguimiento de contactos, ni de salud, ni gubernamental, ni financiera: responde **No** en cada una de esas declaraciones.

### 3.6 Seguridad de los datos
Sigue la tabla de `seguridad-datos.md`:
- ¿Recoge o comparte alguno de los tipos de datos obligatorios? **No**.
- Con eso la consola omite el resto de preguntas. El cifrado en reposo no es obligatorio declararlo; si el formulario ofrece una opción sobre cifrado, solo aplica al tránsito y aquí no hay red.
- Política de privacidad: la URL de 3.1.
- Compartir (botón «Compartir») abre el selector del sistema con una copia: es una acción del usuario, no una recogida por la app.

### 3.7 Otras declaraciones
- **Condición de comerciante (UE, DSA)**: la consola lo pide para distribuir en la UE. Como la app es gratuita y no es una actividad comercial tuya, elige la opción que corresponda a tu situación (si no es comerciante, «No soy comerciante»); si tienes dudas, decídelo tú: es una declaración personal.
- Si aparecen los formularios **Funciones financieras** o **Apps de salud**: **No** en ambos.
- **ID de publicidad**: No lo usa.
- **Permisos sensibles**: `CAMERA` no requiere declaración aparte (la cámara solo sirve para escanear y fotografiar; la app funciona sin ella).
- **Aplicaciones gubernamentales, financieras, de salud**: No.

## 4. Ficha de la tienda principal (español)

Crecer > Presencia en la tienda > **Ficha de la tienda principal**. Idioma es-ES.

| Campo | De dónde sale |
| --- | --- |
| Nombre de la app | `ficha-es.md` > Título |
| Descripción breve | `ficha-es.md` > Descripción corta |
| Descripción completa | `ficha-es.md` > Descripción larga |
| Icono de la app (512 × 512, PNG) | `docs/store/icono-512.png` |
| Gráfico de funciones (1024 × 500) | `docs/store/grafico-funciones-es.png` |
| Capturas de teléfono (Play exige 2; nosotros usamos 4, de 1080 × 1920) | tus capturas `es-1…es-4` (ver `capturas.md`) |
| Captura de tableta | No hace falta |
| Vídeo | Vacío |

### Configuración de la tienda («Configuración de la tienda» o «Detalles de la app», según la consola)
| Campo | Valor |
| --- | --- |
| Categoría | **Herramientas** |
| Etiquetas | las más cercanas a «escáner de documentos» y «documentos» que ofrezca la consola |
| Correo electrónico | mi.contacto.cliente@gmail.com |
| Sitio web | https://tomasmvazquez.github.io/MisDocsSeguros/ |
| Teléfono | vacío (comprueba que la verificación de cuenta no haya hecho público uno) |

## 5. Traducción al inglés

En la ficha principal: **Gestionar traducciones > Idiomas** > añade **English (United States) – en-US** > rellena a mano con `ficha-en.md` (título, descripción corta, larga), `grafico-funciones-en.png` y tus capturas `en-1…en-4` (el móvil en inglés). No uses la traducción automática de Google: los textos ya están escritos.

## 6. Países y precio

- Release > **Países o regiones** > Producción > Añadir países: **todos**.
- Precio: la app es **gratuita**, no hay nada más que fijar. Sin compras dentro de la app.

## 7. Prueba interna (recomendada antes de producción)

1. Test > **Prueba interna** > Crear nueva versión.
2. Sube `app-release.aab`. Acepta Play App Signing si lo pide.
3. Nombre de la versión: `1 (1.0.0)`. Notas de la versión (es y en):

```
<es-ES>
Primera versión de MisDocsSeguros: escanea, guarda y comparte tus documentos con total privacidad.
</es-ES>
<en-US>
First release of MisDocsSeguros: scan, store and share your documents with total privacy.
</en-US>
```

4. Crea una lista de testers con tu correo y comparte el enlace de prueba. Instala desde Play Store y repasa: importar, escanear, marca de agua, compartir, desbloqueo.
5. Si algo falla: corrige, sube `APP_VERSION_CODE` (2, 3…) en `gradle.properties`, regenera el AAB y vuelve a subir. Un código de versión no se puede repetir.

## 8. Producción

1. **No hace falta la prueba cerrada de 12 testers y 14 días** porque tu cuenta personal es antigua. Compruébalo en el panel de la app, en el apartado de acceso a producción: no debe pedirte «Solicitar acceso a producción» ni una prueba cerrada. Si no aparece nada de eso, sigue con el paso 2. Si la exigiera (cuentas personales creadas después de noviembre de 2023), la consola mostrará el requisito y habrá que cumplirlo antes.
2. Producción > **Crear nueva versión** > sube el mismo AAB (o «Añadir desde biblioteca» el de la prueba interna).
3. Pega las mismas notas de la versión del paso 7.
4. Revisa el resumen: no debe haber errores (los avisos se pueden leer, no bloquean).
5. Antes de enviar, comprueba en el panel que todas las tareas de «Configura tu aplicación» están en verde: política de privacidad, acceso, anuncios, clasificación, público objetivo, seguridad de los datos y ficha.
6. **Enviar a revisión** (Publicar cambios). Si activas la «Publicación gestionada», decides tú cuándo sale tras la aprobación; si no, se publica sola.

## 9. La espera

- La primera revisión suele tardar de unos pocos días a una semana; puede alargarse. Google avisa por correo y en la consola («Resumen de publicación»).
- Si rechazan: lee el motivo en el correo y en «Política y programas > Estado de la app». Lo más probable es una declaración que no coincide (por ejemplo seguridad de los datos) o la política sin abrir: corrígelo y vuelve a enviar.
- Cuando se publique, busca la app en Play Store desde otro móvil y comprueba ficha, icono y capturas en ambos idiomas.

## 10. Después

- Vigila **Android vitals** (cierres y ANR) para el objetivo de estabilidad (OBJ-1).
- En cada actualización: sube `APP_VERSION_CODE` y `APP_VERSION_NAME`, genera el AAB, súbelo a producción con notas nuevas.
- Si cambia el manifiesto (red, anuncios, nuevos permisos) revisa `seguridad-datos.md` y la política antes de publicar.
- Reunión de revisión con negocio y POs del MVP (antes de la fase 2).
