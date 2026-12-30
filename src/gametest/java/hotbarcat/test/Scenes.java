package hotbarcat.test;

import hotbarcat.Cat.Mood;
import hotbarcat.HotbarCat;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;

public class Scenes extends Play {
    @Override
    void scene(String name) {
        cmd("give @a diamond_sword", "give @a bread 12", "give @a oak_planks 64"); ctx.waitTicks(30); clearToasts();
        switch (name) { case "main" -> moods(); case "bars" -> bars(); case "coats" -> coats(); case "film" -> film(); default -> throw new IllegalArgumentException(name); }
    }
    static Mood mood() { return HotbarCat.CAT.mood(); }

    void moods() {
        check("sits " + mood(), mood() != Mood.SLEEP && mood() != Mood.SCARED); pic("sit");
        cmd("damage @p 4"); until("jumps when hurt", 4, mc -> mood() == Mood.SCARED); ctx.waitTicks(4); pic("scared");
        until("calms down", 60, mc -> mood() != Mood.SCARED);
        cmd("item replace entity @a hotbar.1 with cod 3"); ctx.runOnClient(mc -> mc.player.getInventory().setSelectedSlot(1));
        until("walks to the fish", 20, mc -> mood() == Mood.WALK); pic("walk");
        until("begs at the slot", 200, mc -> mood() == Mood.BEG && Math.abs(HotbarCat.CAT.x() + 60) < 4); ctx.waitTicks(5); pic("beg");
        ctx.runOnClient(mc -> mc.player.getInventory().setSelectedSlot(0));
        until("stops begging", 5, mc -> mood() != Mood.BEG);
        cmd("time set midnight"); until("sleeps at night", 900, mc -> mood() == Mood.SLEEP); ctx.waitTicks(40); pic("sleep");
        cmd("damage @p 3"); until("wakes up when hurt", 4, mc -> mood() == Mood.SCARED);
        until("sleeps again", 1200, mc -> mood() == Mood.SLEEP);
        cmd("time set day"); until("wakes in the morning", 10, mc -> mood() == Mood.SIT);
        cmd("kill @a"); ctx.waitTicks(30); check("nothing breaks when dead", true);
        ctx.runOnClient(mc -> { mc.player.respawn(); mc.gui.setScreen(null); }); ctx.waitTicks(20); pic("respawned");
        check("still there after respawn " + mood(), mood() != Mood.SLEEP);
        cmd("effect give @a poison 10 1"); ctx.waitTicks(100); check("poison does not break it", true);
        ctx.runOnClient(mc -> mc.player.connection.sendCommand("hotbarcat hide")); ctx.waitTicks(3); pic("hidden");
        ctx.runOnClient(mc -> mc.player.connection.sendCommand("hotbarcat show"));
    }

    /** The cat must stand on top of the bars, never in them. */
    void bars() {
        cmd("item replace entity @a armor.chest with diamond_chestplate", "attribute @p max_health base set 50", "effect give @a absorption 100 4", "effect give @a instant_health 1 5", "item replace entity @a hotbar.0 with cod", "item replace entity @a hotbar.8 with cod");
        ctx.runOnClient(mc -> mc.player.getInventory().setSelectedSlot(0)); until("goes left", 300, mc -> mood() == Mood.BEG); ctx.waitTicks(10); pic("many-hearts");
        cmd("fill ~-2 ~ ~-2 ~2 ~4 ~2 water".replace("~-2 ~ ~-2", "-2 " + gy + " -2").replace("~2 ~4 ~2", "2 " + (gy + 4) + " 2")); ctx.waitTicks(20);
        ctx.runOnClient(mc -> mc.player.getInventory().setSelectedSlot(8)); ctx.waitTicks(3); until("goes right", 400, mc -> mood() == Mood.BEG); ctx.waitTicks(10); pic("air-bar");
        cmd("fill -3 " + gy + " -3 3 " + (gy + 5) + " 3 air", "gamemode creative @a"); ctx.waitTicks(30); pic("creative");
        cmd("gamemode spectator @a"); ctx.waitTicks(10); pic("spectator");
    }

    void coats() {
        for (String c : new String[]{"gray", "black", "tuxedo", "orange", "white", "brown", "cream"}) { ctx.runOnClient(mc -> mc.player.connection.sendCommand("hotbarcat coat " + c)); ctx.waitTicks(4); clearToasts(); ctx.runOnClient(mc -> mc.gui.hud.getChat().clearMessages(false)); pic("coat-" + c); }
        ctx.runOnClient(mc -> mc.player.connection.sendCommand("hotbarcat coat gray")); check("coats", true);
    }

    int n;
    void roll(int ticks) { for (int i = 0; i < ticks; i += 2) { ctx.takeScreenshot(TestScreenshotOptions.of(String.format("f%04d", n++)).disableCounterPrefix()); ctx.waitTicks(2); } }
    void film() {
        cmd("tp @a 0.5 " + gy + " 0.5 0 -5"); clearToasts(); roll(50);
        cmd("item replace entity @a hotbar.2 with salmon 3"); ctx.runOnClient(mc -> mc.player.getInventory().setSelectedSlot(2)); roll(150);
        ctx.runOnClient(mc -> mc.player.getInventory().setSelectedSlot(0)); roll(10); cmd("damage @p 3"); roll(56);
        cmd("time set 13500"); for (int i = 0; i < 700 && mood() != Mood.YAWN; i++) ctx.waitTicks(1); roll(130);
        check("filmed " + n, true);
    }
}
