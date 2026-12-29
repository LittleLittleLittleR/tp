package seedu.hirebase.model.calendar;

import static java.util.Objects.requireNonNull;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import seedu.hirebase.model.event.Event;

/**
 * Immutable options for selecting the calendar period and events shown by the GUI.
 * Without a chosen date, the period is the one containing the current date, so it moves along as days pass.
 */
public final class CalendarViewOptions {

    public static final CalendarViewOptions DEFAULT = new CalendarViewOptions(Period.WEEK, false, false);

    /**
     * The length of the date range to show, which contains the chosen date or else the current date.
     */
    public enum Period {
        DAY,
        WEEK,
        MONTH
    }

    private final Period period;
    private final boolean cancelledOnly;
    private final boolean upcomingOnly;
    private final LocalDate date; // null when the calendar follows the current date

    /**
     * Creates options for a period, cancellation state, and optional exclusion of events that have ended.
     * The calendar follows the current date.
     */
    public CalendarViewOptions(Period period, boolean cancelledOnly, boolean upcomingOnly) {
        this(period, cancelledOnly, upcomingOnly, null);
    }

    private CalendarViewOptions(Period period, boolean cancelledOnly, boolean upcomingOnly, LocalDate date) {
        this.period = requireNonNull(period);
        this.cancelledOnly = cancelledOnly;
        this.upcomingOnly = upcomingOnly;
        this.date = date;
    }

    public Period getPeriod() {
        return period;
    }

    public boolean isCancelledOnly() {
        return cancelledOnly;
    }

    public boolean isUpcomingOnly() {
        return upcomingOnly;
    }

    /**
     * Returns the chosen date, or an empty {@code Optional} if the calendar follows the current date.
     */
    public Optional<LocalDate> getDate() {
        return Optional.ofNullable(date);
    }

    /**
     * Returns a copy with the given period, retaining the chosen date and event filters.
     */
    public CalendarViewOptions withPeriod(Period period) {
        return new CalendarViewOptions(period, cancelledOnly, upcomingOnly, date);
    }

    /**
     * Returns a copy showing only cancelled events when true, or only active events when false.
     */
    public CalendarViewOptions withCancelledOnly(boolean cancelledOnly) {
        return new CalendarViewOptions(period, cancelledOnly, upcomingOnly, date);
    }

    /**
     * Returns a copy that excludes events ending at or before now when true.
     */
    public CalendarViewOptions withUpcomingOnly(boolean upcomingOnly) {
        return new CalendarViewOptions(period, cancelledOnly, upcomingOnly, date);
    }

    /**
     * Returns a copy showing the period that contains {@code date}, however much time passes.
     */
    public CalendarViewOptions withDate(LocalDate date) {
        return new CalendarViewOptions(period, cancelledOnly, upcomingOnly, requireNonNull(date));
    }

    /**
     * Returns a copy that follows the current date again.
     */
    public CalendarViewOptions withoutDate() {
        return new CalendarViewOptions(period, cancelledOnly, upcomingOnly);
    }

    /**
     * Returns a copy moved by the given number of periods, where a negative number moves back.
     * Moving to the period that contains {@code today} makes the calendar follow the current date again.
     */
    public CalendarViewOptions movedBy(int periods, LocalDate today) {
        requireNonNull(today);
        LocalDate start = date == null ? today : date;
        LocalDate moved = switch (period) {
            case DAY -> start.plusDays(periods);
            case WEEK -> start.plusWeeks(periods);
            case MONTH -> start.plusMonths(periods);
        };
        return firstDateOfPeriod(moved).equals(firstDateOfPeriod(today)) ? withoutDate() : withDate(moved);
    }

    private LocalDate firstDateOfPeriod(LocalDate dateInPeriod) {
        return switch (period) {
            case DAY -> dateInPeriod;
            case WEEK -> dateInPeriod.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));
            case MONTH -> dateInPeriod.withDayOfMonth(1);
        };
    }

    /**
     * Creates a calendar for the chosen date, or for the date in {@code now} if none is chosen.
     * The upcoming filter always uses {@code now}.
     * Weeks run from Sunday through Saturday. Ongoing events are upcoming until their end time.
     * Days without matching events remain present, and events retain their order when start times match.
     */
    public Calendar createCalendar(Collection<Event> events, LocalDateTime now) {
        requireNonNull(events);
        requireNonNull(now);
        LocalDate firstDate = firstDateOfPeriod(date == null ? now.toLocalDate() : date);
        LocalDate lastDate = switch (period) {
            case DAY -> firstDate;
            case WEEK -> firstDate.plusDays(6);
            case MONTH -> firstDate.with(TemporalAdjusters.lastDayOfMonth());
        };
        List<Event> matchingEvents = events.stream()
                .filter(event -> event.isCancelled() == cancelledOnly)
                .filter(event -> !upcomingOnly || event.getEnd().isAfter(now))
                .toList();
        return Calendar.of(firstDate, lastDate, matchingEvents);
    }

    @Override
    public boolean equals(Object other) {
        return other == this || other instanceof CalendarViewOptions otherOptions
                && period == otherOptions.period
                && cancelledOnly == otherOptions.cancelledOnly
                && upcomingOnly == otherOptions.upcomingOnly
                && Objects.equals(date, otherOptions.date);
    }

    @Override
    public int hashCode() {
        return Objects.hash(period, cancelledOnly, upcomingOnly, date);
    }
}
