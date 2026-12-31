package lk.vexview.neoforge;

import lk.vexview.VexConfig;
import lk.vexview.client.perf.RenderPerf;
import lk.vexview.neoforge.network.NeoForgeV3Transport;
import lk.vexview.network.NetManager;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

@Mod(value = "vexview_remake", dist = Dist.CLIENT)
public class VexViewForge {
    public static final String MODID = "vexview_remake";
    public static final String NAME = "VexView-Remake";
    public static final String VERSION = "1.0.1";
    public static VexViewForge instance;

    public VexViewForge(IEventBus modEventBus) {
        instance = this;
        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(this::clientSetup);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        NetManager.setTransportFactory(NeoForgeV3Transport::new);
        NetManager.init();
    }

    private void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            VexConfig.init();
            RenderPerf.init();
        });
    }
}
