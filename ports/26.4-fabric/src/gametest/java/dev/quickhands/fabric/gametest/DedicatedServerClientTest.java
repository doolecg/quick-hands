package dev.quickhands.fabric.gametest;

import static dev.quickhands.fabric.gametest.MouseModeClientTest.LEFT;
import static dev.quickhands.fabric.gametest.MouseModeClientTest.active;
import static dev.quickhands.fabric.gametest.MouseModeClientTest.check;

import dev.quickhands.client.Keys;
import dev.quickhands.fabric.gametest.MouseModeClientTest.Wall;
import dev.quickhands.network.Payloads;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

/** The same over a real connection, and against a server that does not know the mod. */
public final class DedicatedServerClientTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        try (var server = context.worldBuilder().createServer()) {
            try (var connection = server.connect()) {
                Wall wall = new Wall(context, server, connection);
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
                context.getInput().pressKey(Keys.toggle());
                context.waitTicks(2);
            }

            // To a client, a server that takes none of the mod's messages is a server without the mod.
            var release = ServerPlayNetworking.unregisterGlobalReceiver(Payloads.Release.TYPE.id());
            check(release != null, "the mod had no receiver to remove");
            try (var connection = server.connect()) {
                context.waitTicks(20);
                context.getInput().pressKey(Keys.toggle());
                context.waitTicks(2);
                check(!active(context), "mouse mode started on a server without the mod");
                context.takeScreenshot("7-not-on-server");
            }
        }
    }
}
