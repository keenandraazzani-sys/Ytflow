package com.ytflow;

import com.cinemamod.mcef.MCEFBrowser;
import net.minecraft.client.gui.GuiGraphics;

/**
 * Satu-satunya tempat yang menyentuh rendering tekstur browser.
 * Dipisah supaya mudah disesuaikan jika API render 26.3 / versi MCEF berbeda.
 *
 * Ide: ambil tekstur dari browser.getRenderer() (MCEF menyediakan texture id OpenGL),
 * lalu gambar sebagai quad penuh di area (x, y, w, h).
 */
final class BrowserDraw {
    private BrowserDraw() {}

    static void draw(GuiGraphics g, MCEFBrowser browser, int x, int y, int w, int h) {
        // IMPLEMENTASI DIISI SESUAI API MCEF untuk 26.3.
        // Lihat contoh: https://github.com/CinemaMod/mcef-fabric-example-mod
        // (di sana ada kode RenderSystem/BufferBuilder yang menggambar getTextureID()).
    }
}
