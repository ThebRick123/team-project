package app;

import data_access.DemoJobSource;
import data_access.FileProfileDataAccess;
import data_access.FileResumeDataAccess;
import data_access.FileShortlistDataAccessObject;
import data_access.GreenhouseJobSource;
import data_access.JobBoard;
import data_access.JoobleJobSearch;
import data_access.OpenAiResumeTailoringService;
import data_access.PdfBoxResumeTextExtractor;
import java.awt.GraphicsEnvironment;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BiConsumer;
import javax.swing.JFrame;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;
import use_case.common.InternshipClassifier;
import use_case.port.JobFetchResult;
import use_case.port.JobSource;
import use_case.port.JobSourceException;
import view.DesktopLinkOpener;

/** Entry point for the Java 11 Swing internship Finder. */
public final class Main {

  private Main() {}

  /** Starts the Finder, offline demo, or command-line API check. */
  public static void main(String[] args) {
    try {
      start(args);
    } catch (IOException | IllegalArgumentException
        | JobSourceException exception) {
      System.err.println(
          "Finder could not start: " + exception.getMessage());
      System.exit(1);
    }
  }

  private static void start(String[] args)
      throws IOException, JobSourceException {

    boolean demo = false;
    boolean checkApi = false;
    Path config = null;

    for (int index = 0; index < args.length; index++) {
      if ("--demo".equals(args[index])) {
        demo = true;
      } else if ("--check-api".equals(args[index])) {
        checkApi = true;
      } else if ("--boards".equals(args[index])
          && index + 1 < args.length) {
        config = Path.of(args[++index]);
      } else {
        throw new IllegalArgumentException(
            "Usage: java -jar TeamProject-1.0-SNAPSHOT.jar "
                + "[--demo | --boards FILE] [--check-api]");
      }
    }

    if (demo && config != null) {
      throw new IllegalArgumentException(
          "Choose either sample data or a board configuration.");
    }

    JobSource source;
    String sourceLabel;

    if (demo) {
      source = new DemoJobSource();
      sourceLabel = "OFFLINE DEMO - fictional sample listings";
    } else {
      List<JobBoard> boards;

      try (InputStream input =
          config == null
              ? Main.class.getResourceAsStream("/boards.properties")
              : Files.newInputStream(config)) {
        boards = BoardConfiguration.load(input);
      }

      Duration timeout = Duration.ofSeconds(8);

      source =
          new GreenhouseJobSource(
              HttpClient.newBuilder()
                  .connectTimeout(timeout)
                  .build(),
              URI.create(
                  "https://boards-api.greenhouse.io/v1/boards/"),
              boards,
              timeout);

      sourceLabel = "Greenhouse directory: " + boards.size() + " company boards";
    }

    if (checkApi) {
      JobFetchResult result = source.fetch();

      System.out.println(sourceLabel);
      System.out.println(
          "Successful boards: " + result.getSuccessfulSources());
      System.out.println(
          "Unavailable boards: " + result.getFailedBoards());
      System.out.println(
          "Postings: " + result.getJobs().size());
      System.out.println(
          "Internship postings: "
              + result.getJobs().stream()
                  .filter(job ->
                      InternshipClassifier.isInternship(job.getTitle()))
                  .count());
      return;
    }

    if (GraphicsEnvironment.isHeadless()) {
      throw new IllegalArgumentException(
          "A graphical desktop is required to open the Finder.");
    }

    boolean offline = demo;

    SwingUtilities.invokeLater(
        () -> showWindow(source, sourceLabel, offline));
  }

  private static void showWindow(
      JobSource source, String sourceLabel, boolean offline) {

    // Keep local operations ordered and independent of network requests.
    ExecutorService worker = Executors.newSingleThreadExecutor(daemonThreads("local-actions"));
    // Company board and Jooble searches can run independently.
    ExecutorService searchWorker = Executors.newFixedThreadPool(2, daemonThreads("finder-search"));
    // A second thread can rematch a saved profile while a board search is waiting.
    ExecutorService recommendationWorker =
        Executors.newFixedThreadPool(2, daemonThreads("recommendation-search"));

    ApplicationExecutors executors =
        new ApplicationExecutors(
            worker,
            searchWorker,
            recommendationWorker,
            SwingUtilities::invokeLater);

    // Handles slow OpenAI requests independently.
    ExecutorService aiWorker =
        Executors.newSingleThreadExecutor(daemonThreads("resume-tailoring-ai"));
    JFrame window = new JFrame("Internship Finder and Tracker");
    window.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

    Path defaultProfile =
        Path.of(
            System.getProperty("user.home"),
            ".intern-finder",
            "profile.json");

    Path profilePath =
        Path.of(
            System.getProperty(
                "internfinder.profile",
                defaultProfile.toString()));

    FileProfileDataAccess profiles =
        new FileProfileDataAccess(profilePath);

    FileShortlistDataAccessObject shortlist =
        new FileShortlistDataAccessObject(
            profilePath.resolveSibling("shortlist.json"));

    Path resumesPath =
        profilePath.resolveSibling("resumes.json");

    FileResumeDataAccess resumes =
        new FileResumeDataAccess(resumesPath);

    EditInternshipProfileApplication editApplication =
            new EditInternshipProfileApplication(
                    shortlist,
                    resumes,
                    executors.getLocalWorker(),
                    executors.getUi());

    DesktopLinkOpener links = new DesktopLinkOpener();

    // Assemble the AI resume tailoring use case.
    TailorResumeApplication tailoring =
        new TailorResumeApplication(
            profiles,
            shortlist,
            resumes,
            new PdfBoxResumeTextExtractor(),
            new OpenAiResumeTailoringService(),
            aiWorker,
            SwingUtilities::invokeLater);

    // The launcher needs the tabs, which do not exist yet.
    AtomicReference<TailorResumeDialogLauncher> launcherRef =
        new AtomicReference<>();

    BiConsumer<String, String> onTailor =
        (postingId, postingTitle) -> {
          TailorResumeDialogLauncher launcher =
              launcherRef.get();

          if (launcher != null) {
            launcher.accept(postingId, postingTitle);
          }
        };

    JTabbedPane tabs;

    if (offline) {
      tabs =
          ProfileApplication.createTabs(
              source,
              profiles,
              executors,
              links,
              sourceLabel,
              shortlist,
              resumes,
              shortlist,
              onTailor,
              editApplication);
    } else {
      tabs =
          ProfileApplication.createLiveTabs(
              source,
              profiles,
              executors,
              links,
              sourceLabel,
              Optional.ofNullable(
                  System.getenv("JOOBLE_API_KEY"))
                  .filter(key -> !key.isBlank())
                  .map(JoobleJobSearch::new),
              shortlist,
              resumes,
              shortlist,
              onTailor,
              editApplication);
    }

    // Preserve the existing Resumes tab.
    ResumeApplication.addResumesTab(
        tabs, profiles, resumesPath);

    // Connect the tailoring dialog to the completed tab pane.
    launcherRef.set(
        new TailorResumeDialogLauncher(
            tabs,
            profiles,
            resumes,
            tailoring,
            worker,
            SwingUtilities::invokeLater));

    window.add(tabs);

    // Cancel network requests and allow pending local writes to finish.
    window.addWindowListener(
        new WindowAdapter() {
          @Override
          public void windowClosed(WindowEvent event) {
            searchWorker.shutdownNow();
            recommendationWorker.shutdownNow();
            aiWorker.shutdownNow();
            worker.shutdown();
          }
        });

    window.pack();
    window.setLocationRelativeTo(null);
    window.setVisible(true);
  }

  private static ThreadFactory daemonThreads(String name) {
    return task -> {
      Thread thread = new Thread(task, name);
      thread.setDaemon(true);
      return thread;
    };
  }
}
