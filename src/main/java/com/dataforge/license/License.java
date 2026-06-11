package com.dataforge.license;

import java.time.LocalDate;
import java.util.List;

/**
 * License - Classe abstraite.
 * Definit le comportement commun a toutes les licences
 */
public abstract class License {

    private String key;
    private String tenantId;
    private LocalDate expiresAt;
    private int usageCount;
    private String status;

    public License() { }

    public License(final String key, final String tenantId, final LocalDate expiresAt) {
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

    public String getKey()              {
        return key;
    }
    public String getTenantId()         {
        return tenantId;
    }
    public LocalDate getExpiresAt()     {
        return expiresAt;
    }
    public int getUsageCount()          {
        return usageCount;
    }
    public String getStatus()           {
        return status;
    }

    public void setKey(final String key)              {
        this.key = key;
    }
    public void setTenantId(final String tenantId)    {
        this.tenantId = tenantId;
    }
    public void setExpiresAt(final LocalDate expiresAt){
        this.expiresAt = expiresAt;
    }
    public void setUsageCount(final int usageCount)   {
        this.usageCount = usageCount;
    }
    public void setStatus(final String status)        {
        this.status = status;
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + " | Key: " + key
                + " | Status: " + status + " | Usage: " + usageCount;
    }
}
