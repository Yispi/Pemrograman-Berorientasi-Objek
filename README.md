# BaseNou Arena - Sistem Manajemen Rental PS

Aplikasi console Java untuk UAS Praktikum Pemrograman Berbasis Objek.

## Cara menjalankan (JDK 11 atau lebih baru)

```
mkdir out
javac -d out src/*.java
java -cp out Main
```

## Struktur class

| Kelompok | Class |
|---|---|
| Abstract class + inheritance | `Konsol` -> `PS3`, `PS4`, `PS5` |
| Interface (Strategy) | `Pembayaran` -> `Tunai`, `EWallet`, `QRIS` |
| Interface (Strategy + Null Object) | `Diskon` -> `BonusJamMain`, `TanpaDiskon` |
| Domain | `Pelanggan`, `SesiRental`, `Reservasi`, `Transaksi` |
| Pengelola | `BaseNouArena` (Singleton, hanya logika), `Operator` (default "Kasir"), `Main` (menu console) |
| Enum | `StatusUnit`, `StatusSesi`, `StatusReservasi`, `JenisTransaksi` |
| Pendukung | `ConsoleUtil` (input console dan format rupiah/jam) |

## Aturan bisnis

- Tarif per jam: PS3 Rp5.000, PS4 Rp8.000, PS5 Rp12.000.
- Bonus: setiap kelipatan 4 jam dibayar mendapat 1 jam gratis (7 jam dibayar = bonus 1, 8 jam = bonus 2).
- Reservasi dibayar penuh di muka; batal = refund 50%.
- Bentrok jadwal dicek dengan total main (jam dibayar + bonus). Perpanjangan ditolak bila unit sudah dipesan.
- Sesi dimulai pada jam lokal saat ini; pelanggan hanya dicatat namanya.
- Jam operasional dihitung dalam satu hari (sesi tidak boleh melewati pukul 24:00).

## Skenario uji

| No | Skenario | Hasil yang diharapkan |
|---|---|---|
| 1 | Sesi 4 jam PS3 (jam mulai = jam lokal saat ini, misal 14:00) | Bonus 1 jam, total main 5 jam (14:00-19:00) |
| 2 | Perpanjang +1 jam | Dibayar 5 jam, bonus tetap 1, selesai 20:00 |
| 3 | Reservasi unit yang sama pukul 19:00 | Ditolak, unit dipakai sesi sampai 20:00 |
| 4 | Reservasi pukul 20:00, lalu perpanjang sesi | Perpanjangan ditolak, unit dipesan pukul 20:00 |
| 5 | Bayar tunai kurang dari tagihan | Ditolak, bisa ulang input |
| 6 | Check-in reservasi lalu akhiri sesi | Tagihan Rp0 (sudah lunas) |
| 7 | Reservasi 8 jam PS5, batal | Refund 50% = Rp48.000 dari Rp96.000 |
| 8 | Matikan promo lalu buat sesi 4 jam | Bonus 0 (TanpaDiskon) |

##LINK Youtube
https://youtu.be/fIto9IJBvOw
