package com.pajak.taxmanagement.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.pajak.taxmanagement.model.TaxCategory;
import com.pajak.taxmanagement.model.TaxTransaction;
import com.pajak.taxmanagement.model.User;
import com.pajak.taxmanagement.repository.TaxCategoryRepository;
import com.pajak.taxmanagement.repository.TaxTransactionRepository;
import com.pajak.taxmanagement.repository.UserRepository;

import jakarta.transaction.Transactional;

@Service
public class TaxService {

    @Autowired
    private TaxTransactionRepository transactionRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TaxCategoryRepository categoryRepository;

    public void completeOnboarding(Long userId) {
        User user = userRepository.findById(userId).orElse(null);
        if (user != null) {
            user.setOnboarded(true);
            userRepository.save(user);
        }
    }

    /**
     * Versi Perbaikan Mutlak: Menghitung nominal dan menyimpan data secara aman
     */
    @Transactional
    public void processTaxCalculation(Long userId, Long categoryId, Double amount) {
        // 1. Validasi keberadaan User dan Kategori di Database
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User dengan ID " + userId + " tidak ditemukan."));
                
        TaxCategory category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new RuntimeException("Kategori master pajak dengan ID " + categoryId + " belum ada di database."));

        // 2. Mengambil tarif (base_rate) secara dinamis dari database, default ke 10% jika kosong
        Double rate = (category.getBaseRate() != null) ? category.getBaseRate() : 0.10;

        // 3. Menghitung nominal hasil perhitungan pajak
        Double calculatedTax = amount * rate;

        // 4. Menyusun objek transaksi baru untuk disimpan
        TaxTransaction transaction = new TaxTransaction();
        transaction.setUser(user);
        transaction.setCategory(category);
        transaction.setTaxableAmount(amount);
        transaction.setCalculatedTax(calculatedTax);
        transaction.setStatus("UNPAID"); // Default status

        // 5. Eksekusi simpan ke database tax_transactions
        transactionRepository.save(transaction);
    }
}