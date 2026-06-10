package com.dataforge.license;

import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

public class UsageLimitValidationTest {

    @Test
    public void testValidLicenseUnderLimit() {
        UsageLimitValidation validation = new UsageLimitValidation();
        TrialLicense license = new TrialLicense("TRIAL-003", "tenant-123", LocalDate.now().plusDays(14));

        assertTrue(validation.isValid(license));
    }

    @Test
    public void testInvalidLicenseOverLimit() {
        UsageLimitValidation validation = new UsageLimitValidation();
        TrialLicense license = new TrialLicense("TRIAL-004", "tenant-999", LocalDate.now().plusDays(14));

        for (int i = 0; i < 1000; i++) {
            license.incrementUsage();
        }

        assertFalse(validation.isValid(license));
    }
}