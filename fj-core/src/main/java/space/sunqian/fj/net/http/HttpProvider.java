package space.sunqian.fj.net.http;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.RetainedParam;
import space.sunqian.fj.base.FjLoader;

import java.net.Proxy;

interface HttpProvider {

    @Nonnull
    HttpProvider INST = FjLoader.loadImpl(HttpProvider.class, 11);

    @Nonnull
    HttpCaller newCaller(
        int bufSize,
        @Nonnull @RetainedParam Proxy proxy
    ) throws HttpNetException;
}
