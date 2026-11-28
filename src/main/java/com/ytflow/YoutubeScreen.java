package com.ytflow;

import net.dimaskama.mcef.api.MCEFBrowser;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/**
 * "Mode ngetik". Layar ini TIDAK menggambar video (itu tugas YoutubeOverlay di HUD),
 * dia hanya menangkap mouse + keyboard dan meneruskannya ke browser.
 *
 * Keluar mode ngetik : Esc, atau klik di luar kotak video.
 * Matikan video      : tekan Delete.
 */
public class YoutubeScreen extends Screen {

    private MCEFBrowser browser;

    public YoutubeScreen() {
        super(Component.literal("YTFlow"));
    }

    @Override
    protected void init() {
        browser = YoutubeOverlay.ensureBrowser();
        browser.setFocus(true);
    }

    /** Dunia tetap berjalan (video & mob) saat mode ngetik. */
    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        if (browser == null) return;
        g.requestCursor(browser.getCursorType());
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(null);
    }

    /** Browser TIDAK ditutup di sini, hanya dilepas fokusnya. */
    @Override
    public void removed() {
        if (browser != null) {
            browser.setFocus(false);
            browser = null;
        }
    }

    // ---- konversi koordinat GUI -> koordinat browser ----

    private MouseButtonEvent toBrowser(MouseButtonEvent e) {
        double s = YoutubeOverlay.scale();
        return new MouseButtonEvent(
                (e.x() - YoutubeOverlay.left()) * s,
                (e.y() - YoutubeOverlay.top()) * s,
                e.buttonInfo());
    }

    private int bx(double x) {
        return (int) ((x - YoutubeOverlay.left()) * YoutubeOverlay.scale());
    }

    private int by(double y) {
        return (int) ((y - YoutubeOverlay.top()) * YoutubeOverlay.scale());
    }

    // ---- input ----

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
        if (browser != null) {
            if (!YoutubeOverlay.contains(event.x(), event.y())) {
                onClose(); // klik di luar kotak = balik ke mode main
                return true;
            }
            browser.onMouseClicked(toBrowser(event), doubled);
        }
        return super.mouseClicked(event, doubled);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (browser != null) browser.onMouseReleased(toBrowser(event));
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (browser != null) {
            browser.onMouseScrolled(bx(mouseX), by(mouseY), verticalAmount);
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public void mouseMoved(double x, double y) {
        if (browser != null) browser.onMouseMoved(bx(x), by(y));
        super.mouseMoved(x, y);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == GLFW.GLFW_KEY_DELETE) {
            YoutubeOverlay.close();
            browser = null;
            onClose();
            return true;
        }
        if (browser != null) browser.onKeyPressed(event);
        return super.keyPressed(event); // Esc -> onClose()
    }

    @Override
    public boolean keyReleased(KeyEvent event) {
        if (browser != null) browser.onKeyReleased(event);
        return super.keyReleased(event);
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        if (browser != null) browser.onCharTyped(event);
        return super.charTyped(event);
    }
}
