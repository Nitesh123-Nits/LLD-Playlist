package Builder;

import java.util.Map;

public class Url {
    private String protocol;
    private String host;
    private int port;
    private String path;
    private Map<String, String> params;
    private String fragment;

    private Url(UrlBuilder builder) {
        this.protocol = builder.protocol;
        this.host = builder.host;
        this.port = builder.port;
        this.path = builder.path;
        this.params = builder.params;
        this.fragment = builder.fragment;
    }

    public static class UrlBuilder {
        private String protocol;
        private String host;
        private int port;
        private String path;
        private Map<String, String> params;
        private String fragment;

        public UrlBuilder setProtocol(String protocol) {
            this.protocol = protocol;
            return this;
        }

        public UrlBuilder setHost(String host) {
            this.host = host;
            return this;
        }

        public UrlBuilder setPort(int port) {
            this.port = port;
            return this;
        }

        public UrlBuilder setPath(String path) {
            this.path = path;
            return this;
        }

        public UrlBuilder setParams(Map<String, String> params) {
            this.params = params;
            return this;
        }

        public UrlBuilder setFragment(String fragment) {
            this.fragment = fragment;
            return this;
        }

        public Url build() {
            return new Url(this);
        }
    }
}
