package es.prometeo.pmdm.ud3.p2;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.view.animation.LinearInterpolator;
import android.widget.SeekBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import es.prometeo.pmdm.ud3.p2.databinding.ActivityMainBinding;

/**
 * Ejercicio E2 · Lista de reproducción (Nivel 1, Nivel 2 y Reto).
 * - Nivel 1: SeekBar sincronizada con Handler cada 200 ms y tiempo mm:ss / mm:ss.
 * - Nivel 2: Lista circular de Pista con Anterior / Siguiente y paso automático.
 * - Reto: pista_rota no rompe la app, disco gira solo mientras suena y
 *   se mantiene la pista actual al girar la pantalla (onSaveInstanceState).
 */
public class MainActivity extends AppCompatActivity {

    private static final String TAG = "E2";
    private static final String KEY_INDICE = "indice_actual";

    private enum Estado { INACTIVO, PREPARANDO, PREPARADO, REPRODUCIENDO, PAUSADO, COMPLETADO, ERROR }

    private static class Pista {
        final String titulo;
        final int resId;

        Pista(String titulo, int resId) {
            this.titulo = titulo;
            this.resId = resId;
        }
    }

    private final List<Pista> lista = Arrays.asList(
            new Pista("Pista 1 (Demo)", R.raw.pista1),
            new Pista("Pista rota (Prueba error)", R.raw.pista_rota),
            new Pista("Pista 3 (Repetición pista1)", R.raw.pista1)
    );

    private int indiceActual = 0;
    private boolean reproducirAlPreparar = false;

    private ActivityMainBinding binding;
    private MediaPlayer player;
    private ObjectAnimator giro;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private Estado estado = Estado.INACTIVO;

    private void setEstado(Estado nuevo) {
        estado = nuevo;
        binding.txtEstado.setText(getString(R.string.estado, nuevo.name()));
        Log.d(TAG, "Estado › " + nuevo);
    }

    private final Runnable actualizador = new Runnable() {
        @Override
        public void run() {
            if (player != null && estado == Estado.REPRODUCIENDO) {
                binding.seek.setProgress(player.getCurrentPosition());
                binding.txtTiempo.setText(tiempo(player.getCurrentPosition(), player.getDuration()));
            }
            handler.postDelayed(this, 200);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        if (savedInstanceState != null) {
            indiceActual = savedInstanceState.getInt(KEY_INDICE, 0);
        }

        // Animación del disco: rotación infinita a velocidad constante
        giro = ObjectAnimator.ofFloat(binding.imgDisco, View.ROTATION, 0f, 360f);
        giro.setDuration(4000);
        giro.setRepeatCount(ValueAnimator.INFINITE);
        giro.setInterpolator(new LinearInterpolator());

        binding.btnPlayPausa.setOnClickListener(v -> {
            switch (estado) {
                case PREPARADO:
                case PAUSADO:
                case COMPLETADO:
                    reproducir();
                    break;
                case REPRODUCIENDO:
                    pausar();
                    break;
                default:
                    Toast.makeText(this, getString(R.string.no_disponible, estado.name()), Toast.LENGTH_SHORT).show();
            }
        });

        binding.btnAnterior.setOnClickListener(v -> anteriorPista(estado == Estado.REPRODUCIENDO));
        binding.btnSiguiente.setOnClickListener(v -> siguientePista(estado == Estado.REPRODUCIENDO));

        binding.seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                if (fromUser && player != null &&
                        (estado == Estado.PREPARADO || estado == Estado.REPRODUCIENDO || estado == Estado.PAUSADO || estado == Estado.COMPLETADO)) {
                    player.seekTo(progress);
                    binding.txtTiempo.setText(tiempo(progress, player.getDuration()));
                }
            }
            @Override public void onStartTrackingTouch(SeekBar sb) { }
            @Override public void onStopTrackingTouch(SeekBar sb) { }
        });

        prepararPistaActual(false);
    }

    private void anteriorPista(boolean autoPlay) {
        indiceActual = (indiceActual - 1 + lista.size()) % lista.size();
        prepararPistaActual(autoPlay);
    }

    private void siguientePista(boolean autoPlay) {
        indiceActual = (indiceActual + 1) % lista.size();
        prepararPistaActual(autoPlay);
    }

    private void prepararPistaActual(boolean autoPlay) {
        reproducirAlPreparar = autoPlay;
        Pista pista = lista.get(indiceActual);
        binding.txtPista.setText(String.format(Locale.getDefault(), "%d/%d %s",
                indiceActual + 1, lista.size(), pista.titulo));
        preparar(pista.resId);
    }

    private void preparar(int resId) {
        liberar();
        Uri uri = Uri.parse("android.resource://" + getPackageName() + "/" + resId);
        player = new MediaPlayer();
        player.setAudioAttributes(new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build());

        player.setOnPreparedListener(mp -> {
            setEstado(Estado.PREPARADO);
            binding.seek.setMax(mp.getDuration());
            binding.seek.setProgress(0);
            binding.txtTiempo.setText(tiempo(0, mp.getDuration()));
            if (reproducirAlPreparar) {
                reproducir();
            }
        });

        player.setOnCompletionListener(mp -> {
            setEstado(Estado.COMPLETADO);
            giro.pause();
            binding.btnPlayPausa.setText(R.string.play);
            siguientePista(true); // Paso automático a la siguiente
        });

        player.setOnErrorListener((mp, what, extra) -> {
            setEstado(Estado.ERROR);
            giro.pause();
            Log.e(TAG, "Error del reproductor: what=" + what + " extra=" + extra);
            Toast.makeText(this, "Pista dañada. Saltando a la siguiente...", Toast.LENGTH_SHORT).show();
            siguientePista(true); // Salta sin cerrar la app
            return true;          // true = error gestionado (evita onCompletion)
        });

        try {
            player.setDataSource(this, uri);
            setEstado(Estado.PREPARANDO);
            player.prepareAsync();
        } catch (IOException e) {
            setEstado(Estado.ERROR);
            Log.e(TAG, "No se pudo abrir la pista", e);
            Toast.makeText(this, "No se pudo abrir el archivo", Toast.LENGTH_SHORT).show();
        }
    }

    private void reproducir() {
        player.start();
        setEstado(Estado.REPRODUCIENDO);
        binding.btnPlayPausa.setText(R.string.pausa);
        if (giro.isStarted()) giro.resume(); else giro.start();
    }

    private void pausar() {
        player.pause();
        setEstado(Estado.PAUSADO);
        binding.btnPlayPausa.setText(R.string.play);
        giro.pause();
    }

    private void liberar() {
        if (player != null) {
            player.release();
            player = null;
        }
        giro.cancel();
        binding.imgDisco.setRotation(0f);
        binding.btnPlayPausa.setText(R.string.play);
        setEstado(Estado.INACTIVO);
    }

    private static String mmss(int ms) {
        return String.format(Locale.getDefault(), "%d:%02d", ms / 60000, ms / 1000 % 60);
    }

    private static String tiempo(int actualMs, int totalMs) {
        return mmss(actualMs) + " / " + mmss(totalMs);
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_INDICE, indiceActual);
    }

    @Override
    protected void onStart() {
        super.onStart();
        handler.post(actualizador);
    }

    @Override
    protected void onStop() {
        super.onStop();
        handler.removeCallbacks(actualizador);
        if (estado == Estado.REPRODUCIENDO) pausar();
    }

    @Override
    protected void onDestroy() {
        liberar();
        super.onDestroy();
    }
}