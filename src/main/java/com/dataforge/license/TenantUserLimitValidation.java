package com.dataforge.license;

/**
 * TenantUserLimitValidation - Strategy Pattern.
 * Verifie que le tenant n'a pas depasse son quota d'utilisateurs
 * Pour l'instant toujours valide - sera enrichi avec TenantManager
 */
public final class TenantUserLimitValidation implements IValidationStrategy {

    private int maxUsers;

    public TenantUserLimitValidation(final int maxUsers) {
        this.maxUsers = maxUsers;
    }

    @Override
    public boolean isValid(final License license) {
        // Validation basique - le tenantId doit exister
        if (license.getTenantId() == null || license.getTenantId().isEmpty()) {
            return false;
        }
        return true;
    }

    public int getMaxUsers()            {
        return maxUsers;
    }
    public void setMaxUsers(final int maxUsers){
        this.maxUsers = maxUsers;
    }
}
