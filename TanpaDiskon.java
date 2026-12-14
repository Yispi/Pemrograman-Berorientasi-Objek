/** Null Object Pattern: dipakai saat tidak ada promo, sehingga tidak perlu cek null. */
public class TanpaDiskon implements Diskon {

    @Override
    public int hitungBonusJam(int jamDibayar) {
        return 0;
    }

    @Override
    public String getNamaPromo() {
        return "Tanpa promo";
    }
}
