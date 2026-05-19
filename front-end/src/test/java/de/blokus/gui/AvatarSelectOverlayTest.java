package de.blokus.gui;

import static org.junit.jupiter.api.Assertions.*;

import java.lang.reflect.Field;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AvatarSelectOverlayTest {

    private int originalAvatarIndex;
    private String originalTheme;

    /**
     * Captures the original avatar index and theme so they can be restored after each test.
     *
     * @author lohuber
     */
    @BeforeEach
    void setUp() throws Exception {
        originalAvatarIndex = AvatarSelectOverlay.getCurrentSelectedAvatarIndex();
        originalTheme = ThemeManager.getActiveTheme();
        setActiveTheme(ThemeManager.CLASSIC);
    }

    /**
     * Restores the persisted avatar index and active theme after each test.
     *
     * @author lohuber
     */
    @AfterEach
    void tearDown() throws Exception {
        AvatarSelectOverlay.setCurrentSelectedAvatarIndex(originalAvatarIndex);
        setActiveTheme(originalTheme);
    }

    /**
     * Verifies that the classic theme returns the unprefixed avatar filename.
     *
     * @author lohuber
     */
    @Test
    void getAvatarFilename_classicTheme_returnsUnprefixedFilename() {
        setActiveTheme(ThemeManager.CLASSIC);

        assertEquals("avatar-1-transparent.png", AvatarSelectOverlay.getAvatarFilename(1));
        assertEquals("avatar-3-transparent.png", AvatarSelectOverlay.getAvatarFilename(3));
        assertEquals("avatar-6-transparent.png", AvatarSelectOverlay.getAvatarFilename(6));
    }

    /**
     * Verifies that the retro theme prefixes avatar filenames with "retro-".
     *
     * @author lohuber
     */
    @Test
    void getAvatarFilename_retroTheme_returnsRetroPrefixedFilename() {
        setActiveTheme(ThemeManager.RETRO);

        assertEquals("retro-avatar-1-transparent.png", AvatarSelectOverlay.getAvatarFilename(1));
        assertEquals("retro-avatar-4-transparent.png", AvatarSelectOverlay.getAvatarFilename(4));
    }

    /**
     * Verifies that the future theme prefixes avatar filenames with "future-".
     *
     * @author lohuber
     */
    @Test
    void getAvatarFilename_futureTheme_returnsFuturePrefixedFilename() {
        setActiveTheme(ThemeManager.FUTURE);

        assertEquals("future-avatar-2-transparent.png", AvatarSelectOverlay.getAvatarFilename(2));
        assertEquals("future-avatar-5-transparent.png", AvatarSelectOverlay.getAvatarFilename(5));
    }

    /**
     * Verifies that an unknown avatar index falls back to index one.
     *
     * @author lohuber
     */
    @Test
    void getAvatarFilename_unknownIndex_fallsBackToIndexOne() {
        setActiveTheme(ThemeManager.CLASSIC);

        assertEquals("avatar-1-transparent.png", AvatarSelectOverlay.getAvatarFilename(99));
        assertEquals("avatar-1-transparent.png", AvatarSelectOverlay.getAvatarFilename(-1));
        assertEquals("avatar-1-transparent.png", AvatarSelectOverlay.getAvatarFilename(0));
    }

    /**
     * Verifies that the fallback for an unknown index still respects the active theme prefix.
     *
     * @author lohuber
     */
    @Test
    void getAvatarFilename_unknownIndexInRetroTheme_fallsBackToIndexOneWithPrefix() {
        setActiveTheme(ThemeManager.RETRO);

        assertEquals("retro-avatar-1-transparent.png", AvatarSelectOverlay.getAvatarFilename(99));
    }

    /**
     * Verifies that the avatar index setter stores the provided value.
     *
     * @author lohuber
     */
    @Test
    void setCurrentSelectedAvatarIndex_storesValue() {
        AvatarSelectOverlay.setCurrentSelectedAvatarIndex(4);

        assertEquals(4, AvatarSelectOverlay.getCurrentSelectedAvatarIndex());
    }

    /**
     * Verifies that successive setter calls overwrite the previously stored value.
     *
     * @author lohuber
     */
    @Test
    void setCurrentSelectedAvatarIndex_overwritesPreviousValue() {
        AvatarSelectOverlay.setCurrentSelectedAvatarIndex(2);
        AvatarSelectOverlay.setCurrentSelectedAvatarIndex(5);

        assertEquals(5, AvatarSelectOverlay.getCurrentSelectedAvatarIndex());
    }

    /**
     * Sets the ThemeManager's active theme directly via reflection to avoid JavaFX side effects.
     *
     * @author lohuber
     */
    private static void setActiveTheme(String theme) {
        try {
            Field field = ThemeManager.class.getDeclaredField("activeTheme");
            field.setAccessible(true);
            field.set(null, theme);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }
}
