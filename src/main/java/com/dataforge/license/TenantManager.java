package com.dataforge.license;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * TenantManager - Gestion des tenants et utilisateurs.
 */
public final class TenantManager {

    private final Map<String, Tenant> tenants;
    private IUserRepository userRepository;

    public TenantManager() {
        this.tenants = new HashMap<>();
    }

    public TenantManager(final IUserRepository userRepository) {
        this.tenants        = new HashMap<>();
        this.userRepository = userRepository;
    }

    public Tenant createTenant(final String name) {
        String tenantId = "T-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Tenant tenant = new Tenant(tenantId, name);
        tenants.put(tenantId, tenant);
        return tenant;
    }

    public void addUserToTenant(final String tenantId, final User user) {
        Tenant tenant = tenants.get(tenantId);
        if (tenant != null && user != null) {
            tenant.addUser(user.getUserId());
            user.setTenantId(tenantId);
        }
    }

    public void deleteUser(final String userId) {
        if (userRepository != null) {
            userRepository.delete(userId);
        }
        // Retire l'user de tous les tenants
        for (Tenant tenant : tenants.values()) {
            tenant.getUsers().remove(userId);
        }
    }

    public Tenant getTenant(final String tenantId) {
        return tenants.get(tenantId);
    }
}
