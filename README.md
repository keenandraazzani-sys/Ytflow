# YTFlow (Fabric 26.3)

Tekan **Y** di dalam game -> layar YouTube terbuka. Cari tutorial, tonton, tekan ESC untuk kembali main.

## Syarat
- Java 25, Gradle 9.6+, Loom 1.17
- Mod MCEF untuk 26.3 (player juga harus memasangnya)
- Fabric API 0.162.0+26.3

## Build
./gradlew build   -> hasil di build/libs/

## Yang HARUS kamu cek (belum bisa saya uji)
1. gradle.properties: isi mcef_version dengan versi MCEF yang mendukung 26.3.
2. BrowserDraw.draw(): isi kode gambar tekstur sesuai API MCEF/26.3.
3. Nama class/method Minecraft 26.3 bisa sedikit beda; perbaiki sesuai error compile.
