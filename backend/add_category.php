<?php
require_once "koneksi.php";

$name        = isset($_POST['name']) ? trim($_POST['name']) : '';
$description = isset($_POST['description']) ? trim($_POST['description']) : '';
$icon_url    = isset($_POST['icon_url']) ? trim($_POST['icon_url']) : '';

if (empty($name)) {
    echo json_encode([
        "result" => "error",
        "message" => "Nama kategori tidak boleh kosong"
    ]);
    exit();
}

// Cek apakah nama kategori sudah ada
$checkStmt = $conn->prepare("SELECT id FROM categories WHERE LOWER(name) = LOWER(?)");
$checkStmt->bind_param("s", $name);
$checkStmt->execute();
$checkRes = $checkStmt->get_result();

if ($checkRes->num_rows > 0) {
    echo json_encode([
        "result" => "error",
        "message" => "Kategori dengan nama tersebut sudah ada"
    ]);
    $checkStmt->close();
    $conn->close();
    exit();
}
$checkStmt->close();

$stmt = $conn->prepare("INSERT INTO categories (name, description, icon_url) VALUES (?, ?, ?)");
$stmt->bind_param("sss", $name, $description, $icon_url);

if ($stmt->execute()) {
    echo json_encode([
        "result" => "success",
        "message" => "Kategori berhasil ditambahkan",
        "inserted_id" => $stmt->insert_id
    ]);
} else {
    echo json_encode([
        "result" => "error",
        "message" => "Gagal menambahkan kategori: " . $stmt->error
    ]);
}

$stmt->close();
$conn->close();
?>
