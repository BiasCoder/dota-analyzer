# Party Analyzer

Service memakai `GET /players/{id}/peers` dari OpenDota. Data berasal dari agregat peers yang dikirim API. Daftar pertandingan terbaru punya sampel tersendiri.

1. Pilih peer dengan `with_games > 0`.
2. Urutkan berdasarkan jumlah game bersama terbesar.
3. Jika jumlah game sama, dahulukan win rate tertinggi. Jika masih sama, dahulukan `account_id` terkecil.
4. Tampilkan maksimal 15 peer.

Tiap entri memuat posisi, nama, avatar jika tersedia, dan jumlah game bersama. Kemenangan berasal dari `with_win`, kekalahan adalah `max(0, with_games - with_win)`, dan win rate adalah `with_win × 100 / with_games` yang ditampilkan dengan satu angka desimal. Nama kosong memakai “Player #ID”. Klik nama untuk membuka dashboard peer.

Daftar berupa kartu di ponsel dan tabel mulai breakpoint `md` (768 px). Jika respons kosong atau semua peer punya nol game bersama, panel menampilkan pesan data kosong. Gangguan peers yang ditangani membuat panel ini dan [kartu Duo](best-cursed-duo.md) kosong dengan peringatan di dashboard.

Rujukan kode [PeerStat.java](../../src/main/java/com/dimas/dotaanalyzer/model/PeerStat.java), [PlayerAnalyzerService.java](../../src/main/java/com/dimas/dotaanalyzer/service/PlayerAnalyzerService.java), dan [dashboard.html](../../src/main/resources/templates/dashboard.html).
