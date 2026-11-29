<?php
require_once "koneksi.php";

$name     = isset($_POST['name']) ? trim($_POST['name']) : '';
$username = isset($_POST['username']) ? trim($_POST['username']) : '';
$password = isset($_POST['password']) ? trim($_POST['password']) : '';
$role     = isset($_POST['role']) ? strtolower(trim($_POST['role'])) : 'user';

// Validasi input wajib
if (empty($name) || empty($username) || empty($password)) {
    echo json_encode([
        "result" => "error",
        "message" => "Nama, username, dan password tidak boleh kosong"
    ]);
    exit();
}

// Pastikan role sesuai dengan ENUM('user', 'admin') pada tabel users
if ($role === 'customer') {
    $role = 'user';
}
if ($role !== 'admin' && $role !== 'user') {
    $role = 'user';
}

// Cek apakah username sudah digunakan
$checkStmt = $conn->prepare("SELECT id FROM users WHERE username = ?");
$checkStmt->bind_param("s", $username);
$checkStmt->execute();
$checkRes = $checkStmt->get_result();

if ($checkRes->num_rows > 0) {
    echo json_encode([
        "result" => "error",
        "message" => "Username sudah digunakan, silakan pilih username lain"
    ]);
    $checkStmt->close();
    $conn->close();
    exit();
}
$checkStmt->close();

// Simpan user baru ke database
$stmt = $conn->prepare("INSERT INTO users (username, password, name, role) VALUES (?, ?, ?, ?)");
$stmt->bind_param("ssss", $username, $password, $name, $role);

if ($stmt->execute()) {
    echo json_encode([
        "result" => "success",
        "message" => "Registrasi berhasil! Silakan login dengan akun Anda.",
        "inserted_id" => $stmt->insert_id
    ]);
} else {
    echo json_encode([
        "result" => "error",
        "message" => "Registrasi gagal: " . $stmt->error
    ]);
}

$stmt->close();
$conn->close();
?>
