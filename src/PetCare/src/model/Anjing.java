package model;

public class Anjing extends Hewan {

    public Anjing(String id, String nama, String pemilik) {
        super(id, nama, pemilik);
    }

    public String getJenis() { return "Anjing"; }
    public double getTarifBoarding() { return 70000; }
    public double getTarifGrooming() { return 100000; }
}