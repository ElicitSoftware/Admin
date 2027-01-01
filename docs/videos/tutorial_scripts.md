# ElicitSurvey Admin video tutorials: narration scripts

Fifteen screencasts with voice-over, one playlist: a new console set up, a survey installed, people
registered, invited and followed to their reports. Draft of 2026-12-26, written from the
administrator's manual (`docs/manual/elicit-admin-manual.tex`).

## How to use these scripts

- **Left column: what the screen does. Right column: what is said.** A line is spoken while
  its action happens, or just after.
- **Lengths** are what the recording came to: every video is about a minute.
- **The voice** is `female-nova`: Kokoro's `af_nova` at 0.95 of its own pace
  (`tools/narrate.py`). The right column is the text it speaks, so write there what should be
  heard and nothing else.
- **The pictures are recorded from a running console**, not drawn: `tools/videos.mjs` holds each
  video's pointer moves, clicks and keys, line by line, and waits for the voice. Change a row
  here and change its step there. See `README.md` for how a video is made.
- **One console runs through the series.** Video 2 starts on a new installation, and **each
  video starts where the one before it ended**. Video 1 is the exception: it tours the console
  the others set up, so it is recorded last.
- **Words to keep** (the manual's): the credential a respondent types is the "access code",
  never a token. A "subject" is a person you registered; a "respondent" is that person as the
  survey sees them. Say "department", "message template", "survey definition", and "apply" a
  definition.
- **Said aloud:** `tools/narrate.py` respells what is written for the eye (`RESPELL`: ".esurvey"
  is said "dot e survey", "OIDC" is spelled out) and corrects what the voice misreads (`SAID`).

## What the series sets up

The department **Riverside Clinic** (code `RIV`), one message template, the **Census Household
Survey** (`fixtures/census-household-survey.esurvey`, the umbrella's census sample exported from
Author), the user `robin.patel`, the subject Dana Winters and the ten subjects of
`fixtures/subjects.csv`. Before video 8, off camera, six of them finish the survey and two stop
part-way (`tools/respondent.mjs`), so the later videos have every status to show.

---

## 1. The console at a glance

**Length:** 0:58. **Start:** the console the series set up, signed in as `admin`, on Search
Subjects with every subject listed. Recorded last.

| On screen | Narration |
|---|---|
| Search Subjects. Pointer on the console's name. | This is the ElicitSurvey admin console. It's where a site registers the people it surveys, invites them, and follows their progress. |
| Pointer down Search Subjects, Register Subjects, Participation. | The navigation on the left is the whole console. Search Subjects, Register Subjects and Participation are the day's work, open to every account. |
| Click Admin. Pointer down its screens. | Admin holds the administrator's screens: departments, message templates, users, and the survey definitions. |
| Click System. Pointer down its screens. | System holds read-only screens that report on the site itself. |
| Pointer on Manual, on the language selector, then on Logout. | The header carries the manual, and a language selector when the site offers more than one language. Logout is at the foot of the navigation. |
| Pointer on a subject's name, status and access code. | A few words the console uses. A subject is a person you've registered. A respondent is that same person as the survey sees them. And the access code is what they enter to reach their survey. |
| Hold. | In this series we set up a new console, install a survey, register people, and follow them to their reports. |

---

## 2. Sign in and create the first department

**Length:** 1:03. **Start:** a new installation with no department and no survey, the browser on
the identity provider's sign-in page.

| On screen | Narration |
|---|---|
| Type `admin` and the password. Click Sign In. | The console never asks for a password itself. It hands you to your site's identity provider, and you sign in there. |
| The notice No department assigned. | On a new installation, the first administrator meets this notice. The account has no department, so the console has nothing to show. |
| Click Add a department. The empty Departments list. Click New Department. | A department is the group a subject belongs to. Choose Add a department, then New Department. |
| Type `Riverside Clinic` and the code `RIV`. | Give it a name, and optionally a short code. The code is how another ElicitSurvey site recognizes this department. |
| Pointer on Default message ID, which reads 1. | Default message ID names the message template sent to this department's subjects. It starts at one. We haven't written a template yet, and the first one will get that ID. |
| Type `surveys@riverside.example.org` in From email. | From email is the sender of every invitation. Use an address your mail relay is allowed to send for. |
| Pointer on Surveys. Click Create department. | Surveys lists the surveys this department runs. None is installed yet. Choose Create department. |
| The Departments list with Riverside Clinic. | The department is created and assigned to you, and the console opens. Next: the message template. |

---

## 3. Write a message template

**Length:** 0:44. **Start:** the state at the end of video 2, signed in, on Search Subjects.

| On screen | Narration |
|---|---|
| Click Admin, then Message Templates. | A message template is what a subject receives: the invitation, with their access code. Open Admin, Message Templates. |
| Click New Message Template. | Choose New Message Template. |
| Choose `text/plain` under MIME type and Riverside Clinic under Department. | Choose the format, plain text or HTML, and the department the template belongs to. |
| Type the subject line. | Write the subject line. |
| Type the body, with `<ACCESS_CODE>` on a line of its own. | Then the body. Write access code, in capitals and angle brackets, where the code should appear. It's replaced with each subject's own code as the message is sent. |
| Pointer on Message preview. | Give the survey's address too. The code alone is not a link. The preview shows the message as it will arrive. |
| Click Save. Pointer on the ID column. | Save. The list shows the template's ID, one: the ID our department already names. Next: installing a survey. |

---

## 4. Install a survey

**Length:** 0:53. **Start:** the state at the end of video 3, signed in, on Search Subjects.
**Before recording:** `fixtures/census-household-survey.esurvey`.

| On screen | Narration |
|---|---|
| Pointer on the notice No survey is installed. | A survey is built in the Author tool and arrives here as a dot e survey file. Until one is installed, the console says so on every screen. |
| Click Admin, then Apply Survey Definition. | Open Admin, Apply Survey Definition. |
| Click Upload and pick the file. | Choose Upload and select the file. You don't say whether it's a new survey or a revision: the file identifies itself. |
| The result New Survey Installed. Pointer on its lines. | The result: installed as a new survey, with the records it brought. Reporting schema rebuilt means the reporting tables are ready too. Nothing needs restarting. |
| Pointer on "This survey is in no department yet". Click Close, then Departments. | One line asks for action: a new survey is in no department yet. Close, and open Departments. |
| Click the pencil. Under Surveys, choose Census Household Survey. | Open the department with the pencil, and under Surveys, add the survey. |
| Click Update department. Pointer on the Surveys column. | Update department. Now its subjects can be registered onto the survey. To update a survey later, apply the newer file the same way. Next: users. |

---

## 5. Users and roles

**Length:** 0:57. **Start:** the state at the end of video 4, signed in, on Search Subjects.

| On screen | Narration |
|---|---|
| Click Admin, then Users. | A console account is a user. Its role says what it may do, and its departments say whose subjects it sees. Open Admin, Users. |
| Pointer on `admin` and `user`, then on the warning above. | Two accounts, admin and user, come with a new installation so that it can be signed into. The warning above asks you to rename them before going live. |
| Click Add User. Type `robin.patel`, Robin, Patel. | Choose Add User. The username must match the person's account in the identity provider. That's what ties the two together. |
| Pointer on Active. | Leave Active ticked. Clearing it later keeps the account, but stops it signing in. |
| Choose Riverside Clinic under Departments. | Choose the departments the account may reach. |
| Open Role. Pointer on `survey_user`, then `survey_admin`. Choose `survey_user`. | And the role. A user does the day's work: searching, registering, and participation. An administrator reaches everything. Choose the highest role the person needs. |
| Click Save. Pointer on the note above the list. | Save. Where a site keeps roles in its identity provider, this screen assigns departments only. The note above the list says which case you are in. Next: registering subjects. |

---

## 6. Register a subject

**Length:** 0:42. **Start:** the state at the end of video 5, signed in, on Search Subjects.

| On screen | Narration |
|---|---|
| Click Register Subjects. | Registering a subject records who they are, issues their access code, and queues their invitation. Open Register Subjects. |
| Pointer on Department and Survey. | The department and the survey are chosen for you when there is only one of each. |
| Type `MRN0142` in External ID. | External ID is optional: an identifier from another system, such as a record number. |
| Type Dana and Winters. | Fill in the first and last name. |
| Type `dana.winters@example.org` in Email. | And the email address, which is required. The invitation goes there. |
| Click Save. The notice Subject saved. | Save. The console confirms, and clears the form for the next subject. |
| Click Search Subjects, then Search. Pointer on the access code and the status. | Their access code is on Search Subjects. Choose Search, and there it is, with the status Not Started. Next: registering many at once. |

---

## 7. Register many with a CSV file

**Length:** 0:56. **Start:** the state at the end of video 6, signed in, on Register Subjects.
**Before recording:** `fixtures/subjects.csv`, ten subjects on survey 1 in department 1.

| On screen | Narration |
|---|---|
| Click CSV file structure. | To register many subjects at once, upload a CSV file. On Register Subjects, open CSV file structure to see its columns. |
| Pointer along the list of columns. | One subject per row: the survey's ID, the department's ID, an optional External ID, then the names, date of birth, email, and phone. |
| Pointer on the column notes. Close CSV file structure. | The survey's ID is shown beside its name on the department's screen. The department's ID is the number at the end of that screen's address. |
| Click Upload CSV and pick the file. | Choose Upload CSV, and pick the file. |
| The confirmation. Pointer on its counts. | Nothing is registered yet. The confirmation says how many subjects the file will register, on which survey and in which department, and lists any row it will refuse. |
| Click Import. The result, a line per subject. | Choose Import. The result lists each subject with their access code, and whether they are new or were already registered. |
| Click Close. | Close. Every one of them has an invitation queued. Next: finding subjects. |

---

## 8. Find subjects and watch progress

**Length:** 0:51. **Start:** the state at the end of video 7; before the take, off camera, six
subjects finish the survey and two stop part-way. Signed in, on Search Subjects.

| On screen | Narration |
|---|---|
| Search Subjects. Pointer on Department(s). | Search Subjects is both the directory and the progress board. Department is required, and starts at every department you reach. |
| Type `Reyes` in Last name. Click Search. | The other fields narrow the result. Type a last name, and choose Search. |
| Clear the field. Click Search. | Clear it and search again to list everyone. |
| Pointer on Status, then on a Not Started, an In Progress and a Finished row. | Status is each subject's progress. Not Started: the code was issued, but never used. In Progress: they've signed in and haven't finished. Finished: they've completed the survey. |
| Click the Status heading. Choose 25 under Page size. | Every column sorts. Page size, at the foot, sets how many rows are shown. |
| Pointer on the list. | The list refreshes itself every ten seconds, so you can watch someone move through their survey without reloading. |
| Pointer on a pencil, then on that row's access code. | To change a subject's details, use the pencil in the Edit column. Their access code doesn't change. Next: inviting and reminding. |

---

## 9. Invite and remind

**Length:** 0:44. **Start:** the state at the end of video 8, signed in, on Search Subjects with
Owen Gallagher found; the site's mailbox (Mailpit) open in a second tab.

| On screen | Narration |
|---|---|
| Pointer on the row of Owen Gallagher, Not Started. | Registering a subject queues their invitation, and the console sends queued mail every five minutes. So a new subject is invited without anyone doing anything more. |
| Under Action, choose Send email. | A reminder goes from the subject's row, one subject at a time. In the Action column, choose Send email. |
| Click Submit. The notice Email sent successfully. | A Submit button appears. Nothing is sent until you choose it. |
| The mailbox. Click the newest message. | What's sent is the template the subject's department names, to the subject's own address, with their access code filled in. |
| Pointer on the subject line, the sender, and the code in the body. | Here it is in a test mailbox: the subject line, the sender, which is the department's From email, and the access code. |
| Back on the console. | A reminder is the same action again. Next: reports. |

---

## 10. Print a respondent's reports

**Length:** 0:42. **Start:** the state at the end of video 9, signed in, on Search Subjects.

| On screen | Narration |
|---|---|
| Type `Reyes`, click Search. Pointer on Finished. | A report is made from a respondent's answers, once they have finished. Find the subject on Search Subjects. Their status must read Finished. |
| Under Action, choose Print reports. Click Submit. | In their Action column, choose Print reports, then Submit. |
| The notice Reports generated successfully. | The console assembles the reports as one PDF and hands it to the browser. Print or save it from there. |
| Pointer on the respondent. | The reports belong to the survey, not the console. Its author chose them in the Author tool: here, a summary of the respondent's answers. |
| Click System, then Connections. | If one report fails, the PDF carries an error block in its place, and the others print as usual. System, Connections lists the report services, and checks that each one answers. Next: participation. |

---

## 11. Participation

**Length:** 0:58. **Start:** the state at the end of video 10, signed in, on Search Subjects.

| On screen | Narration |
|---|---|
| Click Participation. | Participation shows how one survey is doing across your departments, as counts. It never shows a person. |
| Pointer on Survey, Departments and the two dates. | Choose the survey. Departments starts at all of yours, and the two dates narrow it by when subjects were registered. |
| Scroll to the table of measures. Pointer on Registered, the rates, Stalled. | First, the counts: registered, not started, in progress, finished, and the rates built on them. Stalled counts people in progress who haven't touched the survey for two weeks: the ones to remind. |
| Pointer on a count that reads < 5. | A count from one to four reads less than five, so that a narrow filter can't point at one person. |
| Scroll through By department, By week and Progress. | Below: the same by department and by week. Then Progress: where people still in the survey stopped, and how long each step took those who finished. |
| Scroll through Marked questions. | Last, the marked questions: the ones the survey's author marked for this report, with how often each was answered, and how the answers spread. Free text is counted, never shown. |
| Scroll to the top. Pointer on Download CSV and Download PDF. | Download CSV and Download PDF save what the page shows. Next: moving a respondent. |

---

## 12. Move a respondent between sites

**Length:** 0:53. **Start:** the state at the end of video 11, signed in, on Search Subjects with
Marcus Bell found.

| On screen | Narration |
|---|---|
| Pointer on the row of Marcus Bell, Finished. | A respondent can be moved from one ElicitSurvey site to another: a clinic sending its finished respondents to a study's main site, say. Both sites must have the same survey installed. |
| Under Action, choose Export. Click Submit. | At the sending site, find the respondent, choose Export in their Action column, then Submit. |
| Pointer on the respondent's access code. | The browser downloads a dot e survey file holding that one respondent: their answers, their subject record, their department's code, and their access code. |
| Click Admin, then Import Respondent. Pointer on Upload. | At the receiving site, open Admin, Import Respondent, choose Upload, and select the file. |
| Pointer on the page's text. | Three things must be true there, or the import is refused with the reason. The same survey is installed. A department with the same code exists. And the access code isn't already in use. |
| Hold. | An imported respondent arrives as they left: finished stays finished. Next: exporting a definition. |

---

## 13. Export a definition and rename its reporting schema

**Length:** 0:52. **Start:** the state at the end of video 12, signed in, on Search Subjects.

| On screen | Narration |
|---|---|
| Click Admin, then Export Survey Definition. Pointer along the columns. | Export Survey Definition lists every survey installed here, with its key, the revision this site runs, and its reporting schema. |
| Click Download. | Download takes the definition as a file. It carries the survey's structure only, never respondent data. Apply it at another site, or open it in the Author tool. |
| Pointer on "Every download is a fresh revision". | Each download is a fresh revision. To roll one revision out to several sites, download once and distribute that file. |
| Pointer on the schema's name. Click Rename. | Every survey has a reporting schema in the database, where its answers are laid out for analysts. To change its name, choose Rename. |
| Type `report_census`. | Type the new name: lower-case letters, digits, and underscores. |
| Pointer on the caution. | Nothing inside ElicitSurvey is affected. But queries and reporting tools outside ElicitSurvey that use the old name will need the new one. |
| Click Rename. Pointer on the new name in the list. | Rename, and the list shows it. Next: the System screens. |

---

## 14. The System screens

**Length:** 0:56. **Start:** the state at the end of video 13, signed in, on Search Subjects.

| On screen | Narration |
|---|---|
| Click System, then Overview. | The System screens report what this site is running, and test what it depends on. None of them changes anything. Open System, Overview. |
| Pointer on Running, Health, Required settings. | Overview: the version, the health of each area, and whether the required settings were supplied. |
| Scroll to Setup still outstanding. | Setup still outstanding is the part to read first on a new installation. Each item links to the screen that fixes it. |
| Click Database. Scroll. | Database shows both connections, the migrations applied, and what the database holds. |
| Click Branding, then Email. Pointer on Send test email. | Branding shows where each brand asset came from. Email shows the mail settings, and sends a test message through the same relay that invitations use. |
| Click Connections, then Check all. | Connections lists every service this site calls. Check all sends each one a harmless request. |
| Click OIDC. | And OIDC shows the identity you're signed in with, and the roles that reached the console. It's the screen that answers: why can't this account see that? Next: languages. |

---

## 15. Read the console in your language

**Length:** 0:39. **Start:** the state at the end of video 14, signed in, on Search Subjects. The
site offers Spanish and Arabic beside English.

| On screen | Narration |
|---|---|
| Pointer on the language selector. | When a site offers more than one language, a selector appears at the right of the header. |
| Open it and choose Español. | Choose it, and choose a language. |
| The console in Spanish. Pointer on the navigation. | The console reloads in that language. The choice lasts for your browser session, and changes nobody else's console. |
| Choose Arabic. The layout turns right to left. | For a language written right to left, such as Arabic, the whole layout turns. |
| Pointer on the list. Choose English. | Text a language doesn't translate is shown in English rather than left blank. And the survey's own questions aren't translated here; those are the author's to write. |
| Hold. | Which languages are offered is set when the site is installed. That's the series. Thanks for watching. |
