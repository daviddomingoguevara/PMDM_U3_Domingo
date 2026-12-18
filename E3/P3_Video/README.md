# Demo P3 · Vídeo con Media3 ExoPlayer

Sesión 3 (11/12).

Lista con un vídeo local (`res/raw`) y otro en red. `Player.Listener` muestra los estados y los errores. El reproductor se crea en `onStart()` y se libera en `onStop()`.

## Qué remarcar

- `PlayerView` ya trae controles, indicador de carga y capa de subtítulos.
- Estados: IDLE › BUFFERING › READY › ENDED. Tras un error vuelve a IDLE y hay que llamar otra vez a `prepare()`.
- Prueba en clase: activar el modo avión y pasar al vídeo en red › `ERROR_CODE_IO_NETWORK_CONNECTION_FAILED`.
- Se guarda índice y posición al parar y se recuperan al volver.
- El vídeo local se generó para este material (MP4: H.264 + AAC). El de red es el de prueba de la app de demostración de Media3.

## Fuentes oficiales

- [Android Developers · Media3 ExoPlayer: primeros pasos](https://developer.android.com/media/media3/exoplayer/hello-world)
- [Android Developers · Media3 ExoPlayer: eventos del reproductor](https://developer.android.com/media/media3/exoplayer/listening-to-player-events)
- [Android Developers · Media3 ExoPlayer: listas de reproducción](https://developer.android.com/media/media3/exoplayer/playlists)
- [Android Developers · Media3 ExoPlayer: formatos admitidos](https://developer.android.com/media/media3/exoplayer/supported-formats)
- [Android Developers · Versiones de Media3](https://developer.android.com/jetpack/androidx/releases/media3)
