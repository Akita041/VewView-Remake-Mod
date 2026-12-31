package lk.vexview.network;

import java.util.function.Consumer;
import lk.vexview.core.protocol.v3.Channel;
import lk.vexview.core.protocol.v3.ProtocolError;
import lk.vexview.core.protocol.v3.ProtocolLimits;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

/**
 * Fabric implementation of the V3 transport: sends frames via
 * {@link ClientPlayNetworking}.
 */
public final class FabricV3Transport extends V3Transport {
    public FabricV3Transport(ProtocolLimits limits, Sink sink, Consumer<Runnable> mainThreadExecutor,
                             Consumer<ProtocolError> errorSink) {
        super(limits, sink, mainThreadExecutor, errorSink);
    }

    @Override
    protected void sendFrame(Channel channel, byte[] frame) {
        ClientPlayNetworking.send(new VexPayload(VexPayload.typeFor(channel), frame));
    }
}
