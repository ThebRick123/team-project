package data_access;

import entity.Resume;
import entity.User;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.channels.OverlappingFileLockException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import use_case.ai_resume_tailor.TailorResumeDataAccessInterface;
import use_case.resume.create_resume.CreateResumeDataAccessInterface;
import use_case.resume.delete_resume.DeleteResumeDataAccessInterface;
import use_case.resume.import_resume.ImportResumeDataAccessInterface;
import use_case.resume.view_resume.ViewResumeDataAccessInterface;
import use_case.edit_internship_profile.InternshipProfileResumeDataAccessInterface;
import use_case.view_shortlist.ViewShortlistResumeDataAccessInterface;

/** Stores every saved resume as one UTF-8 JSON array, using whole-file replacement. */
public final class FileResumeDataAccess
    implements CreateResumeDataAccessInterface,
        ImportResumeDataAccessInterface,
        DeleteResumeDataAccessInterface,
        ViewResumeDataAccessInterface,
        TailorResumeDataAccessInterface,
        InternshipProfileResumeDataAccessInterface,
        ViewShortlistResumeDataAccessInterface
{
  private final Path path;

  /** Uses the supplied file, creating its parent directory on the first save. */
  public FileResumeDataAccess(Path path) {
    this.path = path.toAbsolutePath().normalize();
  }

  @Override
  public void save(Resume resume) {
    withLock(() -> {
      List<Resume> resumes = new ArrayList<>(readAll());
      resumes.removeIf(existing -> existing.getId().equals(resume.getId()));
      resumes.add(resume);
      replaceFile(resumes);
    });
  }

  @Override
  public Optional<Resume> findById(String id) {
    for (Resume resume : readAll()) {
      if (resume.getId().equals(id)) {
        return Optional.of(resume);
      }
    }
    return Optional.empty();
  }

  @Override
  public List<Resume> findAllByOwner(String ownerId) {
    List<Resume> owned = new ArrayList<>();
    for (Resume resume : readAll()) {
      if (resume.getOwner().getUserId().equals(ownerId)) {
        owned.add(resume);
      }
    }
    return owned;
  }

  @Override
  public void delete(String id) {
    withLock(() -> {
      List<Resume> resumes = new ArrayList<>(readAll());
      resumes.removeIf(existing -> existing.getId().equals(id));
      replaceFile(resumes);
    });
  }

  private interface LockedWrite {
    void run() throws IOException;
  }

  private void withLock(LockedWrite write) {
    try {
      Files.createDirectories(path.getParent());
      Path lockPath = path.resolveSibling(path.getFileName() + ".lock");
      try (FileChannel channel =
               FileChannel.open(lockPath, StandardOpenOption.CREATE, StandardOpenOption.WRITE);
           FileLock lock = channel.tryLock()) {
        if (lock == null) {
          throw new ResumeStorageException("Another copy of the app is saving. Try again.");
        }
        write.run();
      }
    } catch (OverlappingFileLockException exception) {
      throw new ResumeStorageException("Another save is in progress. Try again.", exception);
    } catch (IOException | SecurityException | JSONException exception) {
      throw new ResumeStorageException(
          "Could not save the resume. Check file access and retry.", exception);
    }
  }

  private List<Resume> readAll() {
    try {
      JSONArray array = new JSONArray(Files.readString(path));
      List<Resume> resumes = new ArrayList<>();
      Set<String> ids = new HashSet<>();
      for (int index = 0; index < array.length(); index++) {
        Resume resume = toResume(array.getJSONObject(index));
        // A repeated id would make View and Delete act on the wrong resume. (Blank ids are
        // already rejected by the Resume entity.)
        if (!ids.add(resume.getId())) {
          throw new IllegalArgumentException("Duplicate resume id: " + resume.getId());
        }
        resumes.add(resume);
      }
      return resumes;
    } catch (NoSuchFileException absent) {
      return new ArrayList<>();
    } catch (IOException | JSONException | IllegalArgumentException | DateTimeException
        | SecurityException exception) {
      throw new ResumeStorageException(
          "Could not read the saved resumes. Check the file and retry.", exception);
    }
  }

  private static Resume toResume(JSONObject json) {
    User owner =
        new User(
            json.getString("ownerId"), json.getString("ownerName"), json.getString("ownerEmail"));
    byte[] pdf = Base64.getDecoder().decode(json.getString("pdf"));
    return new Resume(
        json.getString("id"), owner, json.getString("name"),
        LocalDate.parse(json.getString("date")), pdf);
  }

  private void replaceFile(List<Resume> resumes) throws IOException {
    JSONArray array = new JSONArray();
    for (Resume resume : resumes) {
      User owner = resume.getOwner();
      array.put(
          new JSONObject()
              .put("id", resume.getId())
              .put("ownerId", owner.getUserId())
              .put("ownerName", owner.getName())
              .put("ownerEmail", owner.getEmail())
              .put("name", resume.getName())
              .put("date", resume.getDate().toString())
              .put("pdf", Base64.getEncoder().encodeToString(resume.getPdf())));
    }
    Path temporary = Files.createTempFile(path.getParent(), ".resumes-", ".tmp");
    try {
      Files.writeString(temporary, array.toString(2));
      Files.move(
          temporary, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
    } finally {
      Files.deleteIfExists(temporary);
    }
  }
}