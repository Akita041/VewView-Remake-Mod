package lk.vexview.network;

import java.util.function.Consumer;
import lk.vexview.core.protocol.v3.ProtocolError;
import lk.vexview.core.protocol.v3.ProtocolLimits;

/**
 * Creates a loader-specific {@link V3Transport}. Each loader supplies an
 * implementation that knows how to send frames over its own networking stack.
 */
@FunctionalInterface
public interface TransportFactory {
    V3Transport create(ProtocolLimits limits, V3Transport.Sink sink,
                       Consumer<Runnable> mainThreadExecutor, Consumer<ProtocolError> errorSink);
}
