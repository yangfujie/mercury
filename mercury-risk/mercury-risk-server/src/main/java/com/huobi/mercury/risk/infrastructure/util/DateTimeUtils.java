package com.huobi.mercury.risk.infrastructure.util;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Date time util.
 */
public class DateTimeUtils {

    /**
     * Time in milliseconds that represent "2160-01-01T00:00:00Z".
     */
    public static final long ENDLESS = 5995814400_000L;

    static ZoneId defaultZoneId = ZoneId.systemDefault();

    public static LocalDate getLocalDate() {
        return getLocalDateTime().toLocalDate();
    }

    public static LocalTime getLocalTime() {
        return getLocalDateTime().toLocalTime();
    }

    public static LocalDateTime getLocalDateTime() {
        return ZonedDateTime.now(defaultZoneId).toLocalDateTime();
    }

    public static String timestampToDateTimeZoneString(long ts) {
        ZonedDateTime zdt = ZonedDateTime.ofInstant(Instant.ofEpochMilli(ts), defaultZoneId);
        return zdt.format(DT_ZONE_FORMATTER);
    }

    public static String timestampToDateTimeString(long ts) {
        ZonedDateTime zdt = ZonedDateTime.ofInstant(Instant.ofEpochMilli(ts), defaultZoneId);
        return zdt.toLocalDateTime().format(DT_FORMATTER);
    }

    public static String timestampToDateString(long ts) {
        ZonedDateTime zdt = ZonedDateTime.ofInstant(Instant.ofEpochMilli(ts), defaultZoneId);
        return zdt.toLocalDateTime().format(DAY_FORMATTER);
    }

    public static String timestampToTimeString(long ts) {
        ZonedDateTime zdt = ZonedDateTime.ofInstant(Instant.ofEpochMilli(ts), defaultZoneId);
        return zdt.toLocalDateTime().format(TIME_FORMATTER);
    }

    /**
     * 将指定时间调整为 HH:00:00，如果误差在指定范围内。
     */
    public static LocalDateTime normalizeToHour(LocalDateTime datetime, int secondsDelta) {
        LocalDate date = datetime.toLocalDate();
        int hour = datetime.getHour();
        int min = datetime.getMinute();
        int sec = datetime.getSecond();
        if (min == 59 && sec >= (60 - secondsDelta)) {
            // 将 HH:59:55 调整为 (H+1):00
            hour++;
            if (hour == 24) {
                // 将 24:00 调整为 0:00
                hour = 0;
                date = date.plusDays(1);
            }
        } else if (min == 0 && sec < secondsDelta) {
            // 将 HH:00:04 调整为 HH:00:00
        } else {
            throw new IllegalArgumentException("Trigger time " + datetime + " is not at " + hour + ":00:00");
        }
        // 格式化为调整时间:
        LocalDateTime localNormalized = date.atTime(hour, 0);
        return localNormalized;
    }

    /**
     * 将指定时间调整为 HH:mm:00，如果误差在指定范围内。
     */
    public static LocalDateTime normalizeToMinute(LocalDateTime datetime, int secondsDelta) {
        LocalDate date = datetime.toLocalDate();
        int hour = datetime.getHour();
        int min = datetime.getMinute();
        int sec = datetime.getSecond();
        if (sec >= (60 - secondsDelta)) {
            // 将 HH:mm:55 调整为 HH:(mm+1):00
            min++;
            if (min == 60) {
                min = 0;
                hour++;
                if (hour == 24) {
                    hour = 0;
                    date = date.plusDays(1);
                }
            }
        } else if (sec < secondsDelta) {
            // 将 HH:mm:04 调整为 HH:mm:00
        } else {
            throw new IllegalArgumentException("Trigger time " + datetime + " is not at " + hour + ":" + min + ":00");
        }
        // 格式化为调整时间:
        LocalDateTime localNormalized = date.atTime(hour, min);
        return localNormalized;
    }

    /**
     * 获取指定时间的下一整时 HH:00:00，且超过指定间隔
     */
    public static LocalDateTime nextNormalizeHour(LocalDateTime datetime, int secondsInterval) {
        LocalDate date = datetime.toLocalDate();
        int hour = datetime.getHour();
        int min = datetime.getMinute();
        int sec = datetime.getSecond();
        if (min != 0 && sec != 0) {
            // 调整为 (H+1):00
            hour++;
            if (hour == 24) {
                // 将 24:00 调整为 0:00
                hour = 0;
                date = date.plusDays(1);
            }
        }
        LocalDateTime localNormalized = date.atTime(hour, 0);
        Long intervalToSecond = intervalToSecond(datetime, LocalDateTime.of(date, localNormalized.toLocalTime()));
        if (intervalToSecond < secondsInterval) {
            // 调整为 (H+2):00
            hour++;
            if (hour == 24) {
                // 将 24:00 调整为 0:00
                hour = 0;
                date = date.plusDays(1);
            }
        }
        // 格式化为调整时间:
        localNormalized = date.atTime(hour, 0);
        return localNormalized;
    }

    /**
     * 获取指定时间的下一整分钟 HH:mm:00，且超过指定间隔
     */
    public static LocalDateTime nextNormalizeMinute(LocalDateTime datetime, int secondsInterval) {
        LocalDate date = datetime.toLocalDate();
        int hour = datetime.getHour();
        int min = datetime.getMinute();
        int sec = datetime.getSecond();
        if (sec != 0) {
            // 调整为HH:(mm + 1):0
            min++;
            if (min == 60) {
                min = 0;
                hour++;
                if (hour == 24) {
                    hour = 0;
                    date = date.plusDays(1);
                }
            }
        }
        LocalDateTime localNormalized = date.atTime(hour, min);
        Long intervalToSecond = intervalToSecond(datetime, LocalDateTime.of(date, localNormalized.toLocalTime()));
        if (intervalToSecond < secondsInterval) {
            // 调整为HH:(mm + 2):0
            min++;
            if (min == 60) {
                min = 0;
                hour++;
                if (hour == 24) {
                    hour = 0;
                    date = date.plusDays(1);
                }
            }
        }
        // 格式化为调整时间:
        localNormalized = date.atTime(hour, min);
        return localNormalized;
    }

    /**
     * 获取两时间的秒级间隔
     */
    public static Long intervalToSecond(LocalDateTime dateTime1, LocalDateTime dateTime2) {
        long timestamp1 = dateTime1.toInstant(ZoneOffset.UTC).toEpochMilli();
        long timestamp2 = dateTime2.toInstant(ZoneOffset.UTC).toEpochMilli();
        return (timestamp2 - timestamp1) / 1000;
    }

    /**
     * 将指定时间调整为 HH:mm:s0，对秒进行四舍五入。
     */
    public static LocalDateTime normalizeToSecondOf10(LocalDateTime datetime) {
        int sec = datetime.getSecond();
        int n = sec % 10;
        // 对秒进行四舍五入:
        if (n < 5) {
            return datetime.withSecond(sec / 10 * 10).withNano(0);
        } else {
            return datetime.withSecond(sec / 10 * 10).withNano(0).plusSeconds(10);
        }
    }

    /**
     * Convert a timestamp to year and month int like 201808, using configured
     * timezone.
     *
     * @param ts Timestamp as long.
     * @return Year and month as int like "201808".
     */
    public static String timestampToLocalYearAndMonth(long ts) {
        return Instant.ofEpochMilli(ts).atZone(defaultZoneId).format(YEAR_MONTH_FORMATTER);
    }

    /**
     * Convert a timestamp to year and month int like 201808, using configured
     * timezone.
     *
     * @param ts Timestamp as long.
     * @return Year and month as int like "201808".
     */
    public static int timestampToLocalYearAndMonthAsInt(long ts) {
        ZonedDateTime zdt = Instant.ofEpochMilli(ts).atZone(defaultZoneId);
        return zdt.getYear() * 100 + zdt.getMonthValue();
    }

    /**
     * Convert a timestamp to year and month int like 201808, using specific
     * timezone.
     *
     * @param ts Timestamp as long.
     * @return Year and month as int like "201808".
     */
    public static String timestampToLocalYearAndMonth(long ts, ZoneId zoneId) {
        return Instant.ofEpochMilli(ts).atZone(zoneId).format(YEAR_MONTH_FORMATTER);
    }

    static final DateTimeFormatter DT_ZONE_FORMATTER = DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm:ss VV", Locale.US);

    static final DateTimeFormatter DT_FORMATTER = DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm:ss.SSS", Locale.US);

    static final DateTimeFormatter DAY_FORMATTER = DateTimeFormatter.ofPattern("uuuu-MM-dd", Locale.US);

    static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm", Locale.US);

    static final DateTimeFormatter YEAR_MONTH_FORMATTER = DateTimeFormatter.ofPattern("uuuuMM", Locale.US);

}
