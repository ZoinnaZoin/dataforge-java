package com.dataforge.license;

import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

public class TrialLicenseTest {

    @Test
    public void testTrialLicenseInitialization() {
        TrialLicense license = new TrialLicense("TRIAL-001", "tenant-123", LocalDate.now().plusDays(14));

        assertNotNull(license);
        assertEquals("tenant-123", license.getTenantId());
    }

    @Test
    public void testUsageIncrement() {
        TrialLicense license = new TrialLicense("TRIAL-002", "tenant-456", LocalDate.now().plusDays(14));
        int initialUsage = license.getUsageCount();

        license.incrementUsage();

        assertEquals(initialUsage + 1, license.getUsageCount());
    }
}