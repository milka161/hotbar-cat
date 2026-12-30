package hotbarcat.test;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.*;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.client.Minecraft;

/** Plays the mod in the real game, one scene per run. */
abstract class Play implements FabricClientGameTest {
    ClientGameTestContext ctx; TestServerContext server; int gy, shot;

    abstract void scene(String name);

    @Override
    public void runTest(ClientGameTestContext c) {
        ctx = c;
        ctx.runOnClient(mc -> mc.options.getSoundSourceOptionInstance(net.minecraft.sounds.SoundSource.MASTER).set(0.0));
        TestSingleplayerContext world = ctx.worldBuilder().create();
        server = world.getServer();
        cmd("gamerule minecraft:send_command_feedback false", "time set noon", "gamerule minecraft:advance_time false", "gamerule minecraft:advance_weather false", "gamerule minecraft:spawn_mobs false", "gamerule minecraft:show_advancement_messages false", "difficulty normal", "gamemode survival @a", "tp @a 0.5 ~ 0.5 0 0");
        ctx.waitTicks(20);
        gy = ctx.computeOnClient(mc -> mc.player.blockPosition().getY());
        scene(System.getProperty("hotbarcat.test", "main"));
        world.close();
    }

    void cmd(String... l) { for (String s : l) server.runCommand(s); }
    static void check(String what, boolean ok) { System.out.println((ok ? "PASS " : "FAIL ") + what); }
    void pic(String n) { ctx.takeScreenshot(TestScreenshotOptions.of(String.format("%02d-%s", shot++, n)).disableCounterPrefix()); }
    void pic(String n, int w, int h) { ctx.takeScreenshot(TestScreenshotOptions.of(n).disableCounterPrefix().withSize(w, h)); }
    void look(double x, double y, double z) { cmd("execute as @a at @s anchored eyes run tp @s ~ ~ ~ facing " + x + " " + y + " " + z); ctx.waitTicks(3); }
    void clearToasts() { ctx.runOnClient(mc -> mc.gui.toastManager().clear()); }

    boolean until(String what, int ticks, Predicate<Minecraft> p) {
        for (int t = 0; t <= ticks; t++) { if (ctx.computeOnClient(p::test)) { check(what + " after " + t + " ticks", true); return true; } ctx.waitTicks(1); }
        check(what, false); pic("timeout"); return false;
    }
}
