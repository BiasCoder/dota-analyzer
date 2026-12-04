# Best Duo dan Cursed Duo

Kandidat diambil dari seluruh respons `GET /players/{id}/peers` dengan minimal 5 game bersama. Karena batas Top 15 berlaku hanya pada [Party Analyzer](party-analyzer.md), peer di luar daftar itu tetap bisa muncul pada kartu Duo.

| Kandidat | Best Duo | Cursed Duo |
| --- | --- | --- |
| 0 | Kosong | Kosong |
| 1 | Peer ditampilkan jika win rate ≥ 50% | Peer ditampilkan jika win rate < 50% |
| 2 atau lebih | Win rate tertinggi, lalu game bersama terbanyak | Win rate terendah setelah mengecualikan ID Best Duo, lalu game bersama terbanyak |

Untuk dua kandidat atau lebih, pemilihan memakai posisi tertinggi dan terendah dalam kelompok. Cursed Duo bisa punya win rate di atas 50% jika seluruh kandidat berada di atas angka itu. Jika win rate dan jumlah game sama, comparator Duo tidak memakai `account_id` sebagai pembeda tambahan.

Setiap kartu terisi menampilkan nama yang terhubung ke dashboard peer, avatar jika tersedia, win rate, jumlah game bersama, menang, dan kalah. Kartu tanpa hasil menampilkan pesan kosong.

Rujukan kode [PlayerAnalyzerService.java](../../src/main/java/com/dimas/dotaanalyzer/service/PlayerAnalyzerService.java), [PeerStat.java](../../src/main/java/com/dimas/dotaanalyzer/model/PeerStat.java), dan [dashboard.html](../../src/main/resources/templates/dashboard.html).
