package local.dragonclient;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.option.Perspective;

/** Preview only: plays through the client and takes screenshots. */
public class PreviewTest implements FabricClientGameTest {
    private static void set(ClientGameTestContext c, boolean on, String... mods) {
        c.runOnClient(client -> {
            for (String m : mods) if (Config.on(m) != on) Config.toggle(m);
        });
    }

    @Override
    public void runTest(ClientGameTestContext context) {
        context.runOnClient(client -> {
            client.getWindow().setTitle("dragonclient");
            org.spongepowered.asm.mixin.MixinEnvironment.getCurrentEnvironment().audit();
            System.out.println("AUDIT PASSED");
        });
        context.setScreen(HomeScreen::new);
        context.waitTicks(70);
        context.takeScreenshot("01_home");
        context.setScreen(() -> new MenuScreen(null));
        context.waitTicks(50);
        context.takeScreenshot("02_menu");
        context.setScreen(() -> new SettingsScreen(null, "Jump circles"));
        context.waitTicks(40);
        context.takeScreenshot("03_jump_settings");
        context.setScreen(() -> new SettingsScreen(null, "Client options"));
        context.waitTicks(40);
        context.takeScreenshot("04_options");
        context.setScreen(() -> new OptionsScreen(new HomeScreen(), net.minecraft.client.MinecraftClient.getInstance().options));
        context.waitTicks(30);
        context.takeScreenshot("05_vanilla_options");
        context.setScreen(() -> new SelectWorldScreen(new HomeScreen()));
        context.waitTicks(30);
        context.takeScreenshot("06_vanilla_worlds");
        context.setScreen(() -> new QuitScreen(new HomeScreen()));
        context.waitTicks(30);
        context.takeScreenshot("07_quit");

        set(context, false, "Theme menus", "Embers");
        try (var sp = context.worldBuilder().create()) {
            set(context, true, "Theme menus", "Embers");
            sp.getClientWorld().waitForChunksRender();
            sp.getServer().runCommand("give @p diamond_sword");
            sp.getServer().runCommand("time set day");
            context.runOnClient(client -> client.options.setPerspective(Perspective.THIRD_PERSON_FRONT));
            set(context, true, "Dragon hat", "Realistic capes", "Sword on your hip", "Watermark");
            context.waitTicks(30);
            context.takeScreenshot("10_dragon_hat");
            set(context, false, "Dragon hat");
            set(context, true, "China hat");
            context.waitTicks(10);
            context.takeScreenshot("11_china_hat");
            set(context, false, "China hat");

            set(context, true, "Jump circles");
            context.runOnClient(client -> client.options.setPerspective(Perspective.THIRD_PERSON_BACK));
            context.waitTicks(10);
            context.runOnClient(client -> World.spawned = 0);
            context.runOnClient(client -> client.player.jump());
            context.waitTicks(5);
            context.waitTicks(4);
            context.takeScreenshot("12_jump_later");
            context.runOnClient(client -> System.out.println("JUMPRESULT spawned=" + World.spawned + " onGround=" + client.player.isOnGround()));
            context.takeScreenshot("12_jump_circle");
            context.waitTicks(40);
            context.runOnClient(client -> {
                client.options.setPerspective(Perspective.FIRST_PERSON);
                client.player.setPitch(80f);
                World.spawn(client);
            });
            context.waitTicks(9);
            context.takeScreenshot("12_circle_down");
            context.runOnClient(client -> client.player.setPitch(0f));
            context.waitTicks(30);

            context.runOnClient(client -> client.options.setPerspective(Perspective.FIRST_PERSON));
            Config.set("time.value", "18000");
            set(context, true, "Time changer");
            context.waitTicks(10);
            context.takeScreenshot("13_night");
            set(context, false, "Time changer");
            set(context, true, "Custom sky");
            context.waitTicks(10);
            context.takeScreenshot("14_custom_sky");
            set(context, false, "Custom sky");
            set(context, true, "Sky");
            context.waitTicks(10);
            context.takeScreenshot("15_sky");
            set(context, false, "Sky");

            context.setScreen(() -> new MenuScreen(null));
            context.waitTicks(30);
            context.takeScreenshot("16_menu_in_world");
            context.setScreen(() -> new net.minecraft.client.gui.screen.GameMenuScreen(true));
            context.waitTicks(30);
            context.takeScreenshot("17_pause_in_world");
            context.setScreen(() -> null);

            // Everything on at once: any render crash shows up here.
            context.runOnClient(client -> client.options.setPerspective(Perspective.THIRD_PERSON_FRONT));
            for (String name : MenuScreen.allNames()) set(context, true, name);
            context.waitTicks(120);
            context.takeScreenshot("20_everything_on");
            System.out.println("EVERYTHING SURVIVED");
        }
    }
}
