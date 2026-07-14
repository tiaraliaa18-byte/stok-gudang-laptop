<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.util.Map" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Detail & Update Data Laptop</title>
    <style>
        body {
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
            background-color: #f4f7f6;
            margin: 0;
            padding: 40px;
        }
        .container {
            max-width: 900px;
            margin: 0 auto;
            background: #ffffff;
            padding: 30px;
            border-radius: 12px;
            box-shadow: 0 4px 15px rgba(0,0,0,0.05);
        }
        .header {
            border-bottom: 2px solid #eaeeef;
            padding-bottom: 15px;
            margin-bottom: 25px;
        }
        .header h2 {
            color: #2c3e50;
            margin: 0;
        }
        .content-layout {
            display: table;
            width: 100%;
        }
        .image-section {
            display: table-cell;
            width: 40%;
            vertical-align: top;
            text-align: center;
            padding-right: 30px;
        }
        .image-section img {
            max-width: 100%;
            border-radius: 8px;
            box-shadow: 0 2px 8px rgba(0,0,0,0.1);
        }
        .detail-section {
            display: table-cell;
            width: 60%;
            vertical-align: top;
        }
        .spec-table {
            width: 100%;
            border-collapse: collapse;
            margin-bottom: 25px;
        }
        .spec-table td {
            padding: 10px 5px;
            border-bottom: 1px solid #f1f1f1;
        }
        .spec-label {
            font-weight: bold;
            color: #7f8c8d;
            width: 35%;
        }
        .form-group {
            margin-bottom: 15px;
        }
        .form-control {
            width: 100%;
            padding: 8px 10px;
            border: 1px solid #ced4da;
            border-radius: 6px;
            box-sizing: border-box;
            font-family: inherit;
            color: #2c3e50;
        }
        .form-control:focus {
            border-color: #0d6efd;
            outline: none;
            box-shadow: 0 0 4px rgba(13,110,253,0.2);
        }
        .btn {
            padding: 10px 20px;
            border: none;
            border-radius: 6px;
            cursor: pointer;
            font-weight: bold;
            text-decoration: none;
            display: inline-block;
        }
        .btn-primary {
            background-color: #0d6efd;
            color: white;
        }
        .btn-secondary {
            background-color: #6c757d;
            color: white;
            margin-left: 10px;
        }
    </style>
</head>
<body>

<div class="container">
    <%
        // Mengambil data laptop dari request attribute yang dikirim oleh Servlet
        Map<String, String> laptop = (Map<String, String>) request.getAttribute("laptopData");
        if (laptop != null) {
    %>
    
    <div class="header">
        <h2>Edit Data: <%= laptop.get("nama_barang") %></h2>
    </div>

    <div class="content-layout">
        <div class="image-section">
            <img src="assets/images/<%= laptop.get("gambar") %>" alt="Foto Laptop">
            <p style="font-size: 0.85rem; color: #7f8c8d; margin-top: 10px;">File Gambar: <%= laptop.get("gambar") %></p>
        </div>

        <div class="detail-section">
            <form action="laptop" method="POST">
                <input type="hidden" name="action" value="updateLengkap">
                <input type="hidden" name="id_barang" value="<%= laptop.get("id_barang") %>">
                
                <table class="spec-table">
                    <tr>
                        <td class="spec-label">Kode Barang</td>
                        <td>
                            <input type="text" name="kode_barang" class="form-control" value="<%= laptop.get("kode_barang") %>" required>
                        </td>
                    </tr>
                    <tr>
                        <td class="spec-label">Nama Laptop</td>
                        <td>
                            <input type="text" name="nama_barang" class="form-control" value="<%= laptop.get("nama_barang") %>" required>
                        </td>
                    </tr>
                    <tr>
                        <td class="spec-label">Kategori</td>
                        <td>
                            <input type="text" name="kategori" class="form-control" value="<%= laptop.get("kategori") %>" required>
                        </td>
                    </tr>
                    <tr>
                        <td class="spec-label">Prosesor</td>
                        <td>
                            <input type="text" name="prosesor" class="form-control" value="<%= laptop.get("prosesor") %>" required>
                        </td>
                    </tr>
                    <tr>
                        <td class="spec-label">RAM</td>
                        <td>
                            <input type="text" name="ram" class="form-control" value="<%= laptop.get("ram") %>" required>
                        </td>
                    </tr>
                    <tr>
                        <td class="spec-label">Penyimpanan</td>
                        <td>
                            <input type="text" name="storage" class="form-control" value="<%= laptop.get("penyimpanan") %>" required>
                        </td>
                    </tr>
                    <tr>
                        <td class="spec-label">Ukuran Layar</td>
                        <td>
                            <input type="text" name="layar" class="form-control" value="<%= laptop.get("layar") %>" required>
                        </td>
                    </tr>
                    <tr>
                        <td class="spec-label">Harga Resmi (Rp)</td>
                        <td>
                            <input type="number" name="harga" class="form-control" value="<%= laptop.get("harga") %>" style="font-weight: bold; color: #198754;" required>
                        </td>
                    </tr>
                    <tr>
                        <td class="spec-label">Stok Unit</td>
                        <td>
                            <input type="number" name="stok" class="form-control" value="<%= laptop.get("stok") %>" min="0" required>
                        </td>
                    </tr>
                </table>

                <div style="margin-top: 20px;">
                    <button type="submit" class="btn btn-primary">Simpan Perubahan Data</button>
                    <a href="laptop" class="btn btn-secondary">Kembali</a>
                </div>
            </form>
        </div>
    </div>

    <% 
        } else { 
    %>
        <div style="text-align: center; padding: 40px;">
            <p style="color: red; font-weight: bold;">Gagal memuat data detail laptop.</p>
            <a href="laptop" class="btn btn-secondary">Kembali ke Katalog</a>
        </div>
    <% 
        } 
    %>
</div>

</body>
</html>