package com.pajak.taxmanagement.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "users") // Menghubungkan langsung ke tabel 'users' di DB kamu
@Data
@NoArgsConstructor  // Menjamin constructor kosong otomatis dibuat (Wajib untuk JPA)
@AllArgsConstructor // Menjamin constructor penuh otomatis dibuat untuk kemudahan coding
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;
    
    @Column(nullable = false)
    private String password;
    
    private String fullName;
    
    private String photoPath = "default.png";
    
    private String role = "USER"; // Default role: USER atau ADMIN
    
    private boolean onboarded = false;

    // Field Tambahan untuk Biodata Onboarding (Sesuai kolom DB)
    private String address;
    private String phoneNumber;
    private String jobTitle;
}