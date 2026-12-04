# Rencana pengembangan Dota Analyzer

Tujuan rilis pertama adalah membuat satu halaman pemain dengan dua tab yang dapat dibagikan melalui URL. Profil menjawab “bagaimana performa akun ini sepanjang riwayat yang tercatat?”, sementara Party Analyzer mempertahankan analisis pertandingan terakhir dan teman mabar. Fitur berikutnya dapat ditambahkan sebagai tab ketika siap digunakan.

## Navigasi dan kompatibilitas

| Aksi | Tujuan |
| --- | --- |
| Buka `/` | Landing Dota Analyzer dengan satu kolom pencarian Dota ID atau SteamID64 |
| Cari akun | Gunakan konversi SteamID64 yang ada, lalu redirect ke `/player/{dotaId}` sebagai tab Profil |
| Buka Party Analyzer | `/player/{dotaId}/party` untuk akun yang sama |
| Klik nama peer atau Duo | Buka tab Party Analyzer milik peer, agar pengguna dapat melanjutkan penelusuran teman mabar |
| Buka bookmark lama `/player/{dotaId}` | Akun tetap dapat dibuka. Tampilan awal menjadi Profil dan analisis lama berjarak satu klik. |

Gunakan tautan HTML biasa dalam elemen navigasi dengan penanda halaman aktif `aria-current="page"`. URL masing-masing tab mendukung refresh, tombol kembali, dan buka di tab baru. Pencarian akun baru selalu membuka Profil. Gunakan nama Dota Analyzer pada judul halaman, header, dan landing. Pertahankan “Party Analyzer” sebagai nama fitur.

## Isi tab Profil

| Item dari sketsa | Sumber dan pengolahan | Jika data terbatas |
| --- | --- | --- |
| Foto dan nickname | Pakai kembali `PlayerProfile` dari `/players/{id}`. Gunakan rank dan tautan profil yang sudah tersedia di kartu identitas. | Avatar memakai inisial dan nama kosong mengikuti fallback yang sudah ada. |
| Win rate | Ambil `win` dan `lose` dari `/players/{id}/wl` tanpa filter tanggal. Hitung `100 × win / (win + lose)` dan tampilkan jumlah menang dan kalah agar konteksnya jelas. | Total nol menampilkan “Belum ada pertandingan”. Jika endpoint gagal, tampilkan “Data belum tersedia” pada bagian ini. |
| MVP | Usulan definisi adalah jumlah pertandingan saat pemain menerima penghargaan MVP resmi di dalam game. Verifikasi apakah penyedia data menyediakan jumlah tersebut atau penghargaan per match dengan cakupan yang jelas. | Tampilkan “Data MVP belum tersedia” hingga sumber dan cakupan terverifikasi. KDA tertinggi tidak cukup untuk menyimpulkan pemain menerima MVP. |
| Jumlah Rampage | Cari sumber yang mencatat jumlah kejadian Rampage pemain. Jika hanya ada data dari replay terurai, validasi dengan match yang diketahui sebelum membuat agregat. Satu match dapat menyumbang beberapa kejadian. | Jika cakupan parsial, beri label “Rampage pada N match terurai”. Jika sumber belum terbukti, sembunyikan metrik sesuai sketsa. |
| Hero paling sering dimainkan | Ambil `/players/{id}/heroes` tanpa filter tanggal. Pilih entri dengan `games > 0` dan jumlah `games` terbesar. Cocokkan `hero_id` dengan metadata hero yang sudah di-cache. Jika seri, tampilkan semua pemimpin beserta jumlah match masing-masing. | Data kosong menampilkan “Belum ada riwayat hero”. Metadata hero yang hilang memakai “Hero #ID”. |

Gunakan keterangan “berdasarkan riwayat yang tercatat di OpenDota” untuk statistik sepanjang riwayat. Ringkasan 20 pertandingan tetap memiliki periode dan label sendiri di Party Analyzer. Respons API langsung belum berhasil diverifikasi saat penyusunan rencana. Kontrak field dan cakupan data perlu diuji pada langkah pertama.

## Urutan implementasi

1. **Verifikasi sumber data.** Periksa contoh respons profil, win/loss, dan hero dari akun publik serta akun dengan riwayat minim. Simpan fixture kecil untuk tes. Untuk MVP dan Rampage, catat sumber, arti field, unit hitung, dan cakupan. Bila memerlukan satu permintaan detail untuk setiap match, tunda agregasi tersebut agar pembukaan Profil tetap ringan.
2. **Pisahkan navigasi dan tampilan.** Di `DashboardController`, pertahankan normalisasi ID di titik pencarian, arahkan rute akun utama ke Profil, dan tambahkan rute Party. Ekstrak formulir pencarian, kartu identitas, dan navigasi bersama menjadi fragmen Thymeleaf. Pindahkan tampilan analisis lama sambil mempertahankan perubahan yang sedang dikerjakan di `dashboard.html`.
3. **Bangun alur data Profil.** Tambahkan DTO win/loss dan statistik hero ke `OpenDotaClient`, lalu susun view model khusus Profil melalui service. Gunakan cache profil dan hero yang sudah ada. Usulan TTL awal win/loss dan hero pemain adalah 10 menit per Dota ID. Panggil hanya endpoint yang diperlukan tab aktif. Kegagalan satu sumber statistik menampilkan peringatan di panel terkait.
4. **Pertahankan alur Party Analyzer.** Gunakan `PlayerAnalyzerService` untuk rute Party. Verifikasi ringkasan, Recent Matches, Top 15 peers, Best/Cursed Duo, tautan detail, dan peringatan data parsial. Sesuaikan tautan “Muat Ulang Data” agar kembali ke tab yang sama.
5. **Uji dan dokumentasikan.** Tambahkan tes perhitungan dan MockMvc untuk kedua rute. Perbarui README dan dokumentasi fitur. Uji navigasi keyboard, tampilan ponsel, klik peer, refresh, dan tombol kembali. Tambahkan menu berikutnya melalui rute dan template sendiri setelah fiturnya tersedia.

## Kriteria rilis

- Pencarian kedua format ID membuka Profil akun yang sama. Klik tab mempertahankan Dota ID.
- Fixture 3 menang dan 1 kalah menampilkan 75,0% secara numerik. Nol pertandingan, nol kemenangan dari sejumlah pertandingan, dan kegagalan API menghasilkan tampilan yang berbeda.
- Hero favorit ditentukan dari seluruh agregat hero pemain. Tes mencakup urutan respons acak, seri, data kosong, dan metadata hero yang hilang.
- Tab Profil dapat dimuat tanpa endpoint peers atau recent matches. Tab Party dapat dimuat tanpa endpoint win/loss dan hero pemain.
- Semua fitur Party sebelumnya lolos uji regresi, termasuk ketika salah satu endpoint sekunder gagal. MVP dan Rampage memiliki perilaku yang jelas saat sumbernya belum tersedia.

Rujukan: [alur fitur saat ini](features/README.md), [integrasi OpenDota](features/integrasi-opendota.md), [dokumentasi API OpenDota](https://docs.opendota.com/), dan [referensi endpoint pemain](https://github.com/kshammer/opendota_client/blob/main/docs/PlayersApi.md).
