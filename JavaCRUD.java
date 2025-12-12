import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.sql.DriverManager;
import java.sql.Connection;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.SQLException; // Tambahkan import ini untuk menangani error SQL

public class JavaCRUD {

    // --- KONFIGURASI DATABASE ---
    // HOST: localhost, PORT: 3306, DATABASE: perpustakaan
    static final String JDBC_DRIVER = "com.mysql.cj.jdbc.Driver"; // Driver yang BENAR untuk konektor baru
    static final String DB_URL = "jdbc:mysql://localhost:3306/perpustakaan?serverTimezone=UTC"; 
    static final String USER = "root"; 
    static final String PASS = "";     


    static Connection conn;
    static Statement stmt;
    static ResultSet rs;
    
    // Menggunakan BufferedReader untuk input agar bisa membaca string dan mencegah error input
    static InputStreamReader inputStreamReader = new InputStreamReader(System.in);
    static BufferedReader input = new BufferedReader(inputStreamReader);

    public static void main(String[] args) {

        try {
            // 1. Memuat Driver
            Class.forName(JDBC_DRIVER);

            // 2. Koneksi ke Database
            conn = DriverManager.getConnection(DB_URL, USER, PASS);
            stmt = conn.createStatement();
            
            System.out.println("Koneksi Database Berhasil!");

            while (!conn.isClosed()) {
                showMenu();
            }

            // 3. Menutup Koneksi (Jika loop dihentikan)
            stmt.close();
            conn.close();

        } catch (Exception e) {
            System.err.println("\n*** GAGAL KONEKSI DATABASE ***");
            System.err.println("Pastikan: 1. MySQL Server Running, 2. File Driver JAR sudah ditambahkan di BlueJ Preferences.");
            e.printStackTrace();
        }
    }

    static void showMenu() {
        System.out.println("\n========= MENU UTAMA =========");
        System.out.println("1. Insert Data");
        System.out.println("2. Show Data");
        System.out.println("3. Edit Data");
        System.out.println("4. Delete Data");
        System.out.println("0. Keluar");
        System.out.println("==============================");
        System.out.print("PILIHAN> ");

        try {
            // Membaca input baris per baris
            String inputPilihan = input.readLine().trim();
            if (inputPilihan.isEmpty()) {
                System.out.println("Pilihan tidak boleh kosong!");
                return;
            }
            int pilihan = Integer.parseInt(inputPilihan);

            switch (pilihan) {
                case 0:
                    System.out.println("\nKeluar dari program. Koneksi ditutup.");
                    System.exit(0);
                    break;
                case 1:
                    insertBuku();
                    break;
                case 2:
                    showData();
                    break;
                case 3:
                    updateBuku();
                    break;
                case 4:
                    deleteBuku();
                    break;
                default:
                    System.out.println("Pilihan salah!");

            }
        } catch (NumberFormatException e) {
            System.out.println("\n[ERROR] Input harus berupa angka!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static void showData() {
        String sql = "SELECT * FROM buku";

        try {
            rs = stmt.executeQuery(sql);

            System.out.println("\n+--------------------------------+");
            System.out.println("| DATA BUKU DI PERPUSTAKAAN      |");
            System.out.println("+--------------------------------+");
            
            int i = 1;
            while (rs.next()) {
                int idBuku = rs.getInt("id_buku");
                String judul = rs.getString("judul");
                String pengarang = rs.getString("pengarang");

                // Menampilkan ID buku (untuk referensi saat Edit/Delete)
                System.out.printf("%d. [ID: %d] %s -- (%s)\n", i++, idBuku, judul, pengarang);
            }
            if (i == 1) {
                 System.out.println("| Database kosong. Tambahkan data (Pilihan 1).   |");
            }
            System.out.println("+--------------------------------+");

        } catch (Exception e) {
            System.err.println("Error saat menampilkan data: " + e.getMessage());
        }
    }

    static void insertBuku() {
        try {
            System.out.print("Judul: ");
            String judul = input.readLine().trim();
            System.out.print("Pengarang: ");
            String pengarang = input.readLine().trim();

            if (judul.isEmpty() || pengarang.isEmpty()) {
                System.out.println("[WARNING] Judul dan Pengarang tidak boleh kosong.");
                return;
            }

    
            judul = judul.replace("'", "''");
            pengarang = pengarang.replace("'", "''");

            String sql = "INSERT INTO buku (judul, pengarang) VALUE('%s', '%s')";
            sql = String.format(sql, judul, pengarang);

            stmt.execute(sql);
            System.out.println("\n--- Data Berhasil Ditambahkan! ---");

        } catch (Exception e) {
            System.err.println("Error saat insert data: " + e.getMessage());
        }
    }

    static void updateBuku() {
        try {
            showData(); // Tampilkan data untuk memudahkan user memilih ID
            
            System.out.print("\nID buku yang mau diedit: ");
            int idBuku = Integer.parseInt(input.readLine());
            
            // Cek apakah data ada
            if (!isIdExists(idBuku)) {
                System.out.println("[ERROR] ID " + idBuku + " tidak ditemukan.");
                return;
            }

            System.out.print("Judul Baru: ");
            String judul = input.readLine().trim();
            System.out.print("Pengarang Baru: ");
            String pengarang = input.readLine().trim();
            
            // Sanitasi quote
            judul = judul.replace("'", "''");
            pengarang = pengarang.replace("'", "''");

            String sql = "UPDATE buku SET judul='%s', pengarang='%s' WHERE id_buku=%d";
            sql = String.format(sql, judul, pengarang, idBuku);

            stmt.execute(sql);
            System.out.println("\n--- Data ID " + idBuku + " Berhasil Diperbarui! ---");

        } catch (NumberFormatException e) {
            System.out.println("[ERROR] Input ID harus berupa angka.");
        } catch (Exception e) {
            System.err.println("Error saat update data: " + e.getMessage());
        }
    }

    static void deleteBuku() {
        try {
            showData(); // Tampilkan data untuk memudahkan user memilih ID
            
            System.out.print("\nID buku yang mau dihapus: ");
            int idBuku = Integer.parseInt(input.readLine());

             // Cek apakah data ada
            if (!isIdExists(idBuku)) {
                System.out.println("[ERROR] ID " + idBuku + " tidak ditemukan.");
                return;
            }

            String sql = String.format("DELETE FROM buku WHERE id_buku=%d", idBuku);

            stmt.execute(sql);

            System.out.println("\n--- Data ID " + idBuku + " telah terhapus... ---");

        } catch (NumberFormatException e) {
            System.out.println("[ERROR] Input ID harus berupa angka.");
        } catch (Exception e) {
            System.err.println("Error saat delete data: " + e.getMessage());
        }
    }
    
    // Metode helper untuk mengecek keberadaan ID sebelum Update/Delete
    private static boolean isIdExists(int id) throws SQLException {
        ResultSet checkRs = null;
        try {
            String checkSql = "SELECT COUNT(*) FROM buku WHERE id_buku = " + id;
            checkRs = stmt.executeQuery(checkSql);
            if (checkRs.next()) {
                return checkRs.getInt(1) > 0;
            }
        } finally {
            if (checkRs != null) {
                checkRs.close();
            }
        }
        return false;
    }
}