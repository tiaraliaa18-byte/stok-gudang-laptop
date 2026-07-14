<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Tambah Laptop Baru</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <style>
        body { background-color: #f4f6f9; font-family: 'Segoe UI', sans-serif; }
        .card-form { max-width: 600px; margin: 40px auto; background: white; border-radius: 12px; box-shadow: 0 4px 15px rgba(0,0,0,0.05); border: none; }
        .form-label { font-weight: 600; color: #4e73df; }
    </style>
</head>
<body>

    <div class="container">
        <div class="card card-form p-4">
            <h4 class="fw-bold text-primary mb-4">➕ Tambah Laptop Baru</h4>
            
            <form action="laptop" method="POST" enctype="multipart/form-data">
                
                <div class="mb-3">
                    <label for="kode_barang" class="form-label">Kode Laptop</label>
                    <input type="text" class="form-control" id="kode_barang" name="kode_barang" placeholder="Contoh: LPT01" required>
                </div>

                <div class="mb-3">
                    <label for="nama_barang" class="form-label">Nama Laptop</label>
                    <input type="text" class="form-control" id="nama_barang" name="nama_barang" placeholder="Contoh: ASUS TUF Gaming A16" required>
                </div>

                <div class="mb-3">
                    <label for="prosesor" class="form-label">Prosesor</label>
                    <input type="text" class="form-control" id="prosesor" name="prosesor" placeholder="Contoh: Intel i5" required>
                </div>

                <div class="mb-3">
                    <label for="ram" class="form-label">Kapasitas RAM</label>
                    <input type="text" class="form-control" id="ram" name="ram" placeholder="Contoh: 16 GB" required>
                </div>

                <div class="mb-3">
                    <label for="storage" class="form-label">Penyimpanan</label>
                    <input type="text" class="form-control" id="storage" name="storage" placeholder="Contoh: 512 GB " required>
                </div>

                <div class="mb-3">
                    <label for="layar" class="form-label">Ukuran Layar</label>
                    <input type="text" class="form-control" id="layar" name="layar" placeholder="Contoh: 16 inci" required>
                </div>

                <div class="mb-3">
                    <label for="harga" class="form-label">Harga</label>
                    <input type="text" class="form-control" id="harga" name="harga" placeholder="Contoh: 12500000" required>
                </div>

                <div class="mb-3">
                    <label for="stok" class="form-label">Stok Awal</label>
                    <input type="number" class="form-control" id="stok" name="stok" placeholder="Contoh: 5" required>
                </div>
				
				<form action="laptop" method="POST" enctype="multipart/form-data">

    				<div class="mb-3">
        				<label for="gambar" class="form-label">Upload Foto Laptop</label>
        				<input type="file" class="form-control" id="gambar" name="gambar" accept="image/*" required>
        				<div class="form-text">Foto akan di tampilkan di list stok laptop.</div>
    				</div>

    				<div class="mt-4 d-flex gap-2">
        				<button type="submit" class="btn btn-primary fw-semibold px-4">Simpan Data</button>
        				<a href="laptop" class="btn btn-secondary fw-semibold px-4">Batal</a>
    				</div>
				</form>
            </form>
        </div>
    </div>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>