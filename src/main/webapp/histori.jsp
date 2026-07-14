<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.util.List, java.util.Map" %>
<%
    // Proteksi Keamanan: Jika admin belum login, kembalikan ke login.jsp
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
    <title>Histori Aktivitas Admin</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    
    <style>
        body { background-color: #f4f6f9; font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; }
        nav { background-color: #4e73df; padding: 15px 20px; color: white; box-shadow: 0 4px 6px rgba(0,0,0,0.1); margin-bottom: 30px; }
        .card-table { background: white; border: none; border-radius: 12px; box-shadow: 0 4px 12px rgba(0,0,0,0.05); padding: 25px; }
        .table th { background-color: #f8f9fa; color: #4e73df; font-weight: 600; border-bottom: 2px solid #e3e6f0; }
        .badge-activity { font-size: 0.85rem; padding: 6px 12px; border-radius: 20px; }
    </style>
</head>
<body>

    <nav class="d-flex justify-content-between align-items-center">
        <div class="fw-bold fs-5"><i class="fa-solid fa-clock-rotate-left me-2"></i>LOG HISTORI AKTIVITAS TOKO</div>
        <a href="laptop" class="btn btn-light btn-sm fw-semibold text-primary"><i class="fa-solid fa-arrow-left me-1"></i> Kembali ke Dashboard</a>
    </nav>

    <div class="container mb-5">
        <div class="card-table">
            <h4 class="text-dark fw-bold mb-4">Riwayat Aksi Anda</h4>
            
            <div class="table-responsive">
                <table class="table table-hover align-middle">
                    <thead>
                        <tr>
                            <th width="8%">ID Log</th>
                            <th width="15%">Nama Admin</th>
                            <th width="15%">Aktivitas</th>
                            <th width="42%">Deskripsi Aksi</th>
                            <th width="20%">Waktu Kejadian</th>
                        </tr>
                    </thead>
                    <tbody>
                        <%
                            // Mengambil dataHistori dari LaptopServlet.java yang dilempar lewat request
                            List<Map<String, String>> historiList = (List<Map<String, String>>) request.getAttribute("dataHistori");
                            
                            if (historiList != null && !historiList.isEmpty()) {
                                for (Map<String, String> log : historiList) {
                                    // Berikan warna badge dinamis sesuai jenis aksi admin
                                    String badgeClass = "bg-primary";
                                    String aksi = log.get("aktivitas") != null ? log.get("aktivitas").toLowerCase() : "";
                                    if (aksi.contains("tambah") || aksi.contains("insert")) {
                                        badgeClass = "bg-success";
                                    } else if (aksi.contains("ubah") || aksi.contains("update")) {
                                        badgeClass = "bg-warning text-dark";
                                    } else if (aksi.contains("hapus") || aksi.contains("delete")) {
                                        badgeClass = "bg-danger";
                                    }
                        %>
                        <tr>
                            <td><span class="text-muted fw-semibold">#<%= log.get("id_log") %></span></td>
                            <td><strong><%= log.get("nama_admin") %></strong></td>
                            <td><span class="badge <%= badgeClass %> badge-activity"><%= log.get("aktivitas") %></span></td>
                            <td class="text-secondary"><%= log.get("deskripsi") %></td>
                            <td class="text-muted" style="font-size: 0.9rem;"><i class="fa-regular fa-calendar-days me-1"></i> <%= log.get("waktu") %></td>
                        </tr>
                        <%
                                }
                            } else {
                        %>
                        <tr>
                            <td colspan="5" class="text-center py-5 text-muted">
                                <i class="fa-solid fa-folder-open fs-2 mb-3 d-block text-black-50"></i>
                                Belum ada catatan histori aktivitas untuk akun admin ini di database.
                            </td>
                        </tr>
                        <%
                            }
                        %>
                    </tbody>
                </table>
            </div>
        </div>
    </div>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>