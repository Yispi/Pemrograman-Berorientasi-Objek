/**
 * Kontrak promo bonus jam main (Strategy Pattern).
 * Hasilnya berupa jumlah jam gratis, bukan potongan rupiah.
 */
public interface Diskon {

    int hitungBonusJam(int jamDibayar);

    String getNamaPromo();
}
