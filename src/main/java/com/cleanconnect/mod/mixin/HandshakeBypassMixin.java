package com.cleanconnect.mod.mixin;

import net.minecraft.network.PacketBuffer;
import net.minecraft.network.handshake.client.CHandshakePacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CHandshakePacket.class)
public class HandshakeBypassMixin {

    @Shadow
    private String hostName;

    @Inject(method = "write", at = @At("HEAD"))
    private void stripForgeHandshakeMarker(PacketBuffer buf, CallbackInfo ci) {
        if (this.hostName != null && this.hostName.contains("\0FML2\0")) {
            this.hostName = this.hostName.replace("\0FML2\0", "");
        }
    }
}
