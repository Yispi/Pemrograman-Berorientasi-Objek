/** Operator/kasir yang memproses transaksi (tanpa login, hanya dicatat namanya). */
public class Operator {

    private final String nama;

    public Operator(String nama) {
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama operator wajib diisi.");
        }
        this.nama = nama;
    }

    public String getNama() {
        return nama;
    }
}
