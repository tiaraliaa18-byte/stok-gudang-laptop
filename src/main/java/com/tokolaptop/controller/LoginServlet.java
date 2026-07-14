package com.tokolaptop.controller;

import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/Login")
public class LoginServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    // Pastikan doGeT kosong atau mengarah ke login.jsp jika diakses langsung
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.sendRedirect("login.jsp");
    }

    // Method doPost untuk menangani pentalan dari form login.jsp
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String userIn = request.getParameter("username");
        String passIn = request.getParameter("password");
        
        // Simulasi validasi login sukses (bisa disesuaikan ke DB nanti)
        boolean loginSukses = true; 
        
        // --- PERBAIKAN: Bikin ID dan Nama dinamis mengikuti inputan username ---
        int idAdminDariDB = 1;
        String namaLengkapDariDB = "Admin Utama";
        
        if (userIn != null && userIn.equalsIgnoreCase("admin2")) {
            idAdminDariDB = 2;
            namaLengkapDariDB = "Admin 2";
        } else if (userIn != null && !userIn.equalsIgnoreCase("admin")) {
            // Jika mengetik username lain selain admin / admin2, sesuaikan namanya secara otomatis
            idAdminDariDB = 3;
            namaLengkapDariDB = userIn; 
        }
        // ----------------------------------------------------------------------
        
        if (loginSukses) {
            HttpSession session = request.getSession();
            session.setAttribute("idAdminLogon", idAdminDariDB);
            session.setAttribute("usernameLogon", userIn);
            session.setAttribute("namaLogon", namaLengkapDariDB);
            
            // Melempar masuk ke servlet utama (Dashboard)
            response.sendRedirect("laptop");
        } else {
            response.sendRedirect("login.jsp?error=true");
        }
    }
}