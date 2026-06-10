package com.dataforge.license;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class UsageLimitValidationTest {

    @Test
    public void testValidLicenseUnderLimit() {
        UsageLimitValidation validation = new UsageLimitValidation(10);
        TrialLicense license = new TrialLicense("tenant-123");

        assertTrue(validation.isValid(license));
    }

    @Test
    public void testInvalidLicenseOverLimit() {
        UsageLimitValidation validation = new UsageLimitValidation(2);
        TrialLicense license = new TrialLicense("tenant-999");

        license.incrementUsage();
        license.incrementUsage();
        license.incrementUsage();

        assertFalse(validation.isValid(license));
    }
}