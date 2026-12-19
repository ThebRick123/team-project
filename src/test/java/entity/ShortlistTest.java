package entity;

import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

/**
 * Unit tests for the Shortlist entity.
 */
class ShortlistTest {
  private Shortlist shortlist;

  private JobPosting createPosting(String id, String title) {
    return new JobPosting.Builder("greenhouse", "example", id)
            .title(title)
            .company("Example Company")
            .applicationUrl("https://example.com/jobs/" + id)
            .build();
  }

  @BeforeEach
  void setUp() {
    shortlist = new Shortlist("user1");
  }

  @Test
  void testEmptyShortlist() {
    Shortlist shortlist = new Shortlist("user1");

    Assertions.assertEquals("user1", shortlist.getUserId());
    Assertions.assertTrue(shortlist.getPostings().isEmpty());
    Assertions.assertFalse(shortlist.containsPosting("unknown"));
  }

  @Test
  void testAddJobPostingCreatesDefaultProfile() {
    Shortlist shortlist = new Shortlist("user1");
    JobPosting posting = createPosting("101", "Software Intern");

    Assertions.assertTrue(shortlist.addPosting(posting));

    InternshipProfile profile = shortlist.getPostings().get(0);

    Assertions.assertEquals(posting, profile.getJob());
    Assertions.assertFalse(profile.isApplied());
    Assertions.assertNull(profile.getAttachmentId());
    Assertions.assertNull(profile.getDeadline());
  }

  @Test
  void testAddPostingAndPreventDuplicates() {
    Shortlist shortlist = new Shortlist("user1");
    JobPosting job1 = createPosting("101", "Software Intern");
    JobPosting job2 = createPosting("101", "Updated Title");

    InternshipProfile profile =
            new InternshipProfile.InternshipProfileBuilder(job1)
                    .applied(false)
                    .build();

    InternshipProfile duplicate =
            new InternshipProfile.InternshipProfileBuilder(job2)
                    .applied(true)
                    .build();

    Assertions.assertTrue(shortlist.addPosting(profile));
    Assertions.assertTrue(shortlist.containsPosting(profile.getJob().getStableId()));

    Assertions.assertFalse(shortlist.addPosting(duplicate));
    Assertions.assertEquals(1, shortlist.getPostings().size());
  }

  @Test
  void testAddDifferentPostings() {
    Assertions.assertTrue(
            shortlist.addPosting(createPosting("101", "Software Intern")));
    Assertions.assertTrue(
            shortlist.addPosting(createPosting("102", "Data Analyst")));

    Assertions.assertEquals(2, shortlist.getPostings().size());
  }

  @Test
  void testSnapshotIsUnmodified() {
    Shortlist shortlist = new Shortlist("user1");
    shortlist.addPosting(createPosting("101", "Software Intern"));

    List<InternshipProfile> snapshot = shortlist.getPostings();

    Assertions.assertThrows(
            UnsupportedOperationException.class,
            () -> snapshot.clear());

    shortlist.addPosting(createPosting("102", "Data Analyst"));

    Assertions.assertEquals(1, snapshot.size());
    Assertions.assertEquals(2, shortlist.getPostings().size());
  }

  @Test
  void testInvalidInputs() {
    Assertions.assertThrows(
            IllegalArgumentException.class,
            () -> new Shortlist(null));

    Assertions.assertThrows(
            IllegalArgumentException.class,
            () -> new Shortlist("  "));

    Shortlist shortlist = new Shortlist("user1");

    Assertions.assertThrows(
            NullPointerException.class,
            () -> shortlist.addPosting((JobPosting) null));

    Assertions.assertThrows(
            NullPointerException.class,
            () -> shortlist.addPosting((InternshipProfile) null));
  }

  @Test
  void testRemoveExistingPosting() {
    Shortlist shortlist = new Shortlist("user1");
    JobPosting first = createPosting("101", "Software Intern");
    JobPosting second = createPosting("102", "Data Analyst");

    InternshipProfile profile1 =
            new InternshipProfile.InternshipProfileBuilder(first)
                    .applied(false)
                    .build();

    InternshipProfile profile2 =
            new InternshipProfile.InternshipProfileBuilder(second)
                    .applied(true)
                    .build();

    shortlist.addPosting(profile1);
    shortlist.addPosting(profile2);

    Assertions.assertTrue(shortlist.removePosting(first.getStableId()));

    Assertions.assertFalse(shortlist.containsPosting(first.getStableId()));
    Assertions.assertTrue(shortlist.containsPosting(second.getStableId()));
    Assertions.assertEquals(1, shortlist.getPostings().size());
  }

  @Test
  void testRemoveNonexistentPosting() {
    Shortlist shortlist = new Shortlist("user1");
    JobPosting posting = createPosting("101", "Software Intern");

    shortlist.addPosting(posting);

    Assertions.assertFalse(shortlist.removePosting("unknown"));
    Assertions.assertEquals(1, shortlist.getPostings().size());

    Assertions.assertTrue(shortlist.removePosting(posting.getStableId()));
    Assertions.assertFalse(shortlist.removePosting(posting.getStableId()));
    Assertions.assertTrue(shortlist.getPostings().isEmpty());
  }

  @Test
  void testRemoveInvalidPostingId() {
    Shortlist shortlist = new Shortlist("user1");

    Assertions.assertThrows(
            NullPointerException.class,
            () -> shortlist.removePosting(null));
  }
}