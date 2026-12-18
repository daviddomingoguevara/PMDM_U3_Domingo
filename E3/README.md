# UD3 · E3 · Reproductor de vídeo (Media3 ExoPlayer)

Aplicación Android en Java basada en `P3_Video` que implementa un reproductor de vídeo con **Media3 ExoPlayer**, gestionando una lista de reproducción mixta (local y en red), subtítulos externos en WebVTT, control de errores con reintento y ciclo de vida ligado a la actividad[cite: 8, 9].

## Niveles completados
- [x] **Nivel 1 — Vídeo local:** Reproducción de `video_prueba.mp4` desde `res/raw` en un `PlayerView` usando la URI `android.resource://<paquete>/raw/video_prueba`.
- [x] **Nivel 2 — Lista, estado y botones:** Lista con el vídeo local y el vídeo en red (`setMediaItems`), botones **Anterior** / **Siguiente** (`seekToPreviousMediaItem()` / `seekToNextMediaItem()`), título actual y estado en español («Cargando...», «Listo», «Terminado», «Sin preparar»).
- [x] **Reto — Subtítulos, reintentar y girar:**
    - Subtítulos propios añadidos en `res/raw/subtitulos.vtt` con `MediaItem.SubtitleConfiguration` (`MimeTypes.TEXT_VTT`, idioma `"es"`, `C.SELECTION_FLAG_DEFAULT`) y `androidResources { noCompress.add("vtt") }` en `app/build.gradle.kts`.
    - Gestión de errores probada con **modo avión**: muestra un mensaje comprensible según `error.errorCode` y un botón **Reintentar** que ejecuta `player.prepare()` y reanuda la reproducción.
    - Persistencia en rotación: `onSaveInstanceState()` guarda `indice`, `posicion` y `reproducirAlVolver` para continuar exactamente en el mismo punto al girar la pantalla[cite: 8, 9].

## Arquitectura y funcionamiento
- **Separación de responsabilidades (Media3):**
    - `ExoPlayer`: motor de reproducción (lógica y decodificación).
    - `PlayerView`: interfaz gráfica (vídeo, controles, barra de carga y subtítulos).
    - `MediaItem`: definición de cada fuente multimedia, metadatos y subtítulos.
- **Ciclo de vida:** El reproductor se crea en `onStart()` y se libera en `onStop()` (guardando antes el índice y la posición actual) para liberar los decodificadores hardware y evitar fugas de memoria[cite: 8].
- **Subtítulos (`subtitulos.vtt`):** Se ha creado manualmente el archivo `app/src/main/res/raw/subtitulos.vtt` en formato WebVTT para poder probar los subtítulos en el vídeo local `video_prueba.mp4`. Para que ExoPlayer pueda leer el `.vtt` sin que Android lo comprima dentro del APK, se configuró `noCompress.add("vtt")` en Gradle.

Captura de los subtítulos funcionando en ![Captura E3](captura_e3.png)

## Secuencia de estados en Logcat (`tag:E3`)
```text
onStart() › creando ExoPlayer
Estado › Cargando... (BUFFERING)
Estado › Listo (READY)
¿Reproduciendo? true
Error (2001 - ERROR_CODE_IO_NETWORK_CONNECTION_FAILED): Sin conexión a internet. Comprueba tu red.
Reintentando reproducción con prepare()
Estado › Cargando... (BUFFERING)
Estado › Listo (READY)
onStop() › liberando ExoPlayer

