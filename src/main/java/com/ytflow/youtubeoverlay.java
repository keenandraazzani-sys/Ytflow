package com.ytflow;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import net.dimaskama.mcef.api.MCEFApi;
import net.dimaskama.mcef.api.MCEFBrowser;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/**
 * Pemegang browser YouTube + penggambar kotak kecil di HUD.
 * Browser hidup terus meski YoutubeScreen (mode ngetik) ditutup,
 * jadi video tetap jalan sementara pemain bergerak.
 */
public final class YoutubeOverlay {

    /** Resolusi piksel browser (16:9). */
    public static final int BROWSER_W = 640;
    public static final int BROWSER_H = 360;

    /** Lebar kotak sebagai persen dari lebar layar GUI. Ubah kalau mau lebih besar/kecil. */
    private static final int PERCENT = 28;
    /** Jarak kotak dari tepi layar (piksel GUI). */
    private static final int MARGIN = 6;

    private static MCEFBrowser browser;

    private YoutubeOverlay() {}

    public static MCEFBrowser ensureBrowser() {
        if (browser == null) {
            browser = MCEFApi.getInstance().createBrowser("https://www.youtube.com/", false);
            browser.resize(BROWSER_W, BROWSER_H);
        }
        return browser;
    }

    public static MCEFBrowser browser() {
        return browser;
    }

    /** Matikan video sepenuhnya. */
    public static void close() {
        if (browser != null) {
            browser.close();
            browser = null;
        }
    }

    // ---- geometri kotak (semua dalam piksel GUI) ----

    private static int guiWidth() {
        return Minecraft.getInstance().getWindow().getGuiScaledWidth();
    }

    private static int guiHeight() {
        return Minecraft.getInstance().getWindow().getGuiScaledHeight();
    }

    public static int viewWidth() {
        return Math.max(1, guiWidth() * PERCENT / 100);
    }

    public static int viewHeight() {
        return viewWidth() * 9 / 16;
    }

    /** Pojok kanan bawah. */
    public static int left() {
        return guiWidth() - viewWidth() - MARGIN;
    }

    public static int top() {
        return guiHeight() - viewHeight() - MARGIN;
    }

    /** Piksel browser per piksel GUI. */
    public static double scale() {
        return (double) BROWSER_W / viewWidth();
    }

    public static boolean contains(double x, double y) {
        return x >= left() && x < left() + viewWidth()
                && y >= top() && y < top() + viewHeight();
    }

    // ---- render (dipanggil dari HUD) ----

    public static void render(GuiGraphicsExtractor g) {
        if (browser == null) return;
        GpuTextureView view = browser.getTextureView();
        if (view == null) return;
        int l = left();
        int t = top();
        g.blit(view,
                RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR),
                l, t, l + viewWidth(), t + viewHeight(),
                0.0F, 1.0F, 0.0F, 1.0F);
    }
}
