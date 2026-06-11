package com.dataforge.license;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;

public class LicenseServiceTest {

    private ILicenseRepository repositoryMock;
    private LicenseService licenseService;

    @BeforeEach
    public void setUp() {
        // On simule uniquement la base de données
        repositoryMock = mock(ILicenseRepository.class);

        // On utilise le constructeur à 1 paramètre de votre vrai code
        licenseService = new LicenseService(repositoryMock);
    }

    @Test
    public void testCreateLicense() {
        License result = licenseService.createLicense("TRIAL", "tenant-123");

        assertNotNull(result);
        assertEquals("tenant-123", result.getTenantId());

        // On vérifie que le service a bien ordonné la sauvegarde dans le repo
        verify(repositoryMock, times(1)).save(any(License.class));
    }

    @Test
    public void testValidateLicenseReturnsTrueWhenValid() {
        // On crée une vraie licence valide (non expirée)
        TrialLicense validLicense = new TrialLicense("VALID-KEY", "tenant-123", LocalDate.now().plusDays(10));
        when(repositoryMock.findByKey("VALID-KEY")).thenReturn(validLicense);

        boolean isValid = licenseService.validateLicense("VALID-KEY");

        assertTrue(isValid);
        verify(repositoryMock, times(1)).findByKey("VALID-KEY");
    }

    @Test
    public void testValidateLicenseReturnsFalseWhenNotFound() {
        when(repositoryMock.findByKey("UNKNOWN-KEY")).thenReturn(null);

        boolean isValid = licenseService.validateLicense("UNKNOWN-KEY");

        assertFalse(isValid);
        verify(repositoryMock, times(1)).findByKey("UNKNOWN-KEY");
    }

    @Test
    public void testActivateLicense() {
        TrialLicense licenseToActivate = new TrialLicense("KEY", "tenant-123", LocalDate.now().plusDays(10));
        when(repositoryMock.findByKey("KEY")).thenReturn(licenseToActivate);

        licenseService.activateLicense("KEY");

        assertEquals("ACTIVE", licenseToActivate.getStatus());
        verify(repositoryMock, times(1)).save(licenseToActivate);
    }
}