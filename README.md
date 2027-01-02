# GBC Neural Remaster

Android Game Boy / Game Boy Color emulator integration based on:
- https://github.com/Georg-S/GGBoy-Android
- https://github.com/Georg-S/GGBoy-Core

The build includes the upstream emulator frontend/core and the uploaded
Java pixel-preserving scaler, enhancement-mode enum, and temporal
scene-change gate when those files are present.

Important: the Java scaler and frame gate are foundational image
processing utilities, not neural AI inference. ONNX Runtime, Qualcomm
QNN HTP execution, an illustration model, motion-compensated temporal
stabilization, and a production GPU renderer are not claimed as complete.
