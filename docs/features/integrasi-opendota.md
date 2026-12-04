# Integrasi OpenDota

`OpenDotaClient` membaca URL dasar dan konfigurasi dari `application.yml`. Default URL dasar adalah `https://api.opendota.com/api`. Variabel lingkungan opsional `OPENDOTA_API_KEY` dikirim sebagai parameter `api_key` jika nilainya terisi setelah dipangkas.

| Data | Endpoint OpenDota | Kunci cache | TTL setelah ditulis | Maksimal entri |
| --- | --- | --- | --- | ---: |
| Profil | `/players/{id}` | Account ID | 10 menit | 500 |
| Pertandingan | `/players/{id}/recentMatches` | Account ID | 5 menit | 500 |
| Teman mabar | `/players/{id}/peers` | Account ID | 10 menit | 500 |
| Metadata hero | `/constants/heroes` | `all` | 24 jam | 10 |

Cache Caffeine berada di memori proses aplikasi. Ketika ada cache hit, data dipakai langsung. Respons kosong yang dikembalikan sebagai koleksi kosong juga dapat tersimpan. Kegagalan yang melempar exception tidak menghasilkan entri cache.

## Timeout, retry, dan dampak ke dashboard

Timeout koneksi default 10 detik dan timeout baca 30 detik. Permintaan data dashboard mengulang HTTP 5xx atau kegagalan koneksi/I/O setelah jeda 750 ms. Konfigurasi default memberi satu retry, sehingga maksimal dua percobaan per panggilan. HTTP 429 langsung menjadi pesan rate limit, sedangkan HTTP 404 menjadi `IllegalArgumentException`.

| Kondisi | Hasil |
| --- | --- |
| Profil gagal atau objek profil tidak lengkap | Analisis berhenti dan halaman menampilkan error |
| Recent matches melempar `IllegalStateException` | Ringkasan dan daftar match memakai data kosong, disertai peringatan |
| Peers melempar `IllegalStateException` | Party Analyzer dan Duo memakai data kosong, disertai peringatan |
| Metadata hero melempar `IllegalStateException` | Match tetap tampil dengan nama fallback hero, disertai peringatan |
| HTTP 404 pada endpoint sekunder | Exception keluar dari penanganan data parsial dan controller menampilkan error halaman |

Tombol “Muat Ulang Data” pada banner peringatan membuka kembali rute pemain. Rute tersebut menggunakan cache yang sama. [Health check](health-check-opendota.md) melakukan permintaan langsung dengan jalur tersendiri.

Rujukan kode [OpenDotaClient.java](../../src/main/java/com/dimas/dotaanalyzer/service/OpenDotaClient.java), [CacheConfig.java](../../src/main/java/com/dimas/dotaanalyzer/config/CacheConfig.java), [RestClientConfig.java](../../src/main/java/com/dimas/dotaanalyzer/config/RestClientConfig.java), dan [application.yml](../../src/main/resources/application.yml).
