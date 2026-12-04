/**
 * A half-open time interval [start, end): start is the pickup date/time
 * (included) and end is the drop-off date/time (excluded).
 *
 * Slots are ordered by their position on the time line, and two slots that
 * overlap compare as equal (compareTo returns 0). Because a schedule never
 * holds two overlapping rides, "is there a ride overlapping this slot?" is a
 * single BST search: getSchedule().findKey(slot).
 */
public class TimeSlot implements ITimeSlot {

    private final IDateTime start;   // pickup date/time (inclusive)
    private final IDateTime end;     // drop-off date/time (exclusive)

    /**
     * Creates a time slot.
     * @throws IllegalArgumentException unless start is strictly before end
     */
    public TimeSlot(IDateTime start, IDateTime end) {
        if (start == null || end == null)
            throw new IllegalArgumentException("Start and end must not be null");
        if (start.compareTo(end) >= 0)
            throw new IllegalArgumentException("Start must be before end");
        this.start = start;
        this.end = end;
    }

    public IDateTime getStart() {
        return start;
    }

    public IDateTime getEnd() {
        return end;
    }

    /**
     * Negative if this slot ends at or before the other starts, positive if
     * this slot starts at or after the other ends, 0 if the slots overlap.
     * A slot that starts exactly when the other ends does not overlap it. O(1)
     */
    public int compareTo(ITimeSlot other) {
        if (end.compareTo(other.getStart()) <= 0)
            return -1;      // this slot is entirely before the other
        if (start.compareTo(other.getEnd()) >= 0)
            return 1;       // this slot is entirely after the other
        return 0;           // the two slots overlap
    }

    // Returns "MM/DD/YYYY HH:MM - MM/DD/YYYY HH:MM"
    public String toString() {
        return start.format() + " - " + end.format();
    }
}
