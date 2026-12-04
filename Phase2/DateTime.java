/**
 * A single point in time (year, month, day, hour, minute).
 * Immutable: the fields are set only in the constructor.
 * Ordered chronologically, so it can be a BST key (as IDateTime).
 */
public class DateTime implements IDateTime {

    private final int year;
    private final int month;
    private final int day;
    private final int hour;
    private final int minute;

    /**
     * Creates a date/time.
     * @throws IllegalArgumentException if any field is out of range
     *         (including a day that does not exist in that month, e.g. 02/30)
     */
    public DateTime(int year, int month, int day, int hour, int minute) {
        if (year < 1 || month < 1 || month > 12
                || day < 1 || day > daysInMonth(year, month)
                || hour < 0 || hour > 23 || minute < 0 || minute > 59) {
            throw new IllegalArgumentException("Invalid date/time values");
        }
        this.year = year;
        this.month = month;
        this.day = day;
        this.hour = hour;
        this.minute = minute;
    }

    /**
     * Parses text in the exact format "MM/DD/YYYY HH:MM" (used by the CSV
     * files and by the menu).
     * @throws IllegalArgumentException if the text has another format or an invalid value
     */
    public static DateTime parse(String text) {
        if (text == null)
            throw new IllegalArgumentException("Date/time is missing");
        String s = text.trim();
        if (s.length() != 16 || s.charAt(2) != '/' || s.charAt(5) != '/'
                || s.charAt(10) != ' ' || s.charAt(13) != ':')
            throw new IllegalArgumentException("Date/time must be MM/DD/YYYY HH:MM");
        return new DateTime(digits(s, 6, 10),   // year
                            digits(s, 0, 2),    // month
                            digits(s, 3, 5),    // day
                            digits(s, 11, 13),  // hour
                            digits(s, 14, 16)); // minute
    }

    // Value of s[from..to) which must contain only digits
    private static int digits(String s, int from, int to) {
        int value = 0;
        for (int i = from; i < to; i++) {
            char c = s.charAt(i);
            if (c < '0' || c > '9')
                throw new IllegalArgumentException("Date/time must be MM/DD/YYYY HH:MM");
            value = value * 10 + (c - '0');
        }
        return value;
    }

    // Number of days in the month (February has 29 days in leap years)
    private static int daysInMonth(int year, int month) {
        if (month == 2) {
            boolean leap = (year % 4 == 0 && year % 100 != 0) || year % 400 == 0;
            return leap ? 29 : 28;
        }
        if (month == 4 || month == 6 || month == 9 || month == 11)
            return 30;
        return 31;
    }

    public int getYear() {
        return year;
    }

    public int getMonth() {
        return month;
    }

    public int getDay() {
        return day;
    }

    public int getHour() {
        return hour;
    }

    public int getMinute() {
        return minute;
    }

    // Returns "MM/DD/YYYY HH:MM"
    public String format() {
        return String.format("%02d/%02d/%04d %02d:%02d", month, day, year, hour, minute);
    }

    // Chronological order: by year, then month, day, hour, minute. O(1)
    public int compareTo(IDateTime other) {
        if (year != other.getYear())
            return Integer.compare(year, other.getYear());
        if (month != other.getMonth())
            return Integer.compare(month, other.getMonth());
        if (day != other.getDay())
            return Integer.compare(day, other.getDay());
        if (hour != other.getHour())
            return Integer.compare(hour, other.getHour());
        return Integer.compare(minute, other.getMinute());
    }

    public String toString() {
        return format();
    }
}
