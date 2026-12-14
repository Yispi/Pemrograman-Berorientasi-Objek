/** Pembayaran tunai: gagal bila uang yang diterima kurang dari tagihan. */
public class Tunai implements Pembayaran {

    private double uangDiterima;
    private double kembalian;

    public void setUangDiterima(double uangDiterima) {
        if (uangDiterima < 0) {
            throw new IllegalArgumentException("Uang diterima tidak boleh negatif.");
        }
        this.uangDiterima = uangDiterima;
    }

    public double getUangDiterima() {
        return uangDiterima;
    }

    public double getKembalian() {
        return kembalian;
    }

    @Override
    public boolean bayar(double jumlah) {
        if (uangDiterima < jumlah) {
            return false;
        }
        kembalian = uangDiterima - jumlah;
        return true;
    }

    @Override
    public String getNamaMetode() {
        return "Tunai";
    }

    @Override
    public String getRincianBayar() {
        return String.format("Uang diterima : %s%nKembalian     : %s",
                ConsoleUtil.rupiah(uangDiterima), ConsoleUtil.rupiah(kembalian));
    }
}
