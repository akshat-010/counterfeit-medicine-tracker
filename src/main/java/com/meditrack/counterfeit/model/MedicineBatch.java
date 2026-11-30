package com.meditrack.counterfeit.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "medicine_batches")
public class MedicineBatch {

    @Id
    private String generatedHash; // Using the computed SHA-256 string as our Primary Key

    private Long userId;
    private String medicineName;
    private String batchId;
    private String manufacturer;


    public MedicineBatch(){

    }
    public MedicineBatch(Long userId, String medicineName, String batchId, String manufacturer) {
        this.userId = userId;
        this.medicineName = medicineName;
        this.batchId = batchId;
        this.manufacturer = manufacturer;
    }

    public String getGeneratedHash() {
        return generatedHash;
    }

    public Long getUserId() {
        return userId;
    }

    public String getMedicineName() {
        return medicineName;
    }

    public String getBatchId() {
        return batchId;
    }

    public String getManufacturer() {
        return manufacturer;
    }

    public void setGeneratedHash(String generatedHash) {
        this.generatedHash = generatedHash;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public void setMedicineName(String medicineName) {
        this.medicineName = medicineName;
    }

    public void setBatchId(String batchId) {
        this.batchId = batchId;
    }

    public void setManufacturer(String manufacturer) {
        this.manufacturer = manufacturer;
    }

    public String toString() {
        return "MedicineBatch{" +
                "id=" + userId +
                ", medicineName='" + medicineName + '\'' +
                ", batchId='" + batchId + '\'' +
                ", manufacturer='" + manufacturer + '\'' +
                '}';
    }
}
