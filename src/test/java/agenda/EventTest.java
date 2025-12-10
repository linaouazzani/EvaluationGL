package agenda;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import static org.junit.jupiter.api.Assertions.*;

class EventTest {

    private LocalDateTime nov_1_2020_22_30;
    private LocalDate nov_1_2020;
    private Duration min_120;
    private Event simpleEvent;
    private Event repetitiveEvent;

    @BeforeEach
    void setUp() {
        nov_1_2020 = LocalDate.of(2020, 11, 1);
        nov_1_2020_22_30 = LocalDateTime.of(2020, 11, 1, 22, 30);
        min_120 = Duration.ofMinutes(120);

        simpleEvent = new Event("Simple Event", nov_1_2020_22_30, min_120);
        repetitiveEvent = new Event("Repetitive Event", nov_1_2020_22_30, min_120);
    }

    // Test 1: Constructeur et getters
    @Test
    void testConstructorAndGetters() {
        assertEquals("Simple Event", simpleEvent.getTitle());
        assertEquals(nov_1_2020_22_30, simpleEvent.getStart());
        assertEquals(min_120, simpleEvent.getDuration());
    }

    // Test 2: Événement simple - jour de début
    @Test
    void testSimpleEventOnStartDay() {
        assertTrue(simpleEvent.isInDay(nov_1_2020));
    }

    // Test 3: Événement simple - jour avant
    @Test
    void testSimpleEventDayBefore() {
        assertFalse(simpleEvent.isInDay(nov_1_2020.minusDays(1)));
    }

    @Test
    void testMultiDayEvent() {
        Duration twoDays = Duration.ofDays(2);
        Event longEvent = new Event("Long Event", nov_1_2020_22_30, twoDays);

        assertTrue(longEvent.isInDay(nov_1_2020)); // Jour 1
        assertTrue(longEvent.isInDay(nov_1_2020.plusDays(1))); // Jour 2
        assertTrue(longEvent.isInDay(nov_1_2020.plusDays(2))); // Jour 3 (jusqu'à 22h30)
        assertFalse(longEvent.isInDay(nov_1_2020.plusDays(3))); // Jour 4
    }

    @Test
    void testDailyRepetition() {
        repetitiveEvent.setRepetition(ChronoUnit.DAYS);

        assertTrue(repetitiveEvent.isInDay(nov_1_2020));
        assertTrue(repetitiveEvent.isInDay(nov_1_2020.plusDays(1)));
        assertTrue(repetitiveEvent.isInDay(nov_1_2020.plusDays(10)));
        assertTrue(repetitiveEvent.isInDay(nov_1_2020.plusDays(100)));
    }

    @Test
    void testRepetitionWithException() {
        repetitiveEvent.setRepetition(ChronoUnit.DAYS);
        repetitiveEvent.addException(nov_1_2020.plusDays(2));

        assertTrue(repetitiveEvent.isInDay(nov_1_2020.plusDays(1)));
        assertFalse(repetitiveEvent.isInDay(nov_1_2020.plusDays(2))); // Exception
        assertTrue(repetitiveEvent.isInDay(nov_1_2020.plusDays(3)));
    }

    @Test
    void testRepetitionWithDateTermination() {
        repetitiveEvent.setRepetition(ChronoUnit.DAYS);
        LocalDate terminationDate = nov_1_2020.plusDays(5);
        repetitiveEvent.setTermination(terminationDate);

        assertTrue(repetitiveEvent.isInDay(nov_1_2020.plusDays(1)));
        assertTrue(repetitiveEvent.isInDay(nov_1_2020.plusDays(5))); // Dernier jour inclus
        assertFalse(repetitiveEvent.isInDay(nov_1_2020.plusDays(6))); // Après la terminaison
    }

    @Test
    void testRepetitionWithOccurrenceTermination() {
        repetitiveEvent.setRepetition(ChronoUnit.WEEKS);
        repetitiveEvent.setTermination(4L); // 4 occurrences

        assertTrue(repetitiveEvent.isInDay(nov_1_2020)); // 1ère
        assertTrue(repetitiveEvent.isInDay(nov_1_2020.plusWeeks(1))); // 2ème
        assertTrue(repetitiveEvent.isInDay(nov_1_2020.plusWeeks(2))); // 3ème
        assertTrue(repetitiveEvent.isInDay(nov_1_2020.plusWeeks(3))); // 4ème
        assertFalse(repetitiveEvent.isInDay(nov_1_2020.plusWeeks(4))); // 5ème (après terminaison)
    }

    @Test
    void testSetTerminationWithoutRepetition() {
        // Ne devrait pas planter, juste ne rien faire
        simpleEvent.setTermination(nov_1_2020.plusDays(10));
        simpleEvent.setTermination(5L);

        assertTrue(simpleEvent.isInDay(nov_1_2020)); // L'événement simple fonctionne toujours
    }

    @Test
    void testWeeklyRepetition() {
        repetitiveEvent.setRepetition(ChronoUnit.WEEKS);

        // Doit se produire chaque semaine
        assertTrue(repetitiveEvent.isInDay(nov_1_2020));
        assertTrue(repetitiveEvent.isInDay(nov_1_2020.plusWeeks(1)));
        assertTrue(repetitiveEvent.isInDay(nov_1_2020.plusWeeks(2)));

        // Ne doit pas se produire entre les semaines
        assertFalse(repetitiveEvent.isInDay(nov_1_2020.plusDays(1)));
        assertFalse(repetitiveEvent.isInDay(nov_1_2020.plusWeeks(1).plusDays(1)));
    }

    @Test
    void testMonthlyRepetition() {
        repetitiveEvent.setRepetition(ChronoUnit.MONTHS);

        assertTrue(repetitiveEvent.isInDay(nov_1_2020));
        assertTrue(repetitiveEvent.isInDay(nov_1_2020.plusMonths(1)));
        assertTrue(repetitiveEvent.isInDay(nov_1_2020.plusMonths(2)));

        // Ne doit pas se produire entre les mois
        assertFalse(repetitiveEvent.isInDay(nov_1_2020.plusMonths(1).plusDays(1)));
    }

    @Test
    void testOverlappingDaysWithRepetition() {
        // Événement de 22h30 à 02h30 (4 heures, chevauche deux jours)
        Duration fourHours = Duration.ofHours(4);
        Event overlappingEvent = new Event("Overlapping", nov_1_2020_22_30, fourHours);
        overlappingEvent.setRepetition(ChronoUnit.DAYS);

        // Doit se produire sur deux jours pour chaque occurrence
        assertTrue(overlappingEvent.isInDay(nov_1_2020));
        assertTrue(overlappingEvent.isInDay(nov_1_2020.plusDays(1)));

        // Même pour l'occurrence suivante
        assertTrue(overlappingEvent.isInDay(nov_1_2020.plusDays(2))); // 3 nov 22h30-02h30
        assertTrue(overlappingEvent.isInDay(nov_1_2020.plusDays(3))); // 4 nov (partie après minuit)
    }

    @Test
    void testGetNumberOfOccurrences() {
        // Sans terminaison
        assertEquals(0, simpleEvent.getNumberOfOccurrences());

        // Avec terminaison par date
        repetitiveEvent.setRepetition(ChronoUnit.DAYS);
        repetitiveEvent.setTermination(nov_1_2020.plusDays(5));
        assertEquals(6, repetitiveEvent.getNumberOfOccurrences()); // J0 à J5 = 6 jours

        // Avec terminaison par occurrences
        Event event2 = new Event("Test", nov_1_2020_22_30, min_120);
        event2.setRepetition(ChronoUnit.WEEKS);
        event2.setTermination(10L);
        assertEquals(10, event2.getNumberOfOccurrences());
    }

    @Test
    void testGetTerminationDate() {
        // Sans terminaison
        assertNull(simpleEvent.getTerminationDate());

        // Avec terminaison par date
        repetitiveEvent.setRepetition(ChronoUnit.DAYS);
        LocalDate termDate = nov_1_2020.plusDays(5);
        repetitiveEvent.setTermination(termDate);
        assertEquals(termDate, repetitiveEvent.getTerminationDate());

        // Avec terminaison par occurrences
        Event event2 = new Event("Test", nov_1_2020_22_30, min_120);
        event2.setRepetition(ChronoUnit.WEEKS);
        event2.setTermination(4L);
        LocalDate expectedDate = nov_1_2020.plusWeeks(3); // 4 occurrences: J0, J+7, J+14, J+21
        assertEquals(expectedDate, event2.getTerminationDate());
    }

    @Test
    void testToString() {
        String str = simpleEvent.toString();
        assertTrue(str.contains("Simple Event"));
        assertTrue(str.contains("2020-11-01T22:30"));
        assertTrue(str.contains("PT2H"));
    }

    @Test
    void testMultipleExceptions() {
        repetitiveEvent.setRepetition(ChronoUnit.DAYS);
        repetitiveEvent.addException(nov_1_2020.plusDays(1));
        repetitiveEvent.addException(nov_1_2020.plusDays(3));
        repetitiveEvent.addException(nov_1_2020.plusDays(5));

        assertTrue(repetitiveEvent.isInDay(nov_1_2020));
        assertFalse(repetitiveEvent.isInDay(nov_1_2020.plusDays(1)));
        assertTrue(repetitiveEvent.isInDay(nov_1_2020.plusDays(2)));
        assertFalse(repetitiveEvent.isInDay(nov_1_2020.plusDays(3)));
        assertTrue(repetitiveEvent.isInDay(nov_1_2020.plusDays(4)));
        assertFalse(repetitiveEvent.isInDay(nov_1_2020.plusDays(5)));
        assertTrue(repetitiveEvent.isInDay(nov_1_2020.plusDays(6)));
    }

    @Test
    void testEventStartingAtMidnight() {
        LocalDateTime midnight = LocalDateTime.of(2020, 11, 1, 0, 0);
        Event midnightEvent = new Event("Midnight Event", midnight, Duration.ofHours(1));

        assertTrue(midnightEvent.isInDay(nov_1_2020));
        assertFalse(midnightEvent.isInDay(nov_1_2020.plusDays(1)));
    }

    @Test
    void testExceptionHasPriority() {
        // Même si c'est le jour de début, l'exception prime
        repetitiveEvent.setRepetition(ChronoUnit.DAYS);
        repetitiveEvent.addException(nov_1_2020);

        assertFalse(repetitiveEvent.isInDay(nov_1_2020));
        assertTrue(repetitiveEvent.isInDay(nov_1_2020.plusDays(1)));
    }
}