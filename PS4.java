public class PS4 extends Konsol {

    private static final double TARIF = 8000;

    public PS4(String id) {
        super(id, "PlayStation 4");
    }

    @Override
    public double hitungTarifPerJam() {
        return TARIF;
    }
}
