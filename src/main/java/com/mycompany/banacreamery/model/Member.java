package com.mycompany.banacreamery.model;

import java.io.Serializable;

// Entitas data pelanggan member yang mendukung serialisasi berkas biner (.dat)
public class Member implements Serializable {
    private static final long serialVersionUID = 1L;

    private String idMember;
    private String namaMember;
    private String email;

    // Konstruktor default jika email member tidak diisi
    public Member(String idMember, String namaMember) {
        this(idMember, namaMember, "-");
    }

    public Member(String idMember, String namaMember, String email) {
        this.idMember = idMember;
        this.namaMember = namaMember;
        this.email = email;
    }

    public String getIdMember() { return idMember; }
    public String getNamaMember() { return namaMember; }
    public String getEmail() { return (email == null || email.isBlank()) ? "-" : email; }
}