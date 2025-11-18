package com.proyek.model;

import com.proyek.exception.SksPenuhException;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class KRS {
    private final Mahasiswa mahasiswa;
    private final List<MataKuliah> mataKuliahDiambil;
    private int totalSks;

    public KRS(Mahasiswa mahasiswa) {
        this.mahasiswa = mahasiswa;
        this.mataKuliahDiambil = new ArrayList<>();
        this.totalSks = 0;
    }

    /**
     * Menambah mata kuliah ke KRS, return false jika sudah pernah diambil.
     */
    public boolean tambahMataKuliah(MataKuliah mk) throws SksPenuhException {
        assert (this.totalSks >= 0) : "Logika error: Total SKS bernilai negatif";
        for (MataKuliah m : this.mataKuliahDiambil) {
            if (m.getKodeMk().equalsIgnoreCase(mk.getKodeMk())) {
                return false;
            }
        }
        if (totalSks + mk.getSks() > Mahasiswa.MAX_SKS) {
            String pesanError = "SKS akan melebihi batas. Sisa SKS: " +
                    (Mahasiswa.MAX_SKS - totalSks) +
                    ", SKS Matkul: " + mk.getSks();
            throw new SksPenuhException(pesanError);
        }
        this.mataKuliahDiambil.add(mk);
        this.totalSks += mk.getSks();
        return true;
    }

    /**
     * Cetak KRS ke konsol.
     */
    public void cetakKRS() {
        System.out.println("\n--- Kartu Rencana Studi ---");
        System.out.println("NIM   : " + mahasiswa.getNim());
        System.out.println("Nama  : " + mahasiswa.getNama());
        System.out.println("---------------------------");
        System.out.println("Mata Kuliah yang Diambil:");
        if (mataKuliahDiambil.isEmpty()) {
            System.out.println("  (Belum ada mata kuliah yang diambil)");
        } else {
            for (MataKuliah mk : mataKuliahDiambil) {
                System.out.println(mk);
            }
        }
        System.out.println("---------------------------");
        System.out.println("Total SKS: " + totalSks);
    }

    /**
     * Simpan KRS ke file di folder KRSCetak.
     */
    public void simpanKeFile() {
        String dirName = "KRSCetak";
        java.io.File dir = new java.io.File(dirName);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        String safeNama = this.mahasiswa.getNama().replaceAll("[^a-zA-Z0-9_\\-]", "_");
        String fileNameOnly = "KRS_" + this.mahasiswa.getNim() + "_" + safeNama + ".txt";
        String namaFile = dirName + java.io.File.separator + fileNameOnly;
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(namaFile))) {
            writer.write("--- Kartu Rencana Studi ---");
            writer.newLine();
            writer.write("NIM   : " + mahasiswa.getNim());
            writer.newLine();
            writer.write("Nama  : " + mahasiswa.getNama());
            writer.newLine();
            writer.write("---------------------------");
            writer.newLine();
            writer.write("Mata Kuliah yang Diambil:");
            writer.newLine();
            if (mataKuliahDiambil.isEmpty()) {
                writer.write("  (Belum ada mata kuliah yang diambil)");
                writer.newLine();
            } else {
                for (MataKuliah mk : mataKuliahDiambil) {
                    writer.write(mk.toString());
                    writer.newLine();
                }
            }
            writer.write("---------------------------");
            writer.newLine();
            writer.write("Total SKS: " + totalSks);
            writer.newLine();
            System.out.println("\nBERHASIL: KRS telah disimpan ke file '" + namaFile + "'\n");
        } catch (IOException e) {
            System.err.println("\nGAGAL: Terjadi kesalahan saat menulis ke file.\n");
            e.printStackTrace();
        }
    }
}