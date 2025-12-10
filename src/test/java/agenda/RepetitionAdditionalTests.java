package agenda;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class RepetitionAdditionalTests {

    @Test
    void testSetTerminationStoresItCorrectly() throws Exception {
        Repetition repetition = new Repetition(ChronoUnit.DAYS);
        Termination termination = new Termination(LocalDate.of(2025, 1, 1));

        repetition.setTermination(termination);

        // Accès via réflexion pour vérifier que c'est bien stocké
        Field terminationField = Repetition.class.getDeclaredField("termination");
        terminationField.setAccessible(true);

        Termination stored = (Termination) terminationField.get(repetition);
        assertEquals(termination, stored);
    }

    @Test
    void testAddExceptionActuallyStoresDate() throws Exception {
        Repetition repetition = new Repetition(ChronoUnit.WEEKS);
        LocalDate exceptionDate = LocalDate.of(2020, 11, 15);

        repetition.addException(exceptionDate);

        // Accès à la liste des exceptions via la réflexion
        Field exceptionsField = Repetition.class.getDeclaredField("exceptions");
        exceptionsField.setAccessible(true);

        Set<LocalDate> exceptions = (Set<LocalDate>) exceptionsField.get(repetition);
        assertTrue(exceptions.contains(exceptionDate));
        assertEquals(1, exceptions.size());
    }

    @Test
    void testConstructorStoresFrequencyCorrectly() {
        Repetition repetition = new Repetition(ChronoUnit.MONTHS);
        assertEquals(ChronoUnit.MONTHS, repetition.getFrequency());
    }

    @Test
    void testDefaultState() throws Exception {
        Repetition repetition = new Repetition(ChronoUnit.DAYS);

        // Vérif : exceptions vide
        Field exceptionsField = Repetition.class.getDeclaredField("exceptions");
        exceptionsField.setAccessible(true);
        Set<?> exceptions = (Set<?>) exceptionsField.get(repetition);
        assertTrue(exceptions.isEmpty());

        // Vérif : termination null
        Field terminationField = Repetition.class.getDeclaredField("termination");
        terminationField.setAccessible(true);
        assertNull(terminationField.get(repetition));
    }
}
