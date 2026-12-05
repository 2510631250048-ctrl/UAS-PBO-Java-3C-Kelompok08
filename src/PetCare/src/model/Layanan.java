package model;

public abstract class Layanan {
    private String nama;

    public Layanan(String nama) {
        this.nama = nama;
    }

    public String getNama() { return nama; }

    public abstract double hitungBiaya(Hewan hewan, int hari);
}