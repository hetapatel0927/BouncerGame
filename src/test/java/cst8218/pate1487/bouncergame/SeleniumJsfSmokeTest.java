package cst8218.pate1487.bouncergame;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

import java.util.Locale;
import java.util.ResourceBundle;

/**
 * Smoke tests for JSF-related configuration and resource bundles.
 * Selenium-based tests are disabled by default (require running server + ChromeDriver).
 * Bundle and entity tests run without a server.
 */
public class SeleniumJsfSmokeTest {

    @Test
    @Disabled("Enable when local app server and ChromeDriver are configured")
    void opensIndexPage() {
        WebDriver driver = new ChromeDriver();
        try {
            driver.get("http://localhost:8080/bouncer-rahil/faces/index.xhtml");
            assert driver.getPageSource().contains("Bouncer Game");
        } finally {
            driver.quit();
        }
    }

    @Test
    void englishBundleContainsBouncerCreatedKey() {
        ResourceBundle bundle = ResourceBundle.getBundle("Bundle", Locale.ENGLISH);
        Assertions.assertTrue(bundle.containsKey("BouncerCreated"));
        Assertions.assertEquals("Bouncer was successfully created.", bundle.getString("BouncerCreated"));
    }

    @Test
    void frenchBundleContainsBouncerCreatedKey() {
        ResourceBundle bundle = ResourceBundle.getBundle("Bundle", Locale.FRENCH);
        Assertions.assertTrue(bundle.containsKey("BouncerCreated"));
        Assertions.assertEquals("Le bouncer a ete cree avec succes.", bundle.getString("BouncerCreated"));
    }

    @Test
    void englishBundleContainsIndexKeys() {
        ResourceBundle bundle = ResourceBundle.getBundle("Bundle", Locale.ENGLISH);
        Assertions.assertEquals("Bouncer Game", bundle.getString("IndexTitle"));
        Assertions.assertEquals("Language:", bundle.getString("IndexLanguageLabel"));
        Assertions.assertEquals("English", bundle.getString("IndexEnglish"));
        Assertions.assertEquals("Show All Bouncer Items (JSF CRUD)", bundle.getString("IndexShowAllBouncers"));
    }

    @Test
    void frenchBundleContainsIndexKeys() {
        ResourceBundle bundle = ResourceBundle.getBundle("Bundle", Locale.FRENCH);
        Assertions.assertEquals("Jeu de Bouncer", bundle.getString("IndexTitle"));
        Assertions.assertEquals("Langue:", bundle.getString("IndexLanguageLabel"));
        Assertions.assertEquals("Afficher tous les bouncers (JSF CRUD)", bundle.getString("IndexShowAllBouncers"));
    }

    @Test
    void bundleContainsAllListViewKeys() {
        ResourceBundle bundle = ResourceBundle.getBundle("Bundle", Locale.ENGLISH);
        String[] requiredKeys = {
            "ListBouncerTitle", "ListBouncerEmpty", "ListBouncerViewLink",
            "ListBouncerEditLink", "ListBouncerDestroyLink", "ListBouncerCreateLink",
            "ViewBouncerTitle", "ViewBouncerEditLink", "ViewBouncerDestroyLink",
            "EditBouncerTitle", "EditBouncerSaveLink",
            "CreateBouncerTitle", "CreateBouncerSaveLink"
        };
        for (String key : requiredKeys) {
            Assertions.assertTrue(bundle.containsKey(key), "Missing bundle key: " + key);
        }
    }

    @Test
    void frenchBundleHasSameKeysAsEnglish() {
        ResourceBundle en = ResourceBundle.getBundle("Bundle", Locale.ENGLISH);
        ResourceBundle fr = ResourceBundle.getBundle("Bundle", Locale.FRENCH);
        for (String key : en.keySet()) {
            Assertions.assertTrue(fr.containsKey(key),
                "French bundle missing key present in English: " + key);
        }
    }

    @Test
    void bouncerDefaultConstructorHasExpectedDefaults() {
        Bouncer b = new Bouncer();
        Assertions.assertEquals(Bouncer.INITIAL_SIZE, b.getSize());
        Assertions.assertEquals(0, b.getX());
        Assertions.assertEquals(0, b.getY());
        Assertions.assertEquals(0, b.getxSpeed());
        Assertions.assertEquals(0, b.getySpeed());
        Assertions.assertNull(b.getId());
    }

    @Test
    void bouncerParameterizedConstructorSetsFields() {
        Bouncer b = new Bouncer(150, 300, 5);
        Assertions.assertEquals(150, b.getX());
        Assertions.assertEquals(300, b.getY());
        Assertions.assertEquals(5, b.getySpeed());
        Assertions.assertEquals(0, b.getxSpeed());
        Assertions.assertEquals(Bouncer.INITIAL_SIZE, b.getSize());
    }

    @Test
    void bouncerToStringContainsAllFields() {
        Bouncer b = new Bouncer(10, 20, 3);
        b.setxSpeed(4);
        b.setId(99L);
        String str = b.toString();
        Assertions.assertTrue(str.contains("id=99"));
        Assertions.assertTrue(str.contains("x=10"));
        Assertions.assertTrue(str.contains("y=20"));
        Assertions.assertTrue(str.contains("xSpeed=4"));
        Assertions.assertTrue(str.contains("ySpeed=3"));
    }

    @Test
    void updateNonNullFieldsOnlyOverwritesProvidedFields() {
        Bouncer existing = new Bouncer(100, 200, 5);
        existing.setxSpeed(3);
        existing.setSize(30);

        Bouncer patch = new Bouncer();
        patch.setX(999);
        patch.setySpeed(null);
        patch.setxSpeed(null);
        patch.setSize(null);
        patch.setY(null);

        existing.updateNonNullFields(patch);

        Assertions.assertEquals(999, existing.getX());
        // Fields not provided (null) should remain unchanged
        Assertions.assertEquals(200, existing.getY());
        Assertions.assertEquals(3, existing.getxSpeed());
        Assertions.assertEquals(5, existing.getySpeed());
        Assertions.assertEquals(30, existing.getSize());
    }
}
