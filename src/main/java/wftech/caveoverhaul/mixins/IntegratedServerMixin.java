package wftech.caveoverhaul.mixins;

import net.minecraft.client.server.IntegratedServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import wftech.caveoverhaul.CaveOverhaul;
import wftech.caveoverhaul.utils.ColumnCache;
import wftech.caveoverhaul.utils.FabricUtils;
import wftech.caveoverhaul.utils.NoiseBootstrap;

@Mixin(IntegratedServer.class)
public class IntegratedServerMixin {

    //Thread.currentThread().getThreadGroup();
    @Inject(method="initServer()Z", at=@At("HEAD"), remap=true)
    private void initServerMixin(CallbackInfoReturnable<Boolean> cir) {
        FabricUtils.server = (IntegratedServer) (Object) this;
        // Worker threads keep their column caches across worlds in a single JVM
        // session; without this a second world reuses the first world's columns.
        ColumnCache.invalidateAll();
        // Re-seed all noise against this world, and build it before any chunk
        // worker can race the lazy initialisers.
        NoiseBootstrap.reinitAll();
    }
}
