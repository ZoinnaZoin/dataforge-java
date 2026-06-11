package com.dataforge.license;

public class User {

    private String userId;
    private String login;
    private String passwordHash;
    private String tenantId;
    private Role role;

    public User() {}

    public User(String userId, String login, String passwordHash, String tenantId, Role role) {
        this.userId = userId;
        this.login = login;
        this.passwordHash = passwordHash;
        this.tenantId = tenantId;
        this.role = role;
    }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getLogin() { return login; }
    public void setLogin(String login) { this.login = login; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getTenantId() { return tenantId; }
    public void setTenantId(String tenantId) { this.tenantId = tenantId; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
}