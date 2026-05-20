manajemen_pajak_dbmanajemen_pajak_dbmanajemen_pajak_dbmanajemen_pajak_dbmanajemen_pajak_dbmanajemen_pajak_dbmanajemen_pajak_dbmanajemen_pajak_dbmanajemen_pajak_dbsubtrackerdbusersuserssubscriptionssubscriptionCREATE TABLE log_kecurangan (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nama_mahasiswa VARCHAR(100) DEFAULT 'User_CBT_01',
    jenis_pelanggaran VARCHAR(255) NOT NULL, 
    waktu_kejadian DATETIME DEFAULT CURRENT_TIMESTAMP,
    file_bukti VARCHAR(255),
    skor_kecurigaan FLOAT
);

INSERT INTO tax_categories (id, name) VALUES 
(1, 'Penghasilan'),
(2, 'Kendaraan'),
(3, 'Properti'),
(4, 'Konsumsi')
ON DUPLICATE KEY UPDATE name=VALUES(NAME);
