package use_case.edit_internship_profile;

/**
 * Output boundary for the Edit Internship Profile use case.
 */
public interface EditInternshipProfileOutputBoundary {

    /**
     * Prepares the editor with the loaded profile attributes.
     *
     * @param outputData the loaded profile information
     */
    void prepareLoadSuccessView(
            EditInternshipProfileOutputData outputData);

    /**
     * Prepares the success response after saving a profile.
     *
     * @param outputData the saved profile information
     */
    void prepareSaveSuccessView(
            EditInternshipProfileOutputData outputData);

    /**
     * Prepares a failure response.
     *
     * @param errorMessage the reason for the failure
     */
    void prepareFailView(String errorMessage);
}