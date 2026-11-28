package com.cleanconnect.mod;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.ConnectingScreen;
import net.minecraft.client.gui.screen.DownloadTerrainScreen;
import net.minecraft.client.network.play.ClientPlayNetHandler;
import net.minecraft.network.NetworkManager;
import net.minecraft.util.text.StringTextComponent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ExtensionPoint;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.network.FMLNetworkConstants;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(CleanConnectMod.MOD_ID)
public class CleanConnectMod {
    public static final String MOD_ID = "cleanconnect";
    public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

    public CleanConnectMod() {
        ModLoadingContext.get().registerExtensionPoint(
            ExtensionPoint.DISPLAYTEST,
            () -> Pair.of(() -> FMLNetworkConstants.IGNORESERVERONLY, (a, b) -> true)
        );
        MinecraftForge.EVENT_BUS.register(new ClientSessionCleaner());
    }

    public static class ClientSessionCleaner {
        private int cleanconnect$terrainScreenTicks = 0;

        @SubscribeEvent
        public void onGuiOpen(GuiOpenEvent event) {
            if (event.getGui() instanceof ConnectingScreen) {
                Minecraft mc = Minecraft.getInstance();
                cleanconnect$terrainScreenTicks = 0;
                purgeClientSession(mc, true);
            }
        }

        @SubscribeEvent
        public void onClientTick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END) {
                return;
            }

            Minecraft mc = Minecraft.getInstance();
            if (mc.screen instanceof DownloadTerrainScreen) {
                cleanconnect$terrainScreenTicks++;
                if (cleanconnect$terrainScreenTicks >= 20) {
                    cleanconnect$terrainScreenTicks = 0;
                    mc.setScreen(null);
                }
            } else {
                cleanconnect$terrainScreenTicks = 0;
            }
        }

        @SubscribeEvent
        public void onServerLeave(ClientPlayerNetworkEvent.LoggedOutEvent event) {
            Minecraft mc = Minecraft.getInstance();
            NetworkManager manager = event.getNetworkManager();
            if (manager != null && manager.isConnected()) {
                try {
                    manager.disconnect(new StringTextComponent("CleanConnect session reset"));
                } catch (Exception ignored) {
                }
            }
            cleanconnect$terrainScreenTicks = 0;
            purgeClientSession(mc, true);
        }

        @SubscribeEvent
        public void onServerJoin(ClientPlayerNetworkEvent.LoggedInEvent event) {
            Minecraft mc = Minecraft.getInstance();
            cleanconnect$terrainScreenTicks = 0;
            if (mc.gui != null && mc.gui.getChat() != null) {
                mc.gui.getChat().clearMessages(false);
            }
        }

        private void purgeClientSession(Minecraft mc, boolean unloadWorld) {
            if (mc == null) {
                return;
            }
            try {
                ClientPlayNetHandler connection = mc.getConnection();
                if (connection != null) {
                    NetworkManager activeNet = connection.getConnection();
                    if (activeNet != null && activeNet.isConnected()) {
                        activeNet.disconnect(new StringTextComponent("Previous connection closed"));
                    }
                }
            } catch (Exception ignored) {
            }

            if (mc.gui != null) {
                try {
                    if (mc.gui.getChat() != null) {
                        mc.gui.getChat().clearMessages(true);
                    }
                    if (mc.gui.getBossOverlay() != null) {
                        mc.gui.getBossOverlay().reset();
                    }
                    if (mc.gui.getTabList() != null) {
                        mc.gui.getTabList().reset();
                    }
                } catch (Exception ignored) {
                }
            }

            if (unloadWorld && mc.level != null) {
                try {
                    mc.clearLevel();
                } catch (Exception ignored) {
                }
            }

            System.gc();
        }
    }
}
