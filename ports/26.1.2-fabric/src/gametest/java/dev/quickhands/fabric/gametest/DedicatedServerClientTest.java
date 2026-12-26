package dev.quickhands.fabric.gametest;

import static dev.quickhands.fabric.gametest.MouseModeClientTest.LEFT;
import static dev.quickhands.fabric.gametest.MouseModeClientTest.active;
import static dev.quickhands.fabric.gametest.MouseModeClientTest.check;

import dev.quickhands.QuickHands;
import dev.quickhands.client.Keys;
import dev.quickhands.fabric.gametest.MouseModeClientTest.Wall;
import dev.quickhands.network.Payloads;
import java.util.List;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.world.phys.Vec3;

/** The same over a real connection, and against a server that does not know the mod. */
public final class DedicatedServerClientTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        QuickHands.config().setLeaveAfterDrag(true);
        try (var server = context.worldBuilder().createServer()) {
            try (var connection = server.connect()) {
                Wall wall = new Wall(context, server, connection.getClientLevel());
                wall.build();
                wall.setUp("coal 10");
                context.getInput().pressKey(Keys.toggle());
                context.waitTicks(2);
                check(active(context), "mouse mode did not start on a server with the mod");
                wall.point(0);
                context.waitTick();
                context.getInput().holdMouse(LEFT);
                context.waitTick();
                wall.point(3);
                context.waitTicks(2);
                context.getInput().releaseMouse(LEFT);
                context.waitTicks(10);
                wall.expect(1, 3, 3, 2, 2, 0, 0, 0, 0);
                check(!active(context), "letting go did not leave mouse mode");
            }

            // To a client, a server that takes none of the mod's messages is a server without the mod.
            for (var type : List.of(Payloads.TouchBlocks.TYPE, Payloads.Release.TYPE, Payloads.Cancel.TYPE, Payloads.Collect.TYPE,
                    Payloads.Act.TYPE)) {
                check(ServerPlayNetworking.unregisterGlobalReceiver(type.id()) != null, "the mod had no receiver for " + type.id());
            }
            try (var connection = server.connect()) {
                context.waitTicks(20);
                context.getInput().pressKey(Keys.toggle());
                context.waitTicks(2);
                check(!active(context), "mouse mode started on a server without the mod");
                context.takeScreenshot("7-not-on-server");
                // Looking at a furnace: a message, and nothing sent that the server would not know.
                context.runOnClient(minecraft -> minecraft.player.lookAt(EntityAnchorArgument.Anchor.EYES, new Vec3(1.5, -57.5, 3)));
                context.waitTicks(10);
                context.getInput().pressKey(Keys.takeAll());
                context.waitTicks(5);
                context.takeScreenshot("7b-key-not-on-server");
                check(context.computeOnClient(minecraft -> minecraft.getConnection() != null), "the key ended the connection");
            }
        }
    }
}
