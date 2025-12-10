package agenda;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public class Termination {
    private LocalDate terminationDateInclusive;
    private long numberOfOccurrences;

    
    public Termination(LocalDate terminationInclusive) {
        this.terminationDateInclusive = terminationInclusive;
        this.numberOfOccurrences = -1;
    }

   
    public Termination(long numberOfOccurrences) {
        this.numberOfOccurrences = numberOfOccurrences;
        this.terminationDateInclusive = null;
    }

    public LocalDate terminationDateInclusive() {
        return terminationDateInclusive;
    }

    public long numberOfOccurrences() {
        return numberOfOccurrences;
    }

    public boolean isValid(LocalDate day, LocalDateTime start, ChronoUnit frequency) {
        if (terminationDateInclusive != null) {
          
            return !day.isAfter(terminationDateInclusive);
        } else if (numberOfOccurrences > 0) {
           
            long unitsBetween = frequency.between(
                    start.toLocalDate().atStartOfDay(),
                    day.atStartOfDay());
            long occurrenceNumber = unitsBetween + 1;
            return occurrenceNumber <= numberOfOccurrences;
        }
        return true; 
    }
}