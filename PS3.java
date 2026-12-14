public class PS3 extends Konsol {

    private static final double TARIF = 5000;

    public PS3(String id) {
        super(id, "PlayStation 3");
    }

    @Override
    public double hitungTarifPerJam() {
        return TARIF;
    }
}
