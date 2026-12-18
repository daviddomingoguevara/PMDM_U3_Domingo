package es.prometeo.pmdm.ud3.p4;

import android.Manifest;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.util.Log;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageCapture;
import androidx.camera.core.ImageCaptureException;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.core.content.ContextCompat;

import com.google.common.util.concurrent.ListenableFuture;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import es.prometeo.pmdm.ud3.p4.databinding.ActivityMainBinding;

/**
 * Ejercicio E4 · Captura con CameraX.
 * 1) Permiso de cámara en tiempo de ejecución.
 * 2) Vista previa (Preview) y captura (ImageCapture) guardada en el almacenamiento propio.
 * 3) Cambio de cámara (trasera/frontal), control de flash y vista ampliada de la última foto.
 */
public class MainActivity extends AppCompatActivity {

    private static final String TAG = "E4";

    private ActivityMainBinding binding;
    private ImageCapture imageCapture;
    private CameraSelector selectorCamara = CameraSelector.DEFAULT_BACK_CAMERA;
    private int modoFlash = ImageCapture.FLASH_MODE_AUTO;
    private File ultimaFoto;

    private final ActivityResultLauncher<String> pedirPermiso =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), concedido -> {
                Log.d(TAG, "Permiso de cámara concedido: " + concedido);
                if (concedido) {
                    iniciarCamara();
                } else {
                    binding.txtEstado.setText(R.string.sin_permiso);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnFoto.setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                hacerFoto();
            } else {
                pedirPermiso.launch(Manifest.permission.CAMERA);
            }
        });

        binding.btnCambiarCamara.setOnClickListener(v -> {
            selectorCamara = (selectorCamara == CameraSelector.DEFAULT_BACK_CAMERA)
                    ? CameraSelector.DEFAULT_FRONT_CAMERA
                    : CameraSelector.DEFAULT_BACK_CAMERA;
            iniciarCamara();
        });

        binding.btnFlash.setOnClickListener(v -> cambiarModoFlash());

        binding.imgMiniatura.setOnClickListener(v -> {
            if (ultimaFoto != null && ultimaFoto.exists()) {
                mostrarFotoAmpliada(ultimaFoto);
            }
        });

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            iniciarCamara();
        } else {
            pedirPermiso.launch(Manifest.permission.CAMERA);
        }
    }

    private void cambiarModoFlash() {
        if (modoFlash == ImageCapture.FLASH_MODE_AUTO) {
            modoFlash = ImageCapture.FLASH_MODE_ON;
            binding.btnFlash.setText("Flash: ON");
        } else if (modoFlash == ImageCapture.FLASH_MODE_ON) {
            modoFlash = ImageCapture.FLASH_MODE_OFF;
            binding.btnFlash.setText("Flash: OFF");
        } else {
            modoFlash = ImageCapture.FLASH_MODE_AUTO;
            binding.btnFlash.setText("Flash: AUTO");
        }

        if (imageCapture != null) {
            imageCapture.setFlashMode(modoFlash);
        }
    }

    private void iniciarCamara() {
        ListenableFuture<ProcessCameraProvider> futuro = ProcessCameraProvider.getInstance(this);
        futuro.addListener(() -> {
            try {
                ProcessCameraProvider proveedor = futuro.get();

                Preview preview = new Preview.Builder().build();
                preview.setSurfaceProvider(binding.viewFinder.getSurfaceProvider());

                imageCapture = new ImageCapture.Builder()
                        .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                        .setFlashMode(modoFlash)
                        .build();

                proveedor.unbindAll();
                proveedor.bindToLifecycle(this, selectorCamara, preview, imageCapture);
                String lado = (selectorCamara == CameraSelector.DEFAULT_BACK_CAMERA) ? "trasera" : "frontal";
                binding.txtEstado.setText(getString(R.string.camara_lista) + " (" + lado + ")");
                Log.d(TAG, "Cámara iniciada: " + lado);
            } catch (Exception e) {
                Log.e(TAG, "No se pudo abrir la cámara", e);
                binding.txtEstado.setText(R.string.camara_error);
            }
        }, ContextCompat.getMainExecutor(this));
    }

    private void hacerFoto() {
        if (imageCapture == null) return;

        File carpeta = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        String nombre = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
        File archivo = new File(carpeta, "UD3_" + nombre + ".jpg");
        ImageCapture.OutputFileOptions opciones = new ImageCapture.OutputFileOptions.Builder(archivo).build();

        imageCapture.takePicture(opciones, ContextCompat.getMainExecutor(this),
                new ImageCapture.OnImageSavedCallback() {
                    @Override
                    public void onImageSaved(@NonNull ImageCapture.OutputFileResults resultado) {
                        ultimaFoto = archivo;
                        long kb = archivo.length() / 1024;
                        binding.imgMiniatura.setImageURI(Uri.fromFile(archivo));
                        binding.txtEstado.setText(getString(R.string.foto_guardada, archivo.getName(), kb));
                        Log.d(TAG, "Foto en " + archivo.getAbsolutePath() + " (" + kb + " KB)");
                    }

                    @Override
                    public void onError(@NonNull ImageCaptureException e) {
                        Log.e(TAG, "Error al capturar (código " + e.getImageCaptureError() + ")", e);
                        Toast.makeText(MainActivity.this, R.string.foto_error, Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void mostrarFotoAmpliada(File archivo) {
        ImageView visor = new ImageView(this);
        visor.setImageURI(Uri.fromFile(archivo));
        visor.setAdjustViewBounds(true);

        new AlertDialog.Builder(this)
                .setTitle(archivo.getName())
                .setView(visor)
                .setPositiveButton("Cerrar", null)
                .show();
    }
}