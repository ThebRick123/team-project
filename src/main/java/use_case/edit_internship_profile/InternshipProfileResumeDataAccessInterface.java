package use_case.edit_internship_profile;

import entity.Resume;

import java.util.List;
import java.util.Optional;

public interface InternshipProfileResumeDataAccessInterface {
    Optional<Resume> findById(String resumeId);
    List<Resume> findAllByOwner(String ownerId);
}