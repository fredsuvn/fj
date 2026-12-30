package space.sunqian.fj.data.properties;

import space.sunqian.annotation.Nonnull;
import space.sunqian.fj.Fj;
import space.sunqian.fj.base.chars.CharsKit;
import space.sunqian.fj.data.DataFormattingException;
import space.sunqian.fj.io.IOKit;

import java.io.OutputStream;

enum PropertiesFormatterImpl implements PropertiesFormatter {

    INST;

    @Override
    public void formatTo(
        @Nonnull PropertiesData data, @Nonnull OutputStream out
    ) throws DataFormattingException {
        formatTo(data, IOKit.wrapWriter(out, CharsKit.defaultCharset()));
    }

    @Override
    public void formatTo(
        @Nonnull PropertiesData data, @Nonnull Appendable appender
    ) throws DataFormattingException {
        Fj.uncheck(
            () -> data.asProperties().store(IOKit.wrapWriter(appender), null),
            DataFormattingException::new
        );
    }
}
