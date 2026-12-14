import java.text.NumberFormat;
import java.util.Locale;
import java.util.Scanner;

/** Utilitas input/output console dan pemformatan (rupiah, jam). */
public final class ConsoleUtil {

    private static final Scanner SC = new Scanner(System.in);
    private static final NumberFormat FORMAT_ANGKA =
            NumberFormat.getInstance(Locale.forLanguageTag("id-ID"));

    static {
        FORMAT_ANGKA.setMaximumFractionDigits(0);
    }

    private ConsoleUtil() {
    }

    private static String baris() {
        if (!SC.hasNextLine()) {
            System.out.println("\nInput berakhir. Program berhenti.");
            System.exit(0);
        }
        return SC.nextLine().trim();
    }

    public static String bacaTeks(String prompt) {
        while (true) {
            System.out.print(prompt + ": ");
            String s = baris();
            if (!s.isEmpty()) {
                return s;
            }
            System.out.println("  Input tidak boleh kosong.");
        }
    }

    public static int bacaInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt + " [" + min + "-" + max + "]: ");
            String s = baris();
            try {
                int nilai = Integer.parseInt(s);
                if (nilai >= min && nilai <= max) {
                    return nilai;
                }
            } catch (NumberFormatException e) {
                // jatuh ke pesan kesalahan di bawah
            }
            System.out.println("  Masukkan angka bulat antara " + min + " dan " + max + ".");
        }
    }

    public static double bacaDouble(String prompt) {
        while (true) {
            System.out.print(prompt + ": ");
            String s = baris();
            try {
                double nilai = Double.parseDouble(s);
                if (nilai >= 0) {
                    return nilai;
                }
            } catch (NumberFormatException e) {
                // jatuh ke pesan kesalahan di bawah
            }
            System.out.println("  Masukkan angka yang valid (tanpa titik pemisah ribuan).");
        }
    }

    public static boolean konfirmasi(String prompt) {
        while (true) {
            System.out.print(prompt + " (y/n): ");
            String s = baris().toLowerCase();
            if (s.equals("y")) {
                return true;
            }
            if (s.equals("n")) {
                return false;
            }
            System.out.println("  Ketik y atau n.");
        }
    }

    public static String rupiah(double nilai) {
        return "Rp" + FORMAT_ANGKA.format(Math.round(nilai));
    }

    public static String jam(int jam) {
        return String.format("%02d:00", jam);
    }
}
