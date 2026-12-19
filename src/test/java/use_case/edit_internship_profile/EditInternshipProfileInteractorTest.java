package use_case.edit_internship_profile;

import entity.InternshipProfile;
import entity.JobPosting;
import entity.Resume;
import entity.User;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.stream.Collectors;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;




class EditInternshipProfileInteractorTest {

    private static final String USER_ID = "user1";

    private final FakeDataAccess dataAccess =
            new FakeDataAccess();

    private final FakeResumeDataAccess resumeDataAccess =
            new FakeResumeDataAccess();

    private final RecordingOutput output =
            new RecordingOutput();

    private final EditInternshipProfileInteractor interactor =
            new EditInternshipProfileInteractor(
                    dataAccess,
                    resumeDataAccess,
                    output);

    private static JobPosting createPosting() {
        return new JobPosting.Builder(
                "greenhouse", "example", "101")
                .title("Software Engineering Intern")
                .company("Example Company")
                .applicationUrl("https://example.com/jobs/101")
                .build();
    }

    private static final class FakeDataAccess
            implements EditInternshipProfileDataAccessInterface {
        private boolean storageFailure;

        private final Map<String, Map<String, InternshipProfile>>
                profiles = new HashMap<>();

        private Map<String, InternshipProfile> profilesFor(
                String userId) {

            if (storageFailure) {
                throw new IllegalStateException(
                        "Storage unavailable.");
            }

            return profiles.computeIfAbsent(
                    userId, id -> new HashMap<>());
        }

        @Override
        public Optional<InternshipProfile> findProfile(
                String userId, String postingId) {

            return Optional.ofNullable(
                    profilesFor(userId).get(postingId));
        }

        @Override
        public boolean saveProfileIfAbsent(
                String userId, InternshipProfile profile) {

            return profilesFor(userId).putIfAbsent(
                    profile.getJob().getStableId(),
                    profile) == null;
        }

        @Override
        public boolean updateProfileIfPresent(
                String userId, InternshipProfile profile) {

            return profilesFor(userId).replace(
                    profile.getJob().getStableId(),
                    profile) != null;
        }
    }

    private static final class FakeResumeDataAccess
            implements InternshipProfileResumeDataAccessInterface {

        private final Map<String, Resume> resumes =
                new HashMap<>();

        public void addResume(Resume resume) {
            resumes.put(resume.getId(), resume);
        }

        @Override
        public Optional<Resume> findById(String resumeId) {
            return Optional.ofNullable(resumes.get(resumeId));
        }

        @Override
        public List<Resume> findAllByOwner(String ownerId) {
            return resumes.values().stream()
                    .filter(resume -> resume.getOwner()
                            .getUserId().equals(ownerId))
                    .collect(Collectors.toList());
        }
    }

    private static final class RecordingOutput
            implements EditInternshipProfileOutputBoundary {

        private EditInternshipProfileOutputData loadSuccess;
        private EditInternshipProfileOutputData saveSuccess;
        private String error;

        @Override
        public void prepareLoadSuccessView(
                EditInternshipProfileOutputData outputData) {

            loadSuccess = outputData;
        }

        @Override
        public void prepareSaveSuccessView(
                EditInternshipProfileOutputData outputData) {

            saveSuccess = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            error = errorMessage;
        }
    }

    @Test
    void testLoadCreateProfile() {
        JobPosting posting = createPosting();

        interactor.loadProfile(
                new LoadInternshipProfileInputData(
                        USER_ID,
                        posting,
                        InternshipProfileMode.CREATE));

        Assertions.assertNotNull(output.loadSuccess);
        Assertions.assertNull(output.error);

        Assertions.assertEquals(
                posting.getStableId(),
                output.loadSuccess.getPostingId());

        Assertions.assertFalse(output.loadSuccess.isApplied());
        Assertions.assertNull(output.loadSuccess.getDeadline());
        Assertions.assertNull(output.loadSuccess.getAttachmentId());

        Assertions.assertTrue(
                dataAccess.findProfile(
                        USER_ID,
                        posting.getStableId()).isEmpty());

        Assertions.assertNull(output.saveSuccess);
    }

    @Test
    void testLoadCreateProfileRejectsDuplicate() {

        InternshipProfile existing =
                new InternshipProfile.InternshipProfileBuilder(
                        createPosting()).build();

        dataAccess.saveProfileIfAbsent(USER_ID, existing);

        interactor.loadProfile(
                new LoadInternshipProfileInputData(
                        USER_ID,
                        createPosting(),
                        InternshipProfileMode.CREATE));

        Assertions.assertNull(output.loadSuccess);
        Assertions.assertNull(output.saveSuccess);

        Assertions.assertEquals(
                "This job posting is already saved.",
                output.error);
    }

    @Test
    void testLoadEditProfile() {

        JobPosting posting = createPosting();

        LocalDateTime deadline =
                LocalDateTime.of(2027, 1, 15, 23, 59);

        InternshipProfile existing =
                new InternshipProfile.InternshipProfileBuilder(posting)
                        .applied(true)
                        .deadline(deadline)
                        .build();

        dataAccess.saveProfileIfAbsent(USER_ID, existing);

        interactor.loadProfile(
                new LoadInternshipProfileInputData(
                        USER_ID,
                        posting,
                        InternshipProfileMode.EDIT));

        Assertions.assertNotNull(output.loadSuccess);
        Assertions.assertNull(output.error);
        Assertions.assertNull(output.saveSuccess);

        Assertions.assertEquals(
                posting.getStableId(),
                output.loadSuccess.getPostingId());

        Assertions.assertTrue(output.loadSuccess.isApplied());

        Assertions.assertEquals(
                deadline,
                output.loadSuccess.getDeadline());
    }

    @Test
    void testLoadEditProfileRejectsMissingProfile() {

        interactor.loadProfile(
                new LoadInternshipProfileInputData(
                        USER_ID,
                        createPosting(),
                        InternshipProfileMode.EDIT));

        Assertions.assertNull(output.loadSuccess);
        Assertions.assertNull(output.saveSuccess);

        Assertions.assertEquals(
                "This job posting is no longer in your shortlist.",
                output.error);
    }

    @Test
    void testSaveCreateProfile() {

        JobPosting posting = createPosting();

        LocalDateTime deadline =
                LocalDateTime.of(2027, 1, 15, 23, 59);

        interactor.saveProfile(
                new EditInternshipProfileInputData(
                        USER_ID,
                        posting,
                        true,
                        null,
                        deadline,
                        InternshipProfileMode.CREATE));

        Assertions.assertNotNull(output.saveSuccess);
        Assertions.assertNull(output.error);

        InternshipProfile saved =
                dataAccess.findProfile(
                        USER_ID,
                        posting.getStableId()).orElseThrow();

        Assertions.assertTrue(saved.isApplied());
        Assertions.assertEquals(deadline, saved.getDeadline());
        Assertions.assertNull(saved.getAttachmentId());

        Assertions.assertEquals(
                deadline, output.saveSuccess.getDeadline());
    }

    @Test
    void testSaveCreateRejectsDuplicate() {

        JobPosting posting = createPosting();

        InternshipProfile existing =
                new InternshipProfile.InternshipProfileBuilder(posting)
                        .build();

        dataAccess.saveProfileIfAbsent(USER_ID, existing);

        interactor.saveProfile(
                new EditInternshipProfileInputData(
                        USER_ID,
                        createPosting(),
                        true,
                        null,
                        LocalDateTime.of(2027, 1, 15, 23, 59),
                        InternshipProfileMode.CREATE));

        Assertions.assertNull(output.saveSuccess);

        Assertions.assertEquals(
                "This job posting is already saved.",
                output.error);

        InternshipProfile saved =
                dataAccess.findProfile(
                        USER_ID,
                        posting.getStableId()).orElseThrow();

        Assertions.assertFalse(saved.isApplied());
        Assertions.assertNull(saved.getDeadline());
    }

    @Test
    void testSaveEditProfile() {

        JobPosting posting = createPosting();

        InternshipProfile existing =
                new InternshipProfile.InternshipProfileBuilder(posting)
                        .applied(false)
                        .build();

        dataAccess.saveProfileIfAbsent(USER_ID, existing);

        LocalDateTime newDeadline =
                LocalDateTime.of(2027, 2, 20, 17, 0);

        interactor.saveProfile(
                new EditInternshipProfileInputData(
                        USER_ID,
                        posting,
                        true,
                        null,
                        newDeadline,
                        InternshipProfileMode.EDIT));

        Assertions.assertNotNull(output.saveSuccess);
        Assertions.assertNull(output.error);

        InternshipProfile updated =
                dataAccess.findProfile(
                        USER_ID,
                        posting.getStableId()).orElseThrow();

        Assertions.assertTrue(updated.isApplied());

        Assertions.assertEquals(
                newDeadline, updated.getDeadline());
    }

    @Test
    void testSaveEditRejectsMissingProfile() {

        JobPosting posting = createPosting();

        interactor.saveProfile(
                new EditInternshipProfileInputData(
                        USER_ID,
                        posting,
                        true,
                        null,
                        null,
                        InternshipProfileMode.EDIT));

        Assertions.assertNull(output.saveSuccess);

        Assertions.assertEquals(
                "This job posting is no longer in your shortlist.",
                output.error);

        Assertions.assertTrue(
                dataAccess.findProfile(
                        USER_ID,
                        posting.getStableId()).isEmpty());
    }

    private static Resume createResume(
            String resumeId, String ownerId) {

        return new Resume(
                resumeId,
                new User(ownerId, "Test User", ""),
                "Test Resume",
                LocalDate.of(2026, 12, 18),
                new byte[] {1, 2, 3});
    }

    @Test
    void testLoadAvailableResumes() {

        Resume ownResume = createResume("r1", USER_ID);
        Resume otherResume = createResume("r2", "user2");

        resumeDataAccess.addResume(ownResume);
        resumeDataAccess.addResume(otherResume);

        interactor.loadProfile(
                new LoadInternshipProfileInputData(
                        USER_ID,
                        createPosting(),
                        InternshipProfileMode.CREATE));

        Assertions.assertNotNull(output.loadSuccess);
        Assertions.assertNull(output.error);

        Assertions.assertEquals(
                List.of(ownResume),
                output.loadSuccess.getAvailableResumes());
    }

    @Test
    void testSaveProfileWithResume() {

        JobPosting posting = createPosting();

        Resume resume = createResume("r1", USER_ID);
        resumeDataAccess.addResume(resume);

        interactor.saveProfile(
                new EditInternshipProfileInputData(
                        USER_ID,
                        posting,
                        false,
                        resume.getId(),
                        null,
                        InternshipProfileMode.CREATE));

        Assertions.assertNotNull(output.saveSuccess);
        Assertions.assertNull(output.error);

        InternshipProfile saved =
                dataAccess.findProfile(
                        USER_ID,
                        posting.getStableId()).orElseThrow();

        Assertions.assertEquals(
                resume.getId(), saved.getAttachmentId());

        Assertions.assertEquals(
                resume.getId(),
                output.saveSuccess.getAttachmentId());
    }

    @Test
    void testRemoveResumeAttachment() {

        JobPosting posting = createPosting();

        resumeDataAccess.addResume(createResume("r1", USER_ID));

        InternshipProfile existing =
                new InternshipProfile.InternshipProfileBuilder(posting)
                        .attachmentId("r1")
                        .build();

        dataAccess.saveProfileIfAbsent(USER_ID, existing);

        interactor.saveProfile(
                new EditInternshipProfileInputData(
                        USER_ID,
                        posting,
                        false,
                        null,
                        null,
                        InternshipProfileMode.EDIT));

        Assertions.assertNotNull(output.saveSuccess);
        Assertions.assertNull(output.error);

        InternshipProfile updated =
                dataAccess.findProfile(
                        USER_ID,
                        posting.getStableId()).orElseThrow();

        Assertions.assertNull(updated.getAttachmentId());
        Assertions.assertNull(output.saveSuccess.getAttachmentId());
    }

    @Test
    void testRejectMissingResume() {

        JobPosting posting = createPosting();

        interactor.saveProfile(
                new EditInternshipProfileInputData(
                        USER_ID,
                        posting,
                        false,
                        "missing-resume",
                        null,
                        InternshipProfileMode.CREATE));

        Assertions.assertNull(output.saveSuccess);

        Assertions.assertEquals(
                "The selected resume is unavailable.",
                output.error);

        Assertions.assertTrue(
                dataAccess.findProfile(
                        USER_ID,
                        posting.getStableId()).isEmpty());
    }

    @Test
    void testRejectOtherUsersResume() {

        JobPosting posting = createPosting();

        resumeDataAccess.addResume(
                createResume("r1", "user2"));

        interactor.saveProfile(
                new EditInternshipProfileInputData(
                        USER_ID,
                        posting,
                        false,
                        "r1",
                        null,
                        InternshipProfileMode.CREATE));

        Assertions.assertNull(output.saveSuccess);

        Assertions.assertEquals(
                "The selected resume is unavailable.",
                output.error);

        Assertions.assertTrue(
                dataAccess.findProfile(
                        USER_ID,
                        posting.getStableId()).isEmpty());
    }

    @Test
    void testLoadProfileWithMissingAttachment() {

        JobPosting posting = createPosting();

        InternshipProfile existing =
                new InternshipProfile.InternshipProfileBuilder(posting)
                        .attachmentId("deleted-resume")
                        .build();

        dataAccess.saveProfileIfAbsent(USER_ID, existing);

        interactor.loadProfile(
                new LoadInternshipProfileInputData(
                        USER_ID,
                        posting,
                        InternshipProfileMode.EDIT));

        Assertions.assertNotNull(output.loadSuccess);
        Assertions.assertNull(output.error);

        Assertions.assertNull(
                output.loadSuccess.getAttachmentId());

        Assertions.assertEquals(
                "deleted-resume",
                dataAccess.findProfile(
                                USER_ID,
                                posting.getStableId())
                        .orElseThrow()
                        .getAttachmentId());
    }

    private static Stream<Arguments> invalidLoadInputs() {

        return Stream.of(
                Arguments.of((Object) null),

                Arguments.of(new LoadInternshipProfileInputData(
                        null,
                        createPosting(),
                        InternshipProfileMode.CREATE)),

                Arguments.of(new LoadInternshipProfileInputData(
                        "   ",
                        createPosting(),
                        InternshipProfileMode.CREATE)),

                Arguments.of(new LoadInternshipProfileInputData(
                        USER_ID,
                        null,
                        InternshipProfileMode.CREATE))
        );
    }

    @ParameterizedTest
    @MethodSource("invalidLoadInputs")
    void testInvalidLoadInput(LoadInternshipProfileInputData input) {

        interactor.loadProfile(input);

        Assertions.assertNull(output.loadSuccess);
        Assertions.assertNull(output.saveSuccess);

        Assertions.assertEquals(
                "Invalid user or job posting.",
                output.error);

        Assertions.assertTrue(dataAccess.profiles.isEmpty());
    }

    private static Stream<Arguments> invalidSaveInputs() {

        return Stream.of(
                Arguments.of((Object) null),

                Arguments.of(new EditInternshipProfileInputData(
                        null, createPosting(), false, null, null,
                        InternshipProfileMode.CREATE)),

                Arguments.of(new EditInternshipProfileInputData(
                        "   ", createPosting(), false, null, null,
                        InternshipProfileMode.CREATE)),

                Arguments.of(new EditInternshipProfileInputData(
                        USER_ID, null, false, null, null,
                        InternshipProfileMode.CREATE))
        );
    }

    @ParameterizedTest
    @MethodSource("invalidSaveInputs")
    void testInvalidSaveInput(EditInternshipProfileInputData input) {

        interactor.saveProfile(input);

        Assertions.assertNull(output.saveSuccess);

        Assertions.assertEquals(
                "Invalid user or job posting.",
                output.error);

        Assertions.assertTrue(dataAccess.profiles.isEmpty());
    }

    @Test
    void testLoadStorageFailure() {

        dataAccess.storageFailure = true;

        interactor.loadProfile(
                new LoadInternshipProfileInputData(
                        USER_ID,
                        createPosting(),
                        InternshipProfileMode.CREATE));

        Assertions.assertNull(output.loadSuccess);

        Assertions.assertEquals(
                "The internship profile could not be loaded.",
                output.error);
    }

    @Test
    void testCreateStorageFailure() {

        dataAccess.storageFailure = true;

        interactor.saveProfile(
                new EditInternshipProfileInputData(
                        USER_ID,
                        createPosting(),
                        false,
                        null,
                        null,
                        InternshipProfileMode.CREATE));

        Assertions.assertNull(output.saveSuccess);

        Assertions.assertEquals(
                "The internship profile could not be saved.",
                output.error);
    }

    @Test
    void testEditStorageFailure() {

        JobPosting posting = createPosting();

        InternshipProfile existing =
                new InternshipProfile.InternshipProfileBuilder(posting)
                        .build();

        dataAccess.saveProfileIfAbsent(USER_ID, existing);

        dataAccess.storageFailure = true;

        interactor.saveProfile(
                new EditInternshipProfileInputData(
                        USER_ID,
                        posting,
                        true,
                        null,
                        null,
                        InternshipProfileMode.EDIT));

        Assertions.assertNull(output.saveSuccess);

        Assertions.assertEquals(
                "The internship profile could not be saved.",
                output.error);

        dataAccess.storageFailure = false;

        InternshipProfile saved =
                dataAccess.findProfile(
                        USER_ID,
                        posting.getStableId()).orElseThrow();

        Assertions.assertFalse(saved.isApplied());
    }
}