package space.sunqian.fj.net.http;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.RetainedParam;
import space.sunqian.annotation.ThreadSafe;
import space.sunqian.fj.Fj;
import space.sunqian.fj.base.math.MathKit;
import space.sunqian.fj.io.IOKit;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.Proxy;
import java.util.List;
import java.util.Map;

enum HttpProviderImpl implements HttpProvider {
    INST;

    @Override
    public @Nonnull HttpCaller newCaller(
        int bufSize, @Nonnull @RetainedParam Proxy proxy
    ) throws HttpNetException {
        return new CallerImpl(bufSize, proxy);
    }

    @ThreadSafe
    private static final class CallerImpl implements HttpCaller {

        private final int bufSize;
        private final @Nonnull Proxy proxy;

        CallerImpl(int bufSize, @Nonnull @RetainedParam Proxy proxy) throws HttpNetException {
            this.bufSize = bufSize;
            this.proxy = proxy;
        }

        @Override
        public @Nonnull HttpResp request(@Nonnull HttpReq req) throws HttpNetException {
            return Fj.uncheck(() -> request0(req), HttpNetException::new);
        }

        private @Nonnull HttpResp request0(@Nonnull HttpReq req) throws Exception {
            HttpURLConnection connection = (HttpURLConnection) req.url().openConnection(proxy);
            try {
                connection.setConnectTimeout(MathKit.safeInt(req.timeout().toMillis()));
                connection.setReadTimeout(MathKit.safeInt(req.timeout().toMillis()));
                req.headers().forEach((k, list) -> {
                    for (String s : list) {
                        connection.addRequestProperty(k, s);
                    }
                });
                connection.setRequestMethod(req.method());
                HttpReq.Body body = req.body();
                if (body != null) {
                    InputStream in = body.toInputStream();
                    int firstByte = in.read();
                    if (firstByte != -1) {
                        connection.setDoOutput(true);
                        try (OutputStream out = connection.getOutputStream()) {
                            out.write(firstByte);
                            IOKit.readTo(in, out, new byte[bufSize]);
                        }
                    }
                }
                int respCode = connection.getResponseCode();
                String respMsg = connection.getResponseMessage();
                String firstLine = Fj.nonnull(connection.getHeaderField(null), "");
                String protocol = firstLine.substring(0, Math.max(firstLine.indexOf(' '), 0));
                Map<String, List<String>> respHeaders = connection.getHeaderFields();
                String respContentType = connection.getContentType();
                InputStream errBody = connection.getErrorStream();
                InputStream respBody = errBody != null ? errBody : connection.getInputStream();
                return new HttpRespImpl(
                    protocol, respCode, respMsg, respHeaders, respBody, respContentType
                );
            } catch (Exception | Error e) {
                connection.disconnect();
                throw e;
            }
        }
    }
}
