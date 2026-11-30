package com.meditrack.counterfeit.model;

import jakarta.persistence.*;

@Entity
@Table(name = "manufacturers")
public class Manufacturer {

    @Id // 👈 MAKE SURE THIS IS HERE
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String companyName;
    private String username;
    private String password;

    public Manufacturer() {
    }

    public Manufacturer(String companyName, String username, String password) {
        this.companyName = companyName;
        this.username = username;
        this.password = password;
    }

    public String getDisplayId(){
        return String.format("MFG-%04d", id != null ? id : 0);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
