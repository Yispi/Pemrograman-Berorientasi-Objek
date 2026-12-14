/**
 * Satu sesi bermain pada sebuah unit konsol.
 * Sesi mengelola status unit: DIPAKAI saat dibuat, TERSEDIA saat diakhiri.
 */
public class SesiRental {

    private static int counter = 0;

    private final String idSesi;
    private final Pelanggan pelanggan;
    private final Konsol konsol;
    private final int jamMulai;
    private final int jamLunasDimuka;   // jam yang sudah dibayar lewat reservasi
    private final boolean sudahLunas;   // true jika sesi berasal dari reservasi
    private int jamDibayar;
    private int bonusJam;
    private StatusSesi status;

    public SesiRental(Pelanggan pelanggan, Konsol konsol,
                      int jamMulai, int jamDibayar, int bonusJam, int jamLunasDimuka) {
        if (pelanggan == null || konsol == null) {
            throw new IllegalArgumentException("Pelanggan dan konsol wajib diisi.");
        }
        if (jamDibayar < 1) {
            throw new IllegalArgumentException("Durasi minimal 1 jam.");
        }
        if (!konsol.isTersedia()) {
            throw new IllegalStateException("Unit " + konsol.getId() + " sedang dipakai.");
        }
        this.idSesi = String.format("S%03d", ++counter);
        this.pelanggan = pelanggan;
        this.konsol = konsol;
        this.jamMulai = jamMulai;
        this.jamDibayar = jamDibayar;
        this.bonusJam = bonusJam;
        this.jamLunasDimuka = jamLunasDimuka;
        this.sudahLunas = jamLunasDimuka > 0;
        this.status = StatusSesi.BERJALAN;
        konsol.setStatus(StatusUnit.DIPAKAI);
    }

    public String getIdSesi() {
        return idSesi;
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

    public boolean isSudahLunas() {
        return sudahLunas;
    }

    public StatusSesi getStatus() {
        return status;
    }

    public boolean isBerjalan() {
        return status == StatusSesi.BERJALAN;
    }

    public int getTotalJamMain() {
        return jamDibayar + bonusJam;
    }

    public int getJamSelesai() {
        return jamMulai + getTotalJamMain();
    }

    /** Bonus baru tidak pernah lebih kecil dari bonus yang sudah didapat. */
    private int hitungBonusBaru(int jamTambahan, Diskon diskon) {
        return Math.max(bonusJam, diskon.hitungBonusJam(jamDibayar + jamTambahan));
    }

    /** Jam selesai seandainya sesi diperpanjang (untuk pengecekan bentrok). */
    public int getJamSelesaiJikaPerpanjang(int jamTambahan, Diskon diskon) {
        return jamMulai + jamDibayar + jamTambahan + hitungBonusBaru(jamTambahan, diskon);
    }

    public void perpanjang(int jamTambahan, Diskon diskon) {
        if (!isBerjalan()) {
            throw new IllegalStateException("Hanya sesi yang berjalan yang dapat diperpanjang.");
        }
        if (jamTambahan < 1) {
            throw new IllegalArgumentException("Perpanjangan minimal 1 jam.");
        }
        int bonusBaru = hitungBonusBaru(jamTambahan, diskon);
        jamDibayar += jamTambahan;
        bonusJam = bonusBaru;
    }

    /** Tagihan yang masih harus dibayar (jam dibayar dikurangi jam yang sudah lunas). */
    public double hitungBiaya() {
        return (jamDibayar - jamLunasDimuka) * konsol.hitungTarifPerJam();
    }

    public void akhiri() {
        if (!isBerjalan()) {
            throw new IllegalStateException("Sesi sudah selesai.");
        }
        status = StatusSesi.SELESAI;
        konsol.setStatus(StatusUnit.TERSEDIA);
    }

    public String buatRincian() {
        StringBuilder sb = new StringBuilder();
        double tarif = konsol.hitungTarifPerJam();
        sb.append(String.format("Unit           : %s%n", konsol));
        sb.append(String.format("Durasi dibayar : %d jam x %s = %s%n",
                jamDibayar, ConsoleUtil.rupiah(tarif), ConsoleUtil.rupiah(jamDibayar * tarif)));
        sb.append(String.format("Bonus          : %d jam%n", bonusJam));
        sb.append(String.format("Total main     : %d jam (%s - %s)",
                getTotalJamMain(), ConsoleUtil.jam(jamMulai), ConsoleUtil.jam(getJamSelesai())));
        if (sudahLunas) {
            sb.append(String.format("%nSudah dibayar  : -%s (lewat reservasi)",
                    ConsoleUtil.rupiah(jamLunasDimuka * tarif)));
        }
        return sb.toString();
    }

    @Override
    public String toString() {
        return String.format("%s | %s | %s | %s s/d %s",
                idSesi, pelanggan.getNama(), konsol.getId(),
                ConsoleUtil.jam(jamMulai), ConsoleUtil.jam(getJamSelesai()));
    }
}
