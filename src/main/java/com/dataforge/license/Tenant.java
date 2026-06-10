package com.dataforge.license;

import java.util.ArrayList;
import java.util.List;

public class Tenant {

    private String tenantId;
    private String name;
    private List<String> userIds;

    public Tenant() {
        this.userIds = new ArrayList<>();
    }

    public Tenant(String tenantId, String name) {
        this.tenantId = tenantId;
        this.name = name;
        this.userIds = new ArrayList<>();
    }

    public String getTenantId() { return tenantId; }
    public void setTenantId(String tenantId) { this.tenantId = tenantId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public void addUser(String userId) {
        if (!userIds.contains(userId)) {
            userIds.add(userId);
        }
    }

    public List<String> getUsers() {
        return new ArrayList<>(userIds);
    }
}