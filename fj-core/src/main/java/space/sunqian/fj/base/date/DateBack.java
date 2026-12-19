package space.sunqian.fj.base.date;

import space.sunqian.annotation.CachedResult;
import space.sunqian.annotation.Immutable;
import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.annotation.ThreadSafe;
import space.sunqian.fj.Fj;
import space.sunqian.fj.base.lang.TupleN;
import space.sunqian.fj.cache.SimpleCache;

import java.time.DateTimeException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoField;
import java.time.temporal.TemporalAccessor;
import java.time.temporal.TemporalQueries;
import java.util.Date;
import java.util.Locale;
import java.util.function.Function;

final class DateBack {

    private static final @Nonnull DateFormatter defaultFormatter = ofPattern(DatePattern.DEFAULT_PATTERN);

    @CachedResult
    static @Nonnull DateFormatter defaultFormatter() {
        return defaultFormatter;
    }

    @CachedResult
    static @Nonnull DateFormatter ofPattern(@Nonnull String pattern) throws DateException {
        return ofPattern(pattern, ZoneId.systemDefault(), defaultLocale());
    }

    @CachedResult
    static @Nonnull DateFormatter ofPattern(
        @Nonnull String pattern, @Nonnull ZoneId zoneId
    ) throws DateException {
        return ofPattern(pattern, zoneId, defaultLocale());
    }

    @CachedResult
    static @Nonnull DateFormatter ofPattern(
        @Nonnull String pattern, @Nonnull Locale locale
    ) throws DateException {
        return ofPattern(pattern, ZoneId.systemDefault(), locale);
    }

    @CachedResult
    static @Nonnull DateFormatter ofPattern(
        @Nonnull String pattern, @Nonnull ZoneId zoneId, @Nonnull Locale locale
    ) throws DateException {
        TupleN<?> key = TupleN.of(pattern, zoneId, locale);
        return Cache.get(key, k -> {
            String p = (String) k.get(0);
            ZoneId z = (ZoneId) k.get(1);
            Locale l = (Locale) k.get(2);
            return newFormatter(p, z, l);
        });
    }

    @CachedResult
    static @Nonnull DateFormatter ofFormatter(@Nonnull DateTimeFormatter formatter) {
        TupleN<?> key = TupleN.of(formatter);
        return Cache.get(key, k -> newFormatter((DateTimeFormatter) k.get(0)));
    }

    static @Nonnull DateFormatter newFormatter(@Nonnull DateTimeFormatter formatter) {
        return new OfFormatter(formatter);
    }

    static @Nonnull DateFormatter newFormatter(
        @Nonnull String pattern, @Nonnull ZoneId zoneId
    ) throws DateException {
        return newFormatter(pattern, zoneId, defaultLocale());
    }

    static @Nonnull DateFormatter newFormatter(
        @Nonnull String pattern, @Nonnull Locale locale
    ) throws DateException {
        return newFormatter(pattern, ZoneId.systemDefault(), locale);
    }

    static @Nonnull DateFormatter newFormatter(
        @Nonnull String pattern, @Nonnull ZoneId zoneId, @Nonnull Locale locale
    ) throws DateException {
        try {
            return new OfPattern(pattern, zoneId, locale);
        } catch (Exception e) {
            throw new DateException(e);
        }
    }

    private static @Nonnull Locale defaultLocale() {
        return Locale.getDefault(Locale.Category.FORMAT);
    }

    @Immutable
    @ThreadSafe
    private static abstract class AbstractDateFormatter implements DateFormatter {

        private static final @Nonnull String NO_PATTERN = "No pattern in this date formatter.";

        private final @Nonnull DateTimeFormatter formatter;
        private final @Nonnull ZoneId zoneId;
        private final @Nonnull Locale locale;

        private AbstractDateFormatter(
            @Nonnull DateTimeFormatter formatter, @Nullable ZoneId zoneId, @Nullable Locale locale
        ) {
            this.formatter = formatter;
            this.zoneId = Fj.nonnull(zoneId, ZoneId.systemDefault());
            this.locale = Fj.nonnull(locale, defaultLocale());
        }

        @Override
        public @Nonnull ZoneId zoneId() {
            return zoneId;
        }

        @Override
        public @Nonnull Locale locale() {
            return locale;
        }

        @Override
        public @Nonnull String pattern() throws DateException {
            throw new DateException(NO_PATTERN);
        }

        @Override
        public boolean hasPattern() {
            return false;
        }

        @Override
        public @Nonnull String format(@Nonnull Date date) throws DateException {
            try {
                return format(date.toInstant());
            } catch (Exception e) {
                throw toDateException(e);
            }
        }

        @Override
        public @Nonnull String format(@Nonnull TemporalAccessor time) throws DateException {
            try {
                return formatter.format(withZoneId(time, zoneId));
            } catch (Exception e) {
                throw toDateException(e);
            }
        }

        @Override
        public <T> @Nonnull T parse(
            @Nonnull CharSequence dateString, @Nonnull Class<T> timeType
        ) throws DateException {
            try {
                return Fj.as(parse0(formatter.parse(dateString), timeType));
            } catch (Exception e) {
                throw toDateException(e);
            }
        }

        private @Nonnull Object parse0(
            @Nonnull TemporalAccessor parsed, @Nonnull Class<?> timeType
        ) throws DateException {
            try {
                if (Instant.class.equals(timeType)) {
                    return parseToInstant(parsed);
                }
                if (Date.class.equals(timeType)) {
                    return Date.from(parseToInstant(parsed));
                }
                if (LocalDateTime.class.equals(timeType)) {
                    return LocalDateTime.from(parsed);
                }
                if (ZonedDateTime.class.equals(timeType)) {
                    return parseToZonedDateTime(parsed);
                }
                if (OffsetDateTime.class.equals(timeType)) {
                    return parseToOffsetDateTime(parsed);
                }
                if (LocalDate.class.equals(timeType)) {
                    return LocalDate.from(parsed);
                }
                if (LocalTime.class.equals(timeType)) {
                    return LocalTime.from(parsed);
                }
                throw new DateException("Unsupported time type: " + timeType);
            } catch (DateException e) {
                throw e;
            } catch (Exception e) {
                throw toDateException(e);
            }
        }

        private @Nonnull Instant parseToInstant(@Nonnull TemporalAccessor parsed) throws DateTimeException {
            if (parsed.isSupported(ChronoField.INSTANT_SECONDS)) {
                return Instant.from(parsed);
            }
            LocalDateTime localDateTime = LocalDateTime.from(parsed);
            ZoneId effectiveZone = Fj.nonnull(parsed.query(TemporalQueries.zone()), zoneId);
            return ZonedDateTime.of(localDateTime, effectiveZone).toInstant();
        }

        private @Nonnull ZonedDateTime parseToZonedDateTime(
            @Nonnull TemporalAccessor parsed
        ) throws DateTimeException {
            if (parsed.isSupported(ChronoField.INSTANT_SECONDS)
                && !parsed.isSupported(ChronoField.EPOCH_DAY)) {
                ZoneId effectiveZone = Fj.nonnull(parsed.query(TemporalQueries.zone()), zoneId);
                return ZonedDateTime.ofInstant(Instant.from(parsed), effectiveZone);
            }
            if (parsed.query(TemporalQueries.zone()) != null) {
                return ZonedDateTime.from(parsed);
            }
            return ZonedDateTime.of(LocalDateTime.from(parsed), zoneId);
        }

        private @Nonnull OffsetDateTime parseToOffsetDateTime(
            @Nonnull TemporalAccessor parsed
        ) throws DateTimeException {
            if (parsed.isSupported(ChronoField.INSTANT_SECONDS)
                && !parsed.isSupported(ChronoField.EPOCH_DAY)) {
                Instant instant = Instant.from(parsed);
                ZoneId effectiveZone = Fj.nonnull(parsed.query(TemporalQueries.zone()), zoneId);
                return OffsetDateTime.ofInstant(instant, effectiveZone);
            }
            LocalDateTime localDateTime = LocalDateTime.from(parsed);
            ZoneOffset offset = parsed.query(TemporalQueries.offset());
            if (offset != null) {
                return OffsetDateTime.of(localDateTime, offset);
            }
            ZoneId parsedZone = parsed.query(TemporalQueries.zoneId());
            ZoneId effectiveZone = parsedZone != null ? parsedZone : zoneId;
            return OffsetDateTime.of(localDateTime, effectiveZone.getRules().getOffset(localDateTime));
        }

        @Override
        public <T> @Nonnull T toDate(@Nonnull Date date, @Nonnull Class<T> timeType) throws DateException {
            try {
                if (Date.class.equals(timeType)) {
                    return Fj.as(date);
                }
                return toDate(date.toInstant(), timeType);
            } catch (Exception e) {
                throw toDateException(e);
            }
        }

        @Override
        public <T> @Nonnull T toDate(
            @Nonnull TemporalAccessor time, @Nonnull Class<T> timeType
        ) throws DateException {
            try {
                if (timeType.equals(time.getClass())) {
                    return Fj.as(time);
                }
                TemporalAccessor withZone = withZoneId(time, zoneId);
                return Fj.as(toDate0(withZone, timeType));
            } catch (Exception e) {
                throw toDateException(e);
            }
        }

        private @Nonnull Object toDate0(
            @Nonnull TemporalAccessor time, @Nonnull Class<?> timeType
        ) throws DateException {
            try {
                if (Instant.class.equals(timeType)) {
                    return Instant.from(time);
                }
                if (Date.class.equals(timeType)) {
                    return Date.from(Instant.from(time));
                }
                if (LocalDateTime.class.equals(timeType)) {
                    return LocalDateTime.from(time);
                }
                if (ZonedDateTime.class.equals(timeType)) {
                    return ZonedDateTime.from(time);
                }
                if (OffsetDateTime.class.equals(timeType)) {
                    return OffsetDateTime.from(time);
                }
                if (LocalDate.class.equals(timeType)) {
                    return LocalDate.from(time);
                }
                if (LocalTime.class.equals(timeType)) {
                    return LocalTime.from(time);
                }
                throw new DateException("Unsupported conversion from " + time + " to " + timeType + ".");
            } catch (DateException e) {
                throw e;
            } catch (Exception e) {
                throw toDateException(e);
            }
        }

        private @Nonnull TemporalAccessor withZoneId(
            @Nonnull TemporalAccessor time, @Nonnull ZoneId zoneId
        ) throws DateTimeException {
            if (time instanceof Instant) {
                return ZonedDateTime.ofInstant((Instant) time, zoneId);
            }
            if (time instanceof LocalDateTime) {
                return ZonedDateTime.of((LocalDateTime) time, zoneId);
            }
            return time;
        }

        private static @Nonnull DateException toDateException(@Nonnull Exception e) {
            if (e instanceof DateException) {
                return (DateException) e;
            }
            return new DateException(e);
        }
    }

    @Immutable
    @ThreadSafe
    private static final class OfFormatter extends AbstractDateFormatter {

        private OfFormatter(@Nonnull DateTimeFormatter formatter) {
            super(formatter, formatter.getZone(), formatter.getLocale());
        }
    }

    @Immutable
    @ThreadSafe
    private static final class OfPattern extends AbstractDateFormatter {

        private final @Nonnull String pattern;

        private OfPattern(
            @Nonnull String pattern, @Nonnull ZoneId zoneId, @Nonnull Locale locale
        ) throws IllegalArgumentException {
            super(DateTimeFormatter.ofPattern(pattern, locale), zoneId, locale);
            this.pattern = pattern;
        }

        @Override
        public @Nonnull String pattern() {
            return pattern;
        }

        @Override
        public boolean hasPattern() {
            return true;
        }
    }

    private static final class Cache {

        private static final @Nonnull SimpleCache<
            @Nonnull TupleN<?>,
            @Nonnull DateFormatter
            > CACHE = SimpleCache.ofSoft();

        static {
            Fj.registerGlobalCache(CACHE);
        }

        @CachedResult
        private static @Nonnull DateFormatter get(
            @Nonnull TupleN<?> key,
            @Nonnull Function<@Nonnull TupleN<?>, @Nonnull DateFormatter> function
        ) {
            return CACHE.get(key, function);
        }

        private Cache() {
        }
    }

    private DateBack() {
    }
}
