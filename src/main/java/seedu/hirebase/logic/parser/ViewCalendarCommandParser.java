package seedu.hirebase.logic.parser;

import static seedu.hirebase.logic.Messages.MESSAGE_INVALID_COMMAND_FORMAT;

import java.util.Locale;
import java.util.Optional;

import seedu.hirebase.logic.commands.Command;
import seedu.hirebase.logic.commands.ViewCalendarCommand;
import seedu.hirebase.logic.parser.exceptions.ParseException;
import seedu.hirebase.model.calendar.CalendarViewOptions;
import seedu.hirebase.model.calendar.CalendarViewOptions.Period;

/** Parses the optional period, date and filters for {@code view calendar}. */
public class ViewCalendarCommandParser implements Parser<Command> {

    /** An older name for the day period, accepted only when no date is given. */
    private static final String PERIOD_TODAY = "today";
    private static final Prefix PREFIX_PERIOD = new Prefix("period/");
    private static final Prefix PREFIX_DATE = new Prefix("date/");
    private static final Prefix PREFIX_CANCELLED = new Prefix("cancelled/");
    private static final Prefix PREFIX_UPCOMING = new Prefix("upcoming/");

    @Override
    public Command parse(String args) throws ParseException {
        ArgumentMultimap argMultimap = ArgumentTokenizer.tokenize(" " + args,
                PREFIX_PERIOD, PREFIX_DATE, PREFIX_CANCELLED, PREFIX_UPCOMING);
        try {
            argMultimap.verifyNoDuplicatePrefixesFor(PREFIX_PERIOD, PREFIX_DATE, PREFIX_CANCELLED, PREFIX_UPCOMING);
            if (!argMultimap.getPreamble().isEmpty()) {
                throw new ParseException(ViewCalendarCommand.MESSAGE_USAGE);
            }
            String periodText = argMultimap.getValue(PREFIX_PERIOD).orElse("week");
            Optional<String> dateText = argMultimap.getValue(PREFIX_DATE);
            if (periodText.equalsIgnoreCase(PERIOD_TODAY) && dateText.isPresent()) {
                throw new ParseException("period/today cannot be combined with date/.");
            }
            Period period = parsePeriod(periodText);
            boolean cancelledOnly = parseBoolean(argMultimap.getValue(PREFIX_CANCELLED).orElse("false"));
            boolean upcomingOnly = parseBoolean(argMultimap.getValue(PREFIX_UPCOMING).orElse("false"));
            CalendarViewOptions options = new CalendarViewOptions(period, cancelledOnly, upcomingOnly);
            if (dateText.isPresent()) {
                options = options.withDate(ParserUtil.parseDate(dateText.get()));
            }
            return new ViewCalendarCommand(options);
        } catch (ParseException e) {
            throw new ParseException(String.format(MESSAGE_INVALID_COMMAND_FORMAT, ViewCalendarCommand.MESSAGE_USAGE),
                    e);
        }
    }

    private static Period parsePeriod(String value) throws ParseException {
        if (value.equalsIgnoreCase(PERIOD_TODAY)) {
            return Period.DAY;
        }
        try {
            return Period.valueOf(value.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new ParseException("Period must be one of [day, week, month] (ignoring case).", e);
        }
    }

    private static boolean parseBoolean(String value) throws ParseException {
        if (value.equalsIgnoreCase("true")) {
            return true;
        }
        if (value.equalsIgnoreCase("false")) {
            return false;
        }
        throw new ParseException("Calendar filters must be true or false (ignoring case).");
    }
}
