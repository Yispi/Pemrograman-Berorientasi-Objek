/** Pembayaran QRIS (simulasi: selalu berhasil untuk jumlah positif). */
public class QRIS implements Pembayaran {

    @Override
    public boolean bayar(double jumlah) {
        return jumlah > 0;
    }

    @Override
    public String getNamaMetode() {
        return "QRIS";
    }
}
