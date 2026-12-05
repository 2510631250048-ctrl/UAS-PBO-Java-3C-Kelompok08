package model;

public class GroomingService extends Layanan {

    public GroomingService() {
        super("Grooming");
    }

    public double hitungBiaya(Hewan hewan, int hari) {
        return hewan.getTarifGrooming();   // tarif tetap, hari tidak dipakai
    }
}