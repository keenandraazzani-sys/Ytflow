package com.ytflow;

import com.cinemamod.mcef.MCEF;
import com.cinemamod.mcef.MCEFBrowser;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Layar browser YouTube di dalam Minecraft.
 * Browser disimpan statis supaya video tetap lanjut saat layar ditutup (ESC)
 * dan bisa dibuka lagi dengan tombol Y tanpa mulai dari awal.
 */
public class YoutubeScreen extends Screen {
    private static MCEFBrowser browser;
    private static final String START_URL = "https://www.youtube.com/";

    private EditBox searchBox;
    private static final int BAR_H = 24;

    public YoutubeScreen() {
        super(Component.literal("YouTube"));
    }

    @Override
    protected void init() {
        if (!MCEF.isInitialized()) {
            return; // MCEF masih mengunduh Chromium (hanya pertama kali)
        }
        if (browser == null) {
            browser = MCEF.createBrowser(START_URL, false);
        }
        resizeBrowser();

        searchBox = new EditBox(font, 6, 2, width - 12, 20, Component.literal("Cari tutorial"));
        searchBox.setMaxLength(200);
        searchBox.setHint(Component.literal("Cari tutorial (mis. cara membuat farm besi) lalu tekan Enter"));
        addRenderableWidget(searchBox);
    }

    private void resizeBrowser() {
        if (browser != null) browser.resize(width, height - BAR_H);
    }

    @Override
    public void resize(int w, int h) {
        super.resize(w, h);
        resizeBrowser();
    }

    private void search(String query) {
        if (browser == null || query.isBlank()) return;
        String q = URLEncoder.encode(query + " tutorial", StandardCharsets.UTF_8);
        browser.loadURL("https://www.youtube.com/results?search_query=" + q);
    }

    // ---- Render ----
    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        g.fill(0, 0, width, height, 0xFF0F0F0F);
        super.render(g, mouseX, mouseY, partialTick);

        if (browser == null) {
            g.drawCenteredString(font,
                    "Menyiapkan browser (Chromium)... tunggu sebentar, hanya pertama kali.",
                    width / 2, height / 2, 0xFFFFFFFF);
            return;
        }
        // TODO (26.3): gambar tekstur browser di area (0, BAR_H, width, height-BAR_H).
        // Ambil tekstur dari browser.getRenderer(). API gambar tekstur mentah berubah
        // di 26.x, jadi bagian ini mungkin perlu disesuaikan dengan versi MCEF kamu.
        BrowserDraw.draw(g, browser, 0, BAR_H, width, height - BAR_H);
    }

    // ---- Input diteruskan ke browser ----
    private boolean inBrowser(double y) { return y >= BAR_H; }

    @Override
    public boolean mouseClicked(MouseButtonEvent e, boolean doubleClick) {
        if (browser != null && inBrowser(e.y())) {
            searchBox.setFocused(false);
            browser.setFocus(true);
            browser.sendMousePress((int) e.x(), (int) e.y() - BAR_H, e.button());
            return true;
        }
        if (browser != null) browser.setFocus(false);
        return super.mouseClicked(e, doubleClick);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent e) {
        if (browser != null && inBrowser(e.y())) {
            browser.sendMouseRelease((int) e.x(), (int) e.y() - BAR_H, e.button());
            return true;
        }
        return super.mouseReleased(e);
    }

    @Override
    public void mouseMoved(double x, double y) {
        if (browser != null) browser.sendMouseMove((int) x, (int) y - BAR_H);
        super.mouseMoved(x, y);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double sx, double sy) {
        if (browser != null && inBrowser(y)) {
            browser.sendMouseWheel((int) x, (int) y - BAR_H, sy, 0);
            return true;
        }
        return super.mouseScrolled(x, y, sx, sy);
    }

    @Override
    public boolean keyPressed(KeyEvent e) {
        if (searchBox != null && searchBox.isFocused()) {
            if (e.key() == 257 /* ENTER */) { search(searchBox.getValue()); searchBox.setFocused(false); return true; }
            return super.keyPressed(e);
        }
        if (e.key() == 256 /* ESC */) { onClose(); return true; }
        if (browser != null) { browser.sendKeyPress(e.key(), e.scancode(), e.modifiers()); return true; }
        return super.keyPressed(e);
    }

    @Override
    public boolean keyReleased(KeyEvent e) {
        if (browser != null && !(searchBox != null && searchBox.isFocused())) {
            browser.sendKeyRelease(e.key(), e.scancode(), e.modifiers());
            return true;
        }
        return super.keyReleased(e);
    }

    @Override
    public boolean charTyped(CharacterEvent e) {
        if (searchBox != null && searchBox.isFocused()) return super.charTyped(e);
        if (browser != null) { browser.sendKeyTyped((char) e.codepoint(), e.modifiers()); return true; }
        return super.charTyped(e);
    }

    @Override
    public boolean isPauseScreen() {
        return false; // dunia tetap jalan (di singleplayer)
    }
}
