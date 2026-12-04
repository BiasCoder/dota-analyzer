# Health check OpenDota

`GET /api/health/opendota` menguji koneksi server aplikasi ke satu endpoint OpenDota. Pemeriksaan ini tersedia sebagai API JSON. Setiap permintaan memanggil OpenDota langsung tanpa melalui cache atau loop retry pengambilan data dashboard.

| Parameter | Endpoint yang diperiksa |
| --- | --- |
| `accountId` tidak diberikan atau ≤ 0 | `/status`, apa pun nilai `endpoint` |
| ID positif dan `endpoint=profile` | `/players/{id}` |
| ID positif dan `endpoint=peers` | `/players/{id}/peers` |
| ID positif dan `endpoint` kosong atau nilai lain | `/players/{id}/recentMatches` |

Parameter `endpoint` dipangkas dan dikonversi ke huruf kecil. Parameter `accountId` terikat ke `Long`. Input yang gagal dikonversi ditolak oleh binding Spring.

Contoh pemeriksaan dari PowerShell atau terminal lokal saat aplikasi berjalan.

```sh
curl.exe "http://localhost:8080/api/health/opendota?accountId=86745912&endpoint=peers"
```

| Field JSON | Arti |
| --- | --- |
| `status` | `UP` atau `DOWN` |
| `baseUrl` dan `testedEndpoint` | URL dasar OpenDota dan path yang diuji |
| `httpStatus` | Kode HTTP dari OpenDota, atau null jika permintaan gagal tanpa kode respons |
| `latencyMs` | Waktu panggilan dalam milidetik yang diukur oleh aplikasi |
| `checkedAt` | Timestamp saat pemeriksaan dimulai |
| `message` | Keterangan sukses atau kegagalan |

Aplikasi mengembalikan HTTP 200 untuk `UP` dan HTTP 503 untuk `DOWN`. Pemeriksaan membaca body sebagai teks dan menilai keberhasilan panggilan HTTP. Isi JSON OpenDota tidak divalidasi sebagai model data dashboard.

Rujukan kode [DashboardController.java](../../src/main/java/com/dimas/dotaanalyzer/controller/DashboardController.java), [OpenDotaClient.java](../../src/main/java/com/dimas/dotaanalyzer/service/OpenDotaClient.java), dan [ApiHealthStatus.java](../../src/main/java/com/dimas/dotaanalyzer/model/ApiHealthStatus.java).
