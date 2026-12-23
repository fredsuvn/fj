package space.sunqian.fj.net.http;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.RetainedParam;
import space.sunqian.annotation.ThreadSafe;
import space.sunqian.fj.base.CheckKit;
import space.sunqian.fj.io.IOKit;

import java.net.Proxy;

/**
 * {@code HttpCaller} is a very simple HTTP client interface. It can set some default settings for HTTP requests, such
 * as proxy. Implementations are thread-safe.
 *
 * @author sunqian
 */
@ThreadSafe
public interface HttpCaller {

    /**
     * Returns a new {@link HttpCaller} with the default settings.
     *
     * @return a new {@link HttpCaller}
     */
    static @Nonnull HttpCaller newHttpCaller() {
        return new HttpCaller.Builder().build();
    }

    /**
     * Returns a new builder for {@link HttpCaller}.
     *
     * @return a new builder
     */
    static @Nonnull HttpCaller.Builder newBuilder() {
        return new HttpCaller.Builder();
    }

    /**
     * Requests the given http request, returns the response. The stream of the request body, if any, is owned by the
     * caller and is not closed by this method.
     *
     * @param req the given http request
     * @return the response
     * @throws HttpNetException if an error occurs
     */
    @Nonnull
    HttpResp request(@Nonnull HttpReq req) throws HttpNetException;

    /**
     * Builder for {@link HttpCaller}.
     *
     * @author sunqian
     */
    class Builder {

        private @Nonnull Proxy proxy = Proxy.NO_PROXY;
        private int bufSize = IOKit.bufferSize();

        /**
         * Sets the proxy of the caller. The builder retains the given proxy.
         *
         * @param proxy the proxy of the caller
         * @return this builder
         */
        public @Nonnull Builder proxy(@Nonnull @RetainedParam Proxy proxy) {
            this.proxy = proxy;
            return this;
        }

        /**
         * Sets the buffer size of the caller for I/O operations if needed.
         *
         * @param bufSize the buffer size of the caller, must be positive
         * @return this builder
         * @throws IllegalArgumentException if the buffer size is not positive
         */
        public @Nonnull Builder bufSize(int bufSize) throws IllegalArgumentException {
            CheckKit.checkArgument(bufSize > 0, "bufSize must be positive");
            this.bufSize = bufSize;
            return this;
        }

        /**
         * Builds and returns a {@link HttpCaller} with the configurations.
         *
         * @return a {@link HttpCaller} with the configurations
         * @throws HttpNetException if an error occurs
         */
        public @Nonnull HttpCaller build() throws HttpNetException {
            return HttpService.INST.newCaller(bufSize, proxy);
        }
    }
}
