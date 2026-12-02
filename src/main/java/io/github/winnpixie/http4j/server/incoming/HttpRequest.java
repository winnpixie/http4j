package io.github.winnpixie.http4j.server.incoming;


import io.github.winnpixie.http4j.HttpMethod;
import io.github.winnpixie.http4j.server.HttpServer;

import java.nio.channels.SocketChannel;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public record HttpRequest(HttpServer server,
                          SocketChannel channel,
                          HttpMethod method,
                          String path,
                          String protocol,
                          String query,
                          Map<String, String> headers,
                          Map<String, String> queries,
                          byte[] body) {
    private HttpRequest(Builder builder) {
        this(builder.server,
                builder.channel,
                builder.method,
                builder.path,
                builder.protocol,
                builder.query,
                Collections.unmodifiableMap(builder.headers),
                bakeQueries(builder.query),
                builder.body);
    }

    private static Map<String, String> bakeQueries(String query) {
        Map<String, String> queries = new HashMap<>();
        String[] entries = query.split("&");

        for (String entry : entries) {
            String[] pair = entry.split("=", 2);

            queries.put(pair[0], pair.length > 1 ? pair[1] : "");
        }

        return Collections.unmodifiableMap(queries);
    }

    public String getQuery(String key, boolean caseSensitive) {
        if (caseSensitive) {
            return queries.getOrDefault(key, "");
        }

        for (Map.Entry<String, String> entry : queries.entrySet()) {
            if (entry.getKey().equalsIgnoreCase(key)) {
                return entry.getValue();
            }
        }

        return "";
    }

    public String getHeader(String key, boolean caseSensitive) {
        if (caseSensitive) {
            return headers.getOrDefault(key, "");
        }

        for (Map.Entry<String, String> entry : headers.entrySet()) {
            if (entry.getKey().equalsIgnoreCase(key)) {
                return entry.getValue();
            }
        }

        return "";
    }

    static class Builder {
        private HttpServer server;
        private SocketChannel channel;
        private HttpMethod method;
        private String path;
        private String protocol;
        private String query;
        private Map<String, String> headers;
        private byte[] body;

        Builder setServer(HttpServer server) {
            this.server = server;

            return this;
        }

        Builder setChannel(SocketChannel channel) {
            this.channel = channel;

            return this;
        }

        Builder setMethod(HttpMethod method) {
            this.method = method;

            return this;
        }

        Builder setPath(String path) {
            this.path = path;

            return this;
        }

        Builder setProtocol(String protocol) {
            this.protocol = protocol;

            return this;
        }

        Builder setQuery(String query) {
            this.query = query;

            return this;
        }

        Builder setHeaders(Map<String, String> headers) {
            this.headers = headers;

            return this;
        }

        Builder setBody(byte[] body) {
            this.body = body;

            return this;
        }

        HttpRequest build() {
            if (method == null) {
                this.method = HttpMethod.UNKNOWN;
            }

            if (path == null) {
                this.path = "";
            }

            if (protocol == null) {
                this.protocol = "";
            }

            if (query == null) {
                this.query = "";
            }

            if (headers == null) {
                this.headers = Collections.emptyMap();
            }

            if (body == null) {
                this.body = new byte[0];
            }

            return new HttpRequest(this);
        }
    }
}
