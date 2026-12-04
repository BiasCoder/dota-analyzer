# Pencarian pemain

Pemain memasukkan Dota ID (Friend ID) atau SteamID64 numerik pada formulir di header. Landing juga menyediakan tautan contoh untuk Arteezy, Miracle-, dan Dendi.

| Permintaan | Perilaku |
| --- | --- |
| `GET /` dengan parameter kosong atau hanya spasi | Render landing dan akun contoh |
| `GET /?accountId=86745912` | Redirect ke `/player/86745912` |
| `GET /?accountId=76561198047011640` | Konversi SteamID64 lalu redirect ke `/player/86745912` |
| Input nonnumerik, nol, atau di luar rentang | Render landing dengan pesan validasi dan nilai input |
| `GET /player/{accountId}` dengan ID positif | Muat tab Profil pemain dan isi kembali kolom pencarian |
| `GET /player/{accountId}` dengan ID numerik nol atau negatif | Render landing dengan pesan ID tidak valid |

Tautan nama teman mabar dan Duo membuka tab Party Analyzer pemain yang dipilih di `/player/{accountId}/party`. Saat formulir dikirim atau tautan pemain bertanda `data-player-link` diklik, JavaScript menampilkan banner loading, mengganti teks tombol menjadi “Memuat...”, dan menonaktifkan tombol sampai event `pageshow`. Pesan kegagalan server muncul pada panel `role="alert"`.

Formulir mengirim input sebagai teks. Server memangkas spasi di tepi, memvalidasi digit desimal, dan membaca nilainya sebagai Java `long`. Dota ID 1–4294967295 dipakai langsung. Untuk SteamID64 akun pemain dalam rentang 76561197960265729–76561202255233023, server mengurangi 76561197960265728 untuk memperoleh Dota ID. Konversi berjalan lokal tanpa panggilan ke Steam. Angka yang melebihi kapasitas `long` ditampilkan kembali dengan pesan validasi.

Rute `/player/{accountId}` menggunakan Dota ID. Path yang gagal dikonversi ke `long` ditangani oleh binding Spring sebelum metode dashboard dijalankan.

Rujukan kode [DashboardController.java](../../src/main/java/com/dimas/dotaanalyzer/controller/DashboardController.java) dan [dashboard.html](../../src/main/resources/templates/dashboard.html).
