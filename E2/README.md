# UD3 · E2 · Lista de reproducción

Aplicación Android en Java basada en `P2_Reproductor` que implementa un reproductor de audio robusto con `MediaPlayer`, gestionando correctamente su máquina de estados, el control de errores y la animación sincronizada de un disco[cite: 6, 7].

## Niveles completados
- [x] **Nivel 1 — Barra de progreso y tiempo:** `SeekBar` sincronizada cada 200 ms mediante un `Handler`, salto de posición solo cuando el cambio lo realiza el usuario (`fromUser == true`) y tiempo mostrado en formato `mm:ss / mm:ss`.
- [x] **Nivel 2 — Lista con anterior y siguiente:** Lista circular con la clase interna `Pista` (`titulo`, `resId`), botones **Anterior** y **Siguiente**, indicador `<índice/total Título>` y avance automático al terminar cada pista.
- [x] **Reto — Una pista dañada no rompe nada:** Inclusión de `pista_rota.mp3` en la lista (al fallar muestra un aviso y salta a la siguiente sin cerrar la app), disco animado con `ObjectAnimator` que gira únicamente mientras suena y conservación de la pista actual al girar la pantalla mediante `onSaveInstanceState()`[cite: 6, 7].

## Arquitectura y funcionamiento
- **Máquina de estados de `MediaPlayer`:** Se gestionan los estados `INACTIVO`, `PREPARANDO`, `PREPARADO`, `REPRODUCIENDO`, `PAUSADO`, `COMPLETADO` y `ERROR`, evitando `IllegalStateException` mediante `prepareAsync()` y los escuchadores `OnPreparedListener`, `OnCompletionListener` y `OnErrorListener`.
- **Sincronización de la interfaz:** Un `Handler` en el hilo principal (`Looper.getMainLooper()`) lee `getCurrentPosition()` cada 200 ms mientras el estado es `REPRODUCIENDO` y actualiza la `SeekBar` y el `TextView` de tiempo. En `onStop()` se detiene la tarea para no consumir recursos en segundo plano.
- **Animación:** El disco (`ImageView`) usa `ObjectAnimator` sobre `View.ROTATION` con `LinearInterpolator` y repetición infinita; se pausa y reanuda junto con la reproducción del audio.
- **Persistencia en rotación:** `onSaveInstanceState()` guarda `indiceActual` para que, al cambiar la orientación del dispositivo, se recargue la misma pista[cite: 6, 7].

> **Nota sobre los archivos de audio:** En el proyecto base proporcionado solo se incluyen `pista1.mp3` y `pista_rota.mp3` en `res/raw`, por lo que la lista circular se ha configurado con `pista1`, `pista_rota` y una tercera entrada reutilizando `pista1` para poder probar la navegación circular y el salto automático ante errores.

## Pregunta teórica
**¿Qué pasa si `onError` devuelve `false`?**

Si `OnErrorListener.onError()` devuelve `false` (o si no se ha registrado ningún listener), Android interpreta que el error **no ha sido gestionado** y llama automáticamente a `OnCompletionListener.onCompletion()`. Esto provoca que la aplicación actúe como si la pista hubiera terminado normalmente en lugar de tratarla como un fallo, lo que puede generar comportamientos inesperados o estados incoherentes. Al devolver `true`, indicamos que ya nos hemos encargado del error (avisar al usuario y saltar a la siguiente pista) y se evita que se dispare `onCompletion`[cite: 6, 7].

## Capturas

### Reproductor funcionando
![Captura E2](captura_e2.png)

### Gestión de pista dañada (`pista_rota.mp3`)
![Captura pista dañada E2](captura_danada_e2.png)

## Ejemplo de Logcat (`tag:E2`)
```text
Estado › PREPARANDO
Estado › PREPARADO
Estado › REPRODUCIENDO
Error del reproductor: what=1 extra=-2147483648
Estado › ERROR
Estado › PREPARANDO
Estado › PREPARADO
Estado › REPRODUCIENDO