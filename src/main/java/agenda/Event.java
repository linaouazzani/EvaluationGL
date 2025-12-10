package agenda;

import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.HashSet;
import java.util.Set;

public class Event {

    private String myTitle;
    private LocalDateTime myStart;
    private Duration myDuration;
    private Repetition repetition;
    private Termination termination;
    private Set<LocalDate> exceptions = new HashSet<>();

    public Event(String title, LocalDateTime start, Duration duration) {
        this.myTitle = title;
        this.myStart = start;
        this.myDuration = duration;
    }

    public void setRepetition(ChronoUnit frequency) {
        this.repetition = new Repetition(frequency);
    }

    public void addException(LocalDate date) {
        exceptions.add(date);
    }

    public void setTermination(LocalDate terminationInclusive) {
        if (repetition != null) {
            this.termination = new Termination(terminationInclusive);
        }
    }

    public void setTermination(long numberOfOccurrences) {
        if (repetition != null) {
            this.termination = new Termination(numberOfOccurrences);
        }
    }

    public boolean isInDay(LocalDate aDay) {
        
        if (exceptions.contains(aDay)) {
            return false;
        }

        if (repetition == null) {
            
            LocalDateTime end = myStart.plus(myDuration);
            return !aDay.isBefore(myStart.toLocalDate()) && !aDay.isAfter(end.toLocalDate());
        }

       
        ChronoUnit frequency = repetition.getFrequency();

       
        if (aDay.isBefore(myStart.toLocalDate())) {
            return false;
        }

       
        long unitsBetween = frequency.between(
                myStart.toLocalDate().atStartOfDay(),
                aDay.atStartOfDay());

       
        LocalDateTime occurrenceStart = myStart.plus(unitsBetween, frequency);

        
        if (!occurrenceStart.toLocalDate().equals(aDay)) {
            return false;
        }

       
        if (termination != null && !termination.isValid(aDay, myStart, frequency)) {
            return false;
        }

       
        LocalDateTime occurrenceEnd = occurrenceStart.plus(myDuration);
        return !aDay.isBefore(occurrenceStart.toLocalDate()) &&
                !aDay.isAfter(occurrenceEnd.toLocalDate());
    }

   
    public int getNumberOfOccurrences() {
        if (termination != null && termination.terminationDateInclusive() != null) {
            LocalDate startDate = myStart.toLocalDate();
            ChronoUnit frequency = repetition.getFrequency();
            long unitsBetween = frequency.between(
                    startDate.atStartOfDay(),
                    termination.terminationDateInclusive().atStartOfDay());
            return (int) unitsBetween + 1;
        }
        return termination != null ? (int) termination.numberOfOccurrences() : 0;
    }

    public LocalDate getTerminationDate() {
        if (termination != null && termination.numberOfOccurrences() > 0) {
            LocalDate startDate = myStart.toLocalDate();
            ChronoUnit frequency = repetition.getFrequency();
            return startDate.plus(termination.numberOfOccurrences() - 1, frequency);
        }
        return termination != null ? termination.terminationDateInclusive() : null;
    }

    
    public String getTitle() {
        return myTitle;
    }

    public LocalDateTime getStart() {
        return myStart;
    }

    public Duration getDuration() {
        return myDuration;
    }

    @Override
    public String toString() {
        return "Event{title='%s', start=%s, duration=%s}".formatted(myTitle, myStart, myDuration);
    }
}