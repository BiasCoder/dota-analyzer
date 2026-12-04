# Recent Matches

Daftar memakai maksimal 20 pertandingan dari sampel yang sama dengan [ringkasan](ringkasan-pertandingan.md). Setiap entri menampilkan hero, waktu mulai, hasil, K/D/A, rasio KDA, GPM/XPM, durasi, party size, dan Match ID yang membuka halaman pertandingan OpenDota.

| Tampilan | Aturan |
| --- | --- |
| Menang atau kalah | Slot di bawah 128 berarti Radiant. Pemain menang jika sisinya sama dengan sisi pemenang. |
| Rasio KDA | `(kills + assists) / max(deaths, 1)`, dengan dua angka desimal |
| Durasi | Detik dari API diformat menjadi `menit:detik` |
| Waktu mulai | Unix timestamp dalam detik, diformat `dd MMM yyyy, HH:mm` dengan locale Inggris dan zona waktu bawaan server. Nilai nonpositif memakai `-`. |
| Party size | Null atau nonpositif memakai `-`, 1 menjadi “Solo”, dan nilai lebih besar menjadi “Party (N)”. |
| Hero | `hero_id` dipetakan ke `localized_name` dan gambar `img` dari `/constants/heroes`. Path gambar relatif memakai CDN Steam. ID yang belum dikenal tampil sebagai “Hero #ID” tanpa gambar. |

Daftar tampil sebagai kartu satu kolom di ponsel, kartu dua kolom di tablet, dan tabel mulai breakpoint `lg` (1024 px). Jika daftar kosong, panel menampilkan pesan histori belum tersedia. Gangguan metadata hero yang ditangani tetap memungkinkan daftar match tampil dengan fallback.

Rujukan kode [RecentMatch.java](../../src/main/java/com/dimas/dotaanalyzer/model/RecentMatch.java), [HeroInfo.java](../../src/main/java/com/dimas/dotaanalyzer/model/HeroInfo.java), [DashboardViewModel.java](../../src/main/java/com/dimas/dotaanalyzer/model/DashboardViewModel.java), dan [dashboard.html](../../src/main/resources/templates/dashboard.html).
