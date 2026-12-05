package model;

public class Penitipan {
    private Hewan hewan;
    private Layanan layanan;
    private int hari;
    private String status;   // "Check-in", "Perawatan", "Check-out"

    public Penitipan(Hewan hewan, Layanan layanan, int hari) {
        this.hewan = hewan;
        this.layanan = layanan;
        this.hari = hari;
        this.status = "Check-in";
    }

    public Hewan getHewan() { return hewan; }
    public Layanan getLayanan() { return layanan; }
    public int getHari() { return hari; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public double hitungTagihan() {
        return layanan.hitungBiaya(hewan, hari);   // polimorfisme
    }
}