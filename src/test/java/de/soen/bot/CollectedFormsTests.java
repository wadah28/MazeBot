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
        assertFalse(forms.allFormsHaveBeenCollected());

        forms.setTotalForms(2);
        assertFalse(forms.allFormsHaveBeenCollected());
        
        forms.addCollectedForm(2);
        assertTrue(forms.allFormsHaveBeenCollected());
    }

    @Test
    @DisplayName("canCollectForm(form) starts counting at 1")
    void canCollectFormStartsCountingAtOne() {
        final var forms = new CollectedForms();

        forms.addCollectedForm(1);
        assertFalse(forms.canCollectForm(3));

        forms.addCollectedForm(2);
        assertTrue(forms.canCollectForm(3));
    }

    @Test
    @DisplayName("canCollectForm doesn't accept non-positive formIds")
    void canCollectDoesnAcceptNonPositiveForms() {
        final var forms = new CollectedForms();
        assertThrows(IllegalArgumentException.class, () -> forms.addCollectedForm(0));
        assertThrows(IllegalArgumentException.class, () -> forms.addCollectedForm(-123));
    }

    @Test
    @DisplayName("allFormsHaveBeenCollected checks for all formIds below the total")
    void allFormsHaveBeenCollectedChecksForFormsBelowTotal() {
        final var forms = new CollectedForms();
        forms.setTotalForms(2);

        assertThrows(IllegalArgumentException.class, () -> forms.addCollectedForm(2));
        assertFalse(forms.allFormsHaveBeenCollected());

        forms.addCollectedForm(1);
        forms.addCollectedForm(2);
        
        assertTrue(forms.allFormsHaveBeenCollected());
    }

    @Test
    void formHasBeenCollectedWorks() {
        final var forms = new CollectedForms();

        assertFalse(forms.formHasBeenCollected(1));

        assertThrows(IllegalArgumentException.class, () -> forms.addCollectedForm(2));
        assertFalse(forms.formHasBeenCollected(2));

        forms.addCollectedForm(1);
        assertTrue(forms.formHasBeenCollected(1));

        forms.addCollectedForm(2);
        assertTrue(forms.formHasBeenCollected(2));
    }

    @Test
    void cannotCollectFormTwice() {
        final var forms = new CollectedForms();

        forms.addCollectedForm(1);
        assertThrows(IllegalArgumentException.class, () -> forms.addCollectedForm(1));
    }

    @Test
    void cannotSetDifferentFormTotals() {
        final var forms = new CollectedForms();

        forms.setTotalForms(2);
        assertThrows(IllegalStateException.class, () -> forms.setTotalForms(3));
        
        forms.setTotalForms(2);
    }
}
