package com.dataforge.license;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class TenantManager {

    private Map<String, Tenant> tenants;

    public TenantManager() {
        this.tenants = new HashMap<>();
    }

    public Tenant createTenant(String name) {
        String tenantId = UUID.randomUUID().toString().substring(0, 8);
        Tenant tenant = new Tenant(tenantId, name);
        tenants.put(tenantId, tenant);
        return tenant;
    }

    public void addUserToTenant(String tenantId, User user) {
        Tenant tenant = tenants.get(tenantId);
        if (tenant != null && user != null) {
            tenant.addUser(user.getUserId());
            user.setTenantId(tenantId);
        }
    }

    public Tenant getTenant(String tenantId) {
        return tenants.get(tenantId);
    }
}