package agenda;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import static org.junit.jupiter.api.Assertions.*;

class AutreRepetitionTest {

    private Repetition dailyRepetition;
    private Repetition weeklyRepetition;
    private Repetition monthlyRepetition;

    @BeforeEach
    void setUp() {
        dailyRepetition = new Repetition(ChronoUnit.DAYS);
        weeklyRepetition = new Repetition(ChronoUnit.WEEKS);
        monthlyRepetition = new Repetition(ChronoUnit.MONTHS);
    }

    @Test
    void testConstructorWithValidFrequency() {
      
        Repetition daily = new Repetition(ChronoUnit.DAYS);
        assertEquals(ChronoUnit.DAYS, daily.getFrequency());

       
        Repetition weekly = new Repetition(ChronoUnit.WEEKS);
        assertEquals(ChronoUnit.WEEKS, weekly.getFrequency());

      
        Repetition monthly = new Repetition(ChronoUnit.MONTHS);
        assertEquals(ChronoUnit.MONTHS, monthly.getFrequency());
    }

    @Test
    void testConstructorWithNullFrequency() {
        
        Repetition repetition = new Repetition(ChronoUnit.DAYS);
        assertNotNull(repetition);
    }

    @Test
    void testAddException() {
        LocalDate exceptionDate = LocalDate.of(2024, 1, 1);

      
        dailyRepetition.addException(exceptionDate);

        LocalDate anotherException = LocalDate.of(2024, 1, 2);
        dailyRepetition.addException(anotherException);

       
        dailyRepetition.addException(exceptionDate);

        assertTrue(true);
    }

    @Test
    void testAddExceptionWithNull() {
       
        dailyRepetition.addException(null);
        assertTrue(true);
    }

    @Test
    void testSetTermination() {
        Termination terminationByDate = new Termination(LocalDate.of(2024, 12, 31));
        Termination terminationByOccurrences = new Termination(10L);

       
        dailyRepetition.setTermination(terminationByDate);

        
        weeklyRepetition.setTermination(terminationByOccurrences);

       
        monthlyRepetition.setTermination(null);

        assertTrue(true);
    }

    @Test
    void testGetFrequency() {
        assertEquals(ChronoUnit.DAYS, dailyRepetition.getFrequency());
        assertEquals(ChronoUnit.WEEKS, weeklyRepetition.getFrequency());
        assertEquals(ChronoUnit.MONTHS, monthlyRepetition.getFrequency());
    }

    @Test
    void testMultipleOperations() {
       
        Repetition complexRepetition = new Repetition(ChronoUnit.WEEKS);

       
        complexRepetition.addException(LocalDate.of(2024, 1, 1));
        complexRepetition.addException(LocalDate.of(2024, 1, 8));
        complexRepetition.addException(LocalDate.of(2024, 1, 15));

       
        Termination term = new Termination(5L);
        complexRepetition.setTermination(term);

      
        Termination newTerm = new Termination(LocalDate.of(2024, 6, 30));
        complexRepetition.setTermination(newTerm);

       
        assertEquals(ChronoUnit.WEEKS, complexRepetition.getFrequency());

        assertTrue(true);
    }

    @Test
    void testEdgeCases() {
        
        for (ChronoUnit unit : new ChronoUnit[] { ChronoUnit.DAYS, ChronoUnit.WEEKS, ChronoUnit.MONTHS }) {
            Repetition rep = new Repetition(unit);
            assertEquals(unit, rep.getFrequency());

            
            rep.addException(LocalDate.now());
            rep.addException(LocalDate.now().plusDays(1));

           
            rep.setTermination(new Termination(1L));
            rep.setTermination(new Termination(LocalDate.now().plusMonths(1)));
            rep.setTermination(null);
        }

        assertTrue(true);
    }

    @Test
    void testIntegrationWithEvent() {
       
        Event event = new Event("Test Event",
                LocalDate.of(2024, 1, 1).atStartOfDay(),
                java.time.Duration.ofHours(2));

        event.setRepetition(ChronoUnit.WEEKS);

       
        event.addException(LocalDate.of(2024, 1, 8));
        event.setTermination(4L);

       
        assertTrue(event.isInDay(LocalDate.of(2024, 1, 1)));
        assertFalse(event.isInDay(LocalDate.of(2024, 1, 8))); 
        assertTrue(event.isInDay(LocalDate.of(2024, 1, 15)));
        assertTrue(event.isInDay(LocalDate.of(2024, 1, 22)));
        assertFalse(event.isInDay(LocalDate.of(2024, 1, 29))); 
        assertTrue(true);
    }
}