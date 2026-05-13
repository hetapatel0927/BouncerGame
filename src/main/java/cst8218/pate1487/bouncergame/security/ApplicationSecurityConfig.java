package cst8218.pate1487.bouncergame.security;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.annotation.security.DeclareRoles;
import jakarta.security.enterprise.authentication.mechanism.http.BasicAuthenticationMechanismDefinition;
import jakarta.security.enterprise.identitystore.DatabaseIdentityStoreDefinition;
import jakarta.security.enterprise.identitystore.Pbkdf2PasswordHash;

@ApplicationScoped
@DeclareRoles({"APIGroup", "JSFGroup", "Admin"})
@BasicAuthenticationMechanismDefinition(
        realmName = "bouncer-realm"
)
@DatabaseIdentityStoreDefinition(
        dataSourceLookup = "jdbc/MariaDB",
        callerQuery = "SELECT password_hash FROM app_user WHERE username = ? AND enabled = true",
        groupsQuery = "SELECT g.group_name FROM app_group g "
                + "JOIN app_user_group ug ON g.id = ug.group_id "
                + "JOIN app_user u ON u.id = ug.user_id "
                + "WHERE u.username = ?",
        hashAlgorithm = Pbkdf2PasswordHash.class
)
public class ApplicationSecurityConfig {
}
