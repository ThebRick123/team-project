package app;

import interface_adapter.UiTasks;
import interface_adapter.add_to_shortlist.AddToShortlistController;
import interface_adapter.add_to_shortlist.AddToShortlistPresenter;
import interface_adapter.add_to_shortlist.AddToShortlistState;
import interface_adapter.add_to_shortlist.AddToShortlistViewModel;
import interface_adapter.add_to_shortlist.RecommendationPostingOutputDecorator;
import interface_adapter.add_to_shortlist.SearchResultPostingLookup;
import interface_adapter.profile.CreateProfileController;
import interface_adapter.profile.CreateProfilePresenter;
import interface_adapter.profile.ProfileViewModel;
import interface_adapter.profile.UpdateProfileController;
import interface_adapter.profile.UpdateProfilePresenter;
import interface_adapter.recommendation.RecommendationController;
import interface_adapter.recommendation.RecommendationPresenter;
import interface_adapter.recommendation.RecommendationViewModel;
import java.util.Optional;
import java.util.concurrent.Executor;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import javax.swing.JComponent;
import javax.swing.JOptionPane;
import javax.swing.JTabbedPane;
import use_case.add_to_shortlist.AddToShortlistDataAccessInterface;
import use_case.add_to_shortlist.AddToShortlistInteractor;
import use_case.create_profile.CreateProfileInteractor;
import use_case.port.JobSource;
import use_case.port.PagedJobSearchSource;
import use_case.profile.ProfileRepository;
import use_case.recommendation.KeywordInternshipMatcher;
import use_case.recommendation.RecommendationInteractor;
import use_case.recommendation.RecommendationOutputBoundary;
import use_case.remove_from_shortlist.RemoveFromShortlistDataAccessInterface;
import use_case.update_profile.UpdateProfileInteractor;
import use_case.view_shortlist.ViewShortlistDataAccessInterface;
import use_case.view_shortlist.ViewShortlistResumeDataAccessInterface;
import view.LinkOpener;
import view.ProfileView;
import view.RecommendationView;
import use_case.edit_internship_profile.InternshipProfileMode;


/** Wires profile, recommendations, Finder and optional shortlist functionality. */
public final class ProfileApplication {

  private ProfileApplication() {}

  /** Builds the offline desktop application. */
  public static <S extends AddToShortlistDataAccessInterface
          & ViewShortlistDataAccessInterface>
  JTabbedPane createTabs(
          JobSource jobs,
          ProfileRepository profiles,
          ApplicationExecutors executors,
          LinkOpener links,
          String sourceLabel,
          S shortlist,
          ViewShortlistResumeDataAccessInterface resumeDataAccess,
          RemoveFromShortlistDataAccessInterface removal,
          BiConsumer<String, String> onTailor) {

    return createTabs(
            jobs,
            profiles,
            executors,
            links,
            sourceLabel,
            shortlist,
            resumeDataAccess,
            removal,
            onTailor,
            null);
  }

  public static <S extends AddToShortlistDataAccessInterface
          & ViewShortlistDataAccessInterface>
  JTabbedPane createTabs(
          JobSource jobs,
          ProfileRepository profiles,
          ApplicationExecutors executors,
          LinkOpener links,
          String sourceLabel,
          S shortlist,
          ViewShortlistResumeDataAccessInterface resumeDataAccess,
          RemoveFromShortlistDataAccessInterface removal,
          BiConsumer<String, String> onTailor,
          EditInternshipProfileApplication editApplication) {

    Executor worker = executors.getLocalWorker();
    Executor ui = executors.getUi();

    JTabbedPane tabs = new JTabbedPane();

    ShortlistConnections connections =
            shortlist == null
                    ? null
                    : new ShortlistConnections(
                    profiles,
                    shortlist,
                    worker,
                    ui,
                    tabs,
                    editApplication);

    JComponent finder =
            connections == null
                    ? FinderApplication.createView(
                    jobs,
                    executors.getSearchWorker(),
                    ui,
                    links,
                    sourceLabel)
                    : FinderApplication.createView(
                    jobs,
                    executors.getSearchWorker(),
                    ui,
                    links,
                    sourceLabel,
                    connections.boardsLookup,
                    connections.saveFromBoards,
                    connections.editFromBoards);

    withFinder(
            tabs,
            finder,
            jobs,
            profiles,
            executors,
            links,
            sourceLabel,
            connections);

    if (connections != null) {
      if (removal == null) {
        connections.reloadShortlist =
                ShortlistTabApplication.addTab(
                        tabs,
                        profiles,
                        shortlist,
                        resumeDataAccess,
                        worker,
                        ui,
                        links,
                        editApplication);
      } else {
        connections.reloadShortlist =
                ShortlistTabApplication.addTab(
                        tabs,
                        profiles,
                        shortlist,
                        resumeDataAccess,
                        removal,
                        worker,
                        ui,
                        links,
                        onTailor,
                        editApplication);
      }
    }

    return tabs;
  }

  /** Builds the live desktop application with both search sources. */
  public static <S extends AddToShortlistDataAccessInterface
          & ViewShortlistDataAccessInterface>
  JTabbedPane createLiveTabs(
          JobSource jobs,
          ProfileRepository profiles,
          ApplicationExecutors executors,
          LinkOpener links,
          String sourceLabel,
          Optional<PagedJobSearchSource> jooble,
          S shortlist,
          ViewShortlistResumeDataAccessInterface resumeDataAccess,
          RemoveFromShortlistDataAccessInterface removal,
          BiConsumer<String, String> onTailor) {

    return createLiveTabs(
            jobs,
            profiles,
            executors,
            links,
            sourceLabel,
            jooble,
            shortlist,
            resumeDataAccess,
            removal,
            onTailor,
            null);
  }

  public static <S extends AddToShortlistDataAccessInterface
          & ViewShortlistDataAccessInterface>
  JTabbedPane createLiveTabs(
          JobSource jobs,
          ProfileRepository profiles,
          ApplicationExecutors executors,
          LinkOpener links,
          String sourceLabel,
          Optional<PagedJobSearchSource> jooble,
          S shortlist,
          ViewShortlistResumeDataAccessInterface resumeDataAccess,
          RemoveFromShortlistDataAccessInterface removal,
          BiConsumer<String, String> onTailor,
          EditInternshipProfileApplication editApplication) {

    Executor worker = executors.getLocalWorker();
    Executor ui = executors.getUi();

    JTabbedPane tabs = new JTabbedPane();

    ShortlistConnections connections =
            shortlist == null
                    ? null
                    : new ShortlistConnections(
                    profiles,
                    shortlist,
                    worker,
                    ui,
                    tabs,
                    editApplication);

    JComponent finder =
            connections == null
                    ? FinderApplication.createLiveView(
                    jobs,
                    jooble,
                    executors.getSearchWorker(),
                    ui,
                    links,
                    sourceLabel)
                    : FinderApplication.createLiveView(
                    jobs,
                    jooble,
                    executors.getSearchWorker(),
                    ui,
                    links,
                    sourceLabel,
                    connections.boardsLookup,
                    connections.joobleLookup,
                    connections.saveFromBoards,
                    connections.saveFromJooble,
                    connections.editFromBoards,
                    connections.editFromJooble);

    withFinder(
            tabs,
            finder,
            jobs,
            profiles,
            executors,
            links,
            sourceLabel,
            connections);

    if (connections != null) {
      if (removal == null) {
        connections.reloadShortlist =
                ShortlistTabApplication.addTab(
                        tabs,
                        profiles,
                        shortlist,
                        resumeDataAccess,
                        worker,
                        ui,
                        links,
                        editApplication);
      } else {
        connections.reloadShortlist =
                ShortlistTabApplication.addTab(
                        tabs,
                        profiles,
                        shortlist,
                        resumeDataAccess,
                        removal,
                        worker,
                        ui,
                        links,
                        onTailor,
                        editApplication);
      }
    }

    return tabs;
  }

  private static JTabbedPane withFinder(
          JTabbedPane tabs,
          JComponent finder,
          JobSource jobs,
          ProfileRepository profiles,
          ApplicationExecutors executors,
          LinkOpener links,
          String sourceLabel,
          ShortlistConnections connections) {

    Executor ui = executors.getUi();

    UiTasks tasks =
            new UiTasks(executors.getLocalWorker(), ui);

    Executor worker = executors.getLocalWorker();
    Executor searches = executors.getRecommendationWorker();
    // Queue behind pending profile saves without blocking local storage during network waits.
    Executor recommendations = worker == searches
            ? worker : task -> worker.execute(() -> searches.execute(task));
    UiTasks recommendationTasks = new UiTasks(recommendations, ui);

    ProfileViewModel profile = new ProfileViewModel();

    CreateProfileController create =
            new CreateProfileController(
                    new CreateProfileInteractor(
                            profiles, new CreateProfilePresenter(profile, ui)),
                    profile,
                    tasks);

    UpdateProfileController update =
            new UpdateProfileController(
                    new UpdateProfileInteractor(
                            profiles, new UpdateProfilePresenter(profile, ui)),
                    profile,
                    tasks);

    RecommendationViewModel results = new RecommendationViewModel();

    RecommendationPresenter presenter = new RecommendationPresenter(results, ui);
    RecommendationOutputBoundary recommendationOutput = presenter;

    if (connections != null) {
      recommendationOutput =
              new RecommendationPostingOutputDecorator(
                      connections.recommendationLookup, presenter);
    }

    RecommendationController recommend =
            new RecommendationController(
                    new RecommendationInteractor(
                            profiles,
                            jobs,
                            new KeywordInternshipMatcher(),
                            recommendationOutput),
                    results,
                    recommendationTasks);

    tabs.addTab("Finder", finder);

    ProfileView profileView =
            new ProfileView(
                    create,
                    update,
                    profile,
                    () -> tabs.setSelectedIndex(tabs.indexOfTab("Recommendations")));

    RecommendationView recommendationView =
            new RecommendationView(
                    recommend,
                    results,
                    links,
                    sourceLabel,
                    () -> tabs.setSelectedComponent(profileView),
                    connections == null ? null : connections.saveFromRecommendations);

    tabs.addTab("Profile", profileView);
    tabs.addTab("Recommendations", recommendationView);

    tabs.addChangeListener(
            event -> {
              if (tabs.getSelectedComponent() == recommendationView) {
                recommend.open();
              }
            });

    profile.onSavedProfileChange(recommend::profileChanged);
    update.loadProfile();
    return tabs;
  }

  /** Connects independent Finder panels and Recommendations to one shared shortlist use case. */
  private static final class ShortlistConnections {

    private final SearchResultPostingLookup boardsLookup =
            new SearchResultPostingLookup();

    private final SearchResultPostingLookup joobleLookup =
            new SearchResultPostingLookup();

    private final SearchResultPostingLookup recommendationLookup =
            new SearchResultPostingLookup();

    private final Consumer<String> saveFromBoards;
    private final Consumer<String> saveFromJooble;
    private final Consumer<String> saveFromRecommendations;
    private final Consumer<String> editFromBoards;
    private final Consumer<String> editFromJooble;

    private Runnable reloadShortlist = () -> {};

    private ShortlistConnections(
            ProfileRepository profiles,
            AddToShortlistDataAccessInterface shortlist,
            Executor worker,
            Executor ui,
            JTabbedPane tabs,
            EditInternshipProfileApplication editApplication) {

      AddToShortlistViewModel model = new AddToShortlistViewModel();

      AddToShortlistPresenter presenter =
              new AddToShortlistPresenter(model, ui);

      AddToShortlistController controller =
              new AddToShortlistController(
                      new AddToShortlistInteractor(shortlist, presenter));

      model.addPropertyChangeListener(
              event -> {
                AddToShortlistState state = model.getState();
                boolean success = !state.getSuccessMessage().isEmpty();
                if (success) {
                  reloadShortlist.run();
                }
                String message =
                        success ? state.getSuccessMessage() : state.getErrorMessage();

                if (!message.isEmpty()) {
                  JOptionPane.showMessageDialog(
                          null,
                          message,
                          "Shortlist",
                          success
                                  ? JOptionPane.INFORMATION_MESSAGE
                                  : JOptionPane.WARNING_MESSAGE);
                }
              });

      saveFromBoards =
              new SaveToShortlistAction(
                      boardsLookup, profiles, controller, presenter, worker, ui);

      saveFromJooble =
              new SaveToShortlistAction(
                      joobleLookup, profiles, controller, presenter, worker, ui);

      saveFromRecommendations =
              new SaveToShortlistAction(
                      recommendationLookup, profiles, controller, presenter, worker, ui);

      if (editApplication == null) {
        editFromBoards = null;
        editFromJooble = null;
      } else {
        EditInternshipProfileAction editor =
                new EditInternshipProfileAction(
                        tabs,
                        profiles,
                        editApplication,
                        worker,
                        ui,
                        () -> reloadShortlist.run(),
                        InternshipProfileMode.CREATE);

        Consumer<String> onFailure =
                message -> JOptionPane.showMessageDialog(
                        tabs,
                        message,
                        "Save to Shortlist",
                        JOptionPane.ERROR_MESSAGE);

        editFromBoards =
                new EditSearchResultProfileAction(
                        boardsLookup,
                        editor,
                        onFailure);

        editFromJooble =
                new EditSearchResultProfileAction(
                        joobleLookup,
                        editor,
                        onFailure);
      }
    }
  }
}