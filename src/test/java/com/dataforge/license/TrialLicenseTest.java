package com.dataforge.license;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class TrialLicenseTest {

    @Test
    public void testTrialLicenseInitialization() {
        TrialLicense license = new TrialLicense("tenant-123");

        assertNotNull(license);
        assertEquals("tenant-123", license.getTenantId());
        assertTrue(license.isActive());
    }

    @Test
    public void testUsageIncrement() {
        TrialLicense license = new TrialLicense("tenant-456");
        int initialUsage = license.getUsageCount();

        license.incrementUsage();

        assertEquals(initialUsage + 1, license.getUsageCount());
    }
}