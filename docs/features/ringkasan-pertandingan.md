# Ringkasan pertandingan terakhir

Service mengambil maksimal 20 entri pertama dari `GET /players/{id}/recentMatches` sesuai urutan respons OpenDota. Sampel tersebut dipakai juga oleh [Recent Matches](recent-matches.md). Judul ringkasan memakai jumlah entri aktual.

| Metrik | Perhitungan |
| --- | --- |
| Menang | Jumlah match dengan `(player_slot < 128) == radiant_win` |
| Kalah | Jumlah match dikurangi jumlah menang |
| Win rate | Jumlah menang × 100 ÷ jumlah match |
| Rata-rata K/D/A | Rata-rata kills, deaths, dan assists dihitung masing-masing |

Contoh untuk 12 kemenangan dari 20 match, dashboard menampilkan 12 menang, 8 kalah, dan win rate 60.0%. Win rate serta ketiga rata-rata ditampilkan dengan satu angka desimal. Lebar segmen batang menang dan kalah mengikuti proporsinya.

Jika sampel kosong, hitungan dan rata-rata memakai nol, batang proporsi disembunyikan, dan panel memberi pesan data kosong. Jika permintaan gagal dengan `IllegalStateException`, dashboard juga menampilkan peringatan.

Rujukan kode [PlayerAnalyzerService.java](../../src/main/java/com/dimas/dotaanalyzer/service/PlayerAnalyzerService.java), [RecentMatch.java](../../src/main/java/com/dimas/dotaanalyzer/model/RecentMatch.java), dan [DashboardViewModel.java](../../src/main/java/com/dimas/dotaanalyzer/model/DashboardViewModel.java).
