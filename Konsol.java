/**
 * Abstract class untuk semua jenis unit konsol.
 * Perbedaan tarif dan jenis diserahkan ke subclass (polymorphism).
 */
public abstract class Konsol {

    private final String id;
    private final String nama;
    private StatusUnit status;

    protected Konsol(String id, String nama) {
        if (id == null || id.isBlank() || nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Id dan nama konsol wajib diisi.");
        }
        this.id = id;
        this.nama = nama;
        this.status = StatusUnit.TERSEDIA;
    }

    public String getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    public StatusUnit getStatus() {
        return status;
    }

    public void setStatus(StatusUnit status) {
        this.status = status;
    }

    public boolean isTersedia() {
        return status == StatusUnit.TERSEDIA;
    }

    public abstract double hitungTarifPerJam();

    @Override
    public String toString() {
        return id + " (" + nama + ")";
    }
}
