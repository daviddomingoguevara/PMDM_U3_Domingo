package es.prometeo.pmdm.ud3.p3;

import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.media3.common.C;
import androidx.media3.common.MediaItem;
import androidx.media3.common.MediaMetadata;
import androidx.media3.common.MimeTypes;
import androidx.media3.common.PlaybackException;
import androidx.media3.common.Player;
import androidx.media3.exoplayer.ExoPlayer;

import java.util.Arrays;
import java.util.Collections;

import es.prometeo.pmdm.ud3.p3.databinding.ActivityMainBinding;

/**
 * Ejercicio E3 · Reproductor de vídeo con Media3 ExoPlayer (Nivel 1, Nivel 2 y Reto).
 * - Lista con vídeo local (con subtítulos WebVTT) y vídeo en red por HTTPS.
 * - Botones Anterior / Siguiente, estado en español y botón Reintentar ante errores.
 * - Ciclo de vida ligado a onStart() / onStop() y persistencia al girar pantalla.
 */
public class MainActivity extends AppCompatActivity {

    private static final String TAG = "E3";
    private static final String URL_RED = "https://storage.googleapis.com/exoplayer-test-media-0/BigBuckBunny_320x180.mp4";

    private static final String KEY_INDICE = "key_indice";
    private static final String KEY_POSICION = "key_posicion";
    private static final String KEY_REPRODUCIR = "key_reproducir";

    private ActivityMainBinding binding;
    private ExoPlayer player;

    private int indice = 0;
    private long posicion = 0L;
    private boolean reproducirAlVolver = true;

    private final Player.Listener escucha = new Player.Listener() {
        @Override
        public void onPlaybackStateChanged(int playbackState) {
            String nombre;
            switch (playbackState) {
                case Player.STATE_IDLE:
                    nombre = "Sin preparar (IDLE)";
                    break;
                case Player.STATE_BUFFERING:
                    nombre = "Cargando... (BUFFERING)";
                    binding.btnReintentar.setVisibility(View.GONE);
                    break;
                case Player.STATE_READY:
                    nombre = "Listo (READY)";
                    binding.btnReintentar.setVisibility(View.GONE);
                    break;
                case Player.STATE_ENDED:
                    nombre = "Terminado (ENDED)";
                    break;
                default:
                    nombre = "Desconocido";
            }
            binding.txtEstado.setText(getString(R.string.estado, nombre));
            Log.d(TAG, "Estado › " + nombre);
        }

        @Override
        public void onIsPlayingChanged(boolean isPlaying) {
            Log.d(TAG, "¿Reproduciendo? " + isPlaying);
        }

        @Override
        public void onMediaItemTransition(@Nullable MediaItem mediaItem, int reason) {
            binding.txtTitulo.setText(mediaItem != null ? mediaItem.mediaMetadata.title : "");
            binding.btnReintentar.setVisibility(View.GONE);
        }

        @Override
        public void onPlayerError(@NonNull PlaybackException error) {
            String mensaje = traducirError(error.errorCode);
            binding.txtEstado.setText(getString(R.string.error, mensaje));
            binding.btnReintentar.setVisibility(View.VISIBLE);
            Log.e(TAG, "Error (" + error.errorCode + " - " + error.getErrorCodeName() + "): " + mensaje, error);
        }
    };

    private String traducirError(int errorCode) {
        switch (errorCode) {
            case PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED:
            case PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT:
                return "Sin conexión a internet. Comprueba tu red.";
            case PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS:
                return "No se pudo acceder al vídeo en el servidor.";
            case PlaybackException.ERROR_CODE_IO_FILE_NOT_FOUND:
                return "Archivo de vídeo no encontrado.";
            case PlaybackException.ERROR_CODE_DECODER_INIT_FAILED:
            case PlaybackException.ERROR_CODE_DECODING_FAILED:
                return "Error al decodificar el formato de vídeo.";
            default:
                return "Error de reproducción (" + errorCode + ")";
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        if (savedInstanceState != null) {
            indice = savedInstanceState.getInt(KEY_INDICE, 0);
            posicion = savedInstanceState.getLong(KEY_POSICION, 0L);
            reproducirAlVolver = savedInstanceState.getBoolean(KEY_REPRODUCIR, true);
        }

        binding.btnAnterior.setOnClickListener(v -> {
            if (player != null) {
                player.seekToPreviousMediaItem();
                binding.btnReintentar.setVisibility(View.GONE);
            }
        });

        binding.btnSiguiente.setOnClickListener(v -> {
            if (player != null) {
                player.seekToNextMediaItem();
                binding.btnReintentar.setVisibility(View.GONE);
            }
        });

        binding.btnReintentar.setOnClickListener(v -> {
            if (player != null) {
                binding.btnReintentar.setVisibility(View.GONE);
                Log.d(TAG, "Reintentando reproducción con prepare()");
                player.prepare();
                player.play();
            }
        });
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (player != null) {
            indice = player.getCurrentMediaItemIndex();
            posicion = player.getCurrentPosition();
            reproducirAlVolver = player.getPlayWhenReady();
        }
        outState.putInt(KEY_INDICE, indice);
        outState.putLong(KEY_POSICION, posicion);
        outState.putBoolean(KEY_REPRODUCIR, reproducirAlVolver);
    }

    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "onStart() › creando ExoPlayer");
        iniciarReproductor();
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG, "onStop() › liberando ExoPlayer");
        liberarReproductor();
    }

    private void iniciarReproductor() {
        Uri uriLocal = Uri.parse("android.resource://" + getPackageName() + "/" + R.raw.video_prueba);
        Uri uriSubtitulos = Uri.parse("android.resource://" + getPackageName() + "/" + R.raw.subtitulos);

        MediaItem.SubtitleConfiguration subs = new MediaItem.SubtitleConfiguration.Builder(uriSubtitulos)
                .setMimeType(MimeTypes.TEXT_VTT)
                .setLanguage("es")
                .setSelectionFlags(C.SELECTION_FLAG_DEFAULT)
                .build();

        MediaItem local = new MediaItem.Builder()
                .setUri(uriLocal)
                .setSubtitleConfigurations(Collections.singletonList(subs))
                .setMediaMetadata(new MediaMetadata.Builder()
                        .setTitle("1/2 · Vídeo local (MP4 H.264 + AAC + VTT)")
                        .build())
                .build();

        MediaItem red = new MediaItem.Builder()
                .setUri(URL_RED)
                .setMediaMetadata(new MediaMetadata.Builder()
                        .setTitle("2/2 · Vídeo en red (HTTPS)")
                        .build())
                .build();

        player = new ExoPlayer.Builder(this).build();
        binding.playerView.setPlayer(player);
        player.addListener(escucha);
        player.setMediaItems(Arrays.asList(local, red), indice, posicion);
        player.setPlayWhenReady(reproducirAlVolver);
        player.prepare();
    }

    private void liberarReproductor() {
        if (player != null) {
            indice = player.getCurrentMediaItemIndex();
            posicion = player.getCurrentPosition();
            reproducirAlVolver = player.getPlayWhenReady();
            player.removeListener(escucha);
            player.release();
            player = null;
        }
        binding.playerView.setPlayer(null);
    }
}