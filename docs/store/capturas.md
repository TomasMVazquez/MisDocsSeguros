# Lista de capturas de la ficha

Las haces tú, con la **versión de depuración** (`./gradlew installDebug`, instala `…misdocsseguros.debug`, sin `FLAG_SECURE`). Por idioma hacen falta **al menos 4** capturas de **1080 × 1920 px como mínimo** (vertical, relación 9:16; Google admite entre 320 y 3840 px por lado, y el lado largo no puede pasar de 2 veces el corto).

## Antes de empezar
- Móvil en el idioma de la serie (Ajustes del móvil > Idioma): primero **español**, luego **inglés**; la app sigue el idioma del móvil.
- Documentos de ejemplo **sin datos reales**: un DNI o pasaporte de muestra o inventado, una factura de ejemplo, una póliza ficticia. Nada con nombre, número o foto tuyos o de otra persona.
- Barra de estado limpia: hora 12:00, batería llena, sin notificaciones (modo «No molestar»); tema claro. Sin nombres de otras apps.
- Captura con los botones del móvil; si no sale de 1080 × 1920, déjalo así: Google reescala, no recorta.
- Nombres de archivo: `es-1-biblioteca.png`, `en-1-library.png`, etc.

## Las 4 capturas (más una opcional), en este orden

| # | Qué mostrar | Cómo llegar | Por qué |
| --- | --- | --- | --- |
| 1 | **Biblioteca**: 6 a 8 documentos de ejemplo con miniaturas, categorías visibles y el campo de búsqueda | Biblioteca con documentos importados; usa las categorías que trae la app (Identidad, Trabajo, Vehículo, Salud, Otros) o crea «Seguros» y «Facturas» antes; en inglés, las que traiga la app | Es la primera impresión: orden y variedad |
| 2 | **Escanear**: la pantalla de las cuatro esquinas ajustadas sobre un documento inclinado | «Escanear» (botón de la biblioteca) > foto del documento de ejemplo, con las esquinas ya sobre sus bordes | Muestra la función estrella |
| 3 | **Marca de agua**: previsualización con texto de ejemplo («Solo para alquilar el piso») ya colocado sobre el documento | Documento > Compartir > «Con marca de agua»; escribe el texto y arrástralo | Es lo que distingue a la app |
| 4 | **Compartir**: la selección de varios documentos con «Compartir (N)» visible, o el menú de compartir de Android con la copia lista | Biblioteca > ⋮ > «Compartir varios», marca 2 o 3 documentos y toca «Compartir (N)» | Cierra el recorrido: escanear → guardar → compartir |
| 5 *(opcional)* | **Privacidad**: la pantalla de bloqueo/Ajustes con el interruptor «Activar desbloqueo» | Biblioteca > ⋮ > Ajustes | Refuerza el lema; solo si el diseño se ve limpio |

## Reglas para no prometer de más
- No muestres ni escribas «nube», «copia de seguridad» ni «reconocimiento de texto»: la app no los tiene.
- No pongas texto añadido sobre las capturas que diga algo que la app no hace.

## Generar el gráfico de funciones
Si cambias el lema: abre `grafico-funciones.html?lang=es` (o `en`) en Playwright con viewport 1024 × 500, haz la captura y conviértela a RGB (sin alfa).

## Después
Dime que están hechas (o súbelas a `docs/store/capturas/` en una rama aparte) y las repaso contra esta lista; la guía de publicación (HU-41) dice dónde subirlas en la Play Console.
