package cst8218.pate1487.bouncergame.security;

import cst8218.pate1487.bouncergame.service.AppGroupFacade;
import cst8218.pate1487.bouncergame.service.AppUserFacade;
import java.util.Set;
import jakarta.annotation.PostConstruct;
import jakarta.ejb.Singleton;
import jakarta.ejb.Startup;
import jakarta.inject.Inject;

/**
 * SecurityDataSeeder creates default groups and demo users on startup.
 * This helps demonstration and initial testing of authentication/authorization.
 */
@Singleton
@Startup
public class SecurityDataSeeder {

    @Inject
    private AppGroupFacade appGroupFacade;

    @Inject
    private AppUserFacade appUserFacade;

    @PostConstruct
    public void seed() {
        AppGroup apiGroup = ensureGroup("APIGroup");
        AppGroup jsfGroup = ensureGroup("JSFGroup");
        AppGroup adminGroup = ensureGroup("Admin");

        ensureUser("apiuser", "Api@123", Set.of(apiGroup));
        ensureUser("jsfuser", "Jsf@123", Set.of(jsfGroup));
        ensureUser("admin", "Admin@123", Set.of(apiGroup, jsfGroup, adminGroup));
        ensureUser("guest", "Guest@123", Set.of());
    }

    private AppGroup ensureGroup(String name) {
        AppGroup existing = appGroupFacade.findByName(name);
        if (existing != null) {
            return existing;
        }
        AppGroup created = new AppGroup(name);
        appGroupFacade.create(created);
        return appGroupFacade.findByName(name);
    }

    private void ensureUser(String username, String plainPassword, Set<AppGroup> groups) {
        AppUser existing = appUserFacade.findByUsername(username);
        if (existing != null) {
            return;
        }
        AppUser user = new AppUser();
        user.setUsername(username);
        user.setPassword(plainPassword);
        user.setEnabled(true);
        user.setGroups(groups);
        appUserFacade.create(user);
    }
}
