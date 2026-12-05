package model;

public class Kucing extends Hewan {

    public Kucing(String id, String nama, String pemilik) {
        super(id, nama, pemilik);
    }

    public String getJenis() { 
        return "Kucing"; 
    }

    public double getTarifBoarding() { 
        return 50000; 
    }

    public double getTarifGrooming() { 
        return 75000; 
    }
}