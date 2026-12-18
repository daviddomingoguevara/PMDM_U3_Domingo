# E4 · Grabadora de notas de voz
# UD3 · E4 · Cámara con CameraX

Aplicación Android en Java basada en `P4_Camara` que implementa la captura de fotografías utilizando la librería **CameraX**, gestionando permisos en tiempo de ejecución, vista previa en tiempo real, cambio entre cámara trasera y frontal, control de flash y almacenamiento propio de la aplicación.

## Funcionalidades implementadas
- **Permiso de cámara en tiempo de ejecución:** Solicitud moderna mediante `ActivityResultContracts.RequestPermission`. Si se deniega, la aplicación muestra el estado correspondiente y permite volver a solicitarlo al pulsar el botón de captura.
- **Vista previa (`Preview`):** Renderizado fluido de la imagen de la cámara en un `PreviewView` vinculado automáticamente al ciclo de vida de la actividad (`bindToLifecycle`).
- **Captura de fotografías (`ImageCapture`):** Guardado de imágenes en formato `.jpg` con marca de tiempo en el directorio propio de la app (`getExternalFilesDir(Environment.DIRECTORY_PICTURES)`), sin necesidad de permisos de almacenamiento adicionales.
- **Cambio de cámara (trasera ↔ frontal):** Botón para alternar entre `CameraSelector.DEFAULT_BACK_CAMERA` y `CameraSelector.DEFAULT_FRONT_CAMERA`, desvinculando previamente los casos de uso (`unbindAll()`) y volviendo a enlazar la cámara seleccionada.
- **Control de flash:** Botón cíclico que alterna entre `FLASH_MODE_AUTO`, `FLASH_MODE_ON` y `FLASH_MODE_OFF`.
- **Miniatura y visor ampliado:** Tras hacer una foto, se actualiza la miniatura (`ImageView`) junto con el nombre y tamaño del archivo en KB. Al pulsar la miniatura se abre un diálogo (`AlertDialog`) con la foto en grande.

## Arquitectura y funcionamiento
- **Casos de uso de CameraX:** Se combinan `Preview` (para mostrar lo que ve el sensor) e `ImageCapture` (configurado con `CAPTURE_MODE_MINIMIZE_LATENCY` para priorizar la rapidez de disparo).
- **Ciclo de vida:** `ProcessCameraProvider.bindToLifecycle(this, ...)` abre y cierra el hardware de la cámara siguiendo el estado de `MainActivity`, evitando fugas de recursos y conflictos con otras apps.
- **Pruebas en emulador:** Probado con la cámara virtual del emulador (`VirtualScene` / `Emulated`) para validar tanto la cámara trasera como la frontal.

## Ejemplo de Logcat (`tag:E4`)
```text
Permiso de cámara concedido: true
Cámara iniciada: trasera
Foto en /storage/emulated/0/Android/data/es.prometeo.pmdm.ud3.p4/files/Pictures/UD3_20261218_141530.jpg (42 KB)
Cámara iniciada: frontal