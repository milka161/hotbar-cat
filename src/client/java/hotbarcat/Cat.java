package hotbarcat;

import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;

/** What the cat thinks and does. x counts GUI pixels from the middle of the hotbar. */
public final class Cat {
    public enum Mood { SIT, WALK, SCARED, YAWN, SLEEP, BEG }

    /** How far it goes to either side; the hotbar is 182 wide. */
    private static final int REACH = 78;
    private static final int HOME = 70;

    private Mood mood = Mood.SIT;
    private double x = HOME, oldX = HOME, y = 22, oldY = 22, fall;
    private int target = HOME, moodTicks, ticks, calm = 1000, blink = 60, idle = 200;
    private boolean left = true;
    private float health = -1;
    private LocalPlayer body;

    public Mood mood() { return mood; }
    public int x() { return (int) Math.round(x); }

    void tick(Minecraft mc) {
        LocalPlayer p = mc.player;
        if (p == null || mc.level == null) { body = null; return; }
        if (mc.isPaused()) return;
        if (p != body) { body = p; health = -1; calm = 1000; if (mood == Mood.SCARED) set(Mood.SIT); } // joined or came back to life
        ticks++; moodTicks++; calm++; oldX = x; oldY = y;
        if (--blink < 0) blink = 50 + random(90);

        float now = p.getHealth() + p.getAbsorptionAmount();
        if (health >= 0 && now < health - 0.01f && p.isAlive()) scare(mc, health - now);
        health = now;

        boolean fish = p.getMainHandItem().is(ItemTags.CAT_FOOD);
        switch (mood) {
            case SCARED -> { if (moodTicks > 34) set(Mood.SIT); }
            case SLEEP -> { if (!sleepy(mc) || fish) set(Mood.SIT); }
            case YAWN -> { if (fish) set(Mood.SIT); else if (moodTicks > 26) set(sleepy(mc) ? Mood.SLEEP : Mood.SIT); }
            case WALK -> {
                if (fish) target = slot(p);
                double way = target - x, speed = fish ? 1.6 : 0.8;
                if (Math.abs(way) <= speed) { x = target; set(fish ? Mood.BEG : Mood.SIT); }
                else { left = way < 0; x += Math.signum(way) * speed; }
            }
            case BEG -> { if (!fish) set(Mood.SIT); else if (Math.abs(slot(p) - x) > 3) go(slot(p)); }
            case SIT -> {
                if (fish) go(slot(p));
                else if (sleepy(mc)) { if (Math.abs(x - HOME) > 2) go(HOME); else if (moodTicks > 40) set(Mood.YAWN); }
                else if (--idle < 0) {
                    idle = 240 + random(500);
                    if (random(5) == 0) set(Mood.YAWN); else go(random(3) == 0 ? HOME : random(2 * REACH) - REACH);
                }
            }
        }

        // the floor is whatever bar is on top at this side; the cat hops up and drops down
        double floor = floor(mc, p);
        if (y < floor) { y = Math.min(floor, y + 3); if (y == floor) fall = 0; }
        fall -= 0.45;
        if (y > floor || fall > 0) { y += fall; if (y <= floor) { y = floor; fall = 0; } } else fall = 0;
    }

    private void set(Mood m) { mood = m; moodTicks = 0; }
    private void go(int where) { target = Mth.clamp(where, -REACH, REACH); if (Math.abs(target - x) > 2) set(Mood.WALK); }
    private static int slot(LocalPlayer p) { return p.getInventory().getSelectedSlot() * 20 - 80; }
    private static int random(int n) { return ThreadLocalRandom.current().nextInt(n); }

    private void scare(Minecraft mc, float damage) {
        // a burning player should not make it jump twenty times a second
        boolean fresh = mood != Mood.SCARED || moodTicks > 14;
        calm = 0;
        if (!fresh) return;
        set(Mood.SCARED); fall = Math.min(4.2, 2.4 + damage * 0.25); y += 0.1;
        if (HotbarCat.settings.sounds && damage >= 2) sound(mc, "entity.cat.hiss", 0.25f);
    }

    private static void sound(Minecraft mc, String id, float volume) {
        mc.player.playSound(SoundEvent.createVariableRangeEvent(net.minecraft.resources.Identifier.withDefaultNamespace(id)), volume, 1.3f);
    }

    private boolean sleepy(Minecraft mc) {
        long day = Math.floorMod(mc.level.getOverworldClockTime(), 24000L);
        return calm > 300 && mc.level.dimension() == Level.OVERWORLD && day > 12800 && day < 23200;
    }

    /** Distance from the lower edge of the screen to the top of the bars below the cat. */
    private int floor(Minecraft mc, LocalPlayer p) {
        if (!mc.gameMode.canHurtPlayer()) return p.connection.getWaypointManager().hasWaypoints() ? 29 : 22;
        if (x < -4) {
            int rows = Mth.ceil((Math.max(p.getAttributeValue(Attributes.MAX_HEALTH), p.getHealth()) + Mth.ceil(p.getAbsorptionAmount())) / 20), step = Math.max(10 - (rows - 2), 3);
            return 39 + (rows - 1) * step + (p.getArmorValue() > 0 ? 10 : 0);
        }
        int h = 39;
        if (p.getVehicle() instanceof LivingEntity v && v.showVehicleHealth()) h += (Mth.ceil(Math.min(30, v.getMaxHealth() / 2) / 10) - 1) * 10;
        if (p.isEyeInFluid(net.minecraft.tags.FluidTags.WATER) && !p.hasEffect(MobEffects.WATER_BREATHING) || p.getAirSupply() < p.getMaxAirSupply()) h += 10;
        return h;
    }

    void draw(Minecraft mc, GuiGraphicsExtractor g, float part) {
        if (!HotbarCat.settings.visible || mc.player == null || mc.gameMode == null || mc.player.isSpectator()) return;
        int[] c = HotbarCat.settings.colors();
        int cx = g.guiWidth() / 2 + (int) Math.round(Mth.lerp(part, oldX, x)), cy = g.guiHeight() - (int) Math.round(Mth.lerp(part, oldY, y));
        switch (mood) {
            case WALK -> Pictures.get("walk" + ticks / (mc.player.getMainHandItem().is(ItemTags.CAT_FOOD) ? 2 : 4) % 2).draw(g, c, cx, cy, left);
            case SCARED -> Pictures.get("scared").draw(g, c, cx + (moodTicks > 8 && moodTicks % 4 < 2 ? 1 : 0), cy, left);
            case SLEEP -> {
                Pictures.get("sleep" + ticks / 24 % 2).draw(g, c, cx, cy, false);
                for (int i = 0; i < 3; i++) {
                    int t = (ticks + i * 22) % 66, a = Math.min(255, Math.min(t * 24, (66 - t) * 12));
                    if (a > 24) zed(g, cx - 6 + i + t / 8, cy - 15 - t / 5, a << 24 | 0xDDE8F2);
                }
            }
            default -> {
                boolean yawn = mood == Mood.YAWN && moodTicks > 5 && moodTicks < 22;
                Pictures.get("tail" + ticks / (mood == Mood.BEG ? 7 : 22) % 2).draw(g, c, cx + 8, cy, false);
                Pictures.get(yawn ? "yawn" : "sit").draw(g, c, cx, cy, false);
                int ex = cx - 8, ey = cy - 21;
                if (!yawn && mood != Mood.BEG && blink < 4) for (int e : new int[]{4, 10}) { g.fill(ex + e, ey + 6, ex + e + 3, ey + 7, c[1]); g.fill(ex + e, ey + 7, ex + e + 3, ey + 8, c[0]); }
                if (mood == Mood.BEG) for (int e : new int[]{4, 10}) { g.fill(ex + e, ey + 5, ex + e + 3, ey + 8, c[5]); g.fill(ex + e + 1, ey + 5, ex + e + 2, ey + 6, c[6]); } // big round eyes
                if (mc.player.getHealth() <= 6 && ticks / 10 % 2 == 0) { g.fill(ex + 15, ey + 3, ex + 16, ey + 5, 0xFF7FC4EE); g.fill(ex + 16, ey + 4, ex + 17, ey + 5, 0xFF7FC4EE); } // worried
            }
        }
    }

    private static void zed(GuiGraphicsExtractor g, int x, int y, int color) {
        g.fill(x, y, x + 3, y + 1, color); g.fill(x + 2, y + 1, x + 3, y + 2, color); g.fill(x + 1, y + 2, x + 2, y + 3, color); g.fill(x, y + 3, x + 1, y + 4, color); g.fill(x, y + 4, x + 3, y + 5, color);
    }
}
