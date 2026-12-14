/**
 * Kontrak metode pembayaran (Strategy Pattern).
 * Tunai, EWallet, dan QRIS mengimplementasikan interface ini,
 * sehingga BaseNouArena cukup memanggil bayar() tanpa peduli jenisnya.
 */
public interface Pembayaran {

    /** @return true jika pembayaran berhasil. */
    boolean bayar(double jumlah);

    String getNamaMetode();

    /** Keterangan tambahan untuk struk (default kosong). */
    default String getRincianBayar() {
        return "";
    }
}
