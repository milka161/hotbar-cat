package hotbarcat;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class HotbarCat implements ClientModInitializer {
    static final Logger LOG = LoggerFactory.getLogger("hotbarcat");
    static Settings settings;
    public static final Cat CAT = new Cat();

    @Override
    public void onInitializeClient() {
        settings = Settings.load();
        var category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("hotbarcat", "main"));
        KeyMapping hide = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.hotbarcat.hide", InputConstants.Type.KEYSYM, InputConstants.UNKNOWN.getValue(), category));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (hide.consumeClick()) { settings.visible = !settings.visible; settings.save(); }
            CAT.tick(mc);
        });
        HudElementRegistry.attachElementBefore(VanillaHudElements.HELD_ITEM_TOOLTIP, Identifier.fromNamespaceAndPath("hotbarcat", "cat"), (g, delta) -> CAT.draw(Minecraft.getInstance(), g, delta.getGameTimeDeltaPartialTick(false)));

        ClientCommandRegistrationCallback.EVENT.register((d, registry) -> d.register(ClientCommands.literal("hotbarcat")
            .then(ClientCommands.literal("coat").then(ClientCommands.argument("coat", StringArgumentType.word())
                .suggests((c, b) -> SharedSuggestionProvider.suggest(Settings.COATS.keySet(), b))
                .executes(c -> {
                    String coat = StringArgumentType.getString(c, "coat");
                    if (!Settings.COATS.containsKey(coat)) { c.getSource().sendError(Component.literal("Coats: " + String.join(", ", Settings.COATS.keySet()))); return 0; }
                    settings.coat = coat; return done(c.getSource(), "The cat is " + coat + " now.");
                })))
            .then(ClientCommands.literal("hide").executes(c -> { settings.visible = false; return done(c.getSource(), "The cat went out. /hotbarcat show brings it back."); }))
            .then(ClientCommands.literal("show").executes(c -> { settings.visible = true; return done(c.getSource(), "The cat is back."); }))
            .then(ClientCommands.literal("sounds").executes(c -> { settings.sounds = !settings.sounds; return done(c.getSource(), "Cat sounds " + (settings.sounds ? "on." : "off.")); }))));
    }

    private static int done(FabricClientCommandSource s, String text) { settings.save(); s.sendFeedback(Component.literal(text)); return 1; }
}
