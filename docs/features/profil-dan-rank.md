# Profil pemain dan rank

Pencarian membuka tab Profil di `/player/{accountId}`. Tab Party Analyzer tersedia di `/player/{accountId}/party`.

Tab Profil menampilkan win rate dari `/players/{id}/wl` dan hero yang paling sering dimainkan dari `/players/{id}/heroes`, sesuai riwayat yang tercatat di OpenDota. Jika jumlah pertandingan hero tertinggi seri, semua hero yang seri ditampilkan. Statistik yang gagal dimuat menampilkan status pada bagiannya, sementara identitas pemain tetap terlihat. MVP menampilkan status belum tersedia dan Rampage menunggu sumber yang terverifikasi.

Dashboard meminta `GET /players/{id}` dari OpenDota sebagai langkah pertama. Respons harus memuat objek `profile` dengan `account_id`. Jika data profil tidak lengkap atau permintaan profil gagal, controller menampilkan landing dengan pesan kegagalan.

Kartu profil menampilkan nama pemain, avatar, rank, ID yang dicari, dan tautan profil OpenDota. Nama kosong memakai “Unknown Player”. Jika `avatarfull` null, kartu memakai karakter pertama nama tampilan. Tautan Steam muncul jika `profileurl` tersedia dan bernilai non-null.

## Konversi rank

Pembagian bulat `rank_tier / 10` menentukan medali, dan `rank_tier % 10` menentukan bintang. Urutan kode medali 1–8 adalah Herald, Guardian, Crusader, Archon, Legend, Ancient, Divine, dan Immortal. Contohnya, `64` menjadi “Ancient 4”. Sisa positif ditambahkan sebagai bintang untuk jalur non-Immortal. Tier null atau nonpositif menghasilkan “Uncalibrated”. Kode medali di luar 1–8 memakai label dasar “Uncalibrated”.

Immortal memakai `leaderboard_rank` jika tersedia, misalnya “Immortal #5”. Jika field itu null, labelnya “Immortal”.

Rujukan kode [PlayerProfile.java](../../src/main/java/com/dimas/dotaanalyzer/model/PlayerProfile.java), [PlayerAnalyzerService.java](../../src/main/java/com/dimas/dotaanalyzer/service/PlayerAnalyzerService.java), dan [dashboard.html](../../src/main/resources/templates/dashboard.html).
