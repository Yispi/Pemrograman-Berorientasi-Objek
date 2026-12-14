public class PS5 extends Konsol {

    private static final double TARIF = 12000;

    public PS5(String id) {
        super(id, "PlayStation 5");
    }

    @Override
    public double hitungTarifPerJam() {
        return TARIF;
    }
}
