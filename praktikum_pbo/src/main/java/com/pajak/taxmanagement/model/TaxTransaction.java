package com.pajak.taxmanagement.model;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "tax_transactions") // Menghubungkan langsung ke tabel tax_transactions di database kamu
@Data
@NoArgsConstructor  // Constructor kosong otomatis untuk kebutuhan JPA/Hibernate
@AllArgsConstructor // Constructor lengkap untuk kemudahan pembuatan objek di Service
public class TaxTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false) // Mencegah transaksi tanpa user
    private User user;

    @ManyToOne
    @JoinColumn(name = "category_id", nullable = false) // Mencegah transaksi tanpa kategori pajak
    private TaxCategory category;

    private Double taxableAmount; // Nominal dasar (misal gaji bruto)
    
    private Double calculatedTax; // Hasil hitung pajaknya

    private String status;        // PAID / UNPAID

    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        if (this.status == null) {
            this.status = "UNPAID"; // Default status jika frontend tidak mengirimkan status
        }
    }
}