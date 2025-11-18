package com.proyek.model;

public class MataKuliah {
    // Encapsulation: variabel diset private
    private final String kodeMk;
    private final String namaMk;
    private final int sks;

    public MataKuliah(String kodeMk, String namaMk, int sks) {
        this.kodeMk = kodeMk;
        this.namaMk = namaMk;
        this.sks = sks;
    }

    public String getKodeMk() {
        return kodeMk;
    }

    public String getNamaMk() {
        return namaMk;
    }

    public int getSks() {
        return sks;
    }

    @Override
    public String toString() {
        return String.format("  [%s] - %s (%d SKS)", kodeMk, namaMk, sks);
    }
}