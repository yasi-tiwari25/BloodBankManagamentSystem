package com.bloodbank.model;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Entity
@Table(name = "BLOOD_STOCK")
public class BloodStock implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "stock_seq")
    @SequenceGenerator(name = "stock_seq", sequenceName = "STOCK_ID_SEQ", allocationSize = 1)
    @Column(name = "STOCK_ID")
    private int stockId;

    @ManyToOne
    @JoinColumn(name = "DONOR_ID", nullable = false)
    private Donor donor;

    @Column(name = "BLOOD_GROUP", nullable = false)
    private String bloodGroup;

    @Temporal(TemporalType.DATE)
    @Column(name = "COLLECTION_DATE", nullable = false)
    private Date collectionDate;

    @Temporal(TemporalType.DATE)
    @Column(name = "EXPIRY_DATE", nullable = false)
    private Date expiryDate;

    @Column(name = "STATUS", nullable = false)
    private String status; // e.g., "Available", "Dispensed", "Expired"

    // Getters and Setters

    public int getStockId() {
        return stockId;
    }

    public void setStockId(int stockId) {
        this.stockId = stockId;
    }

    public Donor getDonor() {
        return donor;
    }

    public void setDonor(Donor donor) {
        this.donor = donor;
    }

    public String getBloodGroup() {
        return bloodGroup;
    }

    public void setBloodGroup(String bloodGroup) {
        this.bloodGroup = bloodGroup;
    }

    public Date getCollectionDate() {
        return collectionDate;
    }

    public void setCollectionDate(Date collectionDate) {
        this.collectionDate = collectionDate;
    }

    public Date getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(Date expiryDate) {
        this.expiryDate = expiryDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}

