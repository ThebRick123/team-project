package app;

import interface_adapter.remove_from_shortlist.RemoveFromShortlistController;
import interface_adapter.remove_from_shortlist.RemoveFromShortlistPresenter;
import interface_adapter.view_shortlist.ViewShortlistController;
import interface_adapter.view_shortlist.ViewShortlistPresenter;
import interface_adapter.view_shortlist.ViewShortlistViewModel;
import java.util.Objects;
import java.util.concurrent.Executor;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import javax.swing.JTabbedPane;
import javax.swing.JOptionPane;
import use_case.view_shortlist.ViewShortlistResumeDataAccessInterface;
import use_case.profile.ProfileRepository;
import use_case.remove_from_shortlist.RemoveFromShortlistDataAccessInterface;
import use_case.remove_from_shortlist.RemoveFromShortlistInteractor;
import use_case.view_shortlist.ViewShortlistInteractor;
import use_case.edit_internship_profile.InternshipProfileMode;
import use_case.view_shortlist.ViewShortlistDataAccessInterface;
import view.LinkOpener;
import view.ShortlistView;

/** Assembles the shortlist use cases and their Swing tab. */
public final class ShortlistTabApplication {

  private ShortlistTabApplication() {}

  /**
   * Adds a View Shortlist tab without removal functionality.
   *
   * @param tabs the application's tabbed pane
   * @param profiles the profile repository
   * @param shortlist the shortlist repository
   * @param worker the background executor
   * @param ui the Swing UI executor
   * @param links the application link opener
   */
  public static void addTab(
          JTabbedPane tabs,
          ProfileRepository profiles,
          ViewShortlistDataAccessInterface shortlist,
          ViewShortlistResumeDataAccessInterface resumeDataAccess,
          Executor worker,
          Executor ui,
          LinkOpener links) {

    addTabInternal(
            tabs,
            profiles,
            shortlist,
            resumeDataAccess,
            worker,
            ui,
            links,
            viewModel -> null,
            null,
            null);
  }

  /**
   * Adds a Shortlist tab supporting both viewing and removal.
   *
   * @param tabs the application's tabbed pane
   * @param profiles the profile repository
   * @param shortlist the shortlist repository
   * @param removal the removal data-access interface
   * @param worker the background executor
   * @param ui the Swing UI executor
   * @param links the application link opener
   */
  public static void addTab(
          JTabbedPane tabs,
          ProfileRepository profiles,
          ViewShortlistDataAccessInterface shortlist,
          ViewShortlistResumeDataAccessInterface resumeDataAccess,
          RemoveFromShortlistDataAccessInterface removal,
          Executor worker,
          Executor ui,
          LinkOpener links) {

    addTab(
            tabs,
            profiles,
            shortlist,
            resumeDataAccess,
            removal,
            worker,
            ui,
            links,
            null);
  }

  public static void addTab(
          JTabbedPane tabs,
          ProfileRepository profiles,
          ViewShortlistDataAccessInterface shortlist,
          ViewShortlistResumeDataAccessInterface resumeDataAccess,
          RemoveFromShortlistDataAccessInterface removal,
          Executor worker,
          Executor ui,
          LinkOpener links,
          BiConsumer<String, String> onTailor) {

    addTab(
            tabs,
            profiles,
            shortlist,
            resumeDataAccess,
            removal,
            worker,
            ui,
            links,
            onTailor,
            null);
  }

  public static Runnable addTab(
          JTabbedPane tabs,
          ProfileRepository profiles,
          ViewShortlistDataAccessInterface shortlist,
          ViewShortlistResumeDataAccessInterface resumeDataAccess,
          Executor worker,
          Executor ui,
          LinkOpener links,
          EditInternshipProfileApplication editApplication) {

    return addTabInternal(
            tabs,
            profiles,
            shortlist,
            resumeDataAccess,
            worker,
            ui,
            links,
            viewModel -> null,
            null,
            editApplication);
  }


  /**
   * Adds a Shortlist tab supporting viewing, removal, and AI tailoring.
   *
   * @param tabs the application's tabbed pane
   * @param profiles the profile repository
   * @param shortlist the shortlist repository
   * @param removal the removal data-access interface
   * @param worker the background executor
   * @param ui the Swing UI executor
   * @param links the application link opener
   * @param onTailor action receiving the selected posting ID and title
   */
  public static Runnable addTab(
          JTabbedPane tabs,
          ProfileRepository profiles,
          ViewShortlistDataAccessInterface shortlist,
          ViewShortlistResumeDataAccessInterface resumeDataAccess,
          RemoveFromShortlistDataAccessInterface removal,
          Executor worker,
          Executor ui,
          LinkOpener links,
          BiConsumer<String, String> onTailor,
          EditInternshipProfileApplication editApplication) {

    Objects.requireNonNull(removal);

    return addTabInternal(
            tabs,
            profiles,
            shortlist,
            resumeDataAccess,
            worker,
            ui,
            links,

            viewModel -> {
              RemoveFromShortlistPresenter removePresenter =
                      new RemoveFromShortlistPresenter(
                              viewModel, ui);

              RemoveFromShortlistInteractor removeInteractor =
                      new RemoveFromShortlistInteractor(
                              removal, removePresenter);

              RemoveFromShortlistController removeController =
                      new RemoveFromShortlistController(
                              removeInteractor);

              return new RemoveFromShortlistAction(
                      profiles,
                      removeController,
                      removePresenter,
                      worker,
                      ui);
            },

            onTailor,
            editApplication);
  }

  private static Runnable addTabInternal(
          JTabbedPane tabs,
          ProfileRepository profiles,
          ViewShortlistDataAccessInterface shortlist,
          ViewShortlistResumeDataAccessInterface resumeDataAccess,
          Executor worker,
          Executor ui,
          LinkOpener links,
          Function<ViewShortlistViewModel,
                  Consumer<String>> removalFactory,
          BiConsumer<String, String> onTailor,
          EditInternshipProfileApplication editApplication) {

    Objects.requireNonNull(tabs);
    Objects.requireNonNull(profiles);
    Objects.requireNonNull(shortlist);
    Objects.requireNonNull(worker);
    Objects.requireNonNull(ui);
    Objects.requireNonNull(links);
    Objects.requireNonNull(removalFactory);

    ViewShortlistViewModel viewModel =
            new ViewShortlistViewModel();

    ViewShortlistPresenter presenter =
            new ViewShortlistPresenter(viewModel, ui);

    ViewShortlistInteractor interactor =
            new ViewShortlistInteractor(
                    shortlist,
                    resumeDataAccess,
                    presenter);

    ViewShortlistController controller =
            new ViewShortlistController(interactor);

    ViewShortlistAction action =
            new ViewShortlistAction(
                    profiles,
                    controller,
                    presenter,
                    viewModel,
                    worker,
                    ui);

    Consumer<String> removeAction =
            removalFactory.apply(viewModel);

    Consumer<String> editProfileAction = null;

    if (editApplication != null) {

      EditInternshipProfileAction editor =
              new EditInternshipProfileAction(
                      tabs,
                      profiles,
                      editApplication,
                      worker,
                      ui,
                      action,
                      InternshipProfileMode.EDIT);

      editProfileAction =
              new EditSavedProfileAction(
                      profiles,
                      shortlist,
                      editor,

                      message -> JOptionPane.showMessageDialog(
                              tabs,
                              message,
                              "Edit Internship Profile",
                              JOptionPane.ERROR_MESSAGE),

                      worker,
                      ui);
    }

    ShortlistView view =
            new ShortlistView(
                    viewModel,
                    links,
                    action,
                    removeAction,
                    onTailor,
                    editProfileAction);

    tabs.addTab("Shortlist", view);

    tabs.addChangeListener(
            event -> {
              if (tabs.getSelectedComponent() == view) {
                action.run();
              }
            });
    return action;
  }
}