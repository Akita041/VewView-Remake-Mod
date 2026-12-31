package lk.vexview.fabric;

import lk.vexview.VexConfig;
import lk.vexview.VexKeyBinding;
import lk.vexview.client.perf.RenderPerf;
import lk.vexview.network.FabricV3Transport;
import lk.vexview.network.FabricVexNetwork;
import lk.vexview.network.NetManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;

/**
 * Fabric client entry point.
 */
public class VexViewFabric implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        NetManager.setTransportFactory(FabricV3Transport::new);
        FabricVexNetwork.register();
        VexConfig.init();
        RenderPerf.init();
        KeyBindingHelper.registerKeyBinding(VexKeyBinding.SCOREBOARD);
        KeyBindingHelper.registerKeyBinding(VexKeyBinding.HUD_CURSOR);
        FabricClientEvents.register();
    }
}
