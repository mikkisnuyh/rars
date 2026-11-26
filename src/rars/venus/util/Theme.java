package rars.venus.util;

import javax.swing.*;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.metal.DefaultMetalTheme;
import javax.swing.plaf.metal.MetalLookAndFeel;
import java.awt.*;
import java.util.prefs.Preferences;

/**
 * Central place for the GUI colour theme (light or dark).
 * <p>
 * The theme is fixed for the lifetime of the process: it is read once from the
 * persisted {@code DarkMode} preference (see {@link rars.Settings.Bool#DARK_MODE}) and
 * toggling the setting takes effect on the next launch. Reading the preference directly
 * (rather than via {@link rars.Settings}) lets the Settings class itself ask for
 * theme-appropriate defaults while it is still being constructed.
 * <p>
 * Code that paints its own colours should use {@link #pick(Color, Color)} or one of the
 * palette constants below instead of hard-coding light colours.
 */
public final class Theme {
    private Theme() {}

    // ---- Dark palette (neutral greys, slightly cool) ----
    /** Window / panel background. */
    public static final Color DARK_BACKGROUND = new Color(0x2B2D30);
    /** Text areas, tables, lists: the "content" surface. */
    public static final Color DARK_SURFACE = new Color(0x1E1F22);
    /** Alternate table row, raised controls. */
    public static final Color DARK_SURFACE_ALT = new Color(0x26282B);
    /** Borders, separators, disabled controls. */
    public static final Color DARK_BORDER = new Color(0x43454A);
    /** Primary text. */
    public static final Color DARK_FOREGROUND = new Color(0xDFE1E5);
    /** Secondary / disabled text. */
    public static final Color DARK_MUTED = new Color(0x8C8F94);
    /** Selection background. */
    public static final Color DARK_SELECTION = new Color(0x214283);
    /** Accent (focus rings, active tab, links). */
    public static final Color DARK_ACCENT = new Color(0x3574F0);

    private static Boolean dark;

    /** @return true if the GUI is running with the dark theme. */
    public static boolean isDark() {
        if (dark == null) {
            boolean value = false;
            try {
                value = Preferences.userNodeForPackage(rars.Settings.class).getBoolean("DarkMode", false);
            } catch (SecurityException ignored) {
            }
            dark = value;
        }
        return dark;
    }

    /** @return {@code dark} when the dark theme is active, otherwise {@code light}. */
    public static Color pick(Color light, Color dark) {
        return isDark() ? dark : light;
    }

    /** @return {@code dark} when the dark theme is active, otherwise {@code light}. */
    public static int pick(int light, int dark) {
        return isDark() ? dark : light;
    }

    /** Window / panel background for the current theme. */
    public static Color background() {
        return pick(UIManager.getColor("Panel.background"), DARK_BACKGROUND);
    }

    /** Content surface (text area / table) colour for the current theme. */
    public static Color surface() {
        return pick(Color.WHITE, DARK_SURFACE);
    }

    /** Primary text colour for the current theme. */
    public static Color foreground() {
        return pick(Color.BLACK, DARK_FOREGROUND);
    }

    /**
     * Install the look and feel. Must be called on the EDT before any Swing component
     * is created. Does nothing in light mode (keeps the stock Metal/Ocean look).
     */
    public static void install() {
        if (!isDark()) return;
        try {
            MetalLookAndFeel.setCurrentTheme(new DarkMetalTheme());
            UIManager.setLookAndFeel(new MetalLookAndFeel());
        } catch (Exception e) {
            System.err.println("RARS: unable to install dark theme: " + e);
            return;
        }
        UIDefaults d = UIManager.getDefaults();
        ColorUIResource bg = new ColorUIResource(DARK_BACKGROUND);
        ColorUIResource surface = new ColorUIResource(DARK_SURFACE);
        ColorUIResource surfaceAlt = new ColorUIResource(DARK_SURFACE_ALT);
        ColorUIResource fg = new ColorUIResource(DARK_FOREGROUND);
        ColorUIResource muted = new ColorUIResource(DARK_MUTED);
        ColorUIResource sel = new ColorUIResource(DARK_SELECTION);
        ColorUIResource border = new ColorUIResource(DARK_BORDER);
        ColorUIResource accent = new ColorUIResource(DARK_ACCENT);

        // Flat buttons/tabs/scrollbars instead of Ocean's light gradients.
        d.put("Button.gradient", null);
        d.put("ToggleButton.gradient", null);
        d.put("CheckBox.gradient", null);
        d.put("RadioButton.gradient", null);
        d.put("ScrollBar.gradient", null);
        d.put("Slider.gradient", null);
        d.put("Slider.focusGradient", null);
        d.put("MenuBar.gradient", null);
        d.put("InternalFrame.activeTitleGradient", null);

        for (String k : new String[]{"TextArea", "TextField", "TextPane", "EditorPane", "FormattedTextField",
                "PasswordField", "List", "Table", "Tree", "ComboBox", "Spinner"}) {
            d.put(k + ".background", surface);
            d.put(k + ".foreground", fg);
            d.put(k + ".selectionBackground", sel);
            d.put(k + ".selectionForeground", fg);
            d.put(k + ".caretForeground", fg);
            d.put(k + ".inactiveForeground", muted);
            d.put(k + ".inactiveBackground", bg);
        }
        d.put("TextField.disabledBackground", bg);
        d.put("ComboBox.buttonBackground", surfaceAlt);
        d.put("ComboBox.disabledBackground", bg);
        d.put("ComboBox.disabledForeground", muted);
        d.put("Tree.textBackground", surface);
        d.put("Tree.textForeground", fg);

        d.put("Table.gridColor", border);
        d.put("Table.focusCellHighlightBorder", BorderFactory.createLineBorder(accent));
        d.put("TableHeader.background", bg);
        d.put("TableHeader.foreground", fg);
        d.put("TableHeader.cellBorder", BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 1, border),
                BorderFactory.createEmptyBorder(2, 4, 2, 4)));
        // Metal paints scrollbar thumbs with "bumps" in the primary colours; keep them neutral grey.
        ColorUIResource thumb = new ColorUIResource(new Color(0x4E5157));
        d.put("ScrollBar.background", surface);
        d.put("ScrollBar.track", surface);
        d.put("ScrollBar.trackHighlight", surface);
        d.put("ScrollBar.thumb", thumb);
        d.put("ScrollBar.thumbHighlight", thumb);
        d.put("ScrollBar.thumbShadow", thumb);
        d.put("ScrollBar.thumbDarkShadow", border);
        d.put("ScrollBar.highlight", bg);
        d.put("ScrollBar.shadow", border);
        d.put("ScrollBar.darkShadow", border);
        d.put("ScrollPane.background", bg);
        d.put("Viewport.background", surface);

        d.put("Button.background", surfaceAlt);
        d.put("Button.select", border);
        d.put("Button.focus", accent);
        d.put("ToggleButton.background", surfaceAlt);
        d.put("ToggleButton.select", border);

        d.put("TabbedPane.background", bg);
        d.put("TabbedPane.foreground", fg);
        d.put("TabbedPane.selected", sel);
        d.put("TabbedPane.contentAreaColor", surfaceAlt);
        d.put("TabbedPane.tabAreaBackground", bg);
        d.put("TabbedPane.borderHightlightColor", border);
        d.put("TabbedPane.unselectedBackground", bg);
        d.put("TabbedPane.light", border);
        d.put("TabbedPane.highlight", border);
        d.put("TabbedPane.darkShadow", border);
        d.put("TabbedPane.shadow", border);
        d.put("TabbedPane.focus", accent);
        d.put("TabbedPane.selectHighlight", border);

        d.put("ToolTip.background", surfaceAlt);
        d.put("ToolTip.foreground", fg);
        d.put("ToolTip.border", BorderFactory.createLineBorder(border));
        d.put("TitledBorder.titleColor", fg);
        d.put("TitledBorder.border", BorderFactory.createLineBorder(border));
        d.put("Separator.foreground", border);
        d.put("Separator.background", bg);
        d.put("SplitPane.background", bg);
        d.put("SplitPane.dividerFocusColor", border);
        d.put("SplitPaneDivider.draggingColor", border);
        d.put("ProgressBar.foreground", accent);
        d.put("ProgressBar.background", surface);
        d.put("ProgressBar.selectionForeground", fg);
        d.put("ProgressBar.selectionBackground", fg);
        d.put("Label.disabledForeground", muted);
        d.put("ToolBar.background", bg);
        d.put("ToolBar.floatingBackground", bg);
        d.put("ToolBar.dockingBackground", bg);
        d.put("ToolBar.borderColor", border);
        d.put("OptionPane.messageForeground", fg);
        d.put("ColorChooser.swatchesDefaultRecentColor", bg);
    }

    /** Metal theme whose primary/secondary/black/white slots are remapped to the dark palette. */
    private static final class DarkMetalTheme extends DefaultMetalTheme {
        private static final ColorUIResource P1 = new ColorUIResource(DARK_ACCENT);      // focus, active borders
        private static final ColorUIResource P2 = new ColorUIResource(DARK_SELECTION);   // menu selection, scroll thumb shade
        private static final ColorUIResource P3 = new ColorUIResource(DARK_SELECTION);   // text selection
        private static final ColorUIResource S1 = new ColorUIResource(DARK_BORDER.darker()); // dark borders/shadows
        private static final ColorUIResource S2 = new ColorUIResource(DARK_BORDER);      // inactive controls, borders
        private static final ColorUIResource S3 = new ColorUIResource(DARK_BACKGROUND);  // control / panel background
        private static final ColorUIResource FG = new ColorUIResource(DARK_FOREGROUND);
        private static final ColorUIResource BG = new ColorUIResource(DARK_SURFACE);
        private static final ColorUIResource MUTED = new ColorUIResource(DARK_MUTED);

        @Override public String getName() { return "RARS Dark"; }
        @Override protected ColorUIResource getPrimary1() { return P1; }
        @Override protected ColorUIResource getPrimary2() { return P2; }
        @Override protected ColorUIResource getPrimary3() { return P3; }
        @Override protected ColorUIResource getSecondary1() { return S1; }
        @Override protected ColorUIResource getSecondary2() { return S2; }
        @Override protected ColorUIResource getSecondary3() { return S3; }
        // In Metal, "black" is the default text colour and "white" the highlight/content colour.
        @Override protected ColorUIResource getBlack() { return FG; }
        @Override protected ColorUIResource getWhite() { return BG; }
        @Override public ColorUIResource getControlTextColor() { return FG; }
        @Override public ColorUIResource getMenuForeground() { return FG; }
        @Override public ColorUIResource getMenuSelectedForeground() { return FG; }
        @Override public ColorUIResource getInactiveControlTextColor() { return MUTED; }
        @Override public ColorUIResource getMenuDisabledForeground() { return MUTED; }
        @Override public ColorUIResource getHighlightedTextColor() { return FG; }
        @Override public ColorUIResource getUserTextColor() { return FG; }
        @Override public ColorUIResource getSystemTextColor() { return FG; }
        @Override public ColorUIResource getWindowTitleForeground() { return FG; }
        @Override public ColorUIResource getControlHighlight() { return S2; }
        @Override public ColorUIResource getPrimaryControlHighlight() { return S2; }
    }
}
