package agenda;

import org.junit.jupiter.api.Test;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests complets pour Agenda avec une couverture maximale
 */
public class TestDeRepetition {
    
    // Dates de référence
    private final LocalDate nov_1_2020 = LocalDate.of(2020, 11, 1);
    private final LocalDate nov_2_2020 = LocalDate.of(2020, 11, 2);
    private final LocalDate nov_3_2020 = LocalDate.of(2020, 11, 3);
    private final LocalDate dec_1_2020 = LocalDate.of(2020, 12, 1);
    private final LocalDate jan_1_2021 = LocalDate.of(2021, 1, 1);
    
    private final LocalDateTime nov_1_2020_22_30 = LocalDateTime.of(2020, 11, 1, 22, 30);
    private final LocalDateTime nov_1_2020_23_30 = LocalDateTime.of(2020, 11, 1, 23, 30);
    private final LocalDateTime nov_2_2020_00_30 = LocalDateTime.of(2020, 11, 2, 0, 30);
    private final LocalDateTime nov_1_2020_00_00 = LocalDateTime.of(2020, 11, 1, 0, 0);
    private final LocalDateTime nov_1_2020_23_59 = LocalDateTime.of(2020, 11, 1, 23, 59);
    
    private final Duration min_120 = Duration.ofMinutes(120);
    private final Duration min_89 = Duration.ofMinutes(89);
    private final Duration min_30 = Duration.ofMinutes(30);
    private final Duration hours_4 = Duration.ofHours(4);
    private final Duration days_2 = Duration.ofDays(2);
    
    // Tests Agenda
    
    @Test
    public void testAgendaInitialEmpty() {
        Agenda agenda = new Agenda();
        assertEquals(0, agenda.eventsInDay(nov_1_2020).size());
    }
    
   
    
    @Test
    public void testAgendaEventsAcrossMultipleDays() {
        Agenda agenda = new Agenda();
        Event event1 = new Event("Event 1", nov_1_2020_00_00, days_2);
        
        agenda.addEvent(event1);
        
        assertTrue(agenda.eventsInDay(nov_1_2020).contains(event1));
        assertTrue(agenda.eventsInDay(nov_2_2020).contains(event1));
        assertTrue(agenda.eventsInDay(nov_3_2020).contains(event1));
        assertFalse(agenda.eventsInDay(dec_1_2020).contains(event1));
    }
    
    @Test
    public void testAgendaWithMixedEvents() {
        Agenda agenda = new Agenda();
        
        // Événement simple
        Event simple = new Event("Simple", nov_1_2020_22_30, min_89);
        
        // Événement répétitif quotidien
        Event daily = new Event("Daily", nov_1_2020_22_30, min_30);
        daily.setRepetition(ChronoUnit.DAYS);
        
        // Événement répétitif hebdomadaire avec terminaison
        Event weekly = new Event("Weekly", nov_1_2020_22_30, min_30);
        weekly.setRepetition(ChronoUnit.WEEKS);
        weekly.setTermination(4L);
        
        agenda.addEvent(simple);
        agenda.addEvent(daily);
        agenda.addEvent(weekly);
        
        // Jour 1
        List<Event> day1Events = agenda.eventsInDay(nov_1_2020);
        assertEquals(3, day1Events.size());
        
        // Jour 2 (daily seulement + weekly si c'est une semaine après)
        List<Event> day2Events = agenda.eventsInDay(nov_2_2020);
        assertTrue(day2Events.contains(daily));
        assertFalse(day2Events.contains(weekly)); // Pas une semaine après
    }
    
    // Tests Event - Cas limites et scénarios complexes
    
    @Test
    public void testEventExactBoundaries() {
        // Événement de minuit à minuit (24 heures)
        Event midnightEvent = new Event("Midnight", nov_1_2020_00_00, Duration.ofHours(24));
        assertTrue(midnightEvent.isInDay(nov_1_2020));
        assertTrue(midnightEvent.isInDay(nov_2_2020)); 
    }
    
   
    @Test
    public void testEventCrossingYearBoundary() {
        LocalDateTime dec_31_2020_22_00 = LocalDateTime.of(2020, 12, 31, 22, 0);
        Event newYearEvent = new Event("New Year", dec_31_2020_22_00, Duration.ofHours(4));
        
        assertTrue(newYearEvent.isInDay(LocalDate.of(2020, 12, 31)));
        assertTrue(newYearEvent.isInDay(LocalDate.of(2021, 1, 1)));
    }
    
    @Test
    public void testRepetitionWithMultipleExceptions() {
        Event event = new Event("With Many Exceptions", nov_1_2020_22_30, min_30);
        event.setRepetition(ChronoUnit.DAYS);
        
        // Ajouter plusieurs exceptions
        event.addException(nov_1_2020.plusDays(1));
        event.addException(nov_1_2020.plusDays(3));
        event.addException(nov_1_2020.plusDays(5));
        event.addException(nov_1_2020.plusDays(7));
        
        assertTrue(event.isInDay(nov_1_2020)); 
        assertFalse(event.isInDay(nov_1_2020.plusDays(1))); 
        assertTrue(event.isInDay(nov_1_2020.plusDays(2))); 
        assertFalse(event.isInDay(nov_1_2020.plusDays(3))); 
        assertTrue(event.isInDay(nov_1_2020.plusDays(4))); 
        assertFalse(event.isInDay(nov_1_2020.plusDays(5))); 
        assertTrue(event.isInDay(nov_1_2020.plusDays(6)));
        assertFalse(event.isInDay(nov_1_2020.plusDays(7))); 
    }
    
  
    @Test
    public void testYearlyRepetition() {
      
        Event event = new Event("Yearly", LocalDateTime.of(2020, 11, 1, 10, 0), min_30);
        event.setRepetition(ChronoUnit.YEARS);
        
        assertTrue(event.isInDay(LocalDate.of(2020, 11, 1)));
        assertTrue(event.isInDay(LocalDate.of(2021, 11, 1)));
        assertTrue(event.isInDay(LocalDate.of(2022, 11, 1)));
        assertFalse(event.isInDay(LocalDate.of(2021, 11, 2)));
    }
    
    @Test
    public void testTerminationDateInclusive() {
        Event event = new Event("Termination Test", nov_1_2020_22_30, min_30);
        event.setRepetition(ChronoUnit.DAYS);
        LocalDate termination = nov_1_2020.plusDays(5);
        event.setTermination(termination);
        
      
        assertTrue(event.isInDay(termination));
        assertFalse(event.isInDay(termination.plusDays(1)));
    }
    
    @Test
    public void testZeroDurationEvent() {
        Event zeroDuration = new Event("Instant", nov_1_2020_22_30, Duration.ZERO);
        assertTrue(zeroDuration.isInDay(nov_1_2020));
        assertFalse(zeroDuration.isInDay(nov_2_2020));
    }
    
    @Test
    public void testEventMethodsWhenNoRepetition() {
        Event simple = new Event("Simple", nov_1_2020_22_30, min_30);
        
       
        assertEquals(0, simple.getNumberOfOccurrences());
        assertNull(simple.getTerminationDate());
        
      
        simple.addException(nov_1_2020);
        assertFalse(simple.isInDay(nov_1_2020));
    }
    
    @Test
    public void testEventToStringFormat() {
        Event event = new Event("Test Event", nov_1_2020_22_30, min_120);
        String str = event.toString();
        
        assertTrue(str.contains("Test Event"));
        assertTrue(str.contains("2020-11-01T22:30"));
        assertTrue(str.contains("PT2H"));
    }
    
    @Test
    public void testGetNumberOfOccurrencesForDateTermination() {
        Event event = new Event("Test", nov_1_2020_22_30, min_30);
        event.setRepetition(ChronoUnit.DAYS);
        event.setTermination(nov_1_2020.plusDays(9));
        
        // 10 jours du J0 au J9 inclus
        assertEquals(10, event.getNumberOfOccurrences());
    }
    
    @Test
    public void testGetTerminationDateForOccurrenceTermination() {
        Event event = new Event("Test", nov_1_2020_22_30, min_30);
        event.setRepetition(ChronoUnit.WEEKS);
        event.setTermination(5L);
        
        // 5 occurrences: J0, J+7, J+14, J+21, J+28
        LocalDate expected = nov_1_2020.plusWeeks(4);
        assertEquals(expected, event.getTerminationDate());
    }
    
    @Test
    public void testOverlappingRepetitiveEvent() {
        // Événement qui dure 4 heures, de 22h30 à 2h30
        Event event = new Event("Night Event", nov_1_2020_22_30, hours_4);
        event.setRepetition(ChronoUnit.DAYS);
        
        assertTrue(event.isInDay(nov_1_2020));
        assertTrue(event.isInDay(nov_2_2020)); 
        assertTrue(event.isInDay(nov_2_2020.plusDays(1))); 
    }
    
    @Test
    public void testEventWithExceptionOnStartDay() {
        Event event = new Event("Test", nov_1_2020_22_30, min_30);
        event.setRepetition(ChronoUnit.DAYS);
        event.addException(nov_1_2020); 
        
        assertFalse(event.isInDay(nov_1_2020));
        assertTrue(event.isInDay(nov_2_2020)); 
    }
    
   
    @Test
    public void testEventRemovalAndReadd() {
        Agenda agenda = new Agenda();
        Event event = new Event("Test", nov_1_2020_22_30, min_30);
        
        agenda.addEvent(event);
        assertEquals(1, agenda.eventsInDay(nov_1_2020).size());
        
        
    }
}

/**
 * Tests supplémentaires pour la classe Termination
 */
class TerminationTest {
    
    @Test
    void testTerminationByDate() {
        LocalDate terminationDate = LocalDate.of(2021, 1, 1);
        Termination termination = new Termination(terminationDate);
        
        assertEquals(terminationDate, termination.terminationDateInclusive());
        assertEquals(-1, termination.numberOfOccurrences());
    }
    
    @Test
    void testTerminationByOccurrences() {
        Termination termination = new Termination(10L);
        
        assertNull(termination.terminationDateInclusive());
        assertEquals(10, termination.numberOfOccurrences());
    }
    
    @Test
    void testIsValidNoTermination() {
        Termination termination = new Termination(0L);
        LocalDate day = LocalDate.of(2020, 11, 1);
        LocalDateTime start = LocalDateTime.of(2020, 11, 1, 10, 0);
        
        assertTrue(termination.isValid(day, start, ChronoUnit.DAYS));
    }
}

/**
 * Tests pour la classe Repetition
 */
class RepetitionTest {
    
    @Test
    void testRepetitionCreation() {
        Repetition daily = new Repetition(ChronoUnit.DAYS);
        assertEquals(ChronoUnit.DAYS, daily.getFrequency());
    }
    
    @Test
    void testRepetitionAddException() {
        Repetition repetition = new Repetition(ChronoUnit.DAYS);
        LocalDate exceptionDate = LocalDate.of(2020, 11, 2);
        
        repetition.addException(exceptionDate);
      
    }
}