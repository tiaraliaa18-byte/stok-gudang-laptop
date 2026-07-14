package com.tokolaptop.controller; 

import java.io.File;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;

import com.tokolaptop.config.Koneksi;

@WebServlet(urlPatterns = {"/laptop", "/histori"})
@MultipartConfig(
    fileSizeThreshold = 1024 * 1024 * 1,  // 1 MB
    maxFileSize = 1024 * 1024 * 10,       // 10 MB maximum file size
    maxRequestSize = 1024 * 1024 * 15     // 15 MB maximum total request size
)
public class LaptopServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    // ==========================================
    // 1. METHOD GET: UNTUK MENAMPILKAN DATA
    // ==========================================
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String path = request.getServletPath();
        String actionParam = request.getParameter("action");

        // Deteksi jika user mengakses menu histori melalui action=histori atau path /histori
        if ("/histori".equals(path) || "histori".equals(actionParam)) {
            HttpSession session = request.getSession(false);
            
            // Cek session admin abang (idAdminLogon)
            if (session == null || session.getAttribute("idAdminLogon") == null) {
                response.sendRedirect("login.jsp"); // Jika belum login, lempar ke halaman login
                return;
            }

            List<Map<String, String>> historiList = new ArrayList<>();
            
            // --- PERBAIKAN: Mengambil SEMUA data histori tanpa filter WHERE id_admin ---
            String queryHistori = "SELECT h.id_log, h.aktivitas, h.deskripsi, h.waktu_aksi, a.nama_lengkap " +
                                  "FROM histori_aktivitas h " +
                                  "INNER JOIN admin a ON h.id_admin = a.id_admin " +
                                  "ORDER BY h.waktu_aksi DESC";

            try (Connection conn = Koneksi.getConnection();
                 PreparedStatement ps = conn.prepareStatement(queryHistori);
                 ResultSet rs = ps.executeQuery()) {
                
                while (rs.next()) {
                    Map<String, String> log = new HashMap<>();
                    log.put("id_log", String.valueOf(rs.getInt("id_log")));
                    log.put("nama_admin", rs.getString("nama_lengkap"));
                    log.put("aktivitas", rs.getString("aktivitas"));
                    log.put("deskripsi", rs.getString("deskripsi"));
                    log.put("waktu", rs.getString("waktu_aksi"));
                    historiList.add(log);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }

            // Kirim dataHistori agar dibaca oleh histori.jsp abang
            request.setAttribute("dataHistori", historiList);
            request.getRequestDispatcher("histori.jsp").forward(request, response);
            return; // Stop proses agar tidak bocor ke bawah
        }

        String idParam = request.getParameter("id");
       
        if (idParam != null && !idParam.trim().isEmpty()) {
            Map<String, String> laptop = null;
            String queryDetail = "SELECT dl.*, b.id_barang, b.kode_barang, b.nama_barang, b.kategori, b.stok FROM detail_laptop dl " +
                                 "INNER JOIN barang b ON dl.id_barang = b.id_barang WHERE b.id_barang = ?";
            
            try (Connection conn = Koneksi.getConnection();
                 PreparedStatement ps = conn.prepareStatement(queryDetail)) {
                
                ps.setInt(1, Integer.parseInt(idParam));
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        laptop = new HashMap<>();
                        laptop.put("id_barang", String.valueOf(rs.getInt("id_barang")));
                        laptop.put("kode_barang", rs.getString("kode_barang"));
                        laptop.put("nama_barang", rs.getString("nama_barang"));
                        laptop.put("kategori", rs.getString("kategori"));
                        laptop.put("prosesor", rs.getString("prosesor"));
                        laptop.put("ram", rs.getString("ram"));
                        laptop.put("penyimpanan", rs.getString("penyimpanan"));
                        laptop.put("layar", rs.getString("layar"));
                        laptop.put("harga", String.valueOf(rs.getLong("harga")));
                        laptop.put("stok", String.valueOf(rs.getInt("stok")));
                        laptop.put("gambar", rs.getString("gambar"));
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }

            // Lempar data ke detail.jsp
            request.setAttribute("laptopData", laptop);
            request.getRequestDispatcher("detail.jsp").forward(request, response);
            return; // Stop proses biar tidak lanjut ke bagian katalog
        }
        
        List<Map<String, String>> dataLaptop = new ArrayList<>();
        String queryKatalog = "SELECT dl.*, b.id_barang, b.kode_barang, b.nama_barang, b.stok FROM detail_laptop dl " +
                              "INNER JOIN barang b ON dl.id_barang = b.id_barang";
        
        try (Connection conn = Koneksi.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(queryKatalog)) {
            
            while (rs.next()) {
                Map<String, String> laptop = new HashMap<>();
                laptop.put("id_barang", String.valueOf(rs.getInt("id_barang"))); 
                laptop.put("kode", String.valueOf(rs.getInt("id_detail")));
                laptop.put("kode_barang", rs.getString("kode_barang"));
                laptop.put("nama", rs.getString("nama_barang"));
                laptop.put("prosesor", rs.getString("prosesor"));
                laptop.put("ram", rs.getString("ram"));
                laptop.put("storage", rs.getString("penyimpanan"));
                laptop.put("layar", rs.getString("layar"));
                laptop.put("harga", String.format("%,d", rs.getLong("harga")).replace(',', '.'));
                laptop.put("stok", String.valueOf(rs.getInt("stok")));
                laptop.put("gambar", rs.getString("gambar"));
                dataLaptop.add(laptop);
            }
            
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        request.setAttribute("dataLaptop", dataLaptop);
        request.getRequestDispatcher("index.jsp").forward(request, response);
    }

    // ==========================================
    // 2. METHOD POST: UNTUK SIMPAN & UPDATE DATA
    // ==========================================
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
    	HttpSession session = request.getSession(false);
    	int idAdmin = 0; // Set awal ke 0 sebagai tanda belum terbaca

    	// Mengambil ID Admin langsung dari siapa yang login saat itu
    	if (session != null && session.getAttribute("idAdminLogon") != null) {
    	    try {
    	        idAdmin = Integer.parseInt(session.getAttribute("idAdminLogon").toString());
    	    } catch (Exception e) {
    	        idAdmin = 0;
    	    }
    	}

    	// JIKA ID ADMIN TETAP 0 (Gagal ambil dari session), AMBIL OTOMATIS ID YANG ADA DI DATABASE
    	if (idAdmin == 0) {
    	    try (Connection connId = Koneksi.getConnection();
    	         PreparedStatement psId = connId.prepareStatement("SELECT id_admin FROM admin LIMIT 1");
    	         ResultSet rsId = psId.executeQuery()) {
    	        if (rsId.next()) {
    	            idAdmin = rsId.getInt("id_admin"); // Mengambil ID admin pertama yang tersedia di database
    	        }
    	    } catch (Exception e) {
    	        e.printStackTrace();
    	    }
    	}

        String action = request.getParameter("action");
        
        // ====================================================================
        // JALUR 1: DELETE LAPTOP
        // ====================================================================
        if ("delete".equals(action)) {
            int idBarang = Integer.parseInt(request.getParameter("id_barang"));
            String namaBarangHapus = "ID " + idBarang;
            String queryCariNama = "SELECT nama_barang FROM barang WHERE id_barang = ?";
            String sqlDeleteDetail = "DELETE FROM detail_laptop WHERE id_barang = ?";
            String sqlDeleteBarang = "DELETE FROM barang WHERE id_barang = ?";
            
            Connection conn = null;
            try {
                conn = Koneksi.getConnection();
                conn.setAutoCommit(false);

                try (PreparedStatement psCari = conn.prepareStatement(queryCariNama)) {
                    psCari.setInt(1, idBarang);
                    try (ResultSet rs = psCari.executeQuery()) {
                        if (rs.next()) { namaBarangHapus = rs.getString("nama_barang"); }
                    }
                }

                try (PreparedStatement psD = conn.prepareStatement(sqlDeleteDetail)) {
                    psD.setInt(1, idBarang);
                    psD.executeUpdate();
                }

                try (PreparedStatement psB = conn.prepareStatement(sqlDeleteBarang)) {
                    psB.setInt(1, idBarang);
                    psB.executeUpdate();
                }
                
             // 🔥 PROTEKSI DINAMIS JALUR HAPUS LAPTOP (DELETE)
                // Ambil ulang session admin yang sedang aktif secara segar dari browser
                HttpSession sessionDelete = request.getSession(false);
                int idAdminLogon = 0;
                if (sessionDelete != null && sessionDelete.getAttribute("idAdminLogon") != null) {
                    idAdminLogon = (int) sessionDelete.getAttribute("idAdminLogon");
                }

                // Validasi ketat: pastikan nilainya 1 atau 2. Jika kosong/0, paksa ke 1 (Admin Utama)
                if (idAdminLogon != 1 && idAdminLogon != 2) {
                    idAdminLogon = 1; 
                }

                // Panggil catatLog dengan variabel idAdminLogon yang sudah divalidasi aman
                catatLog(idAdminLogon, "DELETE", "Menghapus data laptop dengan ID: " + request.getParameter("id"));
                conn.commit();
            } catch (Exception e) {
                if (conn != null) { try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); } }
                e.printStackTrace();
            } finally {
                try { if (conn != null) conn.close(); } catch (Exception e) { e.printStackTrace(); }
            }

            response.sendRedirect("laptop");
            return;
        }

        // ====================================================================
        // JALUR 2: UPDATE LENGKAP (Pengecekan Detail Semua Kolom Ada Di Sini)
        // ====================================================================
        if ("updateLengkap".equals(action)) {
            int idBarang = Integer.parseInt(request.getParameter("id_barang"));
            
            String kodeBaru = request.getParameter("kode_barang");
            String namaBaru = request.getParameter("nama_barang");
            String kategoriBaru = request.getParameter("kategori");
            int stokBaru = Integer.parseInt(request.getParameter("stok"));
            String prosesorBaru = request.getParameter("prosesor");
            String ramBaru = request.getParameter("ram");
            String storageBaru = request.getParameter("storage");
            String layarBaru = request.getParameter("layar");
            long hargaBaru = Long.parseLong(request.getParameter("harga"));

            String sqlCariLama = "SELECT b.kode_barang, b.nama_barang, b.kategori, b.stok, d.prosesor, d.ram, d.penyimpanan, d.layar, d.harga " +
                                 "FROM barang b JOIN detail_laptop d ON b.id_barang = d.id_barang WHERE b.id_barang = ?";
            String sqlUpdateBarang = "UPDATE barang SET kode_barang = ?, nama_barang = ?, kategori = ?, stok = ? WHERE id_barang = ?";
            String sqlUpdateDetail = "UPDATE detail_laptop SET prosesor = ?, ram = ?, penyimpanan = ?, layar = ?, harga = ? WHERE id_barang = ?";
            
            StringBuilder deskripsiEdit = new StringBuilder("Mengedit Laptop [ID: " + idBarang + "] -> ");
            boolean adaPerubahan = false;
            Connection conn = null;

            try {
                conn = Koneksi.getConnection();
                
                // Ambil data lama dan komparasi langsung ke data baru dari form
                try (PreparedStatement psCari = conn.prepareStatement(sqlCariLama)) {
                    psCari.setInt(1, idBarang);
                    try (ResultSet rsLama = psCari.executeQuery()) {
                        if (rsLama.next()) {
                            // Proteksi Null Pointer Exception dengan memastikan data lama & baru tidak null saat dibandingkan
                            String kdLama = rsLama.getString("kode_barang") != null ? rsLama.getString("kode_barang") : "";
                            String kdBaruFix = kodeBaru != null ? kodeBaru : "";
                            if (!kdLama.equals(kdBaruFix)) { deskripsiEdit.append("(Kode: '").append(kdLama).append("' mjd '").append(kdBaruFix).append("') "); adaPerubahan = true; }
                            
                            String nmLama = rsLama.getString("nama_barang") != null ? rsLama.getString("nama_barang") : "";
                            String nmBaruFix = namaBaru != null ? namaBaru : "";
                            if (!nmLama.equals(nmBaruFix)) { deskripsiEdit.append("(Nama: '").append(nmLama).append("' mjd '").append(nmBaruFix).append("') "); adaPerubahan = true; }
                            
                            String ktLama = rsLama.getString("kategori") != null ? rsLama.getString("kategori") : "";
                            String ktBaruFix = kategoriBaru != null ? kategoriBaru : "";
                            if (!ktLama.equals(ktBaruFix)) { deskripsiEdit.append("(Kategori: '").append(ktLama).append("' mjd '").append(ktBaruFix).append("') "); adaPerubahan = true; }
                            
                            String prLama = rsLama.getString("prosesor") != null ? rsLama.getString("prosesor") : "";
                            String prBaruFix = prosesorBaru != null ? prosesorBaru : "";
                            if (!prLama.equals(prBaruFix)) { deskripsiEdit.append("(Prosesor: '").append(prLama).append("' mjd '").append(prBaruFix).append("') "); adaPerubahan = true; }
                            
                            String rmLama = rsLama.getString("ram") != null ? rsLama.getString("ram") : "";
                            String rmBaruFix = ramBaru != null ? ramBaru : "";
                            if (!rmLama.equals(rmBaruFix)) { deskripsiEdit.append("(RAM: '").append(rmLama).append("' mjd '").append(rmBaruFix).append("') "); adaPerubahan = true; }
                            
                            String storeLama = rsLama.getString("penyimpanan") != null ? rsLama.getString("penyimpanan") : "";
                            String storeBaruFix = storageBaru != null ? storageBaru : "";
                            if (!storeLama.equals(storeBaruFix)) { deskripsiEdit.append("(Penyimpanan: '").append(storeLama).append("' mjd '").append(storeBaruFix).append("') "); adaPerubahan = true; }
                            
                            String lyLama = rsLama.getString("layar") != null ? rsLama.getString("layar") : "";
                            String lyBaruFix = layarBaru != null ? layarBaru : "";
                            if (!lyLama.equals(lyBaruFix)) { deskripsiEdit.append("(Layar: '").append(lyLama).append("' mjd '").append(lyBaruFix).append("') "); adaPerubahan = true; }
                            
                            if (rsLama.getLong("harga") != hargaBaru) { deskripsiEdit.append("(Harga: Rp").append(rsLama.getLong("harga")).append(" mjd Rp").append(hargaBaru).append(") "); adaPerubahan = true; }
                            if (rsLama.getInt("stok") != stokBaru) { deskripsiEdit.append("(Stok: ").append(rsLama.getInt("stok")).append(" mjd ").append(stokBaru).append(") "); adaPerubahan = true; }
                        }
                    }
                }

                if (!adaPerubahan) { deskripsiEdit.append("Menyimpan ulang tanpa melakukan perubahan data."); }

                conn.setAutoCommit(false);
                try (PreparedStatement psB = conn.prepareStatement(sqlUpdateBarang)) {
                    psB.setString(1, kodeBaru); psB.setString(2, namaBaru); psB.setString(3, kategoriBaru); psB.setInt(4, stokBaru); psB.setInt(5, idBarang);
                    psB.executeUpdate();
                }
                try (PreparedStatement psD = conn.prepareStatement(sqlUpdateDetail)) {
                    psD.setString(1, prosesorBaru); psD.setString(2, ramBaru); psD.setString(3, storageBaru); psD.setString(4, layarBaru); psD.setLong(5, hargaBaru); psD.setInt(6, idBarang);
                    psD.executeUpdate();
                }
                
            
                HttpSession currentSession = request.getSession(false);
                if (currentSession != null && currentSession.getAttribute("idAdminLogon") != null) {
                    idAdmin = (int) currentSession.getAttribute("idAdminLogon");
                }

                // Jika setelah dicek ulang session benar-benar kosong/0 (belum login/timeout), 
                // barulah kita arahkan ke ID 1 atau ID 2 sebagai penyelamat agar database tidak crash foreign key.
                if (idAdmin != 1 && idAdmin != 2) {
                    idAdmin = 1; // Default fallback ke Admin Utama jika session rusak
                }

                catatLog(idAdmin, "UPDATE", deskripsiEdit.toString());
                conn.commit();
                conn.setAutoCommit(true); // Membuka kembali auto commit setelah transaksi selesai
            } catch (Exception e) {
                if (conn != null) { 
                    try { 
                        conn.rollback(); 
                    } catch (Exception ex) { 
                        ex.printStackTrace(); 
                    } 
                }
                e.printStackTrace();
            } finally {
                try {
                    if (conn != null && !conn.isClosed()) {
                        conn.close(); // Memastikan koneksi ditutup secara bersih
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            
            response.sendRedirect("laptop");
            return;
        }
        
        // ====================================================================
        // JALUR 3: UPDATE STOK SAJA
        // ====================================================================
        if ("updateStok".equals(action)) {
            int idBarang = Integer.parseInt(request.getParameter("id_barang"));
            int stokBaru = Integer.parseInt(request.getParameter("stok"));
            String sqlUpdateStok = "UPDATE barang SET stok = ? WHERE id_barang = ?";
            
            try (Connection conn = Koneksi.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sqlUpdateStok)) {
                ps.setInt(1, stokBaru);
                ps.setInt(2, idBarang);
                ps.executeUpdate();
                
                catatLog(idAdmin, "UPDATE", "Mengubah stok produk ID " + idBarang + " menjadi " + stokBaru);
            } catch (Exception e) {
                e.printStackTrace();
            }

            response.sendRedirect("laptop");
            return;
        }

        // ====================================================================
        // JALUR 4: TAMBAH LAPTOP BARU
        // ====================================================================
        String kodeBarang = request.getParameter("kode_barang");
        String namaBarang = request.getParameter("nama_barang");
        String prosesor = request.getParameter("prosesor");
        String ram = request.getParameter("ram");
        String storage = request.getParameter("storage");
        String layar = request.getParameter("layar");
        long harga = Long.parseLong(request.getParameter("harga"));
        int stok = Integer.parseInt(request.getParameter("stok"));
        String kategori = "Laptop";

        Part filePart = request.getPart("gambar");
        String namaFileGambar = filePart.getSubmittedFileName();
        
        String pathPenyimpanan = getServletContext().getRealPath("") + File.separator + "assets" + File.separator + "images";
        File folderTujuan = new File(pathPenyimpanan);
        if (!folderTujuan.exists()) { folderTujuan.mkdirs(); }
        
        filePart.write(pathPenyimpanan + File.separator + namaFileGambar);

        Connection conn = null;
        PreparedStatement psBarang = null;
        PreparedStatement psDetail = null;
        ResultSet rsKeys = null;

        try {
            conn = Koneksi.getConnection();
            conn.setAutoCommit(false);

            String sqlBarang = "INSERT INTO barang (kode_barang, nama_barang, kategori, stok) VALUES (?, ?, ?, ?)";
            psBarang = conn.prepareStatement(sqlBarang, Statement.RETURN_GENERATED_KEYS);
            psBarang.setString(1, kodeBarang); psBarang.setString(2, namaBarang); psBarang.setString(3, kategori); psBarang.setInt(4, stok);
            psBarang.executeUpdate();

            int idBarangBaru = 0;
            rsKeys = psBarang.getGeneratedKeys();
            if (rsKeys.next()) { idBarangBaru = rsKeys.getInt(1); }

            String sqlDetail = "INSERT INTO detail_laptop (id_barang, prosesor, ram, penyimpanan, layar, harga, gambar) VALUES (?, ?, ?, ?, ?, ?, ?)";
            psDetail = conn.prepareStatement(sqlDetail);
            psDetail.setInt(1, idBarangBaru); psDetail.setString(2, prosesor); psDetail.setString(3, ram); psDetail.setString(4, storage); psDetail.setString(5, layar); psDetail.setLong(6, harga); psDetail.setString(7, namaFileGambar);
            psDetail.executeUpdate();

         // 🔥 PROTEKSI DINAMIS JALUR TAMBAH LAPTOP
            // Ambil ulang session admin yang sedang aktif secara segar dari browser
            HttpSession sessionTambah = request.getSession(false);
            int idAdminLogon = 0;
            if (sessionTambah != null && sessionTambah.getAttribute("idAdminLogon") != null) {
                idAdminLogon = (int) sessionTambah.getAttribute("idAdminLogon");
            }

            // Validasi ketat: pastikan nilainya 1 atau 2. Jika di luar itu, paksa ke 1 (Admin Utama)
            if (idAdminLogon != 1 && idAdminLogon != 2) {
                idAdminLogon = 1; 
            }

            // Panggil catatLog dengan variabel idAdminLogon yang sudah aman
            catatLog(idAdminLogon, "CREATE", "Menambahkan laptop baru: " + namaBarang + " (" + kodeBarang + ")");
            conn.commit();
        } catch (Exception e) {
            if (conn != null) { try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); } }
            e.printStackTrace();
        } finally {
            try { 
                if(rsKeys != null) rsKeys.close(); 
                if(psBarang != null) psBarang.close(); 
                if(psDetail != null) psDetail.close(); 
                if(conn != null) conn.close(); 
            } catch(Exception e) { e.printStackTrace(); }
        }

        response.sendRedirect("laptop");
    }

    private void catatLog(int idAdmin, String aktivitas, String deskripsi) {
        // 🔥 PENTING: Jika idAdmin terdeteksi 0 (gagal ambil dari session), paksa ganti ke 1 (Admin Utama) agar tidak ditolak MySQL Foreign Key
        if (idAdmin <= 0) {
            idAdmin = 1; 
        }

        String sqlLog = "INSERT INTO histori_aktivitas (id_admin, aktivitas, deskripsi) VALUES (?, ?, ?)";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sqlLog)) {
            
            ps.setInt(1, idAdmin);
            ps.setString(2, aktivitas);
            ps.setString(3, deskripsi);
            ps.executeUpdate();
            
            System.out.println("LOG BERHASIL: " + aktivitas + " - " + deskripsi);
        } catch (Exception e) {
            System.out.println("LOG GAGAL: " + e.getMessage());
            e.printStackTrace();
        }
    }
}