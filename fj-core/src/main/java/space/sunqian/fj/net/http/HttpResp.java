package space.sunqian.fj.net.http;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.annotation.Unmodifiable;
import space.sunqian.fj.Fj;
import space.sunqian.fj.base.chars.CharsKit;
import space.sunqian.fj.io.IOKit;

import java.io.InputStream;
import java.nio.charset.Charset;
import java.util.List;
import java.util.Map;

/**
 * HTTP response information.
 *
 * @author sunqian
 */
public interface HttpResp {

    /**
     * Returns the protocol version of the response, such as {@code HTTP/1.1} or {@code HTTP/2}.
     *
     * @return the protocol version of the response
     */
    @Nonnull
    String protocolVersion();

    /**
     * Returns the status code of the response, such as {@code 200}, {@code 404}, {@code 500}, etc.
     *
     * @return the status code of the response
     */
    int statusCode();

    /**
     * Returns the status text of the response, such as {@code OK}, {@code Not Found}, {@code Internal Server Error},
     * etc., or {@code null} if no reason phrase is available. The reason phrase is optional in HTTP, and the underlying
     * implementation may not expose it.
     *
     * @return the status text of the response, or {@code null} if no reason phrase is available
     */
    @Nullable
    String statusText();

    /**
     * Returns the headers of the response. The returned map and its value lists are unmodifiable.
     *
     * @return the headers of the response
     */
    @Nonnull
    @Unmodifiable
    Map<String, List<String>> headers();

    /**
     * Returns the body of the response. The caller owns the returned stream and should close it when no longer needed;
     * closing the stream releases the underlying response resources.
     *
     * @return the body of the response
     */
    @Nonnull
    InputStream body();

    /**
     * Returns the content type of the response, may be {@code null} if the content type is not specified.
     *
     * @return the content type of the response, may be {@code null} if the content type is not specified
     */
    @Nullable
    String contentType();

    /**
     * Returns the charset of the response, parsed from the content type, may be {@code null} if the charset is not
     * specified.
     *
     * @return the charset of the response, parsed from the content type, may be {@code null} if the charset is not
     * specified
     */
    default @Nullable Charset bodyCharset() {
        String contentType = contentType();
        if (contentType == null) {
            return null;
        }
        return HttpKit.contentCharset(contentType);
    }

    /**
     * Returns the body of the response as a string. The charset of the string is determined by the content type, and if
     * the content type is not specified, {@link CharsKit#defaultCharset()} will be used. Using {@link #bodyCharset()}
     * can get the charset this method uses, if the returned charset is not {@code null}.
     * <p>
     * This method reads the stream returned by {@link #body()} to its end but does not close it; the caller remains
     * responsible for closing the stream.
     *
     * @return the body of the response as a string, may be {@code null} if the response body is empty
     */
    default @Nullable String bodyString() {
        Charset charset = Fj.nonnull(bodyCharset(), CharsKit.defaultCharset());
        return IOKit.string(body(), charset);
    }
}
