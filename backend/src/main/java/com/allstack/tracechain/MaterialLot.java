package com.allstack.tracechain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "material_lots")
public class MaterialLot {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String lotCode;

    @Column(nullable = false)
    private String materialName;

    @Column(nullable = false)
    private String stage; // SUPPLIER_INTAKE, PROCESSING, QA_HOLD, FINISHED_GOODS, RECALLED

    private String parentLotCode;
    private String supplierName;
    private String certificateRef;
    private String checkpointStatus;
    private Instant updatedAt = Instant.now();

    public Long getId() { return id; }
    public String getLotCode() { return lotCode; }
    public void setLotCode(String lotCode) { this.lotCode = lotCode; }
    public String getMaterialName() { return materialName; }
    public void setMaterialName(String materialName) { this.materialName = materialName; }
    public String getStage() { return stage; }
    public void setStage(String stage) { this.stage = stage; }
    public String getParentLotCode() { return parentLotCode; }
    public void setParentLotCode(String parentLotCode) { this.parentLotCode = parentLotCode; }
    public String getSupplierName() { return supplierName; }
    public void setSupplierName(String supplierName) { this.supplierName = supplierName; }
    public String getCertificateRef() { return certificateRef; }
    public void setCertificateRef(String certificateRef) { this.certificateRef = certificateRef; }
    public String getCheckpointStatus() { return checkpointStatus; }
    public void setCheckpointStatus(String checkpointStatus) { this.checkpointStatus = checkpointStatus; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
