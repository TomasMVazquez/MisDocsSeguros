# Historias de INI-3: Biblioteca de documentos

- Iniciativa: docs/iniciativas/INI-3.md
- Estado: APROBADAS por Toms el 2026-12-08 («ok a todo»), con las tres propuestas de «Decisiones». HU-10, HU-11 y HU-18 cumplen el DOR (mockups aprobados); el resto completa el diseño en su refinamiento. En Trello: https://trello.com/b/O61iJlFP/misdocsseguros
- Estimación total: 25 puntos (HU-10 5 + HU-11 2 + HU-12 2 + HU-13 2 + HU-14 2 + HU-15 2 + HU-16 3 + HU-17 2 + HU-18 2 + HU-19 3), más HU-20 (1), HU-21 (3) y HU-22 (2), propuestas, añadidas el 2026-12-09
- Módulos: `:feature:library:domain`, `:data` y `:presentation`, y `:core:data` (Room y archivos) (`docs/architecture.md`). Patrón MVI-Lite (ADR-0008). Visor con `PdfRenderer` (ADR-0006).
- Reglas comunes a todas las historias:
  - Los documentos se copian al almacenamiento interno privado de la app. Nada sale del móvil (ADR-0002) y no se piden permisos de almacenamiento: se usan el selector de fotos y el selector de archivos del sistema.
  - Textos en español e inglés (HU-6) y accesibilidad base (HU-7).
  - Errores con un mensaje claro y sin perder lo que el usuario escribió.

## EP-6 · Importar documentos

### HU-10: Importar una foto de la galería (épica EP-6)
Como usuario, quiero guardar en la app una foto de un documento que ya tengo en la galería, para tenerlo a mano sin buscarlo entre mis fotos.
Criterios de aceptación:
- Dado que estoy en la biblioteca, cuando toco «Añadir» y elijo «Importar de la galería», entonces se abre el selector de fotos del sistema, sin pedir permisos.
- Dado que elijo una foto, cuando se abre «Datos del documento», entonces veo la miniatura, un nombre propuesto que puedo editar y la lista de categorías predefinidas (Identidad, Trabajo, Vehículo, Salud, Otros), con «Otros» marcada por defecto.
- Dado que escribo un nombre y elijo una categoría, cuando toco «Guardar», entonces vuelvo a la biblioteca y el documento aparece primero, en una tarjeta con su miniatura, su nombre, su categoría y la fecha de hoy.
- Dado que dejo el nombre vacío, cuando toco «Guardar», entonces el botón no guarda y se indica que el nombre es obligatorio.
- Dado que cierro el selector sin elegir o salgo de «Datos del documento», cuando vuelvo a la biblioteca, entonces no se guarda nada.
- Dado que no hay espacio suficiente o la foto no se puede leer, cuando toco «Guardar», entonces veo un mensaje de error, no queda ningún archivo a medias y puedo volver a intentarlo.
- Dado que guardé documentos, cuando cierro la app y la abro de nuevo, entonces siguen en la biblioteca, ordenados del más reciente al más antiguo.
Estimación: 5 puntos · Diseño: docs/design/mockups/HU-10.html (aprobado) y «Biblioteca con documentos» de docs/design/preview.html (aprobado) · Datos de prueba: 3 fotos de documentos de ejemplo (sin datos reales) y un móvil casi lleno para el error de espacio
Notas: crea la base de datos local (Room) con las categorías predefinidas y el almacén de archivos. La opción «Escanear» de la hoja «Añadir» llega con INI-4: no se muestra antes (regla de HU-2: nada sin función).
DOR: [x] redactada [x] criterios [x] estimada [x] sin bloqueos [x] diseño [x] datos

### HU-11: Importar una imagen o un PDF desde Archivos (épica EP-6)
Como usuario, quiero guardar en la app un PDF o una imagen que tengo en las descargas o en otra carpeta, para tener juntos todos mis documentos.
Criterios de aceptación:
- Dado que estoy en la biblioteca, cuando toco «Añadir» y elijo «Importar de archivos», entonces se abre el selector de archivos del sistema, filtrado a imágenes y PDF.
- Dado que elijo un PDF, cuando se abre «Datos del documento», entonces veo la miniatura de su primera página y el nombre del archivo sin la extensión como nombre propuesto.
- Dado que guardo el PDF, cuando vuelvo a la biblioteca, entonces su tarjeta muestra la miniatura de la primera página.
- Dado un PDF protegido con contraseña o dañado, cuando lo elijo, entonces veo el mensaje «No se puede abrir este PDF» y no se guarda nada.
- Dado que elijo una imagen, cuando continúo, entonces el flujo es el mismo que en HU-10.
Estimación: 2 puntos · Diseño: docs/design/mockups/HU-10.html (estado «Importar de archivos»; aprobado) · Datos de prueba: un PDF de varias páginas, un PDF con contraseña y un archivo dañado
Dependencias: HU-10.
DOR: [x] redactada [x] criterios [x] estimada [x] sin bloqueos [x] diseño [x] datos

## EP-7 · Organizar y buscar

### HU-12: Filtrar la biblioteca por categoría (épica EP-7)
Como usuario, quiero ver solo los documentos de una categoría, para encontrar rápido lo que busco.
Criterios de aceptación:
- Dado que tengo documentos, cuando abro la biblioteca, entonces veo los chips «Todos» y uno por cada categoría, con «Todos» marcado.
- Dado que toco el chip de una categoría, cuando se actualiza la lista, entonces solo veo sus documentos.
- Dado que una categoría no tiene documentos, cuando la elijo, entonces veo un estado vacío propio de la categoría con «Añadir documento».
- Dado que giro el móvil, cuando vuelve la pantalla, entonces se mantiene el filtro elegido.
Estimación: 2 puntos · Diseño: «Biblioteca con documentos» de docs/design/preview.html (aprobado) + estado vacío de categoría (mockup en su refinamiento) · Datos de prueba: documentos en al menos 3 categorías
Dependencias: HU-10.
DOR: [x] redactada [x] criterios [x] estimada [x] sin bloqueos [x] diseño (`docs/design/mockups/HU-12.html`, aprobado el 2026-12-09) [x] datos

### HU-13: Buscar un documento por nombre (épica EP-7)
Como usuario, quiero buscar un documento escribiendo parte de su nombre, para abrirlo en menos de 10 segundos.
Criterios de aceptación:
- Dado que toco el icono de buscar, cuando escribo, entonces la lista muestra solo los documentos cuyo nombre contiene el texto, sin distinguir mayúsculas ni tildes («dni» encuentra «DNI», «nomina» encuentra «Nómina»).
- Dado que hay un filtro de categoría activo, cuando busco, entonces se busca dentro de esa categoría.
- Dado que no hay resultados, cuando termino de escribir, entonces veo «No hay documentos con ese nombre».
- Dado que cierro la búsqueda, cuando vuelvo a la lista, entonces veo todos los documentos del filtro activo.
Estimación: 2 puntos · Diseño: mockup en su refinamiento · Datos de prueba: nombres con tildes y mayúsculas
Dependencias: HU-10 (y HU-12 para el criterio del filtro).
DOR: [x] redactada [x] criterios [x] estimada [x] sin bloqueos [x] diseño (`docs/design/mockups/HU-13.html`, aprobado el 2026-12-09) [x] datos

### HU-14: Renombrar un documento o cambiarlo de categoría (épica EP-7)
Como usuario, quiero corregir el nombre o la categoría de un documento, para mantener la biblioteca ordenada.
Criterios de aceptación:
- Dado un documento, cuando abro su menú y elijo «Editar», entonces veo «Datos del documento» con el nombre y la categoría actuales.
- Dado que cambio el nombre o la categoría, cuando guardo, entonces la tarjeta se actualiza y el archivo no cambia.
- Dado que dejo el nombre vacío, cuando intento guardar, entonces no se guarda y se indica que el nombre es obligatorio.
Estimación: 2 puntos · Diseño: reutiliza «Datos del documento» de HU-10 + menú del documento (mockup en su refinamiento) · Datos de prueba: no aplica
Dependencias: HU-10.
DOR: [x] redactada [x] criterios [x] estimada [x] sin bloqueos [x] diseño (`docs/design/mockups/HU-14.html`, aprobado el 2026-12-09) [x] datos

### HU-15: Eliminar un documento (épica EP-7)
Como usuario, quiero borrar un documento que ya no necesito, para que no quede en el móvil.
Criterios de aceptación:
- Dado un documento, cuando abro su menú y elijo «Eliminar», entonces veo una confirmación con su nombre que avisa de que no se puede deshacer.
- Dado que confirmo, cuando vuelvo a la biblioteca, entonces el documento ya no aparece y su archivo y su miniatura se han borrado del almacenamiento de la app.
- Dado que cancelo, cuando se cierra la confirmación, entonces no cambia nada.
Estimación: 2 puntos · Diseño: menú del documento y diálogo de confirmación (mockup en su refinamiento) · Datos de prueba: no aplica
Dependencias: HU-10.
DOR: [x] redactada [x] criterios [x] estimada [x] sin bloqueos [x] diseño (`docs/design/mockups/HU-15.html`, aprobado el 2026-12-09) [x] datos

### HU-16: Crear una categoría propia (épica EP-7)
Como usuario, quiero crear mis propias categorías con nombre e icono, para organizar documentos que no encajan en las predefinidas.
Criterios de aceptación:
- Dado que abro «Categorías» desde la biblioteca, cuando se muestra la pantalla, entonces veo las predefinidas y las mías, y el botón «Crear categoría».
- Dado que escribo un nombre y elijo un icono de la lista, cuando guardo, entonces la categoría aparece en «Categorías», en los chips de la biblioteca y en «Datos del documento».
- Dado que el nombre está vacío o ya existe (sin distinguir mayúsculas ni tildes), cuando intento guardar, entonces no se guarda y se explica el motivo.
- Dado que cambio el idioma del móvil, cuando vuelvo, entonces las predefinidas se ven en el idioma nuevo y las mías tal como las escribí.
Estimación: 3 puntos · Diseño: pantalla «Categorías» (flujo F7; mockup en su refinamiento) · Datos de prueba: móvil en español e inglés
Dependencias: HU-10.
DOR: [x] redactada [x] criterios [x] estimada [x] sin bloqueos [x] diseño (`docs/design/mockups/HU-16.html`, aprobado el 2026-12-09) [x] datos

### HU-17: Renombrar y eliminar categorías propias (épica EP-7)
Como usuario, quiero cambiar el nombre de una categoría mía o borrarla, para corregir errores sin perder documentos.
Criterios de aceptación:
- Dado una categoría propia, cuando la renombro, entonces el nombre nuevo se ve en todas partes y sus documentos siguen en ella.
- Dado una categoría propia con documentos, cuando la elimino y confirmo, entonces la categoría desaparece y sus documentos pasan a «Otros».
- Dado una categoría predefinida, cuando abro su menú, entonces no puedo renombrarla ni eliminarla.
Estimación: 2 puntos · Diseño: pantalla «Categorías» (mockup en su refinamiento) · Datos de prueba: una categoría propia con 2 documentos
Dependencias: HU-16.
DOR: [x] redactada [x] criterios [x] estimada [x] sin bloqueos [x] diseño (`docs/design/mockups/HU-17.html`, aprobado el 2026-12-09) [x] datos

### HU-20: Borrar de una vez el nombre del documento (épica EP-7)
Como usuario, quiero un botón «✕» en el campo del nombre del documento, para borrarlo entero de un toque y escribir otro.
Criterios de aceptación:
- Dado que el campo del nombre tiene texto, cuando lo veo en «Datos del documento» (al importar y al editar), entonces aparece un «✕» al final del campo.
- Dado que toco el «✕», cuando se borra el texto, entonces el campo queda vacío y con el foco, y se aplica la validación de nombre obligatorio de HU-10 y HU-14.
- Dado que el campo está vacío, cuando lo veo, entonces no aparece el «✕».
- Dado que uso TalkBack, cuando llego al «✕», entonces se anuncia «Borrar nombre».
Estimación: 1 punto · Diseño: «✕» como el de la búsqueda de HU-13 (mockup en su refinamiento) · Datos de prueba: no aplica
Dependencias: HU-10, HU-14. Origen: mejora de Toms como usuario (retro del sprint 7, 2026-12-09).
DOR: [x] redactada [x] criterios [x] estimada [x] sin bloqueos [x] diseño (`docs/design/mockups/HU-20.html`, aprobado el 2026-12-10) [x] datos

### HU-21: Renombrar y eliminar cualquier categoría (épica EP-7)
Como usuario, quiero renombrar o eliminar también las categorías predefinidas, para dejar solo las que uso, sin quedarme nunca sin ninguna.
Criterios de aceptación:
- Dado cualquier categoría, predefinida o propia, cuando abro su menú en «Categorías», entonces puedo renombrarla o eliminarla, con las validaciones de HU-16 y HU-17.
- Dado que solo queda una categoría, cuando abro su menú, entonces no puedo eliminarla y se explica que tiene que quedar al menos una.
- Dado que elimino una categoría con documentos, cuando confirmo, entonces sus documentos pasan a «Otros».
- Dado que «Otros» tiene documentos, cuando intento eliminarla, entonces no se puede y se explica por qué; vacía, sí se puede.
- Dado que «Otros» ya no existe, cuando elimino otra categoría con documentos, entonces «Otros» se vuelve a crear automáticamente con esos documentos y el aviso lo dice (decisión de Toms, 2026-12-10).
- Dado que renombro una predefinida, cuando cambio el idioma del móvil, entonces se ve con el nombre que le puse, no con la traducción.
Estimación: 3 puntos · Diseño: pantalla «Categorías» de HU-16 y HU-17 (mockup en su refinamiento) · Datos de prueba: una predefinida con documentos; móvil en español e inglés
Dependencias: HU-17. Cambia la decisión 2 de abajo (Toms, 2026-12-09).
DOR: [x] redactada [x] criterios [x] estimada [x] sin bloqueos (destino decidido por Toms el 2026-12-10) [x] diseño (`docs/design/mockups/HU-21.html`, aprobado el 2026-12-10) [x] datos

### HU-22: Reordenar las categorías (épica EP-7)
Como usuario, quiero ordenar las categorías a mi gusto, para tener primero las que más uso.
Criterios de aceptación:
- Dado que estoy en «Categorías», cuando arrastro una categoría por su asa, entonces queda en la nueva posición y el orden se guarda al soltar.
- Dado que cambio el orden, cuando vuelvo a la biblioteca o a «Datos del documento», entonces los chips y las opciones siguen ese orden («Todos» sigue el primero).
- Dado que cierro y abro la app, cuando vuelvo, entonces se mantiene el orden.
- Dado que uso TalkBack, cuando estoy en una categoría, entonces tengo las acciones «Subir» y «Bajar».
Estimación: 2 puntos · Diseño: pantalla «Categorías» (mockup en su refinamiento) · Datos de prueba: 6 categorías
Dependencias: HU-21 (una sola lista). `CategoryEntity` ya tiene `position`. Origen: mejora de Toms como usuario (2026-12-09).
DOR: [x] redactada [x] criterios [x] estimada [x] sin bloqueos [x] diseño (`docs/design/mockups/HU-22.html`, aprobado el 2026-12-10) [x] datos

## EP-8 · Visor de documentos

### HU-18: Ver una imagen a pantalla completa (épica EP-8)
Como usuario, quiero abrir un documento de imagen y ampliarlo, para leer los datos pequeños, como un número de DNI.
Criterios de aceptación:
- Dado un documento de imagen en la biblioteca, cuando toco su tarjeta, entonces se abre el visor con el nombre arriba y la imagen ajustada a la pantalla.
- Dado el visor, cuando pellizco o toco dos veces, entonces la imagen se amplía y puedo moverme por ella; al tocar dos veces de nuevo vuelve al tamaño inicial.
- Dado el visor, cuando giro el móvil o vuelvo atrás, entonces la imagen se recoloca sin errores o vuelvo a la biblioteca.
- Dado que el archivo falta o no se puede leer, cuando abro el documento, entonces veo «No se puede abrir este documento» y puedo volver a la biblioteca.
Estimación: 2 puntos · Diseño: docs/design/mockups/HU-18.html (aprobado) · Datos de prueba: una foto de documento con texto pequeño
Dependencias: HU-10.
DOR: [x] redactada [x] criterios [x] estimada [x] sin bloqueos [x] diseño [x] datos

### HU-19: Ver un PDF con sus páginas (épica EP-8)
Como usuario, quiero abrir un PDF guardado y pasar sus páginas, para consultarlo sin salir de la app.
Criterios de aceptación:
- Dado un documento PDF, cuando toco su tarjeta, entonces se abre el visor con las páginas en vertical y el indicador «página n de N».
- Dado el visor, cuando pellizco o toco dos veces, entonces la página se amplía como en HU-18.
- Dado un PDF de 20 páginas o más, cuando me desplazo, entonces el desplazamiento es fluido y la app no se cierra por falta de memoria.
- Dado que el archivo falta o está dañado, cuando lo abro, entonces veo «No se puede abrir este documento».
Estimación: 3 puntos · Diseño: mockup en su refinamiento (extiende HU-18) · Datos de prueba: un PDF de 1 página y otro de 20 o más
Dependencias: HU-11 y HU-18.
DOR: [x] redactada [x] criterios [x] estimada [x] sin bloqueos [x] diseño (`docs/design/mockups/HU-19.html`, aprobado el 2026-12-09) [x] datos

## Dependencias y trabajo en paralelo

- HU-10 va primero: crea la base de datos, el almacén de archivos y la tarjeta del documento que usan todas las demás.
- Después de HU-10 son independientes entre sí: HU-11 (importar), HU-18 (visor), HU-12 (filtro), HU-14 y HU-15 (menú del documento; tocan el mismo menú, mejor en secuencia) y HU-16 (categorías).
- En secuencia: HU-13 después de HU-12; HU-17 después de HU-16; HU-19 después de HU-11 y HU-18.

## Decisiones (Toms, 2026-12-08)

1. **Cifrado (ADR-0003):** en INI-3 la base de datos es Room sin cifrar y los archivos se guardan sin cifrar en el almacenamiento interno privado; INI-2 añade SQLCipher y el cifrado de archivos. Como la app no está publicada, no hay datos reales que migrar (la base se puede recrear). Descartado meter SQLCipher ya en HU-10.
2. **Categorías propias:** renombrar y eliminar aplican a documentos (HU-14, HU-15) y también a las categorías propias (HU-17, con los documentos pasando a «Otros»). Ampliada por Toms el 2026-12-09: todas las categorías, también las predefinidas, se podrán renombrar y eliminar, dejando siempre al menos una (HU-21).
3. **Tamaño máximo:** sin límite propio; solo se controla que haya espacio libre (HU-10).
