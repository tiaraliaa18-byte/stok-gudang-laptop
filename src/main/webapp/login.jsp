<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Login Admin - Catatan Toko Laptop</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    
    <style>
        body {
            background: linear-gradient(135deg, #1e3c72 0%, #2a5298 100%);
            min-height: 100vh;
            display: flex;
            align-items: center;
            justify-content: center;
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
            margin: 0;
        }
        .login-card {
            background: rgba(255, 255, 255, 0.95);
            border: none;
            border-radius: 16px;
            box-shadow: 0 15px 35px rgba(0, 0, 0, 0.2);
            width: 100%;
            max-width: 420px;
            padding: 40px 35px;
            transition: transform 0.3s ease;
        }
        .login-card:hover {
            transform: translateY(-5px);
        }
        .brand-icon {
            width: 70px;
            height: 70px;
            background: #4e73df;
            color: white;
            border-radius: 50%;
            display: flex;
            align-items: center;
            justify-content: center;
            font-size: 32px;
            margin: 0 auto 20px auto;
            box-shadow: 0 4px 10px rgba(78, 115, 223, 0.4);
        }
        .form-label {
            font-weight: 600;
            color: #495057;
            font-size: 0.9rem;
        }
        .input-group-text {
            background-color: #f8f9fa;
            border-right: none;
            color: #9fa6b2;
        }
        .form-control {
            border-left: none;
            padding: 10px 12px;
            font-size: 0.95rem;
        }
        .form-control:focus {
            box-shadow: none;
            border-color: #ced4da;
        }
        .input-group:focus-within .input-group-text {
            border-color: #4e73df;
            color: #4e73df;
        }
        .input-group:focus-within .form-control {
            border-color: #4e73df;
        }
        .btn-login {
            background: linear-gradient(135deg, #4e73df 0%, #224abe 100%);
            border: none;
            padding: 12px;
            font-weight: 600;
            font-size: 1rem;
            border-radius: 8px;
            box-shadow: 0 4px 12px rgba(78, 115, 223, 0.3);
            transition: all 0.3s ease;
        }
        .btn-login:hover {
            background: linear-gradient(135deg, #224abe 0%, #1e3c72 100%);
            transform: translateY(1px);
            box-shadow: 0 2px 6px rgba(78, 115, 223, 0.2);
        }
        .system-title {
            font-size: 1.4rem;
            font-weight: 700;
            color: #2c3e50;
        }
        .system-subtitle {
            font-size: 0.85rem;
            color: #7f8c8d;
        }
    </style>
</head>
<body>

<div class="login-card">
    <div class="brand-icon">
        <i class="fa-solid fa-laptop-code"></i>
    </div>
    
    <div class="text-center mb-4">
        <h3 class="system-title m-0">Sistem Admin</h3>
        <p class="system-subtitle m-0">Katalog Digital & Stok Toko Laptop</p>
    </div>
    
    <%-- Alert Validasi Error Gagal Login --%>
    <% if (request.getParameter("error") != null) { %>
        <div class="alert alert-danger d-flex align-items-center justify-content-center py-2" role="alert" style="font-size: 0.85rem; border-radius: 8px;">
            <i class="fa-solid fa-circle-exclamation me-2"></i>
            <div>Username atau Password Salah!</div>
        </div>
    <% } %>

    <form action="Login" method="post" class="mt-3">
        <div class="mb-3">
            <label for="username" class="form-label">Username Admin</label>
            <div class="input-group">
                <span class="input-group-text"><i class="fa-solid fa-user"></i></span>
                <input type="text" class="form-control" id="username" name="username" placeholder="Masukkan username" required autocomplete="off">
            </div>
        </div>
        
        <div class="mb-4">
            <label for="password" class="form-label">Password</label>
            <div class="input-group">
                <span class="input-group-text"><i class="fa-solid fa-lock"></i></span>
                <input type="password" class="form-control" id="password" name="password" placeholder="Masukkan password" required>
            </div>
        </div>
        
        <button type="submit" class="btn btn-primary btn-login w-100 text-white">
            Masuk Sistem <i class="fa-solid fa-right-to-bracket ms-1"></i>
        </button>
    </form>
</div>

</body>
</html>