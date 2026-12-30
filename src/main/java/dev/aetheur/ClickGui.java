package dev.aetheur;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class ClickGui extends Screen {
    private static final String[] CATS = {"Movement", "Visual", "Player"};
    private static final int[][] POS = {{30, 50}, {160, 50}, {290, 50}};
    private static final int W = 118, HEAD = 24, ROW = 20;
    private int drag = -1, dx, dy;
    private float hue = 0.7f, glowX, glowY, fade;
    private long last = System.currentTimeMillis();

    public ClickGui() { super(Component.literal("AETHEUR")); }

    private static int alpha(int c, int a) { return (c & 0xFFFFFF) | (a << 24); }

    private static void round(GuiGraphics g, int x, int y, int w, int h, int r, int c) {
        g.fill(x, y + r, x + w, y + h - r, c);
        for (int i = 0; i < r; i++) {
            int in = r - (int) Math.sqrt(r * r - (r - i - 0.5) * (r - i - 0.5));
            g.fill(x + in, y + i, x + w - in, y + i + 1, c);
            g.fill(x + in, y + h - i - 1, x + w - in, y + h - i, c);
        }
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float pt) {}

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        long now = System.currentTimeMillis();
        float dt = Math.min((now - last) / 1000f, 0.1f), ease = 1 - (float) Math.exp(-12 * dt);
        last = now;
        fade += (1 - fade) * ease;
        glowX += (mx - glowX) * ease;
        glowY += (my - glowY) * ease;
        // Mouse position picks the accent colour: blue through violet to pink
        float target = 0.5f + 0.4f * mx / width + 0.08f * my / height;
        hue += (target - hue) * ease;
        int accent = Aetheur.color(hue), accent2 = Aetheur.color(hue + 0.12f);

        g.fill(0, 0, width, height, alpha(0x05050A, (int) (190 * fade)));
        for (int r = 90; r > 0; r -= 10)
            round(g, (int) glowX - r, (int) glowY - r, r * 2, r * 2, r, alpha(accent, 6));

        String title = "A E T H E U R";
        int tx = (width - font.width(title)) / 2;
        for (int i = 0; i < title.length(); i++) {
            String ch = String.valueOf(title.charAt(i));
            g.drawString(font, ch, tx, 18, Aetheur.color(hue + i * 0.012f));
            tx += font.width(ch);
        }

        String tip = null;
        for (int i = 0; i < CATS.length; i++) {
            if (drag == i) { POS[i][0] = mx - dx; POS[i][1] = my - dy; }
            String cat = CATS[i];
            var mods = Modules.ALL.stream().filter(m -> m.category.equals(cat)).toList();
            int x = POS[i][0], y = POS[i][1] + (int) ((1 - fade) * 20), h = HEAD + mods.size() * ROW + 6;
            round(g, x - 1, y - 1, W + 2, h + 2, 8, alpha(accent, 90));
            round(g, x, y, W, h, 7, 0xF20B0B12);
            g.drawString(font, cat, x + 10, y + 8, 0xFFFFFFFF);
            g.fillGradient(x + 10, y + HEAD - 3, x + W - 10, y + HEAD - 2, accent, accent2);
            int ry = y + HEAD;
            for (var m : mods) {
                boolean over = mx >= x && mx < x + W && my >= ry && my < ry + ROW;
                m.anim += ((m.on ? 1 : over ? 0.35f : 0) - m.anim) * ease;
                round(g, x + 4, ry + 1, W - 8, ROW - 2, 4, alpha(accent, (int) (70 * m.anim)));
                if (m.on) g.fill(x + 4, ry + 5, x + 6, ry + ROW - 5, accent);
                g.drawString(font, m.name, x + 11 + (int) (3 * m.anim), ry + 6, m.on ? 0xFFFFFFFF : 0xFF8B8B9C);
                round(g, x + W - 14, ry + 7, 6, 6, 3, m.on ? accent : 0xFF2A2A36);
                if (over) tip = m.info;
                ry += ROW;
            }
        }
        if (tip != null) {
            int w = font.width(tip) + 12, x = Math.min(mx + 10, width - w);
            round(g, x, my + 10, w, 16, 4, 0xF5101018);
            g.drawString(font, tip, x + 6, my + 14, 0xFFCFCFE0);
        }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        for (int i = 0; i < CATS.length; i++) {
            int x = POS[i][0], y = POS[i][1];
            if (mx < x || mx >= x + W || my < y) continue;
            if (my < y + HEAD) { drag = i; dx = (int) mx - x; dy = (int) my - y; return true; }
            String cat = CATS[i];
            var mods = Modules.ALL.stream().filter(m -> m.category.equals(cat)).toList();
            int row = (int) (my - y - HEAD) / ROW;
            if (row < mods.size()) { mods.get(row).toggle(); return true; }
        }
        return false;
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) { drag = -1; return true; }

    @Override
    public boolean isPauseScreen() { return false; }
}
