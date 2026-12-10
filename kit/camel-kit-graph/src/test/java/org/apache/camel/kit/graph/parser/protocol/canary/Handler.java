package org.apache.camel.kit.graph.parser.protocol.canary;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLStreamHandler;
import java.util.concurrent.atomic.AtomicInteger;

/** In-process URL probe for parser tests; it observes fetch attempts without opening a socket. */
public final class Handler extends URLStreamHandler {

    private static final AtomicInteger REQUESTS = new AtomicInteger();

    public static AtomicInteger requests() {
        return REQUESTS;
    }

    public static void recordRequest() {
        REQUESTS.incrementAndGet();
    }

    @Override
    protected URLConnection openConnection(URL url) {
        return new URLConnection(url) {
            @Override
            public void connect() {
                connected = true;
            }

            @Override
            public java.io.InputStream getInputStream() throws IOException {
                connect();
                recordRequest();
                return new ByteArrayInputStream("entity-body".getBytes(java.nio.charset.StandardCharsets.UTF_8));
            }
        };
    }
}
