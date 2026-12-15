# Historias de INI-6 · Publicación en la Play Store

- Iniciativa: `docs/iniciativas/INI-6.md` (MVP, última). Cierra el MVP.
- Estado: borradores del 2026-12-15 para refinar con Toms. Sin historias hasta la reunión con negocio y POs que sigue al sprint 16 (INI-7 e INI-8).
- Hallazgos de la revisión del código (2026-12-15): la app **no tiene icono de lanzador** (`android:icon` ausente y sin `mipmap`), **no hay buildType `release`** ni firma, `versionCode = 1` / `versionName = "0.1.0"`, `targetSdk` y `compileSdk` 37 (cumple el mínimo de Google, API 36 desde el 31-08-2026) y `FLAG_SECURE` bloquea las capturas de pantalla (ADR-0007), así que las capturas de la ficha no salen de una versión normal.

## EP-13 · Ficha y cumplimiento

### HU-37: Icono de la app (épica EP-13)
Como usuario, quiero ver un icono propio de MisDocsSeguros en mi móvil y en la tienda, para reconocer la app.
Criterios de aceptación (borrador):
- Dado el móvil, cuando miro el lanzador, entonces veo el icono adaptable de la app (primer plano y fondo) y, en Android 13 o superior, su versión monocroma para iconos temáticos.
- Dado que la app tiene su icono, cuando la subo a la Play Console, entonces hay una versión de 512 × 512 px.
Estimación: 2 puntos (propuesta) · Diseño: necesita el diseño del icono (Toms o el Diseñador)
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

### HU-39: Política de privacidad y seguridad de los datos (épica EP-13)
Como usuario, quiero leer qué hace la app con mis datos, para confiar en ella.
Criterios de aceptación (borrador):
- Dado la Play Console, cuando completo «Seguridad de los datos», entonces declaro que la app no recoge ni comparte datos (todo se queda en el móvil y cifrado) y que usa la cámara solo en el dispositivo.
- Dado la política de privacidad en español e inglés, cuando abro su dirección web, entonces se ve sin iniciar sesión y dice qué se guarda, dónde, cómo se cifra y qué se comparte solo cuando el usuario lo envía.
- Dado Ajustes, cuando toco «Política de privacidad», entonces se abre en el navegador (la app sigue sin tener permiso de red).
Estimación: 2 puntos (propuesta) · Diseño: fila nueva en Ajustes (mockup en el refinamiento)
Dependencias: ninguna. Notas: necesita un sitio donde alojar la política (¿GitHub Pages?). DOR: [x] redactada [ ] criterios (borrador) [ ] estimada [ ] sin bloqueos (dónde alojarla) [ ] diseño [x] datos

### HU-40: Ficha de la tienda en español e inglés (épica EP-13)
Como equipo, queremos la ficha completa, para que quien la vea entienda y descargue la app.
Criterios de aceptación (borrador):
- Dado la Play Console, cuando completo la ficha, entonces hay título, descripción corta y larga en español e inglés, categoría, datos de contacto, clasificación de contenido, público objetivo y declaración de anuncios (sin anuncios).
- Dado las capturas, cuando las preparo, entonces hay al menos 4 por idioma y un gráfico de funciones de 1024 × 500 px, tomadas de una versión sin `FLAG_SECURE` (solo en depuración).
Estimación: 3 puntos (propuesta) · Diseño: capturas y gráfico del Diseñador
Dependencias: HU-37, HU-38 (versión de depuración sin bloqueo de capturas). DOR: [x] redactada [ ] criterios (borrador) [ ] estimada [ ] sin bloqueos [ ] diseño [x] datos

## EP-14 · Pruebas y lanzamiento

### HU-41: Prueba cerrada y lanzamiento (épica EP-14)
Como equipo, queremos probar la app con testers reales y publicarla, para llegar a producción.
Criterios de aceptación (borrador):
- Dado el AAB, cuando lo subo a prueba interna, entonces lo instalan y lo abren los primeros testers.
- Dado una cuenta personal nueva, cuando lanzo la prueba cerrada, entonces hay **al menos 12 testers** con la prueba activa **14 días seguidos** antes de pedir producción (requisito de Google; a confirmar según el tipo de cuenta de Toms).
- Dado los 14 días, cuando pido producción, entonces respondo el formulario de la Play Console y espero la revisión (habitualmente menos de 7 días).
- Dado el visto bueno, cuando publico, entonces la app está disponible gratis en España y en los países que decidamos.
Estimación: sin puntos de código (tarea de Toms en la Play Console, con 2 semanas de calendario) · Diseño: sin interfaz
Dependencias: HU-37 a HU-40. DOR: [x] redactada [ ] criterios (borrador) [ ] estimada [ ] sin bloqueos (¿testers?) [ ] diseño [x] datos
