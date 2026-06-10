package com.dataforge.license;

import java.time.LocalDate;
import java.util.List;

/**
 * License - Classe abstraite
 * Definit le comportement commun a toutes les licences
 */
public abstract class License {

    protected String key;
    protected String tenantId;
    protected LocalDate expiresAt;
    protected int usageCount;
    protected String status;

    public License() {}

    public License(String key, String tenantId, LocalDate expiresAt) {
        this.key        = key;
        this.tenantId   = tenantId;
        this.expiresAt  = expiresAt;
        this.usageCount = 0;
        this.status     = "ACTIVE";
    }

    // Retourne les fonctionnalites autorisees selon le type de licence
    public abstract List<String> getFeatures();

    // Incremente le compteur d'usage
    public void incrementUsage() {
        this.usageCount++;
    }

    public String getKey()              { return key; }
    public String getTenantId()         { return tenantId; }
    public LocalDate getExpiresAt()     { return expiresAt; }
    public int getUsageCount()          { return usageCount; }
    public String getStatus()           { return status; }

    public void setKey(String key)              { this.key = key; }
    public void setTenantId(String tenantId)    { this.tenantId = tenantId; }
    public void setExpiresAt(LocalDate expiresAt){ this.expiresAt = expiresAt; }
    public void setUsageCount(int usageCount)   { this.usageCount = usageCount; }
    public void setStatus(String status)        { this.status = status; }

    @Override
    public String toString() {
        return getClass().getSimpleName() + " | Key: " + key
                + " | Status: " + status + " | Usage: " + usageCount;
    }
}
