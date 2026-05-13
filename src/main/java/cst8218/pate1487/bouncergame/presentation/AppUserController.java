package cst8218.pate1487.bouncergame.presentation;

import cst8218.pate1487.bouncergame.security.AppGroup;
import cst8218.pate1487.bouncergame.security.AppUser;
import cst8218.pate1487.bouncergame.service.AppGroupFacade;
import cst8218.pate1487.bouncergame.service.AppUserFacade;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.model.SelectItem;
import jakarta.inject.Inject;
import jakarta.inject.Named;

/**
 * AppUserController manages JSF CRUD operations for user accounts and groups.
 */
@Named("appUserController")
@SessionScoped
public class AppUserController implements Serializable {

    @Inject
    private AppUserFacade appUserFacade;

    @Inject
    private AppGroupFacade appGroupFacade;

    private AppUser current;
    private String passwordInput;
    private List<String> selectedGroups = new ArrayList<>();

    public List<AppUser> getItems() {
        return appUserFacade.findAllOrdered();
    }

    public AppUser getCurrent() {
        if (current == null) {
            current = new AppUser();
        }
        return current;
    }

    public String prepareList() {
        return "List";
    }

    public String prepareCreate() {
        current = new AppUser();
        passwordInput = "";
        selectedGroups = new ArrayList<>();
        return "Create";
    }

    public String prepareEdit(AppUser user) {
        current = appUserFacade.find(user.getId());
        passwordInput = "";
        selectedGroups = current.getGroups().stream()
                .map(AppGroup::getGroupName)
                .collect(Collectors.toList());
        return "Edit";
    }

    public String prepareView(AppUser user) {
        current = appUserFacade.find(user.getId());
        return "View";
    }

    public String create() {
        if (appUserFacade.findByUsername(current.getUsername()) != null) {
            addError("Username already exists.");
            return null;
        }
        if (passwordInput == null || passwordInput.isBlank()) {
            addError("Password is required for new users.");
            return null;
        }

        current.setPassword(passwordInput);
        current.setGroups(resolveSelectedGroups());
        if (current.getEnabled() == null) {
            current.setEnabled(true);
        }

        appUserFacade.create(current);
        addInfo("User created successfully.");
        return "List?faces-redirect=true";
    }

    public String update() {
        AppUser persisted = appUserFacade.find(current.getId());
        if (persisted == null) {
            addError("User not found.");
            return null;
        }

        persisted.setEnabled(current.getEnabled());
        persisted.setGroups(resolveSelectedGroups());

        if (passwordInput != null && !passwordInput.isBlank()) {
            persisted.setPassword(passwordInput);
        }

        appUserFacade.edit(persisted);
        addInfo("User updated successfully.");
        return "List?faces-redirect=true";
    }

    public String destroy(AppUser user) {
        AppUser persisted = appUserFacade.find(user.getId());
        if (persisted != null) {
            appUserFacade.remove(persisted);
            addInfo("User deleted successfully.");
        }
        return "List?faces-redirect=true";
    }

    public SelectItem[] getAvailableGroups() {
        List<AppGroup> groups = appGroupFacade.findAll();
        SelectItem[] items = new SelectItem[groups.size()];
        for (int i = 0; i < groups.size(); i++) {
            String groupName = groups.get(i).getGroupName();
            items[i] = new SelectItem(groupName, groupName);
        }
        return items;
    }

    public String getPasswordInput() {
        return passwordInput;
    }

    public void setPasswordInput(String passwordInput) {
        this.passwordInput = passwordInput;
    }

    public List<String> getSelectedGroups() {
        return selectedGroups;
    }

    public void setSelectedGroups(List<String> selectedGroups) {
        this.selectedGroups = selectedGroups;
    }

    private Set<AppGroup> resolveSelectedGroups() {
        Set<AppGroup> groups = new HashSet<>();
        if (selectedGroups == null) {
            return groups;
        }
        for (String groupName : selectedGroups) {
            AppGroup group = appGroupFacade.findByName(groupName);
            if (group != null) {
                groups.add(group);
            }
        }
        return groups;
    }

    private void addInfo(String message) {
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, message, message));
    }

    private void addError(String message) {
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, message, message));
    }
}
