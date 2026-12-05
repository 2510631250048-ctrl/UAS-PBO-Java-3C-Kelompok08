package model;

public abstract class Hewan {
    private String id;
    private String nama;
    private String pemilik;

    public Hewan(String id, String nama, String pemilik) {
        this.id = id;
        this.nama = nama;
        this.pemilik = pemilik;
    }

    public String getId() { 
        return id; 
    }

    public String getNama() { 
        return nama; 
    }

    public String getPemilik() { 
        return pemilik; 
    }

    public abstract String getJenis();
    public abstract double getTarifBoarding();   // per hari
    public abstract double getTarifGrooming();   // sekali layanan
}