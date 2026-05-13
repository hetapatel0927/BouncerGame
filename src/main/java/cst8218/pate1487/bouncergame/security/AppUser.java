package cst8218.pate1487.bouncergame.security;

import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;
import jakarta.enterprise.inject.spi.CDI;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.security.enterprise.identitystore.Pbkdf2PasswordHash;

/**
 * AppUser stores application login accounts used by Jakarta Security.
 * Passwords are stored as hashes and users are authorized through groups.
 */
@Entity
@Table(name = "app_user")
public class AppUser implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 64)
    private String username;

    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    @Column(nullable = false)
    private Boolean enabled = true;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "app_user_group",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "group_id")
    )
    private Set<AppGroup> groups = new HashSet<>();

    public AppUser() {
    }

    public AppUser(String username, String passwordHash) {
        this.username = username;
        this.passwordHash = passwordHash;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    /**
     * Returns blank by design because cleartext password is never stored.
     */
    @Transient
    public String getPassword() {
        return "";
    }

    /**
     * Hashes non-empty cleartext password and stores only the generated entry.
     * Empty or null input means "do not change password".
     */
    public void setPassword(String plainPassword) {
        if (plainPassword == null || plainPassword.isEmpty()) {
            return;
        }
        Pbkdf2PasswordHash hasher = CDI.current().select(Pbkdf2PasswordHash.class).get();
        this.passwordHash = hasher.generate(plainPassword.toCharArray());
    }

    public Boolean getEnabled() {
        return enabled;
    }

    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }

    public Set<AppGroup> getGroups() {
        return groups;
    }

    public void setGroups(Set<AppGroup> groups) {
        this.groups = groups;
    }

    @Transient
    public String getGroupNames() {
        return groups.stream().map(AppGroup::getGroupName).sorted().collect(Collectors.joining(", "));
    }
}
