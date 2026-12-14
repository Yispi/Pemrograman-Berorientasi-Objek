/** Promo: setiap kelipatan 4 jam dibayar mendapat bonus 1 jam (pembagian bulat). */
public class BonusJamMain implements Diskon {

    private static final int JAM_PER_BONUS = 4;

    @Override
    public int hitungBonusJam(int jamDibayar) {
        if (jamDibayar <= 0) {
            return 0;
        }
        return jamDibayar / JAM_PER_BONUS;
    }

    @Override
    public String getNamaPromo() {
        return "Bonus 1 jam setiap 4 jam";
    }
}
