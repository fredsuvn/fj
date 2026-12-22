package space.sunqian.fj.net.http;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;

import java.io.InputStream;
import java.util.List;
import java.util.Map;

final class HttpRespImpl implements HttpResp {

    private final @Nonnull String protocolVersion;
    private final int statusCode;
    private final @Nonnull String statusText;
    private final @Nonnull Map<String, List<String>> headers;
    private final @Nonnull InputStream body;
    private final @Nullable String contentType;

    HttpRespImpl(
        @Nonnull String protocolVersion,
        int statusCode,
        @Nonnull String statusText,
        @Nonnull Map<String, List<String>> headers,
        @Nonnull InputStream body,
        @Nullable String contentType
    ) {
        this.protocolVersion = protocolVersion;
        this.statusCode = statusCode;
        this.statusText = statusText;
        this.headers = headers;
        this.body = body;
        this.contentType = contentType;
    }

    @Override
    public @Nonnull String protocolVersion() {
        return protocolVersion;
    }

    @Override
    public int statusCode() {
        return statusCode;
    }

    @Override
    public @Nonnull String statusText() {
        return statusText;
    }

    @Override
    public @Nonnull Map<String, List<String>> headers() {
        return headers;
    }

    @Override
    public @Nonnull InputStream body() {
        return body;
    }

    @Override
    public @Nullable String contentType() {
        return contentType;
    }
}
