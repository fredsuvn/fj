package space.sunqian.fj.data.properties;

import space.sunqian.annotation.Nonnull;
import space.sunqian.fj.data.ByteFormatter;
import space.sunqian.fj.data.CharFormatter;

/**
 * Represents the properties data formatter that formats a {@link PropertiesData} object to bytes or characters.
 *
 * @author sunqian
 */
public interface PropertiesFormatter extends ByteFormatter<PropertiesData>, CharFormatter<PropertiesData> {

    /**
     * Returns the default {@link PropertiesFormatter}.
     *
     * @return the default {@link PropertiesFormatter}
     */
    static @Nonnull PropertiesFormatter defaultFormatter() {
        return PropertiesFormatterImpl.INST;
    }
}
