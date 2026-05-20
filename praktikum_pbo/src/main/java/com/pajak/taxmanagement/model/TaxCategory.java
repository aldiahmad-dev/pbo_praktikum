package com.pajak.taxmanagement.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "tax_categories")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TaxCategory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    
    private Double baseRate; // Mencocokkan kolom base_rate di database kamu

    private String description; // Mencocokkan kolom description di database kamu
}