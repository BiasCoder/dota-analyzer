# Timeline rilis publik Dota Party Analyzer

**Target 5–11 Desember 2026 (WIB).** Asumsi satu pengembang, sekitar 1–2 jam per hari, untuk merilis dashboard yang sudah ada. Hasil akhir berupa URL HTTPS yang bisa dibuka tanpa login dan dibagikan ke teman mabar.

## Pilihan hosting

Mulai dengan **Render Free Web Service melalui Docker**. Proyek sudah memakai Java 17, Spring Boot, dan Thymeleaf. Satu proses JVM melayani seluruh halaman, OpenDota memasok data, dan cache Caffeine berada di memori. Arsitektur ini cukup dengan satu container tanpa database. Render menyediakan subdomain sehingga biaya awal hosting dan domain bisa USD 0. Vercel Functions tidak menyediakan runtime Java resmi untuk menjalankan aplikasi ini secara langsung.

Pada Render Free, layanan tidur setelah 15 menit tanpa trafik dan biasanya memerlukan sekitar satu menit untuk aktif kembali. Cache aplikasi juga perlu diisi kembali setelah proses dimulai ulang. Jika waktu tunggu ini mengganggu pengguna, pertimbangkan Render Starter sekitar USD 7/bulan untuk satu instance, sebelum pajak atau biaya penggunaan tambahan. Periksa biaya saat memilih paket.

Sumber hosting — [Render Free](https://render.com/docs/free), [Docker di Render](https://render.com/docs/docker), [harga Render](https://render.com/pricing), dan [runtime Vercel](https://vercel.com/docs/functions/runtimes).

## Jadwal kerja

| Tanggal | Langkah | Kriteria selesai |
| --- | --- | --- |
| 5 Des · Baseline | Jalankan `mvn test` dan `mvn spring-boot:run`. Buka landing, cari satu akun publik, lalu klik nama peer. Catat commit dan hasilnya sebagai pembanding. | Tes lulus dan alur pencarian sampai dashboard peer bisa diulang. |
| 6 Des · Container | Buat Dockerfile multistage dengan Maven + JDK 17 untuk build dan JRE 17 untuk menjalankan JAR. Ubah port menjadi `${PORT:8080}` di konfigurasi Spring. Build image, jalankan dengan `PORT=10000` dan petakan port tersebut. | Landing bisa dibuka dari container pada port 10000 dan dari aplikasi lokal pada port default 8080. |
| 7 Des · Deploy percobaan | Hubungkan repo ke Render, pilih Web Service, runtime Docker dan instance Free. Gunakan `/` sebagai health check agar pemeriksaan hosting tidak bergantung pada OpenDota. Deploy commit yang sudah diuji. | URL HTTPS membuka landing dan pencarian akun contoh berhasil dari jaringan luar. |
| 8 Des · Ketahanan | Periksa input kosong, huruf, nol, dan angka di luar rentang long. Tangani overflow yang saat ini dapat lolos validasi digit. Uji profil hilang, peers gagal, dan HTTP 429 dengan mock. Periksa log agar URL berisi API key tidak tercetak jika kelak memakai key. | Input salah mendapat pesan yang dapat ditindaklanjuti. Gangguan peers tetap menyisakan profil dan match, serta menampilkan peringatan. |
| 9 Des · Uji hosting nyata | Dari ponsel, buka URL setelah idle lebih dari 15 menit. Catat waktu landing dan pencarian pertama secara terpisah. Ulangi pencarian akun yang sama saat cache masih aktif. Periksa penggunaan memori, restart, dan timeout di Render. | Ada catatan waktu dingin dan hangat, hasil pencarian nyata, serta keputusan apakah Free memadai. |
| 10 Des · Uji teman mabar | Bagikan URL percobaan ke 2–3 teman. Minta mereka mencari Friend ID sendiri, membaca hasil Duo, dan membuka detail match. Siapkan commit rilis, catat commit deploy terakhir yang lolos, lalu uji deploy ulang commit itu sebagai latihan rollback. | Kendala yang memblokir pencarian atau navigasi sudah diperbaiki dan tersedia versi yang bisa dipulihkan. |
| 11 Des · Rilis publik | Jalankan tes, deploy commit final, lalu cek landing, akun publik, tautan peer dan match lewat jendela privat. Tambahkan URL ke README, beri tag versi, dan bagikan URL setelah pemeriksaan lulus. Pantau log pada jam pertama. | URL publik dapat dipakai tanpa login, hasil pencarian tampil, dan commit yang sedang tayang tercatat. |

## Keputusan saat rilis

- **Publikasikan** jika pencarian nyata berhasil, tampilan ponsel terbaca, dan cold start dapat diterima untuk pengguna awal.
- **Jika pencarian gagal**, cek landing lalu panggil `/api/health/opendota?accountId=86745912&endpoint=profile` untuk membedakan masalah aplikasi dari masalah koneksi ke OpenDota. Untuk HTTP 429, tunggu sebelum menguji kembali. Retry berulang ikut memakai kuota.
- **Jika deploy baru merusak alur yang sebelumnya berhasil**, deploy kembali commit yang telah diuji pada hari keenam dan ulangi pencarian dari URL publik sebelum membagikannya.

[Dokumentasi fitur dan alur aplikasi](features/README.md)
