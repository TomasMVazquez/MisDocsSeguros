# Historias de INI-6 · Publicación en la Play Store

- Iniciativa: `docs/iniciativas/INI-6.md` (MVP, última). Cierra el MVP.
- Estado: borradores del 2026-12-15 para refinar con Toms. Sin historias hasta la reunión con negocio y POs que sigue al sprint 16 (INI-7 e INI-8).
- Hallazgos de la revisión del código (2026-12-15): la app **no tiene icono de lanzador** (`android:icon` ausente y sin `mipmap`), **no hay buildType `release`** ni firma, `versionCode = 1` / `versionName = "0.1.0"`, `targetSdk` y `compileSdk` 37 (cumple el mínimo de Google, API 36 desde el 31-08-2026) y `FLAG_SECURE` bloquea las capturas de pantalla (ADR-0007), así que las capturas de la ficha no salen de una versión normal.

## EP-13 · Ficha y cumplimiento

### HU-37: Icono de la app (épica EP-13)
Como usuario, quiero ver un icono propio de MisDocsSeguros en mi móvil y en la tienda, para reconocer la app. Toms aportó el diseño (2026-12-15): cuadrado oscuro con un DNI, línea de escaneo cian, esquinas de enfoque y un candado.
Criterios de aceptación (borrador):
- Dado el móvil, cuando miro el lanzador, entonces veo el icono adaptable de la app (primer plano y fondo) y, en Android 13 o superior, su versión monocroma para iconos temáticos.
- Dado que la app tiene su icono, cuando la subo a la Play Console, entonces hay una versión de 512 × 512 px.
Estimación: 2 puntos (propuesta) · Diseño: imagen de Toms, redibujada en vectores (mockup en el refinamiento)
Dependencias: ninguna. DOR: [x] redactada [ ] criterios (borrador) [ ] estimada [ ] sin bloqueos (¿quién diseña el icono?) [ ] diseño [x] datos

### HU-38: Compilación de lanzamiento firmada (épica EP-14)
Como equipo, queremos generar el paquete de lanzamiento (AAB) firmado, para subirlo a la Play Console.
Criterios de aceptación (borrador):
- Dado el código, cuando ejecuto el build de lanzamiento, entonces se genera un AAB con R8 y reducción de recursos, sin depurable y con las pruebas de humo en verde.
- Dado la firma, cuando firmo, entonces se usa la clave de subida que guarda Toms fuera del repositorio (nunca en Git ni en el CI) y Play App Signing custodia la clave final.
- Dado el AAB, cuando lo instalo en un móvil, entonces la app funciona igual que la de depuración (biblioteca, bloqueo, escaneo, marca de agua), sin cierres por R8.
- Dado el repositorio, cuando miro `versionCode` y `versionName`, entonces el primer lanzamiento es `1` y `1.0.0`, y cada subida posterior sube el código.
Estimación: 3 puntos (propuesta) · Diseño: sin interfaz
Dependencias: ninguna. Notas: cambio de Gradle y de manifiesto (YELLOW); R8 puede romper Koin, SQLCipher o Room, hay que probar el AAB en un móvil. DOR: [x] redactada [ ] criterios (borrador) [ ] estimada [ ] sin bloqueos (clave de subida) [ ] diseño [x] datos

### HU-39: Política de privacidad, términos de uso y seguridad de los datos (épica EP-13)
Como usuario, quiero leer qué hace la app con mis datos, para confiar en ella.
Criterios de aceptación (borrador):
- Dado la Play Console, cuando completo «Seguridad de los datos», entonces declaro que la app no recoge ni comparte datos (todo se queda en el móvil y cifrado) y que usa la cámara solo en el dispositivo.
- Dado la política de privacidad en español e inglés, cuando abro su dirección web, entonces se ve sin iniciar sesión y dice qué se guarda, dónde, cómo se cifra y qué se comparte solo cuando el usuario lo envía.
- Dado Ajustes, cuando toco «Política de privacidad», entonces se abre en el navegador (la app sigue sin tener permiso de red).
Estimación: 3 puntos (2 política y seguridad de datos + 1 términos de uso; Toms los pidió el 2026-12-15, basados en los de su otra app) · Diseño: fila nueva en Ajustes (mockup en el refinamiento)
Dependencias: ninguna. Notas: necesita un sitio donde alojar la política (¿GitHub Pages?). DOR: [x] redactada [ ] criterios (borrador) [ ] estimada [ ] sin bloqueos (dónde alojarla) [ ] diseño [x] datos

### HU-40: Ficha de la tienda en español e inglés (épica EP-13)
Como equipo, queremos la ficha completa, para que quien la vea entienda y descargue la app.
Criterios de aceptación (borrador):
- Dado la Play Console, cuando completo la ficha, entonces hay título, descripción corta y larga en español e inglés, categoría, datos de contacto, clasificación de contenido, público objetivo y declaración de anuncios (sin anuncios).
- Dado las capturas, cuando las preparo, entonces hay al menos 4 por idioma y un gráfico de funciones de 1024 × 500 px, tomadas de una versión sin `FLAG_SECURE` (solo en depuración).
Estimación: 3 puntos (propuesta) · Diseño: capturas y gráfico del Diseñador
Dependencias: HU-37, HU-38 (versión de depuración sin bloqueo de capturas). DOR: [x] redactada [ ] criterios (borrador) [ ] estimada [ ] sin bloqueos [ ] diseño [x] datos

## EP-14 · Pruebas y lanzamiento

### HU-41: Guía de publicación en la Play Console (épica EP-14)
Como Toms, quiero una guía paso a paso con todo lo que hay que rellenar en la Play Console, para publicar la app sin olvidar ningún requisito.
Criterios de aceptación (borrador):
- Dado `docs/store/guia-publicacion.md`, cuando la sigo, entonces cubre en orden: crear la app, activar Play App Signing, completar «Contenido de la app» (política de privacidad, anuncios, acceso, clasificación de contenido, público objetivo, seguridad de los datos), ficha en español e inglés, países (todos), precio (gratis), subir el AAB a prueba interna, probar, subir a producción y enviar a revisión.
- Dado cada pantalla de la Play Console, cuando la guía pide un dato, entonces ya está escrito en `docs/store/` (textos, respuestas de seguridad de datos, clasificación) para copiar y pegar.
Estimación: 1 punto (la escribe el equipo; Toms ejecuta la publicación, que no cuenta en puntos) · Diseño: sin interfaz
Dependencias: HU-37 a HU-40. Nota: Toms tiene una cuenta personal antigua, así que **no** necesita la prueba cerrada de 12 testers y 14 días. DOR: [x] redactada [ ] criterios (borrador) [ ] estimada [ ] sin bloqueos [ ] diseño [x] datos
