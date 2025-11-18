package com.proyek.model;

public class Mahasiswa {
    private final String nim;
    private final String nama;
    private final String username;
    private final String password;
    private final KRS krs;

    public static final int MAX_SKS = 24;

    public Mahasiswa(String nim, String nama, String username, String password) {
        this.nim = nim;
        this.nama = nama;
        this.username = username;
        this.password = password;
        this.krs = new KRS(this);
    }

    public String getNim() {
        return nim;
    }

    public String getNama() {
        return nama;
    }

    public String getUsername() {
        return username;
    }

    public KRS getKrs() {
        return this.krs;
    }

    /**
     * Mengecek apakah password yang dimasukkan cocok.
     */
    public boolean checkPassword(String inputPassword) {
        return this.password.equals(inputPassword);
    }
}