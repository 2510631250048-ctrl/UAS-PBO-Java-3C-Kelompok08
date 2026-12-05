package model;

public class BoardingService extends Layanan {

    public BoardingService() {
        super("Boarding");
    }

    public double hitungBiaya(Hewan hewan, int hari) {
        return hewan.getTarifBoarding() * hari;
    }
}