package lk.vexview.neoforge.network;

import lk.vexview.network.V3Transport;
import lk.vexview.core.protocol.v3.Channel;
import lk.vexview.core.protocol.v3.ProtocolLimits;
import lk.vexview.core.protocol.v3.ProtocolError;

import java.util.function.Consumer;
import lk.vexview.core.protocol.v3.Channel;
import lk.vexview.core.protocol.v3.ProtocolError;
import lk.vexview.core.protocol.v3.ProtocolLimits;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * NeoForge implementation of the V3 transport: sends frames via
 * {@link PacketDistributor}.
 */
public final class NeoForgeV3Transport extends V3Transport {
    public NeoForgeV3Transport(ProtocolLimits limits, Sink sink, Consumer<Runnable> mainThreadExecutor,
                               Consumer<ProtocolError> errorSink) {
        super(limits, sink, mainThreadExecutor, errorSink);
    }

    @Override
    protected void sendFrame(Channel channel, byte[] frame) {
        PacketDistributor.sendToServer(new VexPayload(VexPayload.typeFor(channel), frame));
    }
}
