package com.lastmetro.view;

import com.lastmetro.model.GameWorld;
import com.lastmetro.model.RouteTimeline;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;

import java.util.Locale;

/** Compact pixel-art HUD. Its pause target is shared with input handling. */
public final class ArcadeHud {
    public static final double PAUSE_X = 1218, PAUSE_Y = 12, PAUSE_SIZE = 46;
    private static final Color PAPER = Color.web("#F3EED9"), RECESS = Color.web("#E6DEC3");
    private static final Color INK = Color.web("#1E1B18"), MUTED = Color.web("#5C5346");
    private static final Color SHADOW = Color.web("#0B101C"), BRASS = Color.web("#D99B26");
    private static final Color GOLD = Color.web("#FFCE00"), JADE = Color.web("#007852");
    private static final Color NAVY = Color.web("#243447"), TRACK = Color.web("#18202E");
    private static final Color CRIMSON = Color.web("#D63638");
    private static final Color STRIPE = Color.web("#6B4423"), STRIPE_INNER = Color.web("#4A2E16");
    private static final Color DIVIDER = Color.web("#C5B999");
    private static final double HIT_FLASH = .180, COIN_FLASH = .100;

    private Image portrait;
    private static String pixelFont = "Monospaced";
    private final ArcadeArt art;
    private int lastHits, lastCoins;
    private double damageRemaining, coinRemaining;

    public ArcadeHud(ArcadeArt art) { this.art = art; }

    public void load() {
        var font = ArcadeHud.class.getResource("/fonts/PressStart2P-Regular.ttf");
        if (font != null) {
            var loaded = Font.loadFont(font.toExternalForm(), 12);
            if (loaded != null) pixelFont = loaded.getFamily();
        }
        var url = ArcadeHud.class.getResource("/assets/pixel-route/commuter.png");
        if (url != null) portrait = new Image(url.toExternalForm());
    }

    public void reset() {
        lastHits = lastCoins = 0;
        damageRemaining = coinRemaining = 0;
    }

    public void update(GameWorld world, double dt) {
        damageRemaining = Math.max(0, damageRemaining - dt);
        coinRemaining = Math.max(0, coinRemaining - dt);
        if (world.getHitsTaken() > lastHits) damageRemaining = HIT_FLASH;
        if (world.getCoinsCollected() > lastCoins) coinRemaining = COIN_FLASH;
        lastHits = world.getHitsTaken();
        lastCoins = world.getCoinsCollected();
    }

    public static boolean hitsPause(double x, double y) {
        return x >= PAUSE_X && x < PAUSE_X + PAUSE_SIZE && y >= PAUSE_Y && y < PAUSE_Y + PAUSE_SIZE;
    }

    public void draw(GraphicsContext gc, GameWorld world, boolean sound, boolean lowMotion,
                     String banner, double bannerTimer, String jump, String slide) {
        gc.save();
        gc.setImageSmoothing(false);
        health(gc, world, lowMotion);
        boolean endless = world.getMode() == GameWorld.Mode.ENDLESS;
        countdown(gc, world, endless, lowMotion);
        route(gc, world, endless);
        odometer(gc, world);
        String status = world.getPlayer().isSlowed() ? "SLOWED"
                : world.getMagnetTime() > 0 ? "MAGNET " + (int) Math.ceil(world.getMagnetTime()) + "s"
                : world.getCombo() >= 3 ? world.getCombo() + " STREAK" : "";
        if (!status.isEmpty()) label(gc, status, 84, 84, 12, GOLD, false);
        if (world.getDodgeNoticeTime() > 0 && !world.isFinaleActive())
            label(gc, "DODGE +15", 1200, 86, 12, GOLD, false, TextAlignment.RIGHT);
        if (bannerTimer > 0 && !banner.isEmpty() && !world.isGameOver() && !world.isFinaleActive()) {
            gc.save();
            gc.setGlobalAlpha(Math.min(1, bannerTimer * 2));
            panel(gc, 320, 650, 640, 37, false);
            label(gc, banner, 640, 674, 13, PAPER, true);
            gc.restore();
        }
        label(gc, jump.toUpperCase(Locale.ROOT) + "  JUMP     " + slide.toUpperCase(Locale.ROOT) + "  SLIDE",
                27, 701, 11, PAPER, false);
        label(gc, "F8 SOUND " + (sound ? "ON" : "OFF") + "   F9 MOTION " + (lowMotion ? "LOW" : "FULL"),
                1253, 701, 10, PAPER, false, TextAlignment.RIGHT);
        gc.restore();
    }

    private void health(GraphicsContext gc, GameWorld world, boolean lowMotion) {
        gc.save();
        boolean hit = damageRemaining > 0;
        double hitAge = HIT_FLASH - damageRemaining;
        if (hit && !lowMotion && hitAge < 2.0 / 60) gc.translate(hitAge < 1.0 / 60 ? 2 : -2, 0);
        box(gc, 16, 12, 56, 56, hit ? CRIMSON : BRASS, 3);
        bevel(gc, 16, 12, 56, 56, hit ? Color.web("#FF8585") : Color.web("#F4C150"),
                hit ? Color.web("#8E211F") : Color.web("#8C5E12"), 2);
        fill(gc, Color.web("#1A2332"), 20, 16, 48, 48);
        if (portrait != null) gc.drawImage(portrait, 238, 45, 104, 118, 22, 16, 44, 48);
        gc.restore();

        for (int i = 0; i < GameWorld.MAX_HEARTS; i++) heart(gc, 84 + i * 25, 12, i < world.getHearts());
        boolean pickedUp = coinRemaining > 0;
        box(gc, 84, 36, 117, 26, pickedUp ? Color.web("#FFF9E2") : PAPER, 3);
        stripe(gc, 86, 38, 22, false);
        art.prop(gc, 0, 98, pickedUp && !lowMotion ? 56 : 57, 16, 16);
        ink(gc, String.format(Locale.US, "%03d", world.getCoinsCollected()), 191, 54, 12, INK, TextAlignment.RIGHT);
        if (world.getMultiplier() > 1) label(gc, "×" + world.getMultiplier(), 212, 54, 15, GOLD, false);
    }

    private void heart(GraphicsContext gc, int x, int y, boolean full) {
        int[] left = {2, 0, 0, 2, 4, 6, 8};
        int[] width = {16, 20, 20, 16, 12, 8, 4};
        int[] height = {3, 3, 4, 2, 2, 2, 2};
        Color edge = full ? INK : Color.web("#2B3445");
        Color core = full ? CRIMSON : Color.web("#181E29");
        int row = y;
        for (int i = 0; i < left.length; i++) {
            fill(gc, edge, x + left[i], row, width[i], height[i]);
            if (i > 0 && i < left.length - 1) fill(gc, core, x + left[i] + 2, row, width[i] - 4, height[i]);
            row += height[i];
        }
        fill(gc, core, x + 3, y + 2, 5, 4);
        fill(gc, core, x + 12, y + 2, 5, 4);
        fill(gc, edge, x + 8, y, 4, 2);
        if (full) fill(gc, Color.web("#FF8585"), x + 4, y + 4, 2, 2);
    }

    private void countdown(GraphicsContext gc, GameWorld world, boolean endless, boolean lowMotion) {
        int seconds = (int) Math.ceil(world.getTimeRemaining());
        boolean urgent = !endless && seconds <= 10;
        box(gc, 550, 10, 180, 38, urgent ? Color.web("#B82924") : JADE, 4);
        fill(gc, urgent ? Color.web("#E04842") : Color.web("#009968"), 552, 12, 176, 2);
        fill(gc, GOLD, 570, 18, 8, 2);
        fill(gc, GOLD, 572, 20, 4, 2);
        fill(gc, GOLD, 567, 22, 14, 16);
        fill(gc, GOLD, 565, 25, 18, 10);
        fill(gc, urgent ? Color.web("#B82924") : JADE, 568, 25, 12, 10);
        fill(gc, GOLD, 573, 25, 2, 6);
        fill(gc, GOLD, 575, 30, 3, 2);
        String clock = endless ? "∞" : String.format(Locale.US, "%02d:%02d", seconds / 60, seconds % 60);
        Color digits = !urgent ? PAPER : !lowMotion && seconds % 2 == 0 ? GOLD : Color.WHITE;
        ink(gc, clock, 650, 37, 20, digits, TextAlignment.CENTER);
    }

    private void route(GraphicsContext gc, GameWorld world, boolean endless) {
        int x = 452, y = 54, w = 376;
        box(gc, x, y, w, 21, TRACK, 3);
        if (endless) {
            for (int at = x + 8; at < x + w - 12; at += 15) arrow(gc, at, y + 5, GOLD);
            fill(gc, TRACK, 549, y + 3, 182, 15);
            ink(gc, "ENDLESS COMMUTE", 640, y + 14, 10, PAPER, TextAlignment.CENTER);
        } else {
            double progress = world.getRouteProgress();
            int trackStart = x + 13, span = w - 26;
            int position = trackStart + (int) Math.round(span * progress);
            fill(gc, Color.web("#39495A"), trackStart, y + 8, span, 6);
            if (position > trackStart) {
                fill(gc, GOLD, trackStart, y + 8, position - trackStart, 6);
                fill(gc, Color.web("#FFF099"), trackStart, y + 8, position - trackStart, 2);
            }
            for (double stop : new double[]{RouteTimeline.FIRST_STREET_END, RouteTimeline.SECOND_STREET_END}) {
                int at = trackStart + (int) Math.round(span * stop / GameWorld.NORMAL_GOAL_METERS);
                boolean passed = world.getDistanceMeters() >= stop;
                fill(gc, passed ? GOLD : Color.web("#BAC3BF"), at - 5, y + 6, 10, 10);
                fill(gc, passed ? INK : TRACK, at - 2, y + 9, 4, 4);
            }
            train(gc, position - 13, y + 3);
            badge(gc, x - 15, 64, "1", GOLD, INK);
            badge(gc, x + w + 16, 64, "4", Color.web("#A0006E"), Color.WHITE);
            flag(gc, x + w + 34, y + 2);
        }
        label(gc, RouteTimeline.label(world.getRouteStage()), 640, 91, 13, PAPER, true);
    }

    private void badge(GraphicsContext gc, int x, int y, String number, Color body, Color text) {
        gc.save();
        gc.translate(x, y);
        gc.scale(22.0 / 28, 22.0 / 28);
        TicketPaper.lineBadge(gc, pixelFont, 0, 0, number, body, text);
        gc.restore();
    }

    private void train(GraphicsContext gc, int x, int y) {
        fill(gc, INK, x + 2, y, 22, 14);
        fill(gc, INK, x, y + 2, 26, 10);
        fill(gc, PAPER, x + 2, y + 2, 22, 9);
        fill(gc, JADE, x + 2, y + 4, 22, 5);
        for (int at : new int[]{4, 10, 16, 21}) fill(gc, GOLD, x + at, y + 4, 3, 4);
        fill(gc, Color.web("#91A297"), x + 4, y + 12, 4, 2);
        fill(gc, Color.web("#91A297"), x + 18, y + 12, 4, 2);
    }

    private void flag(GraphicsContext gc, int x, int y) {
        fill(gc, INK, x, y, 2, 16);
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 4; col++)
                fill(gc, (row + col) % 2 == 0 ? PAPER : INK, x + 2 + 3 * col, y + row * 3, 3, 3);
        }
    }

    private void odometer(GraphicsContext gc, GameWorld world) {
        int x = 1017, y = 12, w = 187, h = 56;
        box(gc, x, y, w, h, PAPER, 4);
        stripe(gc, x + w - 8, y + 2, h - 4, true);
        fill(gc, DIVIDER, x + 2, y + 35, w - 11, 1);
        fill(gc, RECESS, x + 2, y + 36, w - 11, h - 38);
        for (int notch : new int[]{x + 13, x + 26, x + w - 25}) {
            fill(gc, INK, notch, y + 2, 3, 2);
            fill(gc, INK, notch, y + h - 4, 3, 2);
        }
        ink(gc, String.format(Locale.US, "%,d m", (long) world.getDistanceMeters()), x + w - 17, y + 27, 17, INK, TextAlignment.RIGHT);
        ink(gc, "SCORE", x + 10, y + 49, 9, MUTED, TextAlignment.LEFT);
        ink(gc, String.format(Locale.US, "%,d", world.getScore()), x + w - 17, y + 49, 10, INK, TextAlignment.RIGHT);
    }

    public void drawPauseButton(GraphicsContext gc, boolean paused, boolean hover, boolean pressed) {
        double x = PAUSE_X, y = PAUSE_Y + (pressed ? 2 : 0), h = PAUSE_SIZE - (pressed ? 2 : 0);
        Color face = paused ? hover ? Color.web("#E5AA37") : BRASS : hover ? Color.web("#2E4259") : NAVY;
        box(gc, x, y, PAUSE_SIZE, h, face, 3);
        bevel(gc, x, y, PAUSE_SIZE, h, paused ? Color.web("#F4C150") : Color.web("#3B526E"),
                paused ? Color.web("#8C5E12") : Color.web("#121B26"), pressed ? 2 : 4);
        if (paused) {
            for (int i = 0; i < 7; i++) fill(gc, INK, x + 16 + 2 * i, y + 12 + i, 2, 20 - i * 2);
        } else {
            fill(gc, PAPER, x + 15, y + 12, 5, 20);
            fill(gc, PAPER, x + 26, y + 12, 5, 20);
        }
    }

    private static void arrow(GraphicsContext gc, int x, int y, Color color) {
        for (int i = 0; i < 3; i++) fill(gc, color, x + i * 2, y + i * 2, 2, 12 - i * 4);
    }

    private static void stripe(GraphicsContext gc, int x, int y, int h, boolean right) {
        fill(gc, STRIPE, x, y, 6, h);
        fill(gc, STRIPE_INNER, x + 2, y, 2, h);
        fill(gc, DIVIDER, right ? x - 1 : x + 6, y, 1, h);
    }

    private static void bevel(GraphicsContext gc, double x, double y, double w, double h, Color light, Color dark, double depth) {
        fill(gc, light, x + 2, y + 2, w - 4, 2);
        fill(gc, light, x + 2, y + 2, 2, h - 4);
        fill(gc, dark, x + w - 4, y + 4, 2, h - 6);
        fill(gc, dark, x + 4, y + h - depth - 2, w - 6, depth);
    }

    private static void box(GraphicsContext gc, double x, double y, double w, double h, Color face, int shadow) {
        fill(gc, SHADOW, x + shadow, y + shadow, w, h);
        fill(gc, INK, x, y, w, h);
        fill(gc, face, x + 2, y + 2, w - 4, h - 4);
    }

    private static void fill(GraphicsContext gc, Color color, double x, double y, double w, double h) {
        gc.setFill(color);
        gc.fillRect(x, y, w, h);
    }

    private static void ink(GraphicsContext gc, String value, double x, double y, int size, Color color, TextAlignment align) {
        gc.setFont(Font.font(pixelFont, size)); // Press Start 2P has fixed-width digits.
        gc.setTextAlign(align);
        gc.setFill(color);
        gc.fillText(value, x, y);
        gc.setTextAlign(TextAlignment.LEFT);
    }

    public static void panel(GraphicsContext gc, double x, double y, double w, double h, boolean gold) {
        gc.setFill(Color.rgb(7,12,23,.65)); gc.fillRect(x+3,y+5,w,h);
        gc.setFill(Color.web("#111c2a")); gc.fillRect(x,y,w,h);
        gc.setFill(gold?Color.web("#b28142"):Color.web("#293647"));gc.fillRect(x+2,y+2,w-4,h-4);
        gc.setFill(gold?Color.web("#f2d18a"):Color.web("#aab3ab"));gc.fillRect(x+2,y+2,w-4,2);gc.fillRect(x+2,y+2,2,h-4);
        gc.setFill(gold?Color.web("#76512d"):Color.web("#172332"));gc.fillRect(x+4,y+h-4,w-6,2);gc.fillRect(x+w-4,y+4,2,h-6);
    }
    public static void label(GraphicsContext gc, String text, double x, double y, int size, Color color, boolean center) {
        label(gc, text, x, y, size, color, center, center ? TextAlignment.CENTER : TextAlignment.LEFT);
    }
    private static void label(GraphicsContext gc, String text, double x, double y, int size, Color color, boolean center, TextAlignment align) {
        gc.setTextAlign(align); gc.setFont(Font.font(pixelFont, Math.max(7, Math.rint(size * .62))));
        gc.setFill(Color.rgb(4, 8, 15, .65)); gc.fillText(text, x + 1, y + 2, 620);
        gc.setFill(color); gc.fillText(text, x, y, 620); gc.setTextAlign(TextAlignment.LEFT);
    }
}
