package com.cleanconnect.mod.mixin;

import com.cleanconnect.mod.CleanConnectMod;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.DecoderException;
import net.minecraft.network.NetworkManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(NetworkManager.class)
public class SafePacketHandlerMixin {

    @Inject(method = "exceptionCaught", at = @At("HEAD"), cancellable = true)
    private void suppressCrossVersionPacketErrors(ChannelHandlerContext ctx, Throwable throwable, CallbackInfo ci) {
        Throwable root = throwable;
        while (root.getCause() != null) {
            root = root.getCause();
        }
        if (throwable instanceof DecoderException
                || root instanceof IndexOutOfBoundsException
                || root instanceof NullPointerException
                || root instanceof IllegalArgumentException) {
            CleanConnectMod.LOGGER.warn("[CleanConnect] Suppressed non-fatal cross-version packet error: {}", root.toString());
            ci.cancel();
        }
    }
}
