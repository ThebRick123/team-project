package use_case.view_shortlist;

import entity.InternshipProfile;
import entity.Resume;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Output data containing retrieved shortlisted profiles. */
public final class ViewShortlistOutputData {
  private final List<InternshipProfile> profiles;
  private final Map<String, Resume> resumesById;

  /**
   * Constructs output data for a successfully retrieved shortlist.
   *
   * @param profiles the user's saved internship profiles
   */
  public ViewShortlistOutputData(List<InternshipProfile> profiles) {
    this(profiles, Map.of());
  }

  public ViewShortlistOutputData(
          List<InternshipProfile> profiles,
          Map<String, Resume> resumesById) {

    this.profiles = List.copyOf(
            Objects.requireNonNull(profiles));

    this.resumesById = Map.copyOf(resumesById);
  }

  public List<InternshipProfile> getProfiles() {
    return profiles;
  }

  public Resume getAttachedResume(String attachmentId) {
    if (attachmentId == null) {
      return null;
    }

    return resumesById.get(attachmentId);
  }
}