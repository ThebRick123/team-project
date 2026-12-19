package app;

import entity.JobPosting;
import interface_adapter.add_to_shortlist.SearchResultPostingLookup;

import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * Connects a Finder selection to the internship profile editor.
 */
public final class EditSearchResultProfileAction
        implements Consumer<String> {

    private final SearchResultPostingLookup lookup;
    private final Consumer<JobPosting> onEdit;
    private final Consumer<String> onFailure;

    public EditSearchResultProfileAction(
            SearchResultPostingLookup lookup,
            Consumer<JobPosting> onEdit,
            Consumer<String> onFailure) {

        this.lookup = Objects.requireNonNull(lookup);
        this.onEdit = Objects.requireNonNull(onEdit);
        this.onFailure = Objects.requireNonNull(onFailure);
    }

    @Override
    public void accept(String stableId) {

        Optional<JobPosting> posting =
                lookup.findById(stableId);

        if (posting.isEmpty()) {
            onFailure.accept(
                    "This posting is no longer in the search results. Search again.");
            return;
        }

        onEdit.accept(posting.get());
    }
}