package cst8218.pate1487.bouncergame.presentation;

import java.io.Serializable;
import java.util.Locale;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;

/**
 * LanguageController manages locale switching for JSF internationalization.
 */
@Named("languageController")
@SessionScoped
public class LanguageController implements Serializable {

    private Locale locale = Locale.ENGLISH;

    public Locale getLocale() {
        return locale;
    }

    public void setEnglish() {
        setLocale(Locale.ENGLISH);
    }

    public void setFrench() {
        setLocale(Locale.FRENCH);
    }

    private void setLocale(Locale locale) {
        this.locale = locale;
        FacesContext context = FacesContext.getCurrentInstance();
        if (context != null && context.getViewRoot() != null) {
            context.getViewRoot().setLocale(locale);
        }
    }
}
