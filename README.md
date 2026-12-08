# Tata Bike Designer

Aplikasi Android untuk merancang sepeda 3D dengan pendekatan hybrid CAD dan freeform modeling.

## Rencana pengembangan

- Workspace CAD profesional yang adaptif untuk ponsel dan tablet.
- Model rangka sepeda parametrik dengan ukuran dalam mm.
- Kamera 3D: orbit 360°, pan, dan zoom.
- Komponen sepeda yang dapat dipilih dan disesuaikan.
- Material rangka: Hi-ten steel, chromoly, aluminium, carbon fiber, dan titanium.
- Tampilan blueprint, dimensi, serta estimasi berat.
- Penyimpanan proyek offline.
- Ekspor gambar, PDF, GLB/GLTF, dan daftar material.

## Teknologi awal

- Kotlin + Android
- Jetpack Compose untuk antarmuka
- OpenGL ES sebagai fondasi viewport 3D awal; dapat ditingkatkan ke Filament pada tahap berikutnya.
- GitHub Actions untuk build APK otomatis.

## Build

Workflow GitHub Actions akan menjalankan build debug dan mengunggah APK sebagai artifact.
