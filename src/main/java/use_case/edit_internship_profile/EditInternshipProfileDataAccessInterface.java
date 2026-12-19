package use_case.edit_internship_profile;

import entity.InternshipProfile;
import java.util.Optional;

/**
 * Data access interface for creating and editing
 * internship profiles.
 */
public interface EditInternshipProfileDataAccessInterface {

    Optional<InternshipProfile> findProfile(
            String userId, String postingId);

    /**
     * Saves the profile only if its posting is absent
     * from the user's shortlist.
     *
     * @return whether the profile was saved
     */
    boolean saveProfileIfAbsent(
            String userId, InternshipProfile profile);

    /**
     * Updates the profile only if its posting is present
     * in the user's shortlist.
     *
     * @return whether the profile was updated
     */
    boolean updateProfileIfPresent(
            String userId, InternshipProfile profile);
}