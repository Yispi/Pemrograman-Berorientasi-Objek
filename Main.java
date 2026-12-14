import java.util.List;

/** Titik masuk aplikasi: menu console BaseNou Arena. Logika ada di BaseNouArena. */
public class Main {

    private static final BaseNouArena arena = BaseNouArena.getInstance();

    public static void main(String[] args) {
        System.out.println("==============================");
        System.out.println("   BaseNou Arena - Rental PS");
        System.out.println("==============================");

        boolean jalan = true;
        while (jalan) {
            tampilkanMenu();
            int pilih = ConsoleUtil.bacaInt("Pilih menu", 0, 9);
            try {
                switch (pilih) {
                    case 1: mulaiSesi(); break;
                    case 2: perpanjangSesi(); break;
                    case 3: akhiriSesi(); break;
                    case 4: buatReservasi(); break;
                    case 5: checkInReservasi(); break;
                    case 6: batalkanReservasi(); break;
                    case 7: lihatStatusUnit(); break;
                    case 8: lihatRiwayat(); break;
                    case 9: aturPromo(); break;
                    default: jalan = false; break;
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Ditolak: " + e.getMessage());
            }
        }
        System.out.println("Terima kasih. Sampai jumpa di BaseNou Arena!");
    }

    private static void tampilkanMenu() {
        System.out.println("\n=== BaseNou Arena ===  (promo: " + arena.getDiskonAktif().getNamaPromo() + ")");
        System.out.println("1. Mulai Sesi");
        System.out.println("2. Perpanjang Sesi");
        System.out.println("3. Akhiri Sesi & Bayar");
        System.out.println("4. Buat Reservasi (bayar penuh di muka)");
        System.out.println("5. Check-in Reservasi");
        System.out.println("6. Batalkan Reservasi (refund 50%)");
        System.out.println("7. Lihat Status Unit");
        System.out.println("8. Riwayat Transaksi");
        System.out.println("9. Atur Promo Bonus");
        System.out.println("0. Keluar");
    }

    // ------------------------------------------------------------------
    // Alur sesi
    // ------------------------------------------------------------------

    private static void mulaiSesi() {
        System.out.println("\n--- Mulai Sesi ---");
        List<Konsol> tersedia = arena.getKonsolTersedia();
        if (tersedia.isEmpty()) {
            System.out.println("Semua unit sedang dipakai.");
            return;
        }
        Pelanggan pelanggan = inputPelanggan();
        Konsol konsol = pilihKonsol(tersedia);
        if (konsol == null) {
            return;
        }
        int durasi = ConsoleUtil.bacaInt("Durasi dibayar (jam)", 1, BaseNouArena.JAM_TUTUP);
        SesiRental sesi = arena.mulaiSesi(pelanggan, konsol, durasi);
        System.out.println("\nSesi " + sesi.getIdSesi() + " dimulai.");
        System.out.println(sesi.buatRincian());
        System.out.println("Promo          : " + arena.getDiskonAktif().getNamaPromo());
    }

    private static void perpanjangSesi() {
        System.out.println("\n--- Perpanjang Sesi ---");
        SesiRental sesi = pilihSesiBerjalan();
        if (sesi == null) {
            return;
        }
        int tambah = ConsoleUtil.bacaInt("Tambah durasi (jam)", 1, BaseNouArena.JAM_TUTUP);
        arena.perpanjangSesi(sesi, tambah);
        System.out.println("\nSesi " + sesi.getIdSesi() + " diperpanjang.");
        System.out.println(sesi.buatRincian());
    }

    private static void akhiriSesi() {
        System.out.println("\n--- Akhiri Sesi & Bayar ---");
        SesiRental sesi = pilihSesiBerjalan();
        if (sesi == null) {
            return;
        }
        double tagihan = arena.hitungTagihan(sesi);
        System.out.println("\nRincian sesi " + sesi.getIdSesi() + ":");
        System.out.println(sesi.buatRincian());
        System.out.println("Tagihan        : " + ConsoleUtil.rupiah(tagihan));

        Pembayaran metode = null;
        if (tagihan > 0) {
            metode = prosesPembayaran(tagihan);
            if (metode == null) {
                System.out.println("Pembayaran dibatalkan. Sesi tetap berjalan.");
                return;
            }
        } else {
            System.out.println("\nSesi sudah lunas lewat reservasi, tidak ada tagihan tambahan.");
        }
        Transaksi t = arena.akhiriSesi(sesi, metode);
        if (t != null) {
            System.out.println();
            t.cetakStruk();
        }
        System.out.println("Sesi " + sesi.getIdSesi() + " selesai. Unit " + sesi.getKonsol().getId() + " tersedia.");
    }

    // ------------------------------------------------------------------
    // Alur reservasi
    // ------------------------------------------------------------------

    private static void buatReservasi() {
        System.out.println("\n--- Buat Reservasi (bayar penuh di muka) ---");
        Pelanggan pelanggan = inputPelanggan();
        Konsol konsol = pilihKonsol(arena.getDaftarKonsol());
        if (konsol == null) {
            return;
        }
        int jamMulai = ConsoleUtil.bacaInt("Jam mulai", 0, 23);
        int durasi = ConsoleUtil.bacaInt("Durasi dibayar (jam)", 1, BaseNouArena.JAM_TUTUP);
        Reservasi reservasi = arena.buatReservasi(pelanggan, konsol, jamMulai, durasi);

        System.out.println("\nRincian reservasi:");
        System.out.println(reservasi.buatRincian());
        System.out.println("Promo          : " + arena.getDiskonAktif().getNamaPromo());
        System.out.println("Total bayar    : " + ConsoleUtil.rupiah(reservasi.getTotalBayar()));

        Pembayaran metode = prosesPembayaran(reservasi.getTotalBayar());
        if (metode == null) {
            System.out.println("Reservasi tidak dibuat karena belum dibayar.");
            return;
        }
        Transaksi t = arena.bayarReservasi(reservasi, metode);
        System.out.println();
        t.cetakStruk();
        System.out.println("Reservasi " + reservasi.getIdReservasi() + " tersimpan (AKTIF).");
    }

    private static void checkInReservasi() {
        System.out.println("\n--- Check-in Reservasi ---");
        Reservasi reservasi = pilihReservasiAktif();
        if (reservasi == null) {
            return;
        }
        SesiRental sesi = arena.checkInReservasi(reservasi);
        System.out.println("\nCheck-in berhasil. Sesi " + sesi.getIdSesi() + " dimulai (jam awal sudah lunas).");
        System.out.println(sesi.buatRincian());
    }

    private static void batalkanReservasi() {
        System.out.println("\n--- Batalkan Reservasi (refund 50%) ---");
        Reservasi reservasi = pilihReservasiAktif();
        if (reservasi == null) {
            return;
        }
        System.out.println("Total dibayar : " + ConsoleUtil.rupiah(reservasi.getTotalBayar()));
        System.out.println("Refund 50%    : " + ConsoleUtil.rupiah(reservasi.hitungRefund()));
        if (!ConsoleUtil.konfirmasi("Lanjutkan pembatalan?")) {
            System.out.println("Pembatalan dibatalkan.");
            return;
        }
        Transaksi t = arena.batalkanReservasi(reservasi);
        System.out.println();
        t.cetakStruk();
        System.out.println("Reservasi dibatalkan. Slot terbuka kembali.");
    }

    // ------------------------------------------------------------------
    // Laporan
    // ------------------------------------------------------------------

    private static void lihatStatusUnit() {
        System.out.println("\n--- Status Unit ---");
        for (Konsol k : arena.getDaftarKonsol()) {
            System.out.printf("%-7s %-14s %9s/jam  %s%n",
                    k.getId(), k.getNama(), ConsoleUtil.rupiah(k.hitungTarifPerJam()), k.getStatus());
            for (SesiRental s : arena.getSesiBerjalan(k)) {
                System.out.println("        Sesi " + s.getIdSesi() + ": " + s.getPelanggan().getNama()
                        + ", " + ConsoleUtil.jam(s.getJamMulai()) + " - " + ConsoleUtil.jam(s.getJamSelesai()));
            }
            for (Reservasi r : arena.getReservasiAktif(k)) {
                System.out.println("        Reservasi " + r.getIdReservasi() + ": " + r.getPelanggan().getNama()
                        + ", " + ConsoleUtil.jam(r.getJamMulai()) + " - " + ConsoleUtil.jam(r.getJamSelesai()));
            }
        }
    }

    private static void lihatRiwayat() {
        System.out.println("\n--- Riwayat Transaksi ---");
        List<Transaksi> riwayat = arena.getRiwayatTransaksi();
        if (riwayat.isEmpty()) {
            System.out.println("Belum ada transaksi.");
            return;
        }
        for (Transaksi t : riwayat) {
            System.out.printf("%s | %-9s | %-4s | %-12s | %-8s | %s%n",
                    t.getIdTransaksi(), t.getJenis(), t.getReferensi(),
                    t.getPelanggan().getNama(), t.getMetodeBayar().getNamaMetode(),
                    ConsoleUtil.rupiah(t.getTotal()));
        }
        System.out.println("Pendapatan bersih: " + ConsoleUtil.rupiah(arena.hitungPendapatanBersih()));
    }

    private static void aturPromo() {
        System.out.println("\n--- Atur Promo ---");
        System.out.println("Promo aktif: " + arena.getDiskonAktif().getNamaPromo());
        System.out.println("1. " + new BonusJamMain().getNamaPromo());
        System.out.println("2. " + new TanpaDiskon().getNamaPromo());
        int pilih = ConsoleUtil.bacaInt("Pilih promo", 1, 2);
        arena.setDiskonAktif(pilih == 1 ? new BonusJamMain() : new TanpaDiskon());
        System.out.println("Promo aktif sekarang: " + arena.getDiskonAktif().getNamaPromo());
    }

    // ------------------------------------------------------------------
    // Helper input dan pemilihan
    // ------------------------------------------------------------------

    private static Pelanggan inputPelanggan() {
        String nama = ConsoleUtil.bacaTeks("Nama pelanggan");
        return arena.daftarkanPelanggan(nama);
    }

    private static Konsol pilihKonsol(List<Konsol> pilihan) {
        System.out.println("Pilih unit:");
        for (int i = 0; i < pilihan.size(); i++) {
            Konsol k = pilihan.get(i);
            System.out.printf("  %d. %-7s %-14s %s/jam  [%s]%n", i + 1, k.getId(), k.getNama(),
                    ConsoleUtil.rupiah(k.hitungTarifPerJam()), k.getStatus());
        }
        int no = ConsoleUtil.bacaInt("Nomor unit (0 = batal)", 0, pilihan.size());
        return no == 0 ? null : pilihan.get(no - 1);
    }

    private static SesiRental pilihSesiBerjalan() {
        List<SesiRental> berjalan = arena.getSesiBerjalan();
        if (berjalan.isEmpty()) {
            System.out.println("Tidak ada sesi yang berjalan.");
            return null;
        }
        System.out.println("Sesi berjalan:");
        for (int i = 0; i < berjalan.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + berjalan.get(i));
        }
        int no = ConsoleUtil.bacaInt("Nomor sesi (0 = batal)", 0, berjalan.size());
        return no == 0 ? null : berjalan.get(no - 1);
    }

    private static Reservasi pilihReservasiAktif() {
        List<Reservasi> aktif = arena.getReservasiAktif();
        if (aktif.isEmpty()) {
            System.out.println("Tidak ada reservasi aktif.");
            return null;
        }
        System.out.println("Reservasi aktif:");
        for (int i = 0; i < aktif.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + aktif.get(i));
        }
        int no = ConsoleUtil.bacaInt("Nomor reservasi (0 = batal)", 0, aktif.size());
        return no == 0 ? null : aktif.get(no - 1);
    }

    // ------------------------------------------------------------------
    // Pembayaran
    // ------------------------------------------------------------------

    /** @return metode yang siap dipakai membayar, atau null bila dibatalkan. */
    private static Pembayaran prosesPembayaran(double total) {
        System.out.println("\nMetode pembayaran: 1. Tunai  2. E-Wallet  3. QRIS  0. Batal");
        int pilih = ConsoleUtil.bacaInt("Pilih metode", 0, 3);
        if (pilih == 0) {
            return null;
        }
        if (pilih == 1) {
            return bayarTunai(total);
        }
        Pembayaran metode = (pilih == 2) ? new EWallet() : new QRIS();
        System.out.println("Pembayaran " + metode.getNamaMetode() + " (simulasi).");
        return metode;
    }

    private static Pembayaran bayarTunai(double total) {
        Tunai tunai = new Tunai();
        while (true) {
            tunai.setUangDiterima(ConsoleUtil.bacaDouble("Uang diterima (Rp)"));
            if (tunai.getUangDiterima() >= total) {
                System.out.println("Kembalian: " + ConsoleUtil.rupiah(tunai.getUangDiterima() - total));
                return tunai;
            }
            System.out.println("Uang kurang " + ConsoleUtil.rupiah(total - tunai.getUangDiterima()) + ".");
            if (!ConsoleUtil.konfirmasi("Coba masukkan lagi?")) {
                return null;
            }
        }
    }
}
