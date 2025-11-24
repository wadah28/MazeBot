package de.soen.bot;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.text.ParseException;

public class CollectedFormsTests {
    @Test
    @DisplayName("allFormsHaveBeenCollected() is always false, before setTotalForms is called.")
    void allFormsCollectedIsFalseBeforeTotalFormsAreKnown() throws ParseException {
        final var forms = new CollectedForms();
        assertFalse(forms.allFormsHaveBeenCollected());

        forms.addCollectedForm(1);
        forms.commitForms();
        assertFalse(forms.allFormsHaveBeenCollected());

        forms.setTotalForms(2);
        forms.commitForms();
        assertFalse(forms.allFormsHaveBeenCollected());
        
        forms.addCollectedForm(2);
        forms.commitForms();
        assertTrue(forms.allFormsHaveBeenCollected());
    }

    @Test
    @DisplayName("canCollectForm(form) starts counting at 1")
    void canCollectFormStartsCountingAtOne() {
        final var forms = new CollectedForms();

        forms.addCollectedForm(1);
        forms.commitForms();
        assertFalse(forms.canCollectForm(3));

        forms.addCollectedForm(2);
        forms.commitForms();
        assertTrue(forms.canCollectForm(3));
    }

    @Test
    @DisplayName("canCollectForm doesn't accept non-positive formIds")
    void canCollectDoesnAcceptNonPositiveForms() {
        final var forms = new CollectedForms();

        Throwable t =   assertThrows(IllegalArgumentException.class, () -> forms.addCollectedForm(0));
        Throwable u = assertThrows(IllegalArgumentException.class, () -> forms.addCollectedForm(-123));
        assertNotNull(t.getMessage());
        assertNotNull(u.getMessage());
        String msg1 = t.getMessage();
        String msg2 = u.getMessage();
        assertEquals("Form Ids must be greater than zero.",msg1);
        assertEquals("Form Ids must be greater than zero.",msg2);

    }

    @Test
    @DisplayName("allFormsHaveBeenCollected checks for all formIds below the total")
    void allFormsHaveBeenCollectedChecksForFormsBelowTotal() {
        final var forms = new CollectedForms();
        forms.setTotalForms(2);

        assertThrows(IllegalArgumentException.class, () -> forms.addCollectedForm(2));
        assertFalse(forms.allFormsHaveBeenCollected());

        forms.addCollectedForm(1);
        forms.commitForms();
        forms.addCollectedForm(2);
        forms.commitForms();
        
        assertTrue(forms.allFormsHaveBeenCollected());
    }

    @Test
    void formHasBeenCollectedWorks() {
        final var forms = new CollectedForms();

        assertFalse(forms.formHasBeenCollected(1));


        Throwable t =  assertThrows(IllegalArgumentException.class, () -> forms.addCollectedForm(2));
        assertNotNull(t.getMessage());
        String msg = t.getMessage();
        assertEquals("Cannot collect form " + 2 + ".",msg);

        assertFalse(forms.formHasBeenCollected(2));

        forms.addCollectedForm(1);
        forms.commitForms();
        assertTrue(forms.formHasBeenCollected(1));

        forms.addCollectedForm(2);
        forms.commitForms();
        assertTrue(forms.formHasBeenCollected(2));
    }


    @Test
    void cannotCollectFormTwice() {
        final var forms = new CollectedForms();

        forms.addCollectedForm(1);
        forms.commitForms();

        Throwable t =  assertThrows(IllegalArgumentException.class, () -> forms.addCollectedForm(1));
        assertNotNull(t.getMessage());
        String msg = t.getMessage();
        assertEquals("Cannot collect form " + 1 + ".",msg);
    }

    @Test
    void cannotSetDifferentFormTotals() {
        final var forms = new CollectedForms();

        forms.setTotalForms(2);


        Throwable t =  assertThrows(IllegalStateException.class, () -> forms.setTotalForms(3));
        assertNotNull(t.getMessage());
        String msg = t.getMessage();
        assertEquals("The number of totalForms cannot change.",msg);

        forms.setTotalForms(2);
    }
}
