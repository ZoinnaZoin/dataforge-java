package com.dataforge.client;

import com.dataforge.license.*;
import com.dataforge.license.AppConfig;
import com.dataforge.license.AppLogger;

import java.util.Scanner;

/**
 * CLIApp - Point d'entree de l'application
 * Gere la boucle principale et les transitions d'etats (State Pattern)
 */
public class CLIApp {

    private IAppState currentState;
    private boolean running;

    // Services injectes
    private IAuthService authService;
    private TenantManager tenantManager;
    private AppConfig config;
    private AppLogger logger;

    // Utilisateur courant
    private User currentUser;

    public CLIApp() {
        this.config        = AppConfig.getInstance();
        this.logger        = AppLogger.getInstance();
        this.tenantManager = new TenantManager();

        // Initialisation des repositories et services
        ILicenseRepository licenseRepo = new EncryptedJsonLicenseRepository(config.getLicenseFile());
        ILicenseService licenseService = new LicenseService(licenseRepo);

        IUserRepository userRepo       = new UserRepository(config.getUsersFile());
        this.authService               = new AuthService(userRepo, licenseService);

        this.currentState  = new LoggedOutState();
        this.running       = true;
    }

    public void run() {
        logger.debug("Demarrage de DataForge CLI");
        Scanner scanner = new Scanner(System.in);

        while (running) {
            currentState.displayMenu();

            if (scanner.hasNextLine()) {
                String input = scanner.nextLine();

                // Cas special pour ProcessingState qui gere plusieurs etapes
                if (currentState instanceof ProcessingState ps) {
                    ps.handleInput(this, input);
                } else {
                    currentState.handle(this, input);
                }
            }
        }

        scanner.close();
        logger.debug("Arret de DataForge CLI");
    }

    public static void main(String[] args) {
        new CLIApp().run();
    }

    // Retourne le type de licence de l'utilisateur courant
    public String getCurrentLicenseType() {
        if (currentUser == null) return "NONE";
        License license = authService.getLicenseService()
                .getLicense(currentUser.getTenantId());
        if (license == null) return "NONE";
        return license.getClass().getSimpleName()
                .replace("License", "").toUpperCase();
    }

    public IAppState getCurrentState()              { return currentState; }
    public void setState(IAppState state)           { this.currentState = state; }
    public boolean isRunning()                      { return running; }
    public void setRunning(boolean running)         { this.running = running; }
    public User getCurrentUser()                    { return currentUser; }
    public void setCurrentUser(User user)           { this.currentUser = user; }
    public IAuthService getAuthService()            { return authService; }
    public TenantManager getTenantManager()         { return tenantManager; }
    public AppConfig getConfig()                    { return config; }
    public AppLogger getLogger()                    { return logger; }
}
