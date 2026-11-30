package com.meditrack.counterfeit.model;

import jakarta.persistence.*;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.HexFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Entity
@Table(name = "scan_blocks")
public class ScanLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long blockIndex;

    private String previousHash; // Chained ledger tracking link
    private String blockHash;    // Unique signature of this entire scan event block

    private String userId;
    private String userRole;
    private String generatedHash; // The target medicine's original unique key
    private double longitude;
    private double latitude;
    private LocalDateTime timestamp;

    private String verificationStatus; // GENUINE, FLAGGED_CLONED_QR_DETECTED, etc.

    public ScanLog(){

    }

    public ScanLog(String userId, String userRole, String generatedHash, double longitude, double latitude, String previousHash, String verificationStatus) {
        this.userId = userId;
        this.userRole = userRole;
        this.generatedHash = generatedHash;
        this.longitude = longitude;
        this.latitude = latitude;
        this.timestamp = LocalDateTime.now();
        this.previousHash = previousHash;
        this.verificationStatus = verificationStatus;
        this.blockHash = calculateBlockHash();
    }

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "generatedHash", referencedColumnName = "generatedHash", insertable = false, updatable = false)
    private MedicineBatch medicineBatch;

    // Add a getter method for Thymeleaf parsing resolution loops
    public MedicineBatch getMedicineBatch() {
        return medicineBatch;
    }

    public String calculateBlockHash() {
        try {
            String rawBlockData = previousHash + ":" + generatedHash + ":" + latitude + ":" + longitude + ":" + timestamp + ":" + verificationStatus;
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(rawBlockData.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hashBytes);
        } catch (Exception e) {
            throw new RuntimeException("Error executing blockchain mining process", e);
        }
    }

    public String getUserId() {
        return userId;
    }

    public String getUserRole() {
        return userRole;
    }

    public String getGeneratedHash() {
        return generatedHash;
    }

    public double getLongitude() {
        return longitude;
    }

    public double getLatitude() {
        return latitude;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String toString() {
        return "ScanLog{" +
                "userId='" + userId + '\'' +
                ", userRole='" + userRole + '\'' +
                ", generatedHash='" + generatedHash + '\'' +
                ", longitude=" + longitude +
                ", latitude=" + latitude +
                ", timestamp='" + timestamp + '\'' +
                '}';
    }

    public Long getBlockIndex() {
        return blockIndex;
    }

    public void setBlockIndex(Long blockIndex) {
        this.blockIndex = blockIndex;
    }

    public String getBlockHash() {
        return blockHash;
    }

    public String getPreviousHash() {
        return previousHash;
    }

    public void setPreviousHash(String previousHash) {
        this.previousHash = previousHash;
    }

    public void setBlockHash(String blockHash) {
        this.blockHash = blockHash;
    }

    public String getVerificationStatus() {
        return verificationStatus;
    }

    public void setVerificationStatus(String verificationStatus) {
        this.verificationStatus = verificationStatus;
    }
}
