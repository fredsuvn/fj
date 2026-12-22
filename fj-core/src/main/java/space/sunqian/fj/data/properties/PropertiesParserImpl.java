package space.sunqian.fj.data.properties;

import space.sunqian.annotation.Nonnull;
import space.sunqian.fj.Fj;
import space.sunqian.fj.base.chars.CharsKit;
import space.sunqian.fj.data.DataParsingException;
import space.sunqian.fj.io.IOKit;

import java.io.ByteArrayInputStream;
import java.io.CharArrayReader;
import java.io.InputStream;
import java.io.Reader;
import java.nio.channels.Channels;
import java.nio.channels.ReadableByteChannel;
import java.util.Properties;

enum PropertiesParserImpl implements PropertiesParser {
    INST;

    @Override
    public @Nonnull PropertiesData parse(byte @Nonnull [] bytes) throws DataParsingException {
        Reader reader = IOKit.wrapReader(new ByteArrayInputStream(bytes), CharsKit.defaultCharset());
        return parse(reader);
    }

    @Override
    public @Nonnull PropertiesData parse(@Nonnull InputStream input) throws DataParsingException {
        Reader reader = IOKit.wrapReader(input, CharsKit.defaultCharset());
        return parse(reader);
    }

    @Override
    public @Nonnull PropertiesData parse(@Nonnull ReadableByteChannel channel) throws DataParsingException {
        // compatible with JDK8
        @SuppressWarnings("CharsetObjectCanBeUsed")
        Reader reader = Channels.newReader(channel, CharsKit.defaultCharset().name());
        return parse(reader);
    }

    @Override
    public @Nonnull PropertiesData parse(char @Nonnull [] chars) throws DataParsingException {
        Reader reader = new CharArrayReader(chars);
        return parse(reader);
    }

    @Override
    public @Nonnull PropertiesData parse(@Nonnull CharSequence charSequence) throws DataParsingException {
        Reader reader = IOKit.wrapReader(charSequence);
        return parse(reader);
    }

    @Override
    public @Nonnull PropertiesData parse(@Nonnull Reader reader) throws DataParsingException {
        Properties properties = new Properties();
        Fj.uncheck(() -> properties.load(reader), DataParsingException::new);
        return PropertiesData.wrap(properties);
    }
}
