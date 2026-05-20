package com.pajak.taxmanagement.controller;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.pajak.taxmanagement.model.TaxTransaction;
import com.pajak.taxmanagement.repository.TaxTransactionRepository;
import com.pajak.taxmanagement.service.TaxService;

@RestController
@RequestMapping("/api/tax")
@CrossOrigin(origins = "*")
public class TaxController {

    @Autowired
    private TaxService taxService;

    @Autowired
    private TaxTransactionRepository transactionRepository;

    // Mendapatkan semua transaksi (untuk Admin)
    @GetMapping("/all")
    public List<TaxTransaction> getAllTransactions() {
        return transactionRepository.findAll();
    }

    /**
     * Mendapatkan transaksi spesifik per user untuk tabel riwayat di dashboard
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<TaxTransaction>> getTransactionsByUserId(@PathVariable Long userId) {
        try {
            List<TaxTransaction> transactions = transactionRepository.findByUserId(userId);
            return ResponseEntity.ok(transactions);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @PostMapping("/onboarding-complete/{userId}")
    public ResponseEntity<?> completeOnboarding(@PathVariable Long userId) {
        try {
            taxService.completeOnboarding(userId);
            return ResponseEntity.ok(Collections.singletonMap("status", "success"));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Collections.singletonMap("error", e.getMessage()));
        }
    }

    /**
     * VERSI JALUR AMAN: Menangani kalkulasi pajak tanpa membuat frontend/modal stuck
     */
    @PostMapping("/calculate")
    public ResponseEntity<?> calculate(@RequestBody Map<String, Object> payload) {
        try {
            // 1. Konversi manual payload JSON frontend dengan aman
            Long userId = Long.valueOf(payload.get("userId").toString());
            Long categoryId = Long.valueOf(payload.get("categoryId").toString());
            Double amount = Double.valueOf(payload.get("amount").toString());

            // 2. Memproses logika hitung & simpan melalui TaxService terbaru
            taxService.processTaxCalculation(userId, categoryId, amount);
            
            // 3. Jika berhasil melewati baris di atas, kirim status sukses murni
            return ResponseEntity.ok(Map.of(
                "status", "success",
                "message", "Data pajak berhasil disimpan!"
            ));

        } catch (RuntimeException e) {
            // Jika validasi database gagal (misal User/Category kosong), tangkap pesan aslinya di sini
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                "status", "error",
                "error", e.getMessage()
            ));
        } catch (Exception e) {
            // Proteksi global jika terjadi error sistem tak terduga
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                "status", "error",
                "error", "Terjadi kesalahan internal: " + e.getMessage()
            ));
        }
    }
}