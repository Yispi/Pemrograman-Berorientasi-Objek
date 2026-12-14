import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Pengelola utama (Singleton) yang berisi logika bisnis saja:
 * sewa dan sesi, pembayaran dan billing, serta reservasi.
 * Tampilan console ada di class Menu.
 * Penolakan aturan bisnis dilaporkan lewat IllegalStateException.
 */
public class BaseNouArena {

    public static final int JAM_TUTUP = 24;

    private static BaseNouArena instance;

    private final List<Konsol> daftarKonsol = new ArrayList<>();
    private final List<Pelanggan> daftarPelanggan = new ArrayList<>();
    private final List<SesiRental> daftarSesi = new ArrayList<>();
    private final List<Reservasi> daftarReservasi = new ArrayList<>();
    private final List<Transaksi> riwayatTransaksi = new ArrayList<>();
    private Diskon diskonAktif = new BonusJamMain();
    private final Operator operator = new Operator("Kasir");

    private BaseNouArena() {
        isiDataAwal();
    }

    public static BaseNouArena getInstance() {
        if (instance == null) {
            instance = new BaseNouArena();
        }
        return instance;
    }

    private void isiDataAwal() {
        daftarKonsol.add(new PS3("PS3-01"));
        daftarKonsol.add(new PS3("PS3-02"));
        daftarKonsol.add(new PS4("PS4-01"));
        daftarKonsol.add(new PS4("PS4-02"));
        daftarKonsol.add(new PS5("PS5-01"));
        daftarKonsol.add(new PS5("PS5-02"));
    }

    // ------------------------------------------------------------------
    // Akses data
    // ------------------------------------------------------------------

    public Diskon getDiskonAktif() {
        return diskonAktif;
    }

    public void setDiskonAktif(Diskon diskon) {
        if (diskon == null) {
            throw new IllegalArgumentException("Promo tidak boleh kosong.");
        }
        this.diskonAktif = diskon;
    }

    public List<Konsol> getDaftarKonsol() {
        return Collections.unmodifiableList(daftarKonsol);
    }

    public List<Konsol> getKonsolTersedia() {
        List<Konsol> tersedia = new ArrayList<>();
        for (Konsol k : daftarKonsol) {
            if (k.isTersedia()) {
                tersedia.add(k);
            }
        }
        return tersedia;
    }

    public List<SesiRental> getSesiBerjalan() {
        List<SesiRental> berjalan = new ArrayList<>();
        for (SesiRental s : daftarSesi) {
            if (s.isBerjalan()) {
                berjalan.add(s);
            }
        }
        return berjalan;
    }

    public List<SesiRental> getSesiBerjalan(Konsol konsol) {
        List<SesiRental> hasil = new ArrayList<>();
        for (SesiRental s : getSesiBerjalan()) {
            if (s.getKonsol() == konsol) {
                hasil.add(s);
            }
        }
        return hasil;
    }

    public List<Reservasi> getReservasiAktif() {
        List<Reservasi> aktif = new ArrayList<>();
        for (Reservasi r : daftarReservasi) {
            if (r.isAktif()) {
                aktif.add(r);
            }
        }
        return aktif;
    }

    public List<Reservasi> getReservasiAktif(Konsol konsol) {
        List<Reservasi> hasil = new ArrayList<>();
        for (Reservasi r : getReservasiAktif()) {
            if (r.getKonsol() == konsol) {
                hasil.add(r);
            }
        }
        return hasil;
    }

    public List<Transaksi> getRiwayatTransaksi() {
        return Collections.unmodifiableList(riwayatTransaksi);
    }

    public double hitungPendapatanBersih() {
        double pendapatan = 0;
        for (Transaksi t : riwayatTransaksi) {
            if (t.getJenis() == JenisTransaksi.REFUND) {
                pendapatan -= t.getTotal();
            } else {
                pendapatan += t.getTotal();
            }
        }
        return pendapatan;
    }

    /** Mengembalikan pelanggan lama bila namanya sudah terdaftar, bila tidak membuat yang baru. */
    public Pelanggan daftarkanPelanggan(String nama) {
        for (Pelanggan p : daftarPelanggan) {
            if (p.getNama().equalsIgnoreCase(nama.trim())) {
                return p;
            }
        }
        Pelanggan baru = new Pelanggan(nama.trim());
        daftarPelanggan.add(baru);
        return baru;
    }

    // ------------------------------------------------------------------
    // Alur 1: sewa dan sesi bermain
    // ------------------------------------------------------------------

    /** Memulai sesi pada jam lokal saat ini. */
    public SesiRental mulaiSesi(Pelanggan pelanggan, Konsol konsol, int durasi) {
        int jamMulai = LocalTime.now().getHour();
        int bonus = diskonAktif.hitungBonusJam(durasi);
        int selesai = jamMulai + durasi + bonus;
        if (selesai > JAM_TUTUP) {
            throw new IllegalStateException("sesi melewati pukul 24:00 (selesai " + selesai + ":00).");
        }
        periksaBentrok(konsol, jamMulai, selesai);
        SesiRental sesi = new SesiRental(pelanggan, konsol, jamMulai, durasi, bonus, 0);
        daftarSesi.add(sesi);
        return sesi;
    }

    public SesiRental perpanjangSesi(SesiRental sesi, int tambah) {
        int selesaiBaru = sesi.getJamSelesaiJikaPerpanjang(tambah, diskonAktif);
        if (selesaiBaru > JAM_TUTUP) {
            throw new IllegalStateException("sesi melewati pukul 24:00 (selesai " + selesaiBaru + ":00).");
        }
        periksaBentrok(sesi.getKonsol(), sesi.getJamSelesai(), selesaiBaru);
        sesi.perpanjang(tambah, diskonAktif);
        return sesi;
    }

    // ------------------------------------------------------------------
    // Alur 2: pembayaran dan billing
    // ------------------------------------------------------------------

    public double hitungTagihan(SesiRental sesi) {
        return sesi.hitungBiaya();
    }

    /**
     * Mengakhiri sesi. Bila masih ada tagihan, metode pembayaran wajib diberikan.
     *
     * @return transaksi yang dicatat, atau null bila sesi sudah lunas lewat reservasi.
     */
    public Transaksi akhiriSesi(SesiRental sesi, Pembayaran metode) {
        double tagihan = sesi.hitungBiaya();
        if (tagihan <= 0) {
            sesi.akhiri();
            return null;
        }
        if (metode == null || !metode.bayar(tagihan)) {
            throw new IllegalStateException("pembayaran gagal.");
        }
        sesi.akhiri();
        Transaksi t = new Transaksi(JenisTransaksi.SEWA, sesi.getIdSesi(), sesi.getPelanggan(),
                sesi.buatRincian(), tagihan, metode, operator);
        riwayatTransaksi.add(t);
        return t;
    }

    // ------------------------------------------------------------------
    // Alur 3: reservasi
    // ------------------------------------------------------------------

    /** Membuat draf reservasi (belum tersimpan sampai dibayar lewat bayarReservasi). */
    public Reservasi buatReservasi(Pelanggan pelanggan, Konsol konsol, int jamMulai, int durasi) {
        int bonus = diskonAktif.hitungBonusJam(durasi);
        int selesai = jamMulai + durasi + bonus;
        if (selesai > JAM_TUTUP) {
            throw new IllegalStateException("reservasi melewati pukul 24:00 (selesai " + selesai + ":00).");
        }
        periksaBentrok(konsol, jamMulai, selesai);
        return new Reservasi(pelanggan, konsol, jamMulai, durasi, bonus);
    }

    /** Membayar penuh draf reservasi lalu menyimpannya. */
    public Transaksi bayarReservasi(Reservasi reservasi, Pembayaran metode) {
        periksaBentrok(reservasi.getKonsol(), reservasi.getJamMulai(), reservasi.getJamSelesai());
        if (metode == null || !metode.bayar(reservasi.getTotalBayar())) {
            throw new IllegalStateException("pembayaran gagal.");
        }
        daftarReservasi.add(reservasi);
        Transaksi t = new Transaksi(JenisTransaksi.RESERVASI, reservasi.getIdReservasi(),
                reservasi.getPelanggan(), reservasi.buatRincian(), reservasi.getTotalBayar(), metode, operator);
        riwayatTransaksi.add(t);
        return t;
    }

    public SesiRental checkInReservasi(Reservasi reservasi) {
        if (!reservasi.getKonsol().isTersedia()) {
            throw new IllegalStateException("unit " + reservasi.getKonsol().getId()
                    + " masih dipakai sesi lain. Check-in ditunda.");
        }
        SesiRental sesi = reservasi.checkIn();
        daftarSesi.add(sesi);
        return sesi;
    }

    public Transaksi batalkanReservasi(Reservasi reservasi) {
        double refund = reservasi.hitungRefund();
        reservasi.batal();
        Pembayaran metodeAsal = cariMetodeReservasi(reservasi);
        String rincian = String.format("Pembatalan reservasi %s%nDibayar : %s%nRefund 50%% : %s",
                reservasi.getIdReservasi(),
                ConsoleUtil.rupiah(reservasi.getTotalBayar()), ConsoleUtil.rupiah(refund));
        Transaksi t = new Transaksi(JenisTransaksi.REFUND, reservasi.getIdReservasi(),
                reservasi.getPelanggan(), rincian, refund, metodeAsal, operator);
        riwayatTransaksi.add(t);
        return t;
    }

    private Pembayaran cariMetodeReservasi(Reservasi reservasi) {
        for (Transaksi t : riwayatTransaksi) {
            if (t.getJenis() == JenisTransaksi.RESERVASI
                    && t.getReferensi().equals(reservasi.getIdReservasi())) {
                return t.getMetodeBayar();
            }
        }
        return new Tunai();
    }

    // ------------------------------------------------------------------
    // Pengecekan bentrok jadwal
    // ------------------------------------------------------------------

    public boolean cekBentrok(Konsol konsol, int mulai, int selesai) {
        return pesanBentrok(konsol, mulai, selesai) != null;
    }

    private void periksaBentrok(Konsol konsol, int mulai, int selesai) {
        String pesan = pesanBentrok(konsol, mulai, selesai);
        if (pesan != null) {
            throw new IllegalStateException(pesan);
        }
    }

    /** @return pesan penyebab bentrok, atau null bila slot aman. */
    private String pesanBentrok(Konsol konsol, int mulai, int selesai) {
        for (Reservasi r : daftarReservasi) {
            if (r.getKonsol() == konsol && r.isBentrok(mulai, selesai)) {
                return "unit sudah dipesan pukul " + ConsoleUtil.jam(r.getJamMulai())
                        + " - " + ConsoleUtil.jam(r.getJamSelesai())
                        + " (" + r.getIdReservasi() + ").";
            }
        }
        for (SesiRental s : daftarSesi) {
            if (s.getKonsol() == konsol && s.isBerjalan()
                    && mulai < s.getJamSelesai() && selesai > s.getJamMulai()) {
                return "unit dipakai sesi " + s.getIdSesi() + " sampai pukul "
                        + ConsoleUtil.jam(s.getJamSelesai()) + ".";
            }
        }
        return null;
    }
}
