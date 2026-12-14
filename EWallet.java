/** Pembayaran e-wallet (simulasi: selalu berhasil untuk jumlah positif). */
public class EWallet implements Pembayaran {

    @Override
    public boolean bayar(double jumlah) {
        return jumlah > 0;
    }

    @Override
    public String getNamaMetode() {
        return "E-Wallet";
    }
}
