package data_access;

import entity.InternshipProfile;
import entity.JobPosting;

import java.time.LocalDateTime;

import org.json.JSONObject;

/**
 * Converts internship profiles to and from JSON for local persistence.
 */
final class InternshipProfileJsonMapper {

    private InternshipProfileJsonMapper() {
    }

    /**
     * Converts an internship profile into a JSON object.
     *
     * @param profile the internship profile to convert
     * @return the JSON representation
     */
    static JSONObject toJson(InternshipProfile profile) {
        return new JSONObject()
                .put("job",
                        SavedJobPostingJsonMapper.toJson(profile.getJob()))
                .put("applied", profile.isApplied())
                .put("attachmentId",
                        profile.getAttachmentId() == null
                                ? JSONObject.NULL
                                : profile.getAttachmentId())
                .put("deadline",
                        profile.getDeadline() == null
                                ? JSONObject.NULL
                                : profile.getDeadline().toString());
    }

    /**
     * Reconstructs an internship profile from JSON.
     *
     * @param json the saved internship profile data
     * @return the reconstructed internship profile
     */
    static InternshipProfile fromJson(JSONObject json) {

        // Support postings saved before UC14 was introduced.
        if (!json.has("job")) {
            JobPosting job = SavedJobPostingJsonMapper.fromJson(json);

            return new InternshipProfile.InternshipProfileBuilder(job)
                    .build();
        }

        JobPosting job = SavedJobPostingJsonMapper.fromJson(
                json.getJSONObject("job"));

        InternshipProfile.InternshipProfileBuilder builder =
                new InternshipProfile.InternshipProfileBuilder(job)
                        .applied(json.getBoolean("applied"));

        if (!json.isNull("attachmentId")) {
            builder.attachmentId(json.getString("attachmentId"));
        }

        if (!json.isNull("deadline")) {
            builder.deadline(
                    LocalDateTime.parse(json.getString("deadline")));
        }

        return builder.build();
    }
}