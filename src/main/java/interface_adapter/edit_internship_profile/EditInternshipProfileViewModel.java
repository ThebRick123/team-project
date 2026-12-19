package interface_adapter.edit_internship_profile;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.Objects;

/**
 * View model for the Edit Internship Profile use case.
 */
public class EditInternshipProfileViewModel {

    public static final String STATE_PROPERTY = "state";

    private final PropertyChangeSupport support =
            new PropertyChangeSupport(this);

    private EditInternshipProfileState state =
            new EditInternshipProfileState();

    public EditInternshipProfileState getState() {
        return state;
    }

    public void setState(EditInternshipProfileState state) {
        this.state = Objects.requireNonNull(state);
        support.firePropertyChange(STATE_PROPERTY, null, state);
    }

    public void addPropertyChangeListener(
            PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }

    public void removePropertyChangeListener(
            PropertyChangeListener listener) {
        support.removePropertyChangeListener(listener);
    }
}