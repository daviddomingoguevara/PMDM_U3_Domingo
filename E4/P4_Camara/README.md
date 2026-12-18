# Demo P4 · Captura con CameraX

Sesión 4 (15/12).

Permiso de cámara en tiempo de ejecución, vista previa y foto guardada en la carpeta propia de la app.

## Qué remarcar

- Permiso «peligroso»: se declara en el manifiesto **y** se pide en tiempo de ejecución.
- CameraX trabaja con casos de uso (`Preview`, `ImageCapture`, `VideoCapture`, `ImageAnalysis`) ligados al ciclo de vida.
- `getExternalFilesDir()` no necesita permiso de almacenamiento; se borra al desinstalar la app.
- En el emulador la cámara trasera es una escena virtual: sirve para probar.
- Ver la foto: View › Tool Windows › Device Explorer › `/sdcard/Android/data/es.prometeo.pmdm.ud3.p4/files/Pictures`.

## Fuentes oficiales

- [Android Developers · CameraX (visión general)](https://developer.android.com/media/camera/camerax)
- [Android Developers · Codelab: primeros pasos con CameraX](https://developer.android.com/codelabs/camerax-getting-started)
- [Android Developers · CameraX: captura de imágenes](https://developer.android.com/media/camera/camerax/take-photo)
- [Android Developers · Solicitar permisos en tiempo de ejecución](https://developer.android.com/training/permissions/requesting)
- [Android Developers · Almacenamiento específico de la app](https://developer.android.com/training/data-storage/app-specific)
