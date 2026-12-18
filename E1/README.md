# UD3 · E1 · Botonera de sonidos

## Niveles completados
- [x] **Nivel 1:** Tres botones de 80dp con `efecto_beep`, `efecto_boing` y `efecto_tambor` usando un único `SoundPool`.
- [x] **Nivel 2:** Botón Play/Pausa con `pista2.mp3` en bucle (`setLooping(true)`), `SeekBar` de volumen (0–100) y porcentaje en pantalla.
- [x] **Reto:** `SeekBar` de velocidad (0.5x a 2.0x), interruptor «Silencio» global y ciclo de vida `onStart()`/`onStop()` verificado en Logcat.

## ¿Qué hace `setMaxStreams()`?
`setMaxStreams(n)` define el número máximo de canales (streams) de audio que el `SoundPool` puede reproducir **simultáneamente**. Al configurarlo en `4`, los efectos pueden solaparse cuando se pulsan los botones muy seguido. Si se supera ese límite, el sistema detiene el sonido más antiguo o el de menor prioridad para reproducir el nuevo.

## Captura
![Captura E1](captura_e1.png)

## Logcat (`onStart` / `onStop`)
```text
(Pega aquí las 4 líneas de Logcat cuando sales y vuelves a entrar a la app)