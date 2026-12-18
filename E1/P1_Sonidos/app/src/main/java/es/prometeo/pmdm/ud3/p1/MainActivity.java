package es.prometeo.pmdm.ud3.p1;

import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.media.SoundPool;
import android.os.Bundle;
import android.util.Log;
import android.widget.SeekBar;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

import es.prometeo.pmdm.ud3.p1.databinding.ActivityMainBinding;

/**
 * Ejercicio E1 · Botonera de sonidos (Nivel 1, Nivel 2 y Reto).
 * - SoundPool: efectos cortos solapados con control de velocidad y silencio.
 * - MediaPlayer: pista2.mp3 en bucle con Play/Pausa, volumen y silencio.
 * - Ciclo de vida: crea SoundPool y libera todo en onStart() / onStop().
 */
public class MainActivity extends AppCompatActivity {

    private static final String TAG = "E1";

    private ActivityMainBinding binding;

    // ---- SoundPool (efectos) ----
    private SoundPool soundPool;
    private int idBeep, idBoing, idTambor;
    private int efectosListos = 0;
    private float velocidadEfectos = 1.0f;

    // ---- MediaPlayer (música) ----
    private MediaPlayer musica;
    private float volumenMusica = 1.0f;

    // ---- Estado global ----
    private boolean silenciado = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // 1) Botones de efectos (SoundPool)
        binding.btnBeep.setOnClickListener(v -> reproducirEfecto(idBeep, "beep"));
        binding.btnBoing.setOnClickListener(v -> reproducirEfecto(idBoing, "boing"));
        binding.btnTambor.setOnClickListener(v -> reproducirEfecto(idTambor, "tambor"));

        // 2) SeekBar de velocidad (0 a 150 -> mapeado a 0.5x .. 2.0x)
        binding.seekVelocidad.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                velocidadEfectos = 0.5f + (progress / 100f);
                binding.txtVelocidad.setText(
                        String.format(Locale.getDefault(), "Velocidad de efectos: %.2fx", velocidadEfectos)
                );
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        // 3) Botón Play / Pausa (MediaPlayer en bucle con pista2)
        binding.btnPlayPause.setOnClickListener(v -> {
            if (musica == null) {
                crearMusica();
            }
            if (musica.isPlaying()) {
                musica.pause();
                binding.btnPlayPause.setText(R.string.play);
                mostrarMusica("en pausa");
            } else {
                aplicarVolumenMusica();
                musica.start();
                binding.btnPlayPause.setText(R.string.pausa);
                mostrarMusica("sonando en bucle");
            }
        });

        // 4) SeekBar de volumen de la música (0 a 100 -> 0.0f a 1.0f)
        binding.seekVolumen.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                volumenMusica = progress / 100f;
                binding.txtVolumen.setText(
                        String.format(Locale.getDefault(), "Volumen de la música: %d%%", progress)
                );
                aplicarVolumenMusica();
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        // 5) Interruptor Silencio (afecta a efectos y música)
        binding.switchSilencio.setOnCheckedChangeListener((buttonView, isChecked) -> {
            silenciado = isChecked;
            aplicarVolumenMusica();
            Log.d(TAG, "Silencio global: " + (silenciado ? "ACTIVADO" : "DESACTIVADO"));
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "onStart() -> creando SoundPool y cargando efectos");
        inicializarSoundPool();
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG, "onStop() -> liberando SoundPool y MediaPlayer");
        liberarMusica();
        liberarSoundPool();
        binding.btnPlayPause.setText(R.string.play);
        mostrarMusica("parada (onStop)");
    }

    private void inicializarSoundPool() {
        efectosListos = 0;
        binding.txtEfectos.setText(getString(R.string.efectos_cargando));

        AudioAttributes atributos = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();

        soundPool = new SoundPool.Builder()
                .setMaxStreams(4) // Hasta 4 efectos simultáneos (solapamiento)
                .setAudioAttributes(atributos)
                .build();

        soundPool.setOnLoadCompleteListener((pool, sampleId, status) -> {
            Log.d(TAG, "Efecto " + sampleId + " cargado (status=" + status + ")");
            if (status == 0) {
                efectosListos++;
                binding.txtEfectos.setText(getString(R.string.efectos_listos, efectosListos));
            }
        });

        idBeep = soundPool.load(this, R.raw.efecto_beep, 1);
        idBoing = soundPool.load(this, R.raw.efecto_boing, 1);
        idTambor = soundPool.load(this, R.raw.efecto_tambor, 1);
    }

    private void reproducirEfecto(int soundId, String nombre) {
        if (soundPool == null || soundId == 0) return;
        float vol = silenciado ? 0f : 1f;
        // play(id, volIzq, volDer, prioridad, repeticiones, velocidad)
        soundPool.play(soundId, vol, vol, 1, 0, velocidadEfectos);
        Log.d(TAG, "Efecto " + nombre + " (vol=" + vol + ", vel=" + velocidadEfectos + "x)");
    }

    private void crearMusica() {
        musica = MediaPlayer.create(this, R.raw.pista1);
        if (musica != null) {
            musica.setLooping(true);
            aplicarVolumenMusica();
            Log.d(TAG, "MediaPlayer creado con pista2 en bucle");
        }
    }

    private void aplicarVolumenMusica() {
        if (musica != null) {
            float v = silenciado ? 0f : volumenMusica;
            musica.setVolume(v, v);
        }
    }

    private void mostrarMusica(String estado) {
        binding.txtMusica.setText(getString(R.string.musica_estado, estado));
        Log.d(TAG, "Música > " + estado);
    }

    private void liberarMusica() {
        if (musica != null) {
            musica.release();
            musica = null;
            Log.d(TAG, "MediaPlayer liberado");
        }
    }

    private void liberarSoundPool() {
        if (soundPool != null) {
            soundPool.release();
            soundPool = null;
            Log.d(TAG, "SoundPool liberado");
        }
    }
}