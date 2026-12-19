package entity;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Represents a user's shortlist of saved job postings.
 */
public final class Shortlist {

  private final String userId;
  private final List<InternshipProfile> postings;

  /**
   * Creates an empty shortlist for a user.
   *
   * @param userId the identifier of the user
   */
  public Shortlist(String userId) {
    if (userId == null || userId.isBlank()) {
      throw new IllegalArgumentException("User ID must not be blank.");
    }
    this.userId = userId;
    this.postings = new ArrayList<>();
  }

  /**
   * Returns the owner of this shortlist.
   *
   * @return the user identifier
   */
  public String getUserId() {
    return userId;
  }

  /**
   * Adds a posting if it is not already saved.
   *
   * @param posting the job posting to add
   * @return true if added, false if already present
   */
  public boolean addPosting(JobPosting posting) {
    Objects.requireNonNull(posting, "Posting must not be null.");
    if (containsPosting(posting.getStableId())) {
      return false;
    }
    InternshipProfile profile =
            new InternshipProfile.InternshipProfileBuilder(posting)
                    .build();

    postings.add(profile);
    return true;
  }


  public boolean addPosting(InternshipProfile profile) {
    Objects.requireNonNull(profile);

    if (containsPosting(profile.getJob().getStableId())) {
      return false;
    }

    postings.add(profile);
    return true;
  }

  /**
   * Retrieves a saved internship profile by its posting's stable identifier.
   *
   * @param stableId the stable identifier of the posting
   * @return the internship profile, or null if not found
   */
  public InternshipProfile getProfile(String stableId) {
    Objects.requireNonNull(stableId, "Stable ID must not be null.");

    for (InternshipProfile profile : postings) {
      if (profile.getJob().getStableId().equals(stableId)) {
        return profile;
      }
    }

    return null;
  }

  /**
   * Removes a saved posting by its stable identifier.
   *
   * @param stableId the stable identifier of the posting
   * @return true if removed, false if the posting was not found
   */
  public boolean removePosting(String stableId) {
    Objects.requireNonNull(stableId, "Stable ID must not be null.");

    for (int i = 0; i < postings.size(); i++) {
      if (postings.get(i).getJob().getStableId().equals(stableId)) {
        postings.remove(i);
        return true;
      }
    }

    return false;
  }

  /**
   * Checks whether a posting is already saved.
   *
   * @param stableId the stable identifier of the posting
   * @return true if the posting is present
   */
  public boolean containsPosting(String stableId) {
    return getProfile(stableId) != null;
  }

  /**
   * Returns an unmodifiable snapshot of the list of saved profiles.
   * The individual internship profiles remain mutable.
   *
   * @return the saved internship profiles
   */
  public List<InternshipProfile> getPostings() {
    return List.copyOf(postings);
  }
}