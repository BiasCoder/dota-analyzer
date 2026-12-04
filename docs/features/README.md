# Dokumentasi fitur Dota Party Analyzer

Dokumentasi ini mengikuti implementasi Spring MVC dan Thymeleaf di repositori. Browser menerima HTML dashboard dari server. Endpoint diagnostik menyajikan JSON secara terpisah.

| Fitur | Cakupan |
| --- | --- |
| [Pencarian pemain](pencarian-pemain.md) | Landing, validasi Steam32 Account ID, dan navigasi |
| [Profil dan rank](profil-dan-rank.md) | Data profil, avatar, tautan, dan konversi rank |
| [Ringkasan pertandingan](ringkasan-pertandingan.md) | Menang, kalah, win rate, dan rata-rata K/D/A |
| [Recent Matches](recent-matches.md) | Statistik per match, hero, durasi, dan party size |
| [Party Analyzer](party-analyzer.md) | Top 15 teman mabar dan pengurutan |
| [Best Duo dan Cursed Duo](best-cursed-duo.md) | Syarat dan aturan pemilihan |
| [Integrasi OpenDota](integrasi-opendota.md) | Cache, retry, dan penanganan gangguan |
| [Health check OpenDota](health-check-opendota.md) | Endpoint diagnostik, parameter, dan respons |

## Alur dashboard

```mermaid
flowchart TD
    A["Landing atau tautan pemain"] --> B["DashboardController"]
    B --> C["Ambil dan validasi profil"]
    C -->|Profil gagal| D["Landing dengan pesan error"]
    C -->|Profil valid| E["Ambil recent matches"]
    E --> F["Ambil peers"]
    F --> G["Ambil metadata hero"]
    G --> H["Hitung statistik dan susun DashboardViewModel"]
    H --> I["Render dashboard.html"]
```

Saat pencarian dari formulir lolos validasi, browser diarahkan ke halaman pemain sebelum analisis berjalan. Pengambilan data dilakukan berurutan. Untuk kegagalan data sekunder yang ditangani, alur berlanjut dengan data kosong dan peringatan. Bagian Party Analyzer dan Duo memakai respons peers yang sama, sedangkan ringkasan dan daftar pertandingan memakai sampel recent matches yang sama.

[README proyek](../../README.md) memuat cara menjalankan aplikasi. [DESIGN.md](../../DESIGN.md) memuat panduan desain. [Pengujian yang tersedia](../../src/test/java/com/dimas/dotaanalyzer/DotaAnalyzerApplicationTests.java) memakai mock OpenDota untuk menguji perhitungan, rute, health check, dan penanganan kegagalan peers.
