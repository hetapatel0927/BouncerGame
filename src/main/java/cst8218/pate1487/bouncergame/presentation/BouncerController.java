package cst8218.pate1487.bouncergame.presentation;

import cst8218.pate1487.bouncergame.Bouncer;
import cst8218.pate1487.bouncergame.presentation.util.JsfUtil;
import cst8218.pate1487.bouncergame.presentation.util.PaginationHelper;
import cst8218.pate1487.bouncergame.game.BouncerJpaController;

import java.io.Serializable;
import java.util.ResourceBundle;
import jakarta.annotation.Resource;
import jakarta.inject.Named;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.convert.Converter;
import jakarta.faces.convert.FacesConverter;
import jakarta.faces.model.DataModel;
import jakarta.faces.model.ListDataModel;
import jakarta.faces.model.SelectItem;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.PersistenceUnit;
import jakarta.transaction.UserTransaction;

/**
 * BouncerController is the presentation-layer backing bean for JSF pages.
 * It manages the Create, Read, Update, and Delete (CRUD) operations on Bouncer entities.
 * 
 * This controller uses JSF annotations to provide data binding and validation
 * for the Bouncer XHTML pages. It maintains session state and handles pagination
 * of Bouncer lists. The controller interacts with BouncerJpaController to persist
 * data to the database.
 * 
 * Uses CDI @Named to expose itself to JSF pages as a named bean called "bouncerController".
 * Uses @SessionScoped to maintain state across multiple requests within a user session.
 * 
 * @author Rahil28
 */
@Named("bouncerController")
@SessionScoped
public class BouncerController implements Serializable {

    @Resource
    private UserTransaction utx = null;
    @PersistenceUnit(unitName = "my_persistence_unit")
    private EntityManagerFactory emf = null;

    private Bouncer current;
    private DataModel items = null;
    private BouncerJpaController jpaController = null;
    private PaginationHelper pagination;
    private int selectedItemIndex;

    /**
     * Constructor creates a new BouncerController instance.
     */
    public BouncerController() {
    }

    /**
     * Refreshes the currently selected Bouncer from the database.
     * Used by AJAX polling to show updated positions without manual page refresh.
     */
    public void refreshSelected() {
        if (current != null && current.getId() != null) {
            current = getJpaController().findBouncer(current.getId());
        }
    }

    /**
     * Refreshes the list data model from the database.
     * Used by AJAX polling to show updated positions without manual page refresh.
     */
    public void refreshList() {
        recreateModel();
    }

    /**
     * Returns the currently selected Bouncer, or creates a new empty one if none exists.
     * Used by the JSF pages to bind to the current bouncer being edited or viewed.
     * @return the current Bouncer entity
     */
    public Bouncer getSelected() {
        if (current == null) {
            current = new Bouncer();
            selectedItemIndex = -1;
        }
        return current;
    }

    /**
     * Returns the JPA controller, creating it if necessary.
     * The JPA controller provides database access for Bouncer entities.
     * @return the BouncerJpaController instance
     */
    private BouncerJpaController getJpaController() {
        if (jpaController == null) {
            jpaController = new BouncerJpaController(utx, emf);
        }
        return jpaController;
    }

    /**
     * Returns the pagination helper, initializing it if necessary.
     * The pagination helper manages paging through lists of Bouncers.
     * @return the PaginationHelper instance
     */
    public PaginationHelper getPagination() {
        if (pagination == null) {
            pagination = new PaginationHelper(10) {

                @Override
                public int getItemsCount() {
                    return getJpaController().getBouncerCount();
                }

                @Override
                public DataModel createPageDataModel() {
                    return new ListDataModel(getJpaController().findBouncerEntities(getPageSize(), getPageFirstItem()));
                }
            };
        }
        return pagination;
    }

    /**
     * Prepares the List view: recreates the data model and returns the navigation outcome.
     * Called when the user navigates to the list of all Bouncers.
     * @return the JSF outcome "List" to navigate to the list page
     */
    public String prepareList() {
        recreateModel();
        return "List";
    }

    /**
     * Prepares the View page: sets the current bouncer to the selected row and navigates.
     * Called when the user selects a row from the list to view details.
     * @return the JSF outcome "View" to navigate to the view page
     */
    public String prepareView() {
        current = (Bouncer) getItems().getRowData();
        selectedItemIndex = pagination.getPageFirstItem() + getItems().getRowIndex();
        return "View";
    }

    /**
     * Prepares the Create page: initializes an empty Bouncer for creation.
     * Called when the user clicks the "Create New" button.
     * @return the JSF outcome "Create" to navigate to the create page
     */
    public String prepareCreate() {
        current = new Bouncer();
        selectedItemIndex = -1;
        return "Create";
    }

    /**
     * Creates a new Bouncer in the database based on current form data.
     * If successful, displays a success message and returns to the Create page.
     * If an error occurs, displays an error message and returns null (stays on current page).
     * @return the JSF outcome "Create" or null
     */
    public String create() {
        try {
            getJpaController().create(current);
            JsfUtil.addSuccessMessage(ResourceBundle.getBundle("/Bundle").getString("BouncerCreated"));
            return prepareCreate();
        } catch (Exception e) {
            JsfUtil.addErrorMessage(e, ResourceBundle.getBundle("/Bundle").getString("PersistenceErrorOccured"));
            return null;
        }
    }

    /**
     * Prepares the Edit page: sets the current bouncer to the selected row and navigates.
     * Called when the user selects a row from the list to edit.
     * @return the JSF outcome "Edit" to navigate to the edit page
     */
    public String prepareEdit() {
        current = (Bouncer) getItems().getRowData();
        selectedItemIndex = pagination.getPageFirstItem() + getItems().getRowIndex();
        return "Edit";
    }

    /**
     * Updates the current Bouncer in the database with modified form data.
     * If successful, displays a success message and navigates to View.
     * If an error occurs, displays an error message and returns null (stays on current page).
     * @return the JSF outcome "View" or null
     */
    public String update() {
        try {
            getJpaController().edit(current);
            JsfUtil.addSuccessMessage(ResourceBundle.getBundle("/Bundle").getString("BouncerUpdated"));
            return "View";
        } catch (Exception e) {
            JsfUtil.addErrorMessage(e, ResourceBundle.getBundle("/Bundle").getString("PersistenceErrorOccured"));
            return null;
        }
    }

    /**
     * Deletes the currently selected Bouncer and navigates to the List page.
     * Refreshes the pagination and data model after deletion.
     * @return the JSF outcome "List" to navigate back to the list page
     */
    public String destroy() {
        current = (Bouncer) getItems().getRowData();
        selectedItemIndex = pagination.getPageFirstItem() + getItems().getRowIndex();
        performDestroy();
        recreatePagination();
        recreateModel();
        return "List";
    }

    /**
     * Deletes the currently selected Bouncer and either returns to View or List.
     * After deletion, if there are remaining items, returns to View.
     * If no items remain, returns to the List page.
     * @return the JSF outcome "View" or "List"
     */
    public String destroyAndView() {
        performDestroy();
        recreateModel();
        updateCurrentItem();
        if (selectedItemIndex >= 0) {
            return "View";
        } else {
            // all items were removed - go back to list
            recreateModel();
            return "List";
        }
    }

    /**
     * Performs the actual deletion of the current Bouncer from the database.
     * Displays a success or error message based on the result.
     */
    private void performDestroy() {
        try {
            getJpaController().destroy(current.getId());
            JsfUtil.addSuccessMessage(ResourceBundle.getBundle("/Bundle").getString("BouncerDeleted"));
        } catch (Exception e) {
            JsfUtil.addErrorMessage(e, ResourceBundle.getBundle("/Bundle").getString("PersistenceErrorOccured"));
        }
    }

    /**
     * Updates the current selection after a deletion, ensuring the selected index is valid.
     * Adjusts pagination if necessary when the last page becomes empty.
     */
    private void updateCurrentItem() {
        int count = getJpaController().getBouncerCount();
        if (selectedItemIndex >= count) {
            // selected index cannot be bigger than number of items:
            selectedItemIndex = count - 1;
            // go to previous page if last page disappeared:
            if (pagination.getPageFirstItem() >= count) {
                pagination.previousPage();
            }
        }
        if (selectedItemIndex >= 0) {
            current = getJpaController().findBouncerEntities(1, selectedItemIndex).get(0);
        }
    }

    /**
     * Returns the current page of items as a JSF DataModel.
     * Lazily initializes the data model if it doesn't exist.
     * @return the DataModel containing the current page of Bouncers
     */
    public DataModel getItems() {
        if (items == null) {
            items = getPagination().createPageDataModel();
        }
        return items;
    }

    /**
     * Clears the items data model, forcing a refresh from the database on next access.
     */
    private void recreateModel() {
        items = null;
    }

    /**
     * Clears the pagination helper, forcing reinitialization on next access.
     */
    private void recreatePagination() {
        pagination = null;
    }

    /**
     * Navigates to the next page of Bouncers.
     * @return the JSF outcome "List" to remain on the list page
     */
    public String next() {
        getPagination().nextPage();
        recreateModel();
        return "List";
    }

    /**
     * Navigates to the previous page of Bouncers.
     * @return the JSF outcome "List" to remain on the list page
     */
    public String previous() {
        getPagination().previousPage();
        recreateModel();
        return "List";
    }

    /**
     * Returns an array of SelectItems for multi-select dropdown lists.
     * Used by JSF dropdowns to display available Bouncers.
     * @return an array of SelectItems representing all Bouncers
     */
    public SelectItem[] getItemsAvailableSelectMany() {
        return JsfUtil.getSelectItems(getJpaController().findBouncerEntities(), false);
    }

    /**
     * Returns an array of SelectItems for single-select dropdown lists.
     * Used by JSF dropdowns to display available Bouncers with an empty option.
     * @return an array of SelectItems representing all Bouncers
     */
    public SelectItem[] getItemsAvailableSelectOne() {
        return JsfUtil.getSelectItems(getJpaController().findBouncerEntities(), true);
    }

    /**
     * BouncerControllerConverter is a JSF Converter that converts between
     * Bouncer objects and their String representations (IDs) for form binding.
     * This allows JSF to convert user selections into Bouncer entities.
     * 
     * @author Rahil28
     */
    @FacesConverter(forClass = Bouncer.class)
    public static class BouncerControllerConverter implements Converter {

        /**
         * Converts a String ID (from the request) into a Bouncer object.
         * Used when processing form submissions with Bouncer selections.
         * @param facesContext the current JSF context
         * @param component the JSF component being converted
         * @param value the String ID value from the request (or null/empty)
         * @return the Bouncer object with the given ID, or null
         */
        @Override
        public Object getAsObject(FacesContext facesContext, UIComponent component, String value) {
            if (value == null || value.length() == 0) {
                return null;
            }
            BouncerController controller = (BouncerController) facesContext.getApplication().getELResolver().
                    getValue(facesContext.getELContext(), null, "bouncerController");
            return controller.getJpaController().findBouncer(getKey(value));
        }

        /**
         * Converts a String ID to a Long key value.
         * @param value the String representation of the ID
         * @return the Long key value
         */
        java.lang.Long getKey(String value) {
            java.lang.Long key;
            key = Long.valueOf(value);
            return key;
        }

        /**
         * Converts a Long key value to its String representation.
         * @param value the Long ID value
         * @return the String representation of the ID
         */
        String getStringKey(java.lang.Long value) {
            StringBuilder sb = new StringBuilder();
            sb.append(value);
            return sb.toString();
        }

        /**
         * Converts a Bouncer object into a String ID for display in JSF pages.
         * Used when rendering form values to HTML.
         * @param facesContext the current JSF context
         * @param component the JSF component being converted
         * @param object the Bouncer object (or null)
         * @return the String ID of the Bouncer, or null
         * @throws IllegalArgumentException if the object is not a Bouncer
         */
        @Override
        public String getAsString(FacesContext facesContext, UIComponent component, Object object) {
            if (object == null) {
                return null;
            }
            if (object instanceof Bouncer) {
                Bouncer o = (Bouncer) object;
                return getStringKey(o.getId());
            } else {
                throw new IllegalArgumentException("object " + object + " is of type " + object.getClass().getName() + "; expected type: " + Bouncer.class.getName());
            }
        }

    }

}
