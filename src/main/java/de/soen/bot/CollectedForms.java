package de.soen.bot;

import java.util.HashSet;
import java.util.Optional;

public class CollectedForms {
    private Optional<Integer> totalForms = Optional.empty();
    private HashSet<Integer> collectedForms = new HashSet<>();
    private HashSet<Integer> uncommitedForms = new HashSet<>();

    public void setTotalForms(int totalForms) {
        if (this.totalForms.isPresent() && this.totalForms.get() != totalForms)
            throw new IllegalStateException("The number of totalForms cannot change.");
        
        this.totalForms = Optional.of(totalForms);
    }

    public boolean formHasBeenCollected(int form) {
        return this.collectedForms.contains(form);
    }

    public boolean canCollectForm(int form) {
        // No form can be collected twice.
        if (this.collectedForms.contains(form)) return false;

        // The forms need to be collected in order.
        for (int i = 1; i < form; i++) {
            if (!this.collectedForms.contains(i)) return false;
        }
        
        return true;
    }

    public void addCollectedForm(int form) {
        if (form <= 0) throw new IllegalArgumentException("Form Ids must be greater than zero.");
        if (!canCollectForm(form)) throw new IllegalArgumentException("Cannot collect form " + form + ".");
        this.uncommitedForms.add(form);
    }

    public boolean allFormsHaveBeenCollected() {
        return this.totalForms
            .map(totalForms -> totalForms == this.collectedForms.size())
            .orElse(false);
    }

    public void commitForms() {
        for (var form : this.uncommitedForms) {
            this.collectedForms.add(form);
        }
        this.uncommitedForms.clear();
    }
}
