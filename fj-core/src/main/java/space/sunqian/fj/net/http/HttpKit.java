package space.sunqian.fj.net.http;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.fj.Fj;
import space.sunqian.fj.base.chars.CharsKit;

import java.net.Proxy;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.Charset;
import java.util.Map;

/**
 * HTTP utilities. Requests are sent through {@link HttpCaller}.
 *
 * @author sunqian
 */
public final class HttpKit {

    private static final @Nonnull HttpCaller DEFAULT_CALLER = HttpCaller.newHttpCaller();

    /**
     * Requests the given http request, returns the response.
     *
     * @param req the given http request
     * @return the response
     * @throws HttpNetException if an error occurs
     */
    public static @Nonnull HttpResp request(@Nonnull HttpReq req) throws HttpNetException {
        return DEFAULT_CALLER.request(req);
    }

    /**
     * Requests the given http request, returns the response.
     *
     * @param req   the given http request
     * @param proxy the proxy, may be {@code null} if no proxy is needed
     * @return the response
     * @throws HttpNetException if an error occurs
     */
    public static @Nonnull HttpResp request(@Nonnull HttpReq req, @Nullable Proxy proxy) throws HttpNetException {
        return HttpCaller.newBuilder().proxy(Fj.nonnull(proxy, Proxy.NO_PROXY)).build().request(req);
    }

    /**
     * Parses the charset from the given http content type, may be {@code null} if the charset is not specified. The
     * charset name must be valid; an invalid charset name causes the exception thrown by
     * {@link Charset#forName(String)} to propagate.
     *
     * @param contentType the given http content type
     * @return the charset parsed from the given http content type, may be {@code null} if the charset is not specified
     */
    public static @Nullable Charset contentCharset(@Nonnull String contentType) {
        String[] parts = contentType.split(";");
        for (String part : parts) {
            int equalsIndex = part.indexOf('=');
            if (equalsIndex < 0) {
                continue;
            }
            String name = part.substring(0, equalsIndex).trim();
            if (!"charset".equalsIgnoreCase(name)) {
                continue;
            }
            String value = part.substring(equalsIndex + 1).trim();
            if (value.length() >= 2 && value.charAt(0) == '"' && value.charAt(value.length() - 1) == '"') {
                value = value.substring(1, value.length() - 1);
            }
            return Charset.forName(value);
        }
        return null;
    }

    /**
     * Builds and returns a url with the query string. The query string is encoded using
     * {@link CharsKit#defaultCharset()}.
     *
     * @param baseUrl     the base URL
     * @param queryString the map representing the query string
     * @return a URL with the query string
     * @throws HttpNetException if an error occurs
     */
    public static @Nonnull URL buildUrl(
        @Nonnull String baseUrl, @Nonnull Map<@Nonnull String, @Nonnull String> queryString
    ) throws HttpNetException {
        return buildUrl(baseUrl, queryString, CharsKit.defaultCharset());
    }

    /**
     * Builds and returns a url with the query string. The query string is encoded using the specified charset.
     *
     * @param baseUrl     the base URL
     * @param queryString the map representing the query string
     * @param charset     the specified charset for encoding the query string
     * @return a URL with the query string
     * @throws HttpNetException if an error occurs
     */
    public static @Nonnull URL buildUrl(
        @Nonnull String baseUrl,
        @Nonnull Map<@Nonnull String, @Nonnull String> queryString,
        @Nonnull Charset charset
    ) throws HttpNetException {
        StringBuilder url = new StringBuilder(baseUrl);
        if (!queryString.isEmpty()) {
            url.append("?");
            boolean first = true;
            for (Map.Entry<String, String> entry : queryString.entrySet()) {
                if (!first) {
                    url.append("&");
                }
                first = false;
                url.append(encodeUrl(entry.getKey(), charset))
                    .append("=")
                    .append(encodeUrl(entry.getValue(), charset));
            }
        }
        return Fj.uncheck(() -> new URL(url.toString()), HttpNetException::new);
    }

    /**
     * Translates a string into {@code application/x-www-form-urlencoded} format using
     * {@link CharsKit#defaultCharset()}.
     *
     * @param str the string to be translated
     * @return the translated string
     * @throws HttpNetException if an error occurs
     */
    public static @Nonnull String encodeUrl(@Nonnull String str) throws HttpNetException {
        return encodeUrl(str, CharsKit.defaultCharset());
    }

    /**
     * Translates a string into {@code application/x-www-form-urlencoded} format using the specified charset.
     *
     * @param str     the string to be translated
     * @param charset the specified charset
     * @return the translated string
     * @throws HttpNetException if an error occurs
     */
    // URLEncoder.encode(String, Charset) requires JDK 10; the name overload is used for Java 8 compatibility.
    @SuppressWarnings("CharsetObjectCanBeUsed")
    public static @Nonnull String encodeUrl(@Nonnull String str, @Nonnull Charset charset) throws HttpNetException {
        try {
            return URLEncoder.encode(str, charset.name()).replace("+", "%20");
        } catch (Exception e) {
            throw new HttpNetException(e);
        }
    }

    private HttpKit() {
    }
}
