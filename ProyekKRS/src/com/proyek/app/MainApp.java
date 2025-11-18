package com.proyek.app;

import com.proyek.model.*;
import com.proyek.exception.SksPenuhException;

import java.util.*;

public class MainApp {

    // Database untuk menyimpan semua mahasiswa (username sebagai key)
    private static final Map<String, Mahasiswa> databaseMahasiswa = new HashMap<>();
    // Daftar mata kuliah tetap sama, bisa diakses semua
    private static final List<MataKuliah> mkTawaran = new ArrayList<>();
    private static final Map<String, String> opsiMenu = new LinkedHashMap<>();

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        opsiMenu.put("1", "Lihat Mata Kuliah Ditawarkan");
        opsiMenu.put("2", "Ambil Mata Kuliah");
        opsiMenu.put("3", "Lihat KRS Saya");
        opsiMenu.put("4", "Cetak KRS ke File (.txt)");
        opsiMenu.put("5", "Logout (Keluar)");

        // --- Persiapan Data (Dummy Data) ---
        mkTawaran.add(new MataKuliah("IF101", "Dasar Pemrograman", 4));
        mkTawaran.add(new MataKuliah("IF102", "Struktur Data", 3));
        mkTawaran.add(new MataKuliah("UM101", "Agama", 2));
        mkTawaran.add(new MataKuliah("IF103", "PBO", 3));

        // Buat 1 object mahasiswa dengan username & password
        Mahasiswa mhs1 = new Mahasiswa("L0124068", "Naufal Ahmad Fakhriza", "sinopalll", "1234");
        databaseMahasiswa.put(mhs1.getUsername(), mhs1);

        // =============================================
        // === BAGIAN 1: LOGIN LOOP
        // =============================================
        Mahasiswa mahasiswaAktif = null;
        Loading("Memuat Sistem", "Selesai!");
        while (mahasiswaAktif == null) {
            System.out.println("\n--- Silakan Login ---");
            System.out.print("Username: ");
            String username = scanner.nextLine();
            System.out.print("Password: ");
            String password = scanner.nextLine();
            mahasiswaAktif = attemptLogin(username, password);
            if (mahasiswaAktif == null) {
                Loading("Loading", "Login gagal! Username atau password salah!!!");
            }
        }
        Loading("Loading", "Login berhasil! Selamat datang " + mahasiswaAktif.getNama());
        KRS krsAktif = mahasiswaAktif.getKrs();

        // =============================================
        // === BAGIAN 2: MAIN MENU LOOP
        // =============================================
        boolean isRunning = true;
        while (isRunning) {
            header(mahasiswaAktif.getNama(), "Menu Utama");
            for (Map.Entry<String, String> entry : opsiMenu.entrySet()) {
                System.out.println(entry.getKey() + ". " + entry.getValue());
            }
            System.out.print("Pilih menu (1-" + opsiMenu.size() + "): ");
            String pilihan = scanner.nextLine().trim();

            int pilihanInt;
            try {
                pilihanInt = Integer.parseInt(pilihan);
            } catch (NumberFormatException e) {
                Loading("Loading", "Input tidak valid. Harap masukkan angka.");
                continue;
            }
            if (pilihanInt < 1 || pilihanInt > opsiMenu.size()) {
                Loading("Loading", "Pilihan tidak valid. Coba lagi.");
                continue;
            }
            String pilihanKey = String.valueOf(pilihanInt);
            Loading("Loading", opsiMenu.get(pilihanKey));

            switch (pilihanKey) {
                case "1":
                    header(mahasiswaAktif.getNama(), "Daftar Mata Kuliah Ditawarkan");
                    for (int i = 0; i < mkTawaran.size(); i++) {
                        System.out.println((i + 1) + ". " + mkTawaran.get(i));
                    }
                    System.out.println("Tekan enter untuk kembali ke menu utama...");
                    scanner.nextLine();
                    backMenuLoading();
                    break;
                case "2":
                    isRunning = false;
                    while (!isRunning) {
                        header(mahasiswaAktif.getNama(), "Pilih nomor Mata Kuliah yang Ingin Diambil");
                        for (int i = 0; i < mkTawaran.size(); i++) {
                            System.out.println((i + 1) + ". " + mkTawaran.get(i));
                        }
                        try {
                            System.out.print("Masukkan nomor (1-" + mkTawaran.size() + " atau 0 untuk kembali): ");
                            int idxPilihan = Integer.parseInt(scanner.nextLine());
                            if (idxPilihan > 0 && idxPilihan <= mkTawaran.size()) {
                                MataKuliah mkPilihan = mkTawaran.get(idxPilihan - 1);
                                boolean added = krsAktif.tambahMataKuliah(mkPilihan);
                                if (added) {
                                    Loading("Loading", "Mata Kuliah " + mkPilihan.getNamaMk() + " berhasil ditambahkan.");
                                } else {
                                    Loading("Loading", "Mata Kuliah " + mkPilihan.getNamaMk() + " sudah diambil sebelumnya.");
                                }
                                isRunning = false;
                            } else if (idxPilihan == 0) {
                                backMenuLoading();
                                isRunning = true;
                            } else {
                                Loading("Loading", "Nomor pilihan tidak valid.");
                            }
                        } catch (NumberFormatException e) {
                            Loading("Loading", "Input tidak valid. Harap masukkan angka.");
                        } catch (SksPenuhException e) {
                            Loading("Loading", "GAGAL: " + e.getMessage());
                        }
                    }
                    break;
                case "3":
                    krsAktif.cetakKRS();
                    System.out.println("\nTekan enter untuk kembali ke menu utama...");
                    scanner.nextLine();
                    backMenuLoading();
                    break;
                case "4":
                    header(mahasiswaAktif.getNama(), "Cetak KRS ke File");
                    krsAktif.simpanKeFile();
                    System.out.println("Tekan enter untuk kembali ke menu utama...");
                    scanner.nextLine();
                    backMenuLoading();
                    break;
                case "5":
                    isRunning = false;
                    System.out.println("Anda telah logout. Terima kasih " + mahasiswaAktif.getNama() + "!");
                    break;
            }
        }
        scanner.close();
    }

    private static Mahasiswa attemptLogin(String username, String password) {
        Mahasiswa mhs = databaseMahasiswa.get(username);
        if (mhs == null) {
            return null;
        }
        if (mhs.checkPassword(password)) {
            return mhs;
        } else {
            return null;
        }
    }

    private static void Loading(String awal, String akhir) {
        System.out.print(awal);
        try {
            for (int i = 0; i < 3; i++) {
                Thread.sleep(500);
                System.out.print(".");
            }
            Thread.sleep(500);
            System.out.println("\n" + akhir);
            Thread.sleep(1000);
            clearScreen();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    private static void clearScreen() {
        try {
            if (System.getProperty("os.name").contains("Windows")) {
                new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
            } else {
                System.out.print("\033[H\033[2J");
                System.out.flush();
            }
        } catch (Exception e) {
            System.out.println("Gagal membersihkan layar.");
        }
    }

    private static void header(String nama, String title) {
        System.out.println("\n--- Sistem Mini-KRS ---");
        System.out.println("Mahasiswa: " + nama);
        System.out.println(title + ": ");
    }

    private static void backMenuLoading() {
        Loading("Loading", "Kembali ke Menu Utama.");
    }
}