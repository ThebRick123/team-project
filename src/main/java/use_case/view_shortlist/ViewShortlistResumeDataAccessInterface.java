package use_case.view_shortlist;

import entity.Resume;
import java.util.List;

public interface ViewShortlistResumeDataAccessInterface {

    List<Resume> findAllByOwner(String ownerId);
}