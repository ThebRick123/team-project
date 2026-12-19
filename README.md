# CSC207: Internship Finder and Tracker
## [TUT0301] Group 40 - BA3185
### Team Members
- Emily Kim
- Jerry Zhou
- Austin Wu
- Yuheng Liu
- Lingnan Meng
---
## Project Description
### Domain
The team is building a Java Swing desktop application for finding internships, recording the resume used for each application, and tracking progress and deadlines.

Finder (UC4) searches public Greenhouse boards and Jooble Canada. Students can also create and update a qualification profile (UC5–UC6) and get personalized recommendations from the configured Greenhouse boards (UC7). Selecting a recommendation shows which skills match the profile and which other skills the posting mentions (UC10). Students can save, view, and remove shortlisted internships (UC8, UC11, UC12), and compare a saved PDF resume against a shortlisted posting using AI (UC13).

---
## User Stories
### User Story 1
As a student, I want to search for internships by keyword, company, or location so that I can find relevant openings and go directly to the application page.

### User Story 2
As a user, I want to create or upload multiple resume versions and associate them with my saved internship 
applications so that I can keep track of which resume I submitted to each employer.

### User Story 3
As a user, I want to the save internship postings that I intend to apply to under individual profiles, so that I can attach deadlines and files
which are relevant to each of them.

### User Story 4
As a user, I want to have a hub where I can receive a visual summary of my internship application progress, including 
the number of applications submitted over time and the number that have progressed beyond the first interview, 
so that I can evaluate my application progress.

### User Story 5
As a user, I want to save my qualifications and internship preferences so that I can get personalized
recommendations without entering a new search each time.

### User Story 6
As a user, I want to save internship postings that I may apply to into a shortlist so that I can easily find them and 
work on them later.

### User Story 7
As a user, I want to remove internship postings from my shortlist so that I can keep my shortlist updated and focus on 
opportunities I am still interested in.

### User Story 8
As a user, I want to use AI to analyze my saved résumé against a shortlisted internship posting so that I can identify 
matching and missing skills and receive suggestions to tailor my résumé to the position.

### User Story 9
As a user, I want to see which skills in an internship posting match my profile and which ones I have
not listed so that I can decide what to add to my profile or learn next.

---
## Use Cases
### Use Case 1: View Resume

Owner: Emily Kim

MVP: Yes

Primary actor: A user finding internships

Preconditions: User has a profile

Trigger: The user enters the resume tab

Success outcome: User can look through the resumes they have saved

Main success scenario:
1. User signs in with their profile
2. User clicks on their list of resumes
3. User can scroll through the list of resumes
4. User selects a resume and clicks View PDF, and the system opens it

Extensions:
- 3a. The user has no saved resumes, so the system shows an empty list.
- 4b. The computer can't open PDFs, so the system shows an error message.

### Use Case 2: Import Resume

Owner: Emily Kim

MVP: Yes

Primary actor: A user finding internships

Preconditions: User has a profile

Trigger: The user clicks the import resume button

Success outcome: The imported resume is saved and appears in the user's resume list

Main success scenario:  
1. User signs in with their profile
2. User clicks on their list of resumes
3. User clicks on resume builder
4. User clicks import resume button
5. User selects a PDF; the review screen previews it and suggests the file name as the resume name
6. User edits the name if needed and clicks Save Resume
7. Resume is imported and saved in the list

Extensions:
- 6a. The resume name is empty, so the system shows "Resume name cannot be empty"
- 6b. The file isn't a valid PDF, so the system shows "Invalid PDF file" and nothing is saved
- 6c. Saving fails (for example, another copy of the app is saving), so the system shows the reason and keeps the PDF on the review screen for another try
- 4a. The user cancels the file chooser, so nothing is imported

### Use Case 3: Build resume

Owner: Emily Kim

MVP: No

Primary actor: A user finding internships

Preconditions: User has a profile

Trigger: User clicks the resume builder

Success outcome: A resume is saved on the system

Main success scenario:  
1. User signs in with their profile
2. User clicks on the resume tab
3. User clicks on the resume builder
4. Program asks for the user's contact details (full name, email, phone, city, LinkedIn or website), a summary, any number of experience entries (job title, company, time period, what they did), education entries (school, degree and major, time period), skills and certifications (name, description, time period). A live preview shows the formatted resume
5. User clicks Generate Resume; the review screen shows the PDF and asks for a resume name (for example "Software Intern - Fall 2026"). Nothing is saved yet
6. User clicks Save Resume, and the resume is saved in the list of resumes

Extensions:
- 4a. The full name is missing, so the system asks the user to fill it in
- 4b. A field contains characters the PDF fonts cannot draw (for example Chinese letters or emoji), so the system names those characters and asks the user to replace them before generating
- 5a. The user clicks Back on the review screen, so they return to the builder with their draft intact and nothing is saved
- 6a. The resume name is empty, so the system shows "Resume name cannot be empty"
- 6b. Saving fails (for example, another copy of the app is saving), so the system shows the reason and keeps the draft on the review screen for another try

### Use Case 4: Search Internship Opportunities
Owner: Yuheng Liu

**MVP.** Search one employer or all 500 boards in the default Greenhouse directory. Students can start reviewing matches while the remaining boards are still being checked.

**Beyond the MVP.** Filter internships by work arrangement on either tab. Search employers outside the directory through Jooble Canada and load more matching internships without repeating the search.

Implementation: [Finder architecture and verification](docs/design/finder.md).
Shared integration contract: [Job source and Ling compatibility review](docs/design/shared-job-contract.md).

Primary actor: A user looking for internship opportunities.

#### MVP: Search configured company boards

**Supporting actor.** Greenhouse Job Board API.

**Preconditions.** Finder is open and has an internet connection. **Company boards** works without credentials.

**Trigger.** The student presses **Search** or Enter after entering search criteria.

**Success outcome.** The student can review matching internships and open a listing.

**Main success scenario**

1. Open **Company boards**. Choose an employer to search its board, or leave **Company** blank to search the whole directory by keyword, location, or work arrangement.
2. Press **Search**. Finder keeps postings whose titles contain an internship indicator such as `intern`, `internship`, or `co-op`. Matching ignores case and respects word boundaries, so `Software Engineering Intern` qualifies and `Internal Tools Engineer` does not.
3. Review the match count and each posting’s title, company, location, and work arrangement. A missing location appears as **Not specified**.
4. Select a row to copy its URL or choose **Open application page** to visit the listing. To keep it for later, choose **Save to Shortlist**, which passes the selected posting to [UC8](#use-case-8-add-an-internship-posting-to-the-shortlist).

**Extensions**

- **Empty search.** Enter a keyword, company, or location, or choose a work arrangement.
- **Work arrangement.** On either tab, choose **Any**, **Remote**, **Hybrid**, or **On-site**. A listing offering remote or hybrid work matches either choice. Listings with an unspecified arrangement appear under **Any**.
- **No matches.** A successful search can return zero matching internships. Matches indicate keyword relevance. Students review the posting for eligibility.
- **Greenhouse directory search.** The progress indicator shows how many boards Finder has checked, including boards with no matches.
- **Greenhouse board unavailable.** If some requested boards fail, Finder displays matches from the others and identifies the unavailable boards. If all fail, it displays an error.
- **Browser fails to open.** The selected listing URL remains available to copy.

**Failure guarantee.** A failed search preserves saved jobs and resumes.

**Time to first result.** On December 3, 2026, we ran each version once from a fresh start, searching the same 500 boards for `AI`. The sequential version showed the first match after 69.645 s. With up to four boards fetched at a time and results displayed as they arrived, the first match appeared after 0.277 s and the search finished in 29.345 s. Both runs returned 1,225 matches. [Benchmark setup and results](docs/design/finder.md#greenhouse-directory-timing-2026-12-03)

#### Beyond the MVP: Search outside the company directory

Students can also find internships at employers outside the configured Greenhouse directory through **Jooble Canada**. Live searches require a Canada-issued `JOOBLE_API_KEY`.

1. Open **Jooble Canada** and enter search criteria or choose a work arrangement, then press **Search**. If a company is missing from **Company boards**, choose **Continue in Jooble** to copy your criteria into the Jooble tab. Review or edit them, then press **Search**. Without a key, **Jooble setup** opens the setup instructions.
2. Review up to 10 distinct matching internships. **Load more** shows up to 10 additional matches, using any already fetched before requesting another page. A posting that appears on several pages is shown once.
3. Choose **Open application page** to visit the selected listing. The **Source** link opens Jooble’s homepage.

**If a page fails to load.** An initial request failure displays an error. If a later page fails, the displayed results stay visible and **Load more** retries that page.

### Use Case 5: Create a Qualification Profile

Owner: Lingnan Meng

MVP: Yes, supporting UC7

Primary actor: Student

Preconditions: The student does not have a saved profile.

Trigger: The student opens **Profile**.

Success outcome: The student can reuse their qualifications and preferences across sessions.

Main Success Scenario

1. The student enters their program and at least one skill.
2. The student may enter an expected graduation year, preferred roles, locations, and work arrangement.
3. The student selects **Save profile**.
4. The system validates the entries, removes duplicate skills, and saves the profile locally.
5. The student can select **View recommendations** to continue to [UC7](#use-case-7-view-personalized-internship-recommendations).

Extensions

- 3a. The student cancels before saving. No profile is created.
- 4a. The program or skills are missing, or the optional year is invalid. The form keeps the entries so the student can correct them.
- 4b. Saving fails. The system explains the problem and keeps the form available for another attempt.

### Use Case 6: Update a Qualification Profile

Owner: Lingnan Meng

MVP: Yes, supporting UC7

Primary actor: Student

Preconditions: The student has a saved profile.

Trigger: The student opens **Profile** or selects **Edit profile** from Recommendations.

Success outcome: The student sees the saved changes and receives recommendations based on the updated profile.

Main Success Scenario

1. The system loads the saved qualifications and preferences.
2. The student edits one or more fields and selects **Save changes**.
3. The system validates the entries and applies the edited fields to the latest saved profile.
4. The form displays the saved values.
5. If the student has already opened Recommendations, the system updates the matches using the postings it has loaded. Otherwise, it uses the new profile when the student opens the tab.

Extensions

- 1a. Loading fails. The student can try again with **Reload profile**.
- 2a. The student selects **Cancel edits** to discard unsaved changes.
- 3a. Validation or saving fails. The form keeps the edits for correction or retry.
- 3b. Another window saved changes. Edits to different fields are preserved. If both windows changed the same field, the last successful save determines its value. A window with unsaved edits keeps its draft until the student saves or reloads.

### Use Case 7: View Personalized Internship Recommendations

Owner: Lingnan Meng

MVP: Yes

Primary actor: Student

Supporting actor: Greenhouse Job Board API

Preconditions: The student has a saved qualification profile.

Trigger: The student opens **Recommendations** or selects **View recommendations** from Profile.

Success outcome: The student sees ranked internships and can open a posting or save it to their shortlist.

Main Success Scenario

1. The system reads the saved profile and loads postings from the configured Greenhouse boards on the first search.
2. It keeps internships and co-ops that fit the selected role, location, and work arrangement preferences. Postings with an unspecified work arrangement remain visible.
3. It looks for at least one profile skill in the title or description and removes duplicate postings.
4. As boards respond, the system ranks matches using the number of matching skills and the gaps it detects. It gives less weight to postings with very little skill information.
5. The student selects a posting to see its details, including the [skill gap analysis](#use-case-10-view-skill-gap-analysis).
6. The student can choose **Open application page** or [**Save to Shortlist**](#use-case-8-add-an-internship-posting-to-the-shortlist).

Extensions

- 1a. The profile is missing or unreadable. The system explains the problem so the student can create or reload their profile.
- 1b. Some boards fail. The system shows the available results with a warning. If the first search fails entirely, the student can retry.
- 4a. No postings match. The student can edit their skills or preferences.
- 4b. The student saves profile changes during a search. The system updates existing matches and uses the new profile for incoming postings without restarting the search.
- 4c. The student selects **Refresh job postings** to request current listings. The previous completed results stay visible during the refresh and remain available if the request fails.

Program and graduation year are saved for reference. The matcher does not check eligibility or submit applications.

### Use Case 8: Add an Internship Posting to the Shortlist

Owner: Rui Zhou

MVP: Yes

Primary actor: User

Preconditions:
- The application is running.
- The user has a saved profile.
- The user has selected a displayed internship posting in Finder or Recommendations. A posting already displayed during an ongoing Finder search can also be saved.

Trigger: The user clicks the “Save to Shortlist” button for the currently displayed internship posting.

Success outcome: 
- The selected internship posting is saved to the user's shortlist and remains available for retrieval in future 
sessions.

Main Success Scenario: 
1. The user requests to add the currently displayed internship posting to the shortlist.
2. The system identifies the currently displayed internship posting.
3. The system checks whether the internship posting is already in the user's shortlist.
4. The system adds the internship posting to the user's shortlist.
5. The system saves the updated shortlist.
6. The system confirms that the internship posting was successfully added.
7. The user can later view the saved internship posting from the Shortlist tab.

Extensions:

2a. The user does not have a saved profile, or their profile cannot be read.
- The system informs the user that a saved, readable profile is required.
- The shortlist remains unchanged.

3a. The internship posting is already in the shortlist.
- The system does not add a duplicate internship posting.
- The system informs the user that the internship posting has already been saved.

4a. The internship posting can no longer be saved or does not exist.
- The system does not modify the shortlist.
- The system informs the user that the posting could not be added.

5a. The shortlist cannot be saved because of a system or data-storage error.
- The system informs the user that the internship posting could not be saved.
- The user's existing shortlist remains unchanged.

### Use Case 9: Delete Resume
Owner: Emily Kim

MVP: Yes

Primary actor: A user finding internships

Preconditions: User has a profile and have a resume saved.

Trigger: The user clicks on the delete resume button

Success outcome: The saved resume is deleted completely from the system and disappears from the resume list

Main success scenario:
1. User signs in with their profile
2. User clicks on their list of resumes
3. User clicks on a resume
4. User clicks delete resume and confirms
5. Resume is deleted from the system

Extensions:
- 4a. The user clicks Cancel or No in the confirmation dialog, so the resume is not deleted

### Use Case 10: View Skill Gap Analysis

Owner: Lingnan Meng

MVP: No, additional functionality extending UC7

Primary actor: Student

Preconditions: The student has a saved profile and at least one personalized recommendation.

Trigger: The student selects a posting in **Recommendations**.

Success outcome: The student can see why the posting matched and identify skills to review before applying.

Main Success Scenario

1. The student selects an internship from the ranked list.
2. **Internship details** shows matching profile keywords and any skills from the built-in catalog that appear in the posting but are absent from the profile.
3. The student reads a short excerpt around a matching keyword and can open the original posting for context.
4. The student can select **Edit profile** to add skills they already have (UC6).

Extensions

- 2a. No additional catalog skills are found. The system reports that no additional skills were detected.
- 2b. Only one or two catalog skills are detected. The system shows the count with **Limited info**. With three or more, it also shows the percentage listed in the profile.
- 2c. A custom profile keyword matches but no catalog skills are detected. The system shows **Custom match only**.

For example, if a posting mentions Python and SQL and the profile lists only Python, the student sees Python as a match and SQL as a possible gap.

The comparison runs locally using the saved profile. It needs no resume or AI service. Keywords can miss requirements or include optional skills. The percentage describes coverage of detected catalog skills and cannot predict eligibility.

### Use Case 11: View Shortlist

Owner: Rui Zhou

MVP: Yes, supporting functionality for UC8

Primary actor: User

Preconditions:
- The application is running. 
- The user has a saved profile.

Trigger: The user opens the Shortlist tab.

Success outcome:
- The system displays the internship postings saved to the user's shortlist, including postings saved in previous
sessions.

Main Success Scenario:
1. The user selects the Shortlist tab to view their saved internship postings.
2. The system identifies the user through their saved profile. 
3. The system retrieves the internship postings saved to the user's shortlist. 
4. The system displays the saved postings, including their titles, companies, locations, and application links. 
5. The user can select a saved posting to review its information and open its application page.

Extensions:

2a. The user does not have a saved profile. 
- The system informs the user that a profile must be created before accessing the shortlist.

3a. The shortlist cannot be retrieved because of a system or data-storage error. 
- The system informs the user that the shortlist could not be loaded. 
- The system does not incorrectly display the shortlist as empty.

4a. The user's shortlist is empty. 
- The system displays a message indicating that no internship postings have been saved. 
- The user can return to Finder to search for internships to save.

5a. The application page cannot be opened. 
- The system informs the user that the application page could not be opened. 
- The saved posting remains in the shortlist.

### Use Case 12: Remove an Internship Posting from the Shortlist

Owner: Rui Zhou

MVP: No

Primary actor: User

Preconditions:
- The application is running. 
- The user has a saved profile. 
- The user is viewing their shortlist.

Trigger: The user selects an internship posting in the Shortlist tab and clicks the "Remove from Shortlist" button.

Success outcome:
- The selected internship posting is removed from the user's shortlist. 
- The removal is saved persistently, so the posting does not reappear in future sessions. 
- The Shortlist tab reflects the updated shortlist.

Main Success Scenario:
1. The user selects an internship posting from their shortlist. 
2. The user requests to remove the selected posting. 
3. The system identifies the user and the selected internship posting. 
4. The system checks whether the posting exists in the user's shortlist. 
5. The system removes the posting from the user's shortlist. 
6. The system saves the updated shortlist. 
7. The system confirms that the posting was successfully removed. 
8. The system updates the Shortlist tab to display the remaining saved postings.

Extensions:

2a. No internship posting is selected.
- The "Remove from Shortlist" button remains disabled.
- The shortlist remains unchanged.

3a. The user does not have a saved profile. 
- The system informs the user that a profile is required. 
- No shortlist is modified.

4a. The selected posting is no longer in the shortlist.
- The system informs the user that the posting could not be found. 
- The shortlist remains unchanged.

6a. The shortlist cannot be updated because of a system or data-storage error.
- The system informs the user that the posting could not be removed. 
- The previously saved shortlist remains unchanged.

### Use Case 13: AI Resume Tailoring for a Shortlisted Internship

Owner: Rui Zhou

MVP: No, additional functionality extending UC8 and UC11

Primary actor: User

Supporting actor: OpenAI API

Preconditions:
- The application is running.
- The user has a saved profile.
- The user has at least one internship posting in their shortlist.
- The user has at least one saved resume in PDF format.
- The selected internship has a job description to analyze.
- The OpenAI API is configured and available.

Trigger: The user selects an internship posting in the Shortlist tab and clicks the "Tailor Resume" button.

Success outcome:
- The system analyzes the selected resume against the internship posting's description.
- The system displays skills from the resume that match the internship requirements.
- The system identifies relevant skills that are missing from the resume.
- The system provides suggested improvements to existing resume text, along with explanations.
- The user can copy the suggested improvements.
- The original resume PDF remains unchanged.

Main Success Scenario:
1. The user opens the Shortlist tab.
2. The user selects an internship posting from their shortlist.
3. The user clicks the "Tailor Resume" button.
4. The system retrieves the user's saved resumes and asks for consent to send resume text and the internship description to OpenAI.
5. The user provides consent and selects a saved resume.
6. The user clicks the "Analyze Resume" button.
7. The system identifies the user and verifies that the selected internship belongs to their shortlist and that the selected resume belongs to them.
8. The system extracts text from the saved PDF resume.
9. The system sends the extracted resume text and internship description to the OpenAI API for analysis.
10. The system receives the analysis, identifies matched and missing skills, and retains up to four suggestions whose original passages appear in the extracted resume text (ignoring whitespace differences).
11. The system displays the analysis results, including the original text, suggested text, and explanation for each improvement.
12. The user reviews the suggestions and may copy them for use in their resume.

Extensions:

2a. No internship posting is selected.
- The "Tailor Resume" button remains disabled.
- No analysis is performed.

4a. The user has no saved resumes.
- The system informs the user that they must save or upload a resume first.
- No analysis is performed.

5a. The user declines consent.
- The tailoring window does not open.
- No resume information is transmitted to OpenAI.

7a. The selected internship or resume does not belong to the user.
- The system rejects the analysis request.
- No resume text is sent to OpenAI.

7b. The selected internship has no job description.
- The system explains that there is no description to analyze.
- No AI request is made.

8a. The PDF cannot be processed or contains no extractable text.
- The system reports that the resume could not be analyzed.
- The original PDF remains unchanged.

9a. The OpenAI API is unavailable, incorrectly configured, or returns an error.
- The system displays an error message.
- The user may retry the analysis.
- No resume modifications are made.

10a. The AI produces no applicable suggestions.
- The system displays any available analysis results, even if there are no applicable suggestions.

Additional Notes:
- AI-generated suggestions are recommendations only and must be reviewed by the user for accuracy. The AI is instructed not to invent qualifications or experience; matching original passages does not guarantee that every suggested rewrite is factually accurate.
- The system does not automatically modify or overwrite the original PDF.
- The user can copy suggested text, but applying changes is outside the scope of UC13.
- API requests are performed asynchronously to keep the Swing interface responsive.
- The implementation follows Clean Architecture, separating the Swing view, interface adapters, use-case interactor, 
and external API/data-access services.

### Use Case 14: Create/Edit & Save an extended profile of an internship posting to Shortlist
Owner: Austin Wu

MVP: Yes

Primary actor: User

Preconditions
- The application is running and the user is logged in
- There are internship postings displayed in the search window
    - Alternatively, there are postings saved in the shortlist

Trigger
- User double-clicks a job posting, or clicks the 'Save to shortlist' button

Success outcome:
- The user saves a newly edited/created profile of the internship posting to the shortlist.

Main Success Scenario:
1. The user selects an internship posting to create or edit its extended profile.
2. The system retrieves the existing internship profile.
3. The system creates a view panel to display the profile's editable attributes.
4. The user edits one or more attributes.
5. The user selects Save.
6. The system validates the supplied attributes.
7. The system saves the internship profile to the user's shortlist.
8. The system informs the user that the profile has been successfully saved.

Extensions:

2a. The user does not have a saved user profile.
- The system informs the user that a user profile must be created before creating an extended profile for this posting.

2b. An extended profile does not exist for the selected posting.
- The system provides a profile with default attributes.

4a. The user chooses to attach a resume.
- The system allows the user to select one of their saved resumes.

4b. The previously attached resume no longer exists.
- The system displays the profile as having no attached resume.

5a. The user selects Cancel.
- The system discards the unsaved changes and closes the editor.

6a. One or more supplied attributes are invalid.
- The system informs the user and allows them to correct their entries.

7a. The posting is not already shortlisted.
- The system adds the new internship profile to the shortlist.

7b. The posting is already shortlisted.
- The system updates its existing internship profile.

7c. Saving fails.
- The system informs the user and retains their unsaved changes for retry.

---
## Minimal Viable Product (MVP)
| Team Member | MVP Use Case |
|-------------|--------------|
|Emily Kim| Use Case 1: View Resume; Use Case 2: Import Resume; Use case 9: Delete Resume|
|Jerry Zhou| Use Case 8: Add an Internship Posting to the Shortlist, Use Case 11: View Shortlist|
|Austin Wu Use Case 14: Edit & Save Profile of Internship Posting to Shortlist|   
|Yuheng Liu| UC4: Search internships on the configured Greenhouse company boards |
|Lingnan Meng| UC7: View Personalized Internship Recommendations, supported by UC5: Create a Qualification Profile and UC6: Update a Qualification Profile |
---
## Entities
- **`JobPosting`** is the shared snapshot of a listing. It holds the title, employer, location, description text, and application URL. Finder reads `getWorkArrangements()` for the available modes. The single-value accessor `getWorkArrangement()` returns `UNKNOWN` for unspecified or multiple modes. `getStableId()` combines the source, board, and external posting ID so Finder can skip a posting it has already shown.
- **`InternshipProfile`**  representes an extended profile attached to a given job posting that was saved to the shortlist. In addition to the JobPosting itself, it has fields deadline: LocalDateTime, applied: boolean, and attachmentId: String (Identifies a Resume object). 
- **`User`** represents a student and has fields for their user ID, name, and email.
- **`Resume`** represents one version of a student's resume, identified by an ID and described by a name and date.
- **`QualificationProfile`** stores the student’s program, optional graduation year, skills, and internship preferences. Recommendations (UC7) and skill gap analysis (UC10) use the same saved profile. [Profile design](docs/design/profile.md)
- **`Shortlist`** represents a user's collection of saved internship postings for UC8, UC11, and UC12. Its instance variables are `userId: String` and `postings: List<InternshipProfile>`. Its relevant methods are `getUserId()`, `addPosting(JobPosting)`, `removePosting(String stableId)`, `containsPosting(String stableId)`, and `getPostings()`. Duplicate detection uses each posting's stable ID.

**Shared entity details for Shortlist and AI Resume Tailoring**

| Entity | Instance variables | Relevant methods |
| --- | --- | --- |
| `JobPosting` | `source`, `boardToken`, `externalJobId`, `title`, `company`, `location`, `descriptionText`, `applicationUrl`, `workArrangement` | `getSource()`, `getBoardToken()`, `getExternalJobId()`, `getStableId()`, `getTitle()`, `getCompany()`, `getLocation()`, `getDescriptionText()`, `getApplicationUrl()`, `getWorkArrangement()` |
| `User` | `userId`, `name`, `email` | `getUserId()`, `getName()`, `getEmail()` |
| `Resume` | `id`, `owner`, `name`, `date`, `pdf` | `getId()`, `getOwner()`, `getName()`, `getDate()`, `getPdf()` |

A `JobPosting` can appear in many searches. A `Shortlist` belongs to one user and stores postings they may apply to later. Finder passes the selected posting’s stable ID to UC8 when the student chooses **Save to Shortlist**.

---
## API Usage
| Finder tab | Where listings come from | How the search works |
| --- | --- | --- |
| **Company boards** | One employer’s public Greenhouse board or the full configured directory | Each keyword must appear in the title or description. One- and two-character alphanumeric keywords match whole words. Searching for `AI` also finds `GenAI` and `artificial intelligence`. Location matches any part of the displayed location. Both filters ignore case. |
| **Jooble Canada** | Employers indexed by Jooble in Canada | Jooble searches by job keywords, employer name, or location. Finder checks the employer name on returned listings when a company is specified. |

### OpenAI API — UC13 AI Resume Tailoring

UC13 uses the [OpenAI Responses API](https://platform.openai.com/docs/api-reference/responses) to analyze a saved PDF resume against a shortlisted internship posting. The application sends a structured-output request to `POST https://api.openai.com/v1/responses` and receives matched skills, missing skills, and suggestions with original text, revised text, and explanations.

**Verification:** A live OpenAI analysis was successfully exercised during development. Automated tests also use an injected local HTTP server to test API request and response handling without requiring a live API key.

The feature requires an OpenAI API key with available credits. Configure the `OPENAI_API_KEY` environment variable in the terminal or IntelliJ run configuration before launching the application.

To use the feature:
1. Save an internship posting to the Shortlist.
2. Upload or create a resume in the Resumes tab.
3. Open the Shortlist tab and select an internship.
4. Click "Tailor Resume" and accept the privacy notice.
5. Select a saved resume and click "Analyze Resume".
6. Review the matched skills, missing skills, and suggested improvements.

Only after the user consents and requests analysis does the application send extracted resume text and the internship description to OpenAI. The request sets `store` to `false`. The application checks that each suggested edit refers to a passage present in the resume, allowing for PDF whitespace differences. Suggestions can be copied using **Copy Suggestions**, but the original PDF is not modified. This check does not independently verify the factual accuracy of AI-generated rewrites.

API requests run asynchronously to keep the Swing interface responsive. The application handles missing credentials, unavailable services, and invalid resume content.

### Greenhouse Job Board API

Finder uses a [default directory of 500 employers](src/main/resources/boards.properties). Selecting a company searches its board. Leaving **Company** blank searches the whole directory, with up to four board requests at a time. Finder and Profile Recommendations share a 15-minute cache of successful board responses. Changing search criteria or opening Recommendations can reuse those postings. An unavailable board is retried on the next search that includes it.

Profile Recommendations checks all configured boards and matches postings locally. Saving profile changes reuses the loaded postings. Selecting **Refresh job postings** requests fresh listings.

The directory prioritizes employers with evidence of Canadian internships, or both Canadian hiring and internship hiring. Additional international employers had an internship or co-op title on their public board when checked on November 30, 2026. Openings and locations change over time.

Candidates came from [Simplify internships](https://github.com/SimplifyJobs/Summer2027-Internships), [Simplify early-career listings](https://github.com/SimplifyJobs/New-Grad-Positions), [Canadian internship listings](https://github.com/Francklin9999/canada-internship), [Deriverge’s Canadian employers](https://deriverge.com/tools/companies-using-greenhouse/canada/), the [StoreSignal ATS job boards directory](https://github.com/storesignalhq/ats-job-boards) ([CC BY 4.0](https://creativecommons.org/licenses/by/4.0/)), and [Headcount Labs’ internship snapshot](https://huggingface.co/datasets/HeadcountLabs/internships) ([ODbL 1.0](https://opendatacommons.org/licenses/odbl/1-0/)). Board identifiers were selected, checked against Greenhouse, deduplicated and mapped to employer display names.

Finder requests `GET https://boards-api.greenhouse.io/v1/boards/{board_token}/jobs?content=true`. The response includes the full description in `content` and the original posting URL in `absolute_url`. [Greenhouse Job Board API](https://docs.greenhouse.io/job-board.html#list-jobs)

If an employer lists only a work arrangement such as `In-Office`, Finder checks the posting's location metadata for the city. For onsite and hybrid roles it can also use the attached offices' locations. When a city is available, the result shows both, for example `London, UK (In-Office)`.

### Jooble REST API

Finder sends one POST per requested page to `https://ca.jooble.org/api/{key}`. For example, with Keywords `software`, Company `Amazon`, and Location `Toronto`, Finder sends the following first-page request.

```json
{"keywords": "software", "location": "Toronto", "companysearch": false, "page": 1}
```

When job keywords are present, Finder sends them with `companysearch: false`. In this example it then keeps internships whose employer name contains `Amazon`, ignoring case. With only a company (or a company and a location), Finder sends the company name as `keywords` with `companysearch: true`. With only a location, Finder sends an empty `keywords` string. A blank location defaults to `Canada` after input validation. Finder uses Jooble’s `snippet` for the description and `link` for the listing URL. [Jooble REST API](https://help.jooble.org/en/support/solutions/articles/60001448238-rest-api-documentation)

A live check on November 30, 2026 confirmed that Jooble Canada accepts both an employer-name search for Tenstorrent and a Toronto search with an empty keyword string.

**Search** starts at page 1, even if the fields are unchanged. Finder reads pages in order and skips duplicate posting IDs until it has 10 matching internships or runs out of results. With a work arrangement selected, each click checks up to three new pages. **Load more** continues from the next page even if the current batch has no matches.

**Load more** shows matches already fetched but not yet displayed. If it can fill the batch from those matches, it makes no API request. Otherwise it continues from the next unread page, making one request per additional page. Finder disables **Load more** once it reaches the end and has shown every match. Changing Jooble’s keywords, company, location, or work arrangement clears the displayed results.

---

## Design Diagrams


### Finder — Class Diagrams

![UC4 Finder search boundaries, controller, presenter, and view model](docs/design/finder-uml/finder-classes.svg)

![UC4 Greenhouse and Jooble search sources, pagination, and the shared JobPosting entity](docs/design/finder-uml/finder-sources.svg)

### Finder — Sequence Diagrams

![UC4 MVP — Search Greenhouse company boards and display progress as boards finish](docs/design/finder-uml/greenhouse-search.svg)

![UC4 beyond the MVP — Search Jooble and load more internships from the same search](docs/design/finder-uml/jooble-pagination.svg)

![UC4 to UC8 — Display search results and pass the selected posting to the shortlist](docs/design/finder-uml/finder-shortlist.svg)


### Profile and Recommendations


| Use case | Class diagram | Sequence diagram |
| --- | --- | --- |
| UC5 Create profile | [Create profile](docs/design/profile.md#create-profile-classes) | [Save a new profile](docs/design/profile.md#create-profile-sequence) |
| UC6 Update profile | [Update profile](docs/design/profile.md#update-profile-classes) | [Load](docs/design/profile.md#load-profile-sequence) · [Save changes](docs/design/profile.md#update-profile-sequence) |
| UC7 Recommendations | [Matching and ranking](docs/design/profile.md#recommendation-classes) | [Load, update and refresh](docs/design/profile.md#recommendation-sequence) |
| UC10 Skill gap analysis | [Shared with UC7](docs/design/profile.md#recommendation-classes) | [Compare skills and display gaps](docs/design/profile.md#skill-gap-sequence) |

[Profile demo and design decisions](docs/design/profile.md) · [PlantUML sources](docs/design/profile-uml/plantuml)

### UML Class Diagram

[UC4 class diagram and Clean Architecture dependencies](docs/design/finder.md#architecture-and-source-dependencies)

### Sequence Diagrams

[UC4 search, pagination, and result display](docs/design/finder.md#runtime-sequence)

### Resume — UC1, UC2, UC3 and UC9

The class diagrams show the use-case boundaries, controllers, presenters, data access interfaces, and shared domain entities. The sequence diagrams show user actions, validation, persistence and UI feedback.

| Use case | UML class diagram | UML sequence diagram |
| --- | --- | --- |
| UC1 View Resume | [SVG](docs/design/resume-uml/view-resume-classes.svg) · [PlantUML](docs/design/resume-uml/view-resume-classes.puml) | [SVG](docs/design/resume-uml/view-resume.svg) · [PlantUML](docs/design/resume-uml/view-resume.puml) |
| UC2 Import Resume | [SVG](docs/design/resume-uml/import-resume-classes.svg) · [PlantUML](docs/design/resume-uml/import-resume-classes.puml) | [SVG](docs/design/resume-uml/import-resume.svg) · [PlantUML](docs/design/resume-uml/import-resume.puml) |
| UC3 Build Resume | [SVG](docs/design/resume-uml/build-resume-classes.svg) · [PlantUML](docs/design/resume-uml/build-resume-classes.puml) | [SVG](docs/design/resume-uml/build-resume.svg) · [PlantUML](docs/design/resume-uml/build-resume.puml) |
| UC9 Delete Resume | [SVG](docs/design/resume-uml/delete-resume-classes.svg) · [PlantUML](docs/design/resume-uml/delete-resume-classes.puml) | [SVG](docs/design/resume-uml/delete-resume.svg) · [PlantUML](docs/design/resume-uml/delete-resume.puml) |

### Shortlist — UC8, UC11 and UC12

The class diagrams show the use-case boundaries, controllers, presenters, data access interfaces, and shared domain entities. The sequence diagrams show user actions, background execution, persistence and UI feedback.

| Use case | UML class diagram | UML sequence diagram |
| --- | --- | --- |
| UC8 Add to Shortlist | [SVG](docs/design/shortlist-uml/add-shortlist-classes.svg) · [PlantUML](docs/design/shortlist-uml/add-shortlist-classes.puml) | [SVG](docs/design/shortlist-uml/add-to-shortlist.svg) · [PlantUML](docs/design/shortlist-uml/add-to-shortlist.puml) |
| UC11 View Shortlist | [SVG](docs/design/shortlist-uml/view-shortlist-classes.svg) · [PlantUML](docs/design/shortlist-uml/view-shortlist-classes.puml) | [SVG](docs/design/shortlist-uml/view-shortlist.svg) · [PlantUML](docs/design/shortlist-uml/view-shortlist.puml) |
| UC12 Remove from Shortlist | [SVG](docs/design/shortlist-uml/remove-shortlist-classes.svg) · [PlantUML](docs/design/shortlist-uml/remove-shortlist-classes.puml) | [SVG](docs/design/shortlist-uml/remove-from-shortlist.svg) · [PlantUML](docs/design/shortlist-uml/remove-from-shortlist.puml) |

### AI Resume Tailoring — UC13

| Diagram | Rendered diagram | Editable source |
| --- | --- | --- |
| Control and presentation (class diagram) | [SVG](docs/design/ai-resume-tailor-uml/tailor-classes.svg) | [PlantUML](docs/design/ai-resume-tailor-uml/tailor-classes.puml) |
| Persistence and external services (class diagram) | [SVG](docs/design/ai-resume-tailor-uml/tailor-dependencies.svg) | [PlantUML](docs/design/ai-resume-tailor-uml/tailor-dependencies.puml) |
| AI resume analysis (sequence diagram) | [SVG](docs/design/ai-resume-tailor-uml/analyze-resume.svg) | [PlantUML](docs/design/ai-resume-tailor-uml/analyze-resume.puml) |

![UC13 persistence and external service dependencies](docs/design/ai-resume-tailor-uml/tailor-dependencies.svg)

### Design principles

- **Dependency Inversion (DIP):** `TailorResumeInteractor` depends on `ResumeTextExtractor`, `ResumeTailoringService`, and data access interfaces rather than PDFBox, OpenAI, or JSON storage directly. Implementations are injected at the application layer.
- **Interface Segregation (ISP):** Separate data access interfaces serve the add, view, remove, and AI tailoring use cases, rather than requiring every interactor to depend on the entire persistence API.
- **Single Responsibility (SRP):** PDF text extraction, AI communication, use-case coordination and presentation are handled by separate components.
- **Decorator pattern:** `SearchResultPostingOutputDecorator` and `RecommendationPostingOutputDecorator` maintain a lookup of postings for UC8 while delegating presentation to the original output boundary. The Finder decorator now publishes lookup entries for partial search results as well as completed results.

### Concurrent execution architecture

[Architecture diagram (SVG)](docs/design/application-uml/concurrent-execution.svg) · [PlantUML source](docs/design/application-uml/concurrent-execution.puml)

The application separates Finder searches, recommendation searches, local Profile/Shortlist operations, and AI analysis into four background executors (single-threaded local and AI workers, two-thread Finder and recommendation pools). `ApplicationExecutors` groups the local, Finder, recommendation, and UI executors for `ProfileApplication`; AI execution is wired separately in `TailorResumeApplication`. Swing UI updates are dispatched to the Event Dispatch Thread. `Main` creates the executors and shuts them down when the window closes.

This separation prevents long-running search or AI analysis tasks from occupying the local Shortlist executor. Recommendation requests queue a handoff behind pending local profile saves, and a second recommendation thread allows rematching during an active search. Partial Finder results are also registered for saving immediately, without waiting for the full search to finish.

---
## Data Persistence

By default, the application stores local data under `~/.intern-finder/`:

| File | Contents |
| --- | --- |
| `profile.json` | Saved qualification profile and user identity |
| `shortlist.json` | Saved internship posting snapshots associated with user IDs |
| `resumes.json` | Saved resumes, including PDF bytes encoded in Base64 |

Shortlist additions and removals are persisted by `FileShortlistDataAccessObject`. The repository checks stable posting IDs to prevent duplicates and uses locking and whole-file replacement to protect updates. Reopening the application restores the saved Shortlist when its tab is opened. The saved posting snapshots remain available without fetching the job board again. UC13 reads saved postings and resumes but does not modify either file. The default location can be overridden using the `internfinder.profile` Java system property; the other two files are stored alongside that profile file.

---

## How to Run
Use **JDK 11** and Maven. Build and launch the app from the directory containing `pom.xml`.
It opens with five tabs: **Finder**, **Profile**, **Recommendations**, **Shortlist**, and **Resumes**.
To search live listings, open **Finder** and choose **Company boards** or **Jooble Canada**.

```bash
mvn verify
java -jar target/TeamProject-1.0-SNAPSHOT.jar
```

In IntelliJ, import `pom.xml`, select JDK 11 for the project SDK and Maven runner, and run `app.Main`. On macOS with multiple JDKs, run `export JAVA_HOME="$(/usr/libexec/java_home -v 11)"` in the terminal before building. Check the selected JDK with `mvn -version`.

- **Try a company board.** Open **Company boards**, type `tens` in **Company**, choose **Tenstorrent**, and press **Search** to check its current openings. To search across employers instead, clear **Company**, enter `software` in **Keywords**, and press **Search** again. The number of live matches can change.
- **Try Jooble Canada.** Set `JOOBLE_API_KEY` in the local environment of the `app.Main` run configuration (or the launching shell), then restart Finder. Jooble opens by default when configured. Try `Tenstorrent` under **Company** with both other fields empty, or try `Toronto` under **Location** alone. Press **Search**. Without a key, the Jooble tab displays setup instructions and **Company boards** remains available.

To try Finder offline, launch it with its bundled fictional listings.

```bash
java -jar target/TeamProject-1.0-SNAPSHOT.jar --demo
```

In **Finder**, enter `python` in **Keywords**, leave **Location** blank, and press **Search**. The sample results are **Software Engineering Intern** and **Data Science Co-op**. Replace `python` with `java` and search again. Only **Software Engineering Intern** matches, even though the **Internal Tools Engineer** listing also mentions Java. Try `unmatched` to see the empty result.

To try recommendations offline, open **Profile**, enter a program and `Python` as your skill,
leave preferences unrestricted, and save. In **Recommendations**, select **Data Science Co-op**.
Python matches and SQL appears as a possible gap. Add SQL to your profile and save again.
The comparison updates without **Refresh job postings**. Profiles persist in
`~/.intern-finder/profile.json`. See the [profile demo](docs/design/profile.md) to try this with a separate file.

### Try Shortlist and AI Resume Tailoring

1. Create and save a profile, then search Finder or open Recommendations.
2. Select a posting and click **Save to Shortlist**. Open **Shortlist** to view it. You can save already-displayed Finder results while the search continues.
3. Restart the app and open **Shortlist** again to verify persistence. Select a posting and click **Remove from Shortlist** to remove it, or keep it for AI analysis.
4. To try AI analysis, import a text-based PDF resume in **Resumes**. Configure `OPENAI_API_KEY` in your IntelliJ run configuration or launching terminal and restart the application. Never commit the key.
5. Select a saved posting with a job description in **Shortlist**, click **Tailor Resume**, accept the privacy notice, select the resume, and click **Analyze Resume**. Review the results and use **Copy Suggestions** if desired.

The offline demo can be used for Shortlist functionality without live job-board requests. AI analysis still requires internet access and a valid OpenAI API key with available credits. Scanned PDFs without readable text cannot be analyzed by the current extractor.

To configure company boards, create a properties file containing `boardToken=Company Name`
entries and supply its path:

```bash
java -jar target/TeamProject-1.0-SNAPSHOT.jar --boards /path/to/boards.properties
```

Greenhouse board connectivity can be checked separately from the UI and unit tests:

```bash
java -jar target/TeamProject-1.0-SNAPSHOT.jar --check-api
```

Tests use local HTTP fixtures and run without an internet connection once dependencies
are installed. `mvn validate` runs Checkstyle; `mvn verify` also tests and packages.
`mvn spotless:apply` applies the course Google formatter (run it with JDK 11).
See the [Finder design](docs/design/finder.md) for CA boundaries and acceptance coverage.

### Shortlist and AI regression tests

- [`FinderShortlistConcurrencyTest`](src/test/java/view/FinderShortlistConcurrencyTest.java) verifies that an already-displayed posting can be saved before an active Finder search finishes, in both offline and live tab configurations.
- [`ShortlistIntegrationTest`](src/test/java/app/ShortlistIntegrationTest.java) includes a regression test that holds a recommendation search open and verifies that the Shortlist loads independently.
- [`ProfileWorkflowTest`](src/test/java/view/ProfileWorkflowTest.java) verifies that recommendations wait for pending profile creation and updates without requiring a manual refresh.
- [`TailorResumeInteractorTest`](src/test/java/use_case/ai_resume_tailor/TailorResumeInteractorTest.java) and [`OpenAiResumeTailoringServiceTest`](src/test/java/data_access/OpenAiResumeTailoringServiceTest.java) cover the AI use-case logic and API integration using injected test dependencies.

Run the full test suite, Checkstyle, packaging, and JaCoCo report with:

```bash
mvn clean verify
```

The HTML coverage report is generated at `target/site/jacoco/index.html`.

---
