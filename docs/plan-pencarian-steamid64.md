# Rencana pencarian dengan Dota ID dan SteamID64

Targetnya satu kolom pencarian untuk dua format numerik. Dalam rencana ini, “ID Steam general” berarti SteamID64 akun pemain, seperti angka di akhir URL Steam Community berbentuk `/profiles/...`. Nama tampilan, nama login, dan URL profil lengkap berada di luar cakupan awal.

## Alur yang diusulkan

1. Formulir tetap mengirim `GET /?accountId=...` sebagai teks. Pangkas spasi di kedua ujung. Pertahankan landing untuk input kosong.
2. Buat parser Java yang menerima digit desimal dan mengembalikan Dota ID sebagai `long`. Tangani kegagalan parsing dan overflow sebagai kesalahan validasi. Lakukan konversi di server agar angka 17 digit tidak kehilangan presisi saat diproses sebagai JavaScript Number.
3. Terapkan aturan berikut berdasarkan nilai numerik. Panjang atau awalan angka saja tidak cukup untuk mengenali akun pemain.

| Nilai masukan | Hasil |
| --- | --- |
| 1 sampai 4294967295 | Gunakan langsung sebagai Dota ID |
| 76561197960265729 sampai 76561202255233023 | Kurangi 76561197960265728, lalu gunakan hasilnya sebagai Dota ID |
| Nilai lain atau teks nonnumerik | Tampilkan pesan validasi dan pertahankan input agar bisa diperbaiki |

4. Di `DashboardController.home`, ganti validasi dan pemanggilan `Long.parseLong` saat ini dengan parser. Arahkan hasil ke `/player/{dotaId}`. Rute dashboard, tautan teman, kunci cache, dan panggilan OpenDota tetap memakai Dota ID. Konversi berlangsung lokal tanpa permintaan tambahan ke Steam.
5. Di `dashboard.html`, perbarui label menjadi “Dota ID atau SteamID64”, beri contoh kedua format, dan sesuaikan petunjuk landing serta pesan error. Bedakan kesalahan format dari profil yang gagal ditemukan di OpenDota.
6. Setelah implementasi lulus pengujian, perbarui README dan dokumentasi fitur pencarian. Jalankan `mvn test` sebelum memasukkan perubahan ke jadwal rilis.

## Kriteria penerimaan

- Uji parser dan rute dengan `86745912` dan `76561198047011640`. Keduanya harus redirect ke `/player/86745912`.
- Uji nilai minimum dan maksimum pada kedua rentang. SteamID64 paling kecil yang diterima menghasilkan 1 dan yang terbesar menghasilkan 4294967295.
- Uji nol, negatif, huruf, angka di celah kedua rentang, nilai dasar SteamID64, batas atas ditambah satu, dan angka yang melampaui kapasitas long. Formulir harus menampilkan pesan validasi tanpa menghubungi OpenDota atau menghasilkan HTTP 500.
- Uji input dengan spasi di tepi serta input kosong. Periksa kembali tautan contoh akun dan navigasi peer melalui dashboard.

[Implementasi pencarian saat ini](features/pencarian-pemain.md) · [Referensi konversi SteamID64](https://steamid.one/convert/steamid64-to-accountid)
