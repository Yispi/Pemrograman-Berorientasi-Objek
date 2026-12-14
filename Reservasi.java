/** Pemesanan slot jam pada sebuah unit; dibayar penuh di muka. */
public class Reservasi {

    private static final double PERSEN_REFUND = 0.5;
    private static int counter = 0;

    private final String idReservasi;
    private final Pelanggan pelanggan;
    private final Konsol konsol;
    private final int jamMulai;
    private final int jamDibayar;
    private final int bonusJam;
    private final double totalBayar;
    private StatusReservasi status;

    public Reservasi(Pelanggan pelanggan, Konsol konsol,
                     int jamMulai, int jamDibayar, int bonusJam) {
        if (pelanggan == null || konsol == null) {
            throw new IllegalArgumentException("Pelanggan dan konsol wajib diisi.");
        }
        if (jamDibayar < 1) {
            throw new IllegalArgumentException("Durasi minimal 1 jam.");
        }
        this.idReservasi = String.format("R%03d", ++counter);
        this.pelanggan = pelanggan;
        this.konsol = konsol;
        this.jamMulai = jamMulai;
        this.jamDibayar = jamDibayar;
        this.bonusJam = bonusJam;
        this.totalBayar = jamDibayar * konsol.hitungTarifPerJam();
        this.status = StatusReservasi.AKTIF;
    }

    public String getIdReservasi() {
        return idReservasi;
    }

    public Pelanggan getPelanggan() {
        return pelanggan;
    }

    public Konsol getKonsol() {
        return konsol;
    }

    public int getJamMulai() {
        return jamMulai;
    }

    public int getJamDibayar() {
        return jamDibayar;
    }

    public int getBonusJam() {
        return bonusJam;
    }

    public double getTotalBayar() {
        return totalBayar;
    }

    public StatusReservasi getStatus() {
        return status;
    }

    public boolean isAktif() {
        return status == StatusReservasi.AKTIF;
    }

    public int getJamSelesai() {
        return jamMulai + jamDibayar + bonusJam;
    }

    /** Hanya reservasi AKTIF yang menahan slot waktu. */
    public boolean isBentrok(int mulai, int selesai) {
        return isAktif() && mulai < getJamSelesai() && selesai > jamMulai;
    }

    public double hitungRefund() {
        return totalBayar * PERSEN_REFUND;
    }

    /** Mengubah reservasi menjadi sesi yang jam awalnya sudah lunas. */
    public SesiRental checkIn() {
        if (!isAktif()) {
            throw new IllegalStateException("Reservasi " + idReservasi + " tidak aktif.");
        }
        SesiRental sesi = new SesiRental(pelanggan, konsol, jamMulai, jamDibayar, bonusJam, jamDibayar);
        status = StatusReservasi.CHECK_IN;
        return sesi;
    }

    public void batal() {
        if (!isAktif()) {
            throw new IllegalStateException("Reservasi " + idReservasi + " tidak dapat dibatalkan.");
        }
        status = StatusReservasi.BATAL;
    }

    public String buatRincian() {
        double tarif = konsol.hitungTarifPerJam();
        return String.format("Unit           : %s%n"
                        + "Durasi dibayar : %d jam x %s = %s%n"
                        + "Bonus          : %d jam%n"
                        + "Total main     : %d jam (%s - %s)",
                konsol,
                jamDibayar, ConsoleUtil.rupiah(tarif), ConsoleUtil.rupiah(totalBayar),
                bonusJam,
                jamDibayar + bonusJam, ConsoleUtil.jam(jamMulai), ConsoleUtil.jam(getJamSelesai()));
    }

    @Override
    public String toString() {
        return String.format("%s | %s | %s | %s s/d %s | %s",
                idReservasi, pelanggan.getNama(), konsol.getId(),
                ConsoleUtil.jam(jamMulai), ConsoleUtil.jam(getJamSelesai()), status);
    }
}
