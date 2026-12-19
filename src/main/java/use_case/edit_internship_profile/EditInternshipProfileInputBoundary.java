package use_case.edit_internship_profile;

public interface EditInternshipProfileInputBoundary {
    void loadProfile(LoadInternshipProfileInputData inputData);

    void saveProfile(EditInternshipProfileInputData inputData);
}
