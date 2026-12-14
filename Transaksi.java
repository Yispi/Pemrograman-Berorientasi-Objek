import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Catatan transaksi (sewa, reservasi, atau refund) beserta struknya. */
public class Transaksi {

    private static final DateTimeFormatter FORMAT_WAKTU = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static int counter = 0;

    private final String idTransaksi;
    private final JenisTransaksi jenis;
    private final String referensi;     // id sesi atau id reservasi terkait
    private final Pelanggan pelanggan;
    private final String rincian;
    private final double total;
    private final Pembayaran metodeBayar;
    private final Operator operator;
    private final LocalDateTime waktu;

    public Transaksi(JenisTransaksi jenis, String referensi, Pelanggan pelanggan, String rincian,
                     double total, Pembayaran metodeBayar, Operator operator) {
        this.idTransaksi = String.format("T%03d", ++counter);
        this.jenis = jenis;
        this.referensi = referensi;
        this.pelanggan = pelanggan;
        this.rincian = rincian;
        this.total = total;
        this.metodeBayar = metodeBayar;
        this.operator = operator;
        this.waktu = LocalDateTime.now();
    }

    public String getIdTransaksi() {
        return idTransaksi;
    }

    public JenisTransaksi getJenis() {
        return jenis;
    }

    public String getReferensi() {
        return referensi;
    }

    public Pelanggan getPelanggan() {
        return pelanggan;
    }

    public double getTotal() {
        return total;
    }

    public Pembayaran getMetodeBayar() {
        return metodeBayar;
    }

    public LocalDateTime getWaktu() {
        return waktu;
    }

    public void cetakStruk() {
        String garis = "=".repeat(46);
        String garisTipis = "-".repeat(46);
        System.out.println(garis);
        System.out.println("               BaseNou Arena");
        System.out.println(garis);
        System.out.printf("No         : %s (%s)%n", idTransaksi, jenis);
        System.out.printf("Referensi  : %s%n", referensi);
        System.out.printf("Waktu      : %s%n", waktu.format(FORMAT_WAKTU));
        System.out.printf("Pelanggan  : %s%n", pelanggan);
        System.out.printf("Operator   : %s%n", operator.getNama());
        System.out.println(garisTipis);
        System.out.println(rincian);
        System.out.println(garisTipis);
        String label = (jenis == JenisTransaksi.REFUND) ? "TOTAL REFUND" : "TOTAL BAYAR";
        System.out.printf("%-12s : %s%n", label, ConsoleUtil.rupiah(total));
        System.out.printf("%-12s : %s%n", "Metode", metodeBayar.getNamaMetode());
        String detail = metodeBayar.getRincianBayar();
        if (!detail.isEmpty() && jenis != JenisTransaksi.REFUND) {
            System.out.println(detail);
        }
        System.out.println(garis);
    }
}
