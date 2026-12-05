package model;

public class Reptil extends Hewan {

    public Reptil(String id, String nama, String pemilik) {
        super(id, nama, pemilik);
    }

    public String getJenis() { return "Reptil"; }
    public double getTarifBoarding() { return 40000; }
    public double getTarifGrooming() { return 60000; }
}