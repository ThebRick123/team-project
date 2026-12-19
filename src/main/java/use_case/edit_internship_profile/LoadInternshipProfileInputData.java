package use_case.edit_internship_profile;

import entity.JobPosting;
import java.util.Objects;

/**
 * Input data for loading an internship profile.
 */
public class LoadInternshipProfileInputData {

    private final String userId;
    private final JobPosting posting;
    private final InternshipProfileMode mode;

    public LoadInternshipProfileInputData(
            String userId,
            JobPosting posting,
            InternshipProfileMode mode) {

        this.userId = userId;
        this.posting = posting;
        this.mode = Objects.requireNonNull(mode);
    }

    String getUserId() {
        return userId;
    }

    JobPosting getPosting() {
        return posting;
    }

    InternshipProfileMode getMode() {
        return mode;
    }
}