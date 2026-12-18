# Navegador, Archivos y Transfer (todo en una app)

App para Android y Android TV con tres herramientas; al abrirla preguntas cuál usar:
**Navegador**, **Archivos** y **Transfer** (el servidor para pasar archivos por Wi-Fi).
Si ya tenías la app Transfer separada, desinstálala o no la inicies a la vez (usan el mismo puerto 4747).
El **navegador** está pensado para abrir apps de tu Wi-Fi como **Transfer**. Descarga `Navegador-Transfer.apk` en [Releases](../../releases/latest).

## Qué tiene

- **Escribir dirección**: botón azul grande en la barra (y en la página de inicio, o con la tecla Menú) que abre un cuadro para escribir o pegar cualquier `http://`, `https://` o nombre `.local`. Si escribes palabras, busca en internet.
- **Nombres `.local`**: abre `transfer.local:4747` aunque la TV no los entienda
  (los resuelve él mismo por mDNS).
- **Busca solo en tu red**: la pantalla de inicio muestra las páginas que encuentra
  en el Wi-Fi (puertos 4747, 8080, 8000, 8888, 5000, 3000 y 80) y marca las de Transfer.
- **Descargas con estado**: botón ⬇ y una barra azul arriba muestran el avance, la velocidad y el
  tamaño. En el panel de Descargas puedes cancelar, reintentar, abrir, reproducir o ver el archivo en Archivos.
- **Instalar APK desde el navegador**: al terminar de descargar un `.apk` pregunta si instalarlo,
  y en el panel de Descargas queda el botón **Instalar** (sin pasar por Archivos).
- **Pestañas**, buscar texto en la página, ver el sitio como computadora, historial, tamaño del texto,
  pantalla completa, compartir enlace, borrar datos y menú al mantener pulsado un enlace o imagen (menú ⋮).
- **Subir archivos**: abre el selector de archivos del equipo (en TV necesitas un
  explorador instalado, por ejemplo "Files" o "X-plore").
- **Descargar**: guarda en **Descargas/Navegador** con el progreso en una notificación.
- **Control remoto**: flechas para moverse, OK para abrir, Atrás para volver. Lo
  seleccionado se resalta en azul. La tecla Menú lleva a la barra de direcciones.
- **Videos en pantalla completa**, favoritos (★) y recientes.
- Acepta páginas `http://` y certificados propios de apps locales (pregunta antes).
- Aparece en el menú de apps de Android TV.

## Transfer (incluido)

- Botón **Iniciar / Detener** y campo para elegir el puerto (por defecto 4747).
- Muestra `http://transfer.local:4747` y la dirección con números. Sigue funcionando con la pantalla apagada.
- Los archivos recibidos quedan en **Descargas/Transfer** (se ven en Archivos).
- Con Transfer iniciado, el Navegador de esta misma app lo encuentra solo en su pantalla de inicio.

## Archivos (explorador)

- Navega por el almacenamiento interno, tarjeta SD / USB y carpetas frecuentes.
- **Copiar, cortar, pegar, borrar, renombrar, crear carpeta**, seleccionar varios y compartir.
- **Instalar apps**: toca un `.apk` (la primera vez pide el permiso "instalar apps desconocidas").
- Abrir archivos con otras apps, ver detalles, ordenar y mostrar archivos ocultos.
- Mantén presionado un archivo (o la tecla Menú del control) para ver sus opciones.
- La primera vez pide el permiso para ver todos los archivos.

## Reproductor de video y audio

- Toca un video o audio en Archivos y se reproduce con controles (pausa, adelantar y
  atrasar 10 s, siguiente, velocidad, pista de audio y subtítulos). Reproduce toda la
  carpeta en orden y recuerda dónde te quedaste.
- Formatos: MP4, MKV, WebM, AVI, MOV, TS/M2TS, MP3, FLAC, OGG/Opus, AAC, WAV y más.
  Audio extra (AC3, E-AC3, DTS, TrueHD) con decodificadores FFmpeg incluidos.
- **VOD y streaming**: enlaces `.m3u8` (HLS), `.mpd` (DASH), Smooth Streaming y listas
  `.m3u`/`.pls`, locales o de internet. Usa el botón **▶ Enlace** de Archivos.
- En el navegador, al abrir un enlace de video aparece la opción Reproducir o Descargar.
- Control remoto: OK muestra los controles, izquierda/derecha adelanta o atrasa.

## JavaScript

Está **activado** por defecto. En Menú (⋮) hay un interruptor para desactivarlo o volver a activarlo
(Transfer y la mayoría de las páginas necesitan JavaScript).

## Si una página no carga bien

Menú (⋮) > **Diagnóstico de la página**: muestra la versión del WebView (el motor de Android que dibuja las
páginas), qué funciones modernas tiene y los errores de JavaScript de la página. Si el WebView es viejo,
actualiza "Android System WebView" o Chrome desde la tienda de apps.

## Links

Cuarta opción de la pantalla inicial: muestra **todas las apps/accesos que creaste** con iconos grandes,
repartidos para ocupar toda la pantalla (más links = cuadros más pequeños, siempre llenando el espacio).
Tocas uno y se abre en el navegador.

## CrearApp

Al abrir cualquier página (IP local o enlace externo) aparece en la barra el botón azul **＋ CrearApp**.
Lo tocas, confirmas el nombre y la página queda como app dentro del navegador, en
**Inicio > Mis accesos directos** y en la pantalla principal de la app. Si ya existe muestra
**✓ App creada** y permite editarla.
Cada app lleva un **icono**: si la página trae el suyo se copia automáticamente; si no (o si prefieres otro)
lo eliges entre emojis y banderas, o dejas la letra. Se puede cambiar después con **Editar**.

## Accesos directos

Tú eliges las páginas: Menú (⋮) > **Nuevo acceso directo** (escribes nombre y dirección) o
**Acceso directo a esta página**. En el Inicio del navegador, **Mis accesos directos** permite agregar,
**editar** y **quitar**. También aparecen en la pantalla principal de la app, y se abren siempre con este
navegador. En teléfonos se pueden **fijar en el menú de apps** (botón "Guardar y fijar en el menú de apps"). En teléfonos y tablets aparece como una app más. Algunos
lanzadores de Android TV no permiten accesos directos nuevos; ahí usa favoritos (★).

## Código

`browser/` es un módulo del mismo proyecto que `app/` (Java puro, sin librerías).
GitHub Actions compila los dos APK en cada cambio a `main`.

## Actualizar la app

Cada compilación sube sola el número de versión (se ve en la pantalla inicial). Para que
`Navegador-Transfer.apk` se instale **encima** de la anterior, todas las versiones deben estar firmadas con la
misma llave. La llave no está en el repositorio: se guarda como secreto `KEYSTORE_BASE64` en
GitHub (Settings > Secrets and variables > Actions). Sin ese secreto se firma con una llave de prueba distinta
en cada compilación, y Android no deja actualizar encima (hay que desinstalar antes).
