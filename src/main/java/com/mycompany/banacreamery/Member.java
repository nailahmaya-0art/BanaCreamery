package com.mycompany.banacreamery;

import java.io.Serializable;

public class Member implements Serializable {
    private static final long serialVersionUID = 1L;

    private String idMember;
    private String namaMember;
    private String email;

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