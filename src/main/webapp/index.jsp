<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.util.List, java.util.Map" %>
<%
    // 1. CEK DETEKSI LOGIN ADMIN (Paling atas sebelum HTML dimuat)
    if (session == null || session.getAttribute("usernameLogon") == null) {
        response.sendRedirect("login.jsp");
        return; 
    }
%>
<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Dashboard Toko Laptop</title>
    
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    
    <style>
        body { background-color: #f4f6f9; font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; margin: 0; padding: 0; }
        nav { background-color: #4e73df; padding: 15px 20px; color: white; display: flex; justify-content: space-between; align-items: center; box-shadow: 0 4px 6px rgba(0,0,0,0.1); margin-bottom: 30px; }
        nav .brand { font-size: 1.25rem; font-weight: bold; }
        
        /* Style Khusus Card Kotak-Kotak Ala Netflix/E-Commerce */
        .laptop-card {
            background: white;
            border: none;
            border-radius: 12px;
            box-shadow: 0 4px 12px rgba(0,0,0,0.05);
            transition: transform 0.3s ease, box-shadow 0.3s ease;
            height: 100%;
            display: flex;
            flex-direction: column;
            overflow: hidden;
        }
        .laptop-card:hover {
            transform: translateY(-5px);
            box-shadow: 0 8px 20px rgba(0,0,0,0.15);
        }
        .card-img-container {
            width: 100%;
            height: 200px;
            background-color: #fff;
            display: flex;
            align-items: center;
            justify-content: center;
            padding: 15px;
            border-bottom: 1px solid #eaecf4;
        }
        .card-img-top {
            max-width: 100%;
            max-height: 100%;
            object-fit: contain;
        }
        .card-body {
            padding: 18px;
            display: flex;
            flex-direction: column;
            flex-grow: 1;
        }
        .laptop-title {
            font-size: 1.05rem;
            font-weight: 600;
            color: #2e59d9;
            margin-bottom: 8px;
            text-decoration: none;
        }
        .laptop-title:hover {
            color: #4e73df;
        }
        .specs-text {
            font-size: 0.85rem;
            color: #858796;
            margin-bottom: 3px;
        }
        .laptop-price {
            font-size: 1.2rem;
            font-weight: bold;
            color: #1cc88a;
            margin-top: auto;
            padding-top: 10px;
        }
    </style>
</head>
<body>

    <nav class="d-flex justify-content-between align-items-center px-4">
    <div class="brand">KATALOG DIGITAL & STOK TOKO LAPTOP</div>
    
    <a href="logout" class="btn btn-danger fw-bold btn-sm text-white shadow-sm" 
       style="border-radius: 5px; padding: 6px 15px;"
       onclick="return confirm('Apakah anda yakin ingin keluar dari sistem?')">
       Logout
    </a>
	</nav>

    <div class="container mb-5">
        <div class="d-flex gap-2 mb-4">
            <a href="tambah-laptop.jsp" class="btn btn-primary fw-semibold">+ Tambah Laptop Baru</a>
            <a href="histori" class="btn btn-secondary fw-semibold">📜 Lihat Histori</a>
        </div>

        <h4 class="text-dark fw-bold mb-4">Katalog Laptop Tersedia</h4>
        
        <div class="row row-cols-1 row-cols-sm-2 row-cols-md-3 row-cols-lg-4 g-4">
            <%
                // 2. MENGAMBIL DATA LAPTOP DARI SERVLET
                List<Map<String, String>> dataLaptop = (List<Map<String, String>>) request.getAttribute("dataLaptop");
                
                if (dataLaptop != null && !dataLaptop.isEmpty()) {
                    for (Map<String, String> laptop : dataLaptop) {
                        // Antisipasi jika nama gambar kosong di database
                        String namaGambar = laptop.get("gambar");
                        if (namaGambar == null || namaGambar.trim().isEmpty()) {
                            namaGambar = "default.jpg";
                        }
            %>
            <div class="col">
                <div class="laptop-card">
                    <div class="card-img-container">
                        <a href="laptop?id=<%= laptop.get("id_barang") %>">
                            <img src="assets/images/<%= namaGambar %>" class="card-img-top" alt="Foto Laptop">
                        </a>
                    </div>
                    
                    <div class="card-body">
                        <span class="badge bg-secondary mb-2" style="width: fit-content;">ID: <%= laptop.get("id_barang") %></span>
                        
                        <a href="laptop?id=<%= laptop.get("id_barang") %>" class="laptop-title">
                            <%= laptop.get("nama") %>
                        </a>
                        
                        <div class="my-2">
                            <div class="specs-text">⚙️ <%= laptop.get("prosesor") %></div>
                            <div class="specs-text">💾 RAM <%= laptop.get("ram") %> | <%= laptop.get("storage") %></div>
                            <div class="specs-text">🖥️ Layar <%= laptop.get("layar") %></div>
                        </div>
                        
                        <div class="d-flex justify-content-between align-items-center mt-3 pt-2 border-top">
                            <div class="laptop-price">Rp <%= laptop.get("harga") %></div>
                            <span class="badge bg-success px-2 py-1">Stok: <%= laptop.get("stok") %></span>
                        </div>
                    </div>
                    <div style="display: block; width: 100%; text-align: center; margin-top: 15px; box-sizing: border-box;">
					    <form action="laptop" method="POST" onsubmit="return confirm('Apakah abang yakin mau menghapus laptop ini?');" style="display: block; width: 100%;">
					        <input type="hidden" name="action" value="delete">
					        <input type="hidden" name="id_barang" value="<%= laptop.get("id_barang") %>">
					        
					        <button type="submit" class="btn btn-danger" style="background-color: #dc3545; color: white; border: none; padding: 10px 0; border-radius: 6px; cursor: pointer; font-weight: bold; width: 100%; display: block; box-sizing: border-box;">
					            Hapus Produk
					        </button>
					    </form>
					</div>
                </div>
        </div>
    <% 
            } // <--- Ini penutup perulangan laptop/while/for abang yang tadi hilang!
        } else { 
    %>
        <div class="col-12 w-100 text-center text-muted py-5 card bg-white">
            <h5>Belum ada data laptop di database atau Server belum dijalankan lewat Servlet.</h5>
        </div>
    <% 
        } 
    %>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>