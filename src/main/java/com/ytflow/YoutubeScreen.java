package com.ytflow;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import net.dimaskama.mcef.api.MCEFApi;
import net.dimaskama.mcef.api.MCEFBrowser;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class YoutubeScreen extends Screen {

    private static final int MAX_BROWSER_WIDTH = 1920;

    private MCEFBrowser browser;
    // perbandingan ukuran piksel browser terhadap ukuran GUI Minecraft
    private double scale = 1.0;

    public YoutubeScreen() {
        super(Component.literal("YTFlow"));
    }

    @Override
    protected void init() {
        if (browser == null) {
            browser = MCEFApi.getInstance().createBrowser("https://www.youtube.com/", false);
        }
        int windowPx = minecraft.getWindow().getWidth();
        int targetWidth = Math.min(windowPx, MAX_BROWSER_WIDTH);
        scale = (double) targetWidth / width;
        browser.resize(targetWidth, (int) (height * scale));
        browser.setFocus(true);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        if (browser == null) return;
        GpuTextureView view = browser.getTextureView();
        if (view != null) {
            g.blit(view,
                    RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR),
                    0, 0, width, height,
                    0.0F, 1.0F, 0.0F, 1.0F);
        }
        g.requestCursor(browser.getCursorType());
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(null);
    }

    @Override
    public void removed() {
        if (browser != null) {
            browser.close();
            browser = null;
        }
    }

    private MouseButtonEvent scaled(MouseButtonEvent e) {
        return new MouseButtonEvent(e.x() * scale, e.y() * scale, e.buttonInfo());
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
        if (browser != null) browser.onMouseClicked(scaled(event), doubled);
        return super.mouseClicked(event, doubled);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (browser != null) browser.onMouseReleased(scaled(event));
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (browser != null) {
            browser.onMouseScrolled((int) (mouseX * scale), (int) (mouseY * scale), verticalAmount);
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public void mouseMoved(double x, double y) {
        if (browser != null) browser.onMouseMoved((int) (x * scale), (int) (y * scale));
        super.mouseMoved(x, y);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (browser != null) browser.onKeyPressed(event);
        return super.keyPressed(event);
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
