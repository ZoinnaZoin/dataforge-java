package com.dataforge.license;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class AuthServiceTest {

    private IUserRepository userRepositoryMock;
    private ILicenseService licenseServiceMock;
    private AuthService authService;

    @BeforeEach
    public void setUp() {
        // On simule les deux dépendances
        userRepositoryMock = mock(IUserRepository.class);
        licenseServiceMock = mock(ILicenseService.class);

        authService = new AuthService(userRepositoryMock, licenseServiceMock);
    }

    @Test
    public void testRegisterSuccess() {
        // Préparation : le login est libre
        when(userRepositoryMock.findByLogin("nouveau")).thenReturn(null);

        // On simule la création de licence pour récupérer une clé
        License mockLicense = mock(License.class);
        when(mockLicense.getKey()).thenReturn("CLE-TEST-123");
        when(licenseServiceMock.createLicense(eq("STANDARD"), anyString())).thenReturn(mockLicense);

        // on tente l'inscription
        User result = authService.register("nouveau", "motdepasse", "STANDARD");

        assertNotNull(result, "L'utilisateur ne doit pas être null");
        assertTrue(authService.isAuthenticated(result.getUserId()), "L'utilisateur doit être connecté immédiatement");

        // On vérifie que la base et le service de licence ont bien été appelés
        verify(userRepositoryMock, times(1)).save(result);

        verify(licenseServiceMock, times(1)).createLicense(eq("STANDARD"), eq(result.getTenantId()));

        verify(licenseServiceMock, times(1)).activateLicense("CLE-TEST-123");
    }

    @Test
    public void testRegisterFailsWhenUserExists() {
        // Préparation : le login est déjà pris
        User existingUser = mock(User.class);
        when(userRepositoryMock.findByLogin("stefan")).thenReturn(existingUser);

        User result = authService.register("stefan", "mdp", "STANDARD");

        assertNull(result, "L'inscription doit échouer et renvoyer null");
        verify(userRepositoryMock, never()).save(any(User.class));
    }

    @Test
    public void testLoginSuccess() {
        // Préparation : l'utilisateur existe
        User mockUser = mock(User.class);
        when(mockUser.getPasswordHash()).thenReturn("vraiMDP");
        when(mockUser.getUserId()).thenReturn("U-9999");
        when(userRepositoryMock.findByLogin("stefan")).thenReturn(mockUser);

        User result = authService.login("stefan", "vraiMDP");

        assertNotNull(result);
        assertEquals(mockUser, result, "La méthode doit renvoyer l'utilisateur connecté");
        assertTrue(authService.isAuthenticated("U-9999"), "La session de l'utilisateur doit être active");
    }

    @Test
    public void testLoginFailureWrongPassword() {
        // Préparation : l'utilisateur existe mais avec un autre mot de passe
        User mockUser = mock(User.class);
        when(mockUser.getPasswordHash()).thenReturn("vraiMDP");
        when(userRepositoryMock.findByLogin("stefan")).thenReturn(mockUser);

        // mauvais mot de passe
        User result = authService.login("stefan", "fauxMDP");

        assertNull(result, "Le login doit échouer avec un mauvais mot de passe");
    }

    @Test
    public void testLoginFailureUserNotFound() {
        // Préparation : utilisateur inexistant
        when(userRepositoryMock.findByLogin("inconnu")).thenReturn(null);

        User result = authService.login("inconnu", "mdp");

        assertNull(result, "Le login doit échouer si l'utilisateur n'existe pas");
    }

    @Test
    public void testLogout() {
        // On connecte un utilisateur pour le test
        User mockUser = mock(User.class);
        when(mockUser.getPasswordHash()).thenReturn("mdp");
        when(mockUser.getUserId()).thenReturn("U-7777");
        when(userRepositoryMock.findByLogin("stefan")).thenReturn(mockUser);

        authService.login("stefan", "mdp");
        assertTrue(authService.isAuthenticated("U-7777"));

        authService.logout("U-7777");

        assertFalse(authService.isAuthenticated("U-7777"), "La session doit être détruite");
    }
}