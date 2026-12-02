package com.supportia.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "mot_cle")

public class MotCle{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message= "Le libellé est obligatoire")
    @Size(max=50)
    @Column(nullable = false, unique = true, length = 50)
    private String libelle;

    public MotCle() {
    }
        public MotCle(String libelle) {
            this.libelle = libelle;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getLibelle() { return libelle; }
    public void setLibelle(String libelle) { this.libelle = libelle; }
}