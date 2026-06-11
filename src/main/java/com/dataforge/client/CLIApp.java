package com.dataforge.client;

import com.dataforge.license.IAuthService;
import com.dataforge.license.ILicenseService;
import com.dataforge.license.ILicenseRepository;
import com.dataforge.license.IUserRepository;
import com.dataforge.license.LicenseService;
import com.dataforge.license.UserRepository;
import com.dataforge.license.AuthService;
import com.dataforge.license.EncryptedJsonLicenseRepository;
import com.dataforge.license.TenantManager;
import com.dataforge.license.License;
import com.dataforge.license.TrialLicense;
import com.dataforge.license.StandardLicense;
import com.dataforge.license.PremiumLicense;
import com.dataforge.license.User;
import com.dataforge.license.AppConfig;
import com.dataforge.license.AppLogger;

import java.util.Scanner;

/**
 * CLIApp - Point d'entree de l'application.
 */
public final class CLIApp {

    private IAppState currentState;
    private boolean running;

    private IAuthService authService;
    private TenantManager tenantManager;
    private ILicenseService licenseService;
    private AppConfig config;
    private AppLogger logger;
    private User currentUser;

    public CLIApp() {
        this.config        = AppConfig.getInstance();
        this.logger        = AppLogger.getInstance();

        ILicenseRepository licenseRepo = new EncryptedJsonLicenseRepository(config.getLicenseFile());
        this.licenseService            = new LicenseService(licenseRepo);

        IUserRepository userRepo       = new UserRepository(config.getUsersFile());
        this.authService               = new AuthService(userRepo, licenseService);
        this.tenantManager             = new TenantManager(userRepo);

        this.currentState  = new LoggedOutState();
        this.running       = true;
    }

    public void run() {
        logger.debug("Demarrage de DataForge CLI");
        Scanner scanner = new Scanner(System.in);

        // Affiche le menu initial
        currentState.displayMenu();

        while (running) {
            if (scanner.hasNextLine()) {
                String input = scanner.nextLine();
                IAppState stateBefore = currentState;

                if (currentState instanceof ProcessingState ps) {
                    ps.handleInput(this, input);
                } else {
                    currentState.handle(this, input);
                }

                // Si l'etat a change vers ProcessingState, affiche le menu immediatement
                if (running && currentState != stateBefore) {
                    if (currentState instanceof ProcessingState ps) {
                        ps.handleInput(this, ""); // declenche l'affichage du menu
                    } else {
                        currentState.displayMenu();
                    }
                } else if (running && !(currentState instanceof ProcessingState)) {
                    currentState.displayMenu();
                }
            }
        }

        scanner.close();
        logger.debug("Arret de DataForge CLI");
    }

    public static void main(final String[] args) {
        new CLIApp().run();
    }

    public String getCurrentLicenseType() {
        if (currentUser == null) return "NONE";
        License license = licenseService.getLicenseByTenantId(currentUser.getTenantId());
        if (license == null) return "NONE";
        if (license instanceof TrialLicense)    return "TRIAL";
        if (license instanceof StandardLicense) return "STANDARD";
        if (license instanceof PremiumLicense)  return "PREMIUM";
        return "NONE";
    }

    public IAppState getCurrentState()              {
        return currentState;
    }
    public void setState(final IAppState state)           {
        this.currentState = state;
    }
    public boolean isRunning()                      {
        return running;
    }
    public void setRunning(final boolean running)         {
        this.running = running;
    }
    public User getCurrentUser()                    {
        return currentUser;
    }
    public void setCurrentUser(final User user)           {
        this.currentUser = user;
    }
    public IAuthService getAuthService()            {
        return authService;
    }
    public ILicenseService getLicenseService()      {
        return licenseService;
    }
    public TenantManager getTenantManager()         {
        return tenantManager;
    }
    public AppConfig getConfig()                    {
        return config;
    }
    public AppLogger getLogger()                    {
        return logger;
    }
}
