# Translation request: ElicitSurvey Admin

This document is generated from the application's English text file and is meant to be handed,
as is, to a translator or to an AI translation agent. It contains everything needed to produce a
complete language file for one target language. A finished translation is placed in this
repository's `i18n/` directory, alongside this document, and is packaged into the application at
build time, so it ships with the release and travels with the version of the code it was made
against.

## About the application

ElicitSurvey Admin is the administration console of the ElicitSurvey platform. Survey administrators
and clinical or research staff use it to register subjects, generate and send survey invitation
access codes, track each subject's progress, download reports, manage departments, message
templates and user accounts, and install survey definitions. The texts below are the console's
own words: navigation items, buttons, grid column headers, form labels, dialogs, notifications
and short help texts. Data entered by staff (names, departments, template bodies) and the survey
definitions themselves are not included and stay as entered.

**Audience and tone:** professional staff in a healthcare or research setting. Use clear,
concise, gender-neutral language and the formal register where the language distinguishes one
(for example *usted* in Spanish). Keep button labels short.

## Glossary and words to keep

| Term | Meaning | Rule |
|------|---------|------|
| ElicitSurvey | Product name | Never translate or transliterate; always one word, never "Elicit" alone |
| access code | The credential a subject types to open their survey | Translate consistently; never call it a "token" or "password" |
| subject / respondent | The person invited to take a survey (subject before, respondent once they answer) | Keep the distinction |
| department | Organizational unit that owns subjects and templates | Translate consistently |
| message template | Stored invitation or reminder email text | Translate consistently |
| survey definition | The authored survey installed into this console (the `.elicit` file) | Translate consistently; "apply" installs or updates it |
| role, administrator, user | Access levels | Translate consistently |
| content language | A language a survey's own questions and options are published in, as opposed to the language of the console itself | Translate consistently; keep it distinct from the console's language |
| base language | The language a survey's content is written in, and the one every untranslated string falls back to | Translate consistently |
| PDF, CSV, JSON, HTTP, OIDC, API, ID, URL | Technical names | Keep as written |

## Rules for the translation

1. Keep every placeholder such as `{0}`, `{1}` exactly as written; move it inside the sentence
   where the language needs it, but never remove, rename or reorder it with another placeholder.
2. Where a row is flagged **params**, the value is processed by Java MessageFormat: any apostrophe
   in your translation must be doubled (`l''accès`). Rows without the flag may use a single
   apostrophe normally.
3. Where a row is flagged **html**, keep the HTML tags and translate only the text between them.
4. Respect the *Max length* column where given; these strings sit in buttons, menus and grid headers.
5. Do not translate the keys (the first column). Do not add, remove or reorder keys.
6. For right-to-left languages, write the text naturally; the console mirrors the layout.
7. Return exactly one file named `translations_<tag>.properties` (for example
   `translations_es_419.properties`, `translations_ar.properties`), UTF-8 encoded, with the same
   keys in the same order as the English file at the end of this document, one `key=translation`
   per line, and a first line `# Reviewed by <name or agent>, <date>`.

## Brand strings

Deployments mount their own brand. The organization name shown in the header comes from the
brand's own files and is translated there, not in this file, through a `localized` block keyed
by language tag in `brand-config.json` (`name`, `organization`) and `brand-info.json`
(`description`):

```json
{
  "name": "Healthcare Test Brand",
  "organization": "Healthcare Test Organization",
  "localized": {
    "es-419": { "name": "Marca de prueba de salud", "organization": "Organización de prueba de salud" },
    "ar": { "name": "علامة الرعاية الصحية التجريبية", "organization": "مؤسسة الرعاية الصحية التجريبية" }
  }
}
```

The base `name` also derives a technical identifier and must stay as it is.

## Strings to translate

Every row is one key in `translations.properties`. Return a file `translations_<tag>.properties` with exactly these keys in this order, one `key=translation` per line, UTF-8, no additions and no omissions.

| Key | English | Where it appears | Max length | Notes |
|-----|---------|------------------|------------|-------|
| `common.language` | Language | Header · language selector accessible name | 20 |  |
| `common.logoAlt` | {0} logo | Header · logo image alternative text | 40 | params: {0} = organization name |
| `common.appTitle` | {0} {1} | Header · application title | 40 | params: {0} = organization name, {1} = application type; identical in most languages (reorder only) |
| `common.appTitle.default` | ElicitSurvey {0} | Header · application title when no brand is mounted | 40 | params: {0} = application type; identical in most languages, ElicitSurvey stays one word |
| `common.appType.admin` | Admin | Header · the word appended to the organization name | 20 |  |
| `common.save` | Save | Any form · button | 15 |  |
| `common.cancel` | Cancel | Any form · button | 15 |  |
| `common.close` | Close | Any dialog · button | 15 |  |
| `common.edit` | Edit | Any grid · button | 15 |  |
| `common.search` | Search | Search screens · button | 15 |  |
| `common.yes` | Yes | Confirmation dialogs · button | 10 |  |
| `common.no` | No | Confirmation dialogs · button | 10 | identical |
| `registerView.pageTitle` | Register subjects | Register subjects page · browser tab title | 30 |  |
| `registerView.firstName` | First name | Register subjects page · form field label | 25 |  |
| `registerView.lastName` | Last name | Register subjects page · form field label | 25 |  |
| `registerView.middleName` | Middle name | Register subjects page · form field label | 25 |  |
| `registerView.dob` | Date of birth | Register subjects page · date picker label | 25 |  |
| `registerView.datePicker.today` | Today | Register subjects page · date picker "today" button | 10 |  |
| `registerView.email` | Email | Register subjects page · form field label | 25 |  |
| `registerView.phone` | Phone | Register subjects page · form field label | 25 |  |
| `registerView.xid` | External ID | Register subjects page · form field label; the caller's own identifier for the subject | 25 |  |
| `registerView.error.departmentRequired` | Department is required | Register subjects page · field error | 60 |  |
| `registerView.error.surveyRequired` | Survey is required | Register subjects page · field error | 60 |  |
| `registerView.error.firstNameRequired` | First name is required | Register subjects page · field error | 60 |  |
| `registerView.error.lastNameRequired` | Last name is required | Register subjects page · field error | 60 |  |
| `registerView.error.firstNameTooLong` | First name can be at most {0} characters | Register subjects page and CSV import · field error; also in a refused CSV row or API record | 60 | params: {0} = the most characters allowed |
| `registerView.error.lastNameTooLong` | Last name can be at most {0} characters | Register subjects page and CSV import · field error; also in a refused CSV row or API record | 60 | params: {0} = the most characters allowed |
| `registerView.error.middleNameTooLong` | Middle name can be at most {0} characters | Register subjects page and CSV import · field error; also in a refused CSV row or API record | 60 | params: {0} = the most characters allowed |
| `registerView.error.dobPast` | Date of birth must be in the past | Register subjects page · field error | 60 |  |
| `registerView.error.emailInvalid` | Enter a valid email address | Register subjects page · field error | 60 |  |
| `registerView.error.emailTooLong` | Email address can be at most {0} characters | Register subjects page and CSV import · field error; also in a refused CSV row or API record | 60 | params: {0} = the most characters allowed |
| `registerView.error.phoneFormat` | Phone must be ###-###-#### | Register subjects page · field error; keep ###-###-#### | 60 |  |
| `registerView.error.duplicateXid` | Duplicate entry: a subject with the external ID {0} already exists for this department. | Register subjects page · notification | 120 | params: {0} = external ID |
| `registerView.error.databaseTitle` | Database error | Register subjects page · error dialog title | 30 |  |
| `registerView.error.database` | Database error: {0} | Register subjects page · error dialog text | 120 | params: {0} = technical error text |
| `registerView.btnUpdate` | Update subject | Register subjects page · primary button when editing | 20 |  |
| `registerView.btnUploadCsv` | Upload CSV | Register subjects page · upload button | 20 |  |
| `registerView.upload.dropFile` | Drop a CSV file here | Register subjects page · upload drop-zone hint | 40 |  |
| `registerView.upload.error.tooBig` | The file is too big (5 MB maximum) | Register subjects page · upload error | 60 |  |
| `registerView.upload.error.wrongType` | Only .csv files can be uploaded | Register subjects page · upload error | 60 |  |
| `registerView.upload.error.tooMany` | Upload one file at a time | Register subjects page · upload error | 60 |  |
| `registerView.csvImport.successTitle` | CSV import succeeded | Register subjects page · success dialog title | 30 |  |
| `registerView.csvImport.errorTitle` | CSV import error | Register subjects page · error dialog title | 30 |  |
| `registerView.csvImport.summary.heading` | Successfully imported {0} subjects: | Register subjects page · CSV import result dialog, heading above the per-subject list | 60 | params: {0} = number of subjects, always 2 or more |
| `registerView.csvImport.summary.headingOne` | Successfully imported 1 subject: | Register subjects page · CSV import result dialog, heading above a single-subject list | 60 |  |
| `registerView.csvImport.summary.subject` | {0} — {1} | Register subjects page · CSV import result dialog, one line per imported row | 100 | params: {0} = import outcome from the service, left in English; {1} = the subject's name, external id and access code; the value is punctuation only, so it is identical in most languages |
| `registerView.csvImport.summary.xid` | xid {0} | Register subjects page · CSV import result dialog, the subject's external id inside a result line | 30 | params: {0} = the external id itself |
| `registerView.csvImport.summary.accessCode` | access code {0} | Register subjects page · CSV import result dialog, the subject's access code inside a result line | 40 | params: {0} = the access code itself |
| `registerView.csvImport.errorsHeading` | Errors: | Register subjects page · CSV import result dialog, heading above the list of errors the service returned | 30 |  |
| `registerView.csvImport.lineErrorsHeading` | Import completed with errors: | Register subjects page · CSV import error dialog, heading above the list of rejected rows | 60 |  |
| `registerView.apiDoc.title` | REST API instructions | Register subjects page · collapsible section title | 40 |  |
| `registerView.error.subjectNotFound` | Subject not found. | Register subjects page · notification | 80 |  |
| `registerView.error.notYourDepartment` | This subject belongs to a department you are not assigned to. Nothing was changed. | Register subjects page · notification | 120 |  |
| `registerView.error.surveyNotOffered` | This department does not register subjects onto that survey. Choose one of its surveys. | Register subjects page · notification when the chosen survey is not one of the department's | 110 |  |
| `registerView.csvImport.failed` | The file could not be imported. The details are in the application log. | Register subjects page, CSV import · text of the error dialog | 120 |  |
| `registerView.csvConfirm.title` | Import these subjects? | Register subjects page, CSV import · title of the confirmation dialog | 40 |  |
| `registerView.csvConfirm.intro` | The file will register {0} subject(s): | Register subjects page, CSV import · confirmation dialog, above the list of surveys and departments | 60 | params: {0} = number of subjects |
| `registerView.csvConfirm.group` | {0} — {1}: {2} | Register subjects page, CSV import · one line of the confirmation | 80 | params: {0} = survey name, {1} = department name, {2} = number of subjects; punctuation only, so identical in most languages |
| `registerView.csvConfirm.refused` | These {0} line(s) will be refused: | Register subjects page, CSV import · confirmation dialog, above the refused lines | 50 | params: {0} = number of lines |
| `registerView.csvConfirm.import` | Import | Register subjects page, CSV import · confirm button of the confirmation dialog | 15 |  |
| `registerView.unknownDepartment` | Unknown | Register subjects page · department name fallback | 20 |  |
| `registerView.error.excludedXid` | External ID {0} is in the exclude list for department {1} | Register subjects page · notification | 100 | params: {0} = external ID, {1} = department name |
| `registerView.subjectSaved` | Subject saved | Register subjects page · notification | 30 |  |
| `registerView.error.fixValidation` | Please fix the validation errors | Register subjects page · notification | 60 |  |
| `registerView.error.accessCode` | Error generating a new access code. Please try again | Register subjects page · notification | 80 |  |
| `registerView.subjectUpdated` | Subject updated | Register subjects page · notification | 30 |  |
| `registerView.survey` | Survey | Register subjects page · survey selector label | 20 |  |
| `registerView.department` | Department | Register subjects page · department selector label | 20 |  |
| `registerView.csvDoc.title` | CSV file structure | Register subjects page · collapsible section title | 40 |  |
| `registerView.intro.methods` | You can register subjects individually using the form, a REST API, or by uploading a CSV file with multiple subjects. | Register subjects page · paragraph | 160 |  |
| `registerView.intro.clickBelow` | Click below to see the required CSV file format and examples: | Register subjects page · paragraph | 80 |  |
| `registerView.csvDoc.columnsIntro` | The CSV file should contain the following columns in order: | Register subjects page · paragraph (also used in the API instructions) | 80 |  |
| `registerView.csvDoc.comments` | All rows starting with a '#' character are treated as comments and ignored. | Register subjects page · paragraph; keep the '#' character | 100 |  |
| `registerView.csvDoc.columnDescriptions` | Column descriptions: | Register subjects page · heading | 30 |  |
| `registerView.csvDoc.example` | Example CSV data: | Register subjects page · heading | 30 |  |
| `registerView.csvDoc.col.departmentId` | Integer (required) - must be a valid department ID for the user | Register subjects page · CSV column description; column names stay in English | 80 |  |
| `registerView.csvDoc.col.firstName` | String (required) - the subject's first name | Register subjects page · CSV column description | 60 |  |
| `registerView.csvDoc.col.lastName` | String (required) - the subject's last name | Register subjects page · CSV column description | 60 |  |
| `registerView.csvDoc.col.middleName` | String (optional) - the subject's middle name | Register subjects page · CSV column description | 60 |  |
| `registerView.csvDoc.col.dob` | Date (optional) - date of birth in yyyy-MM-dd or MM/dd/yyyy format | Register subjects page · CSV column description; keep the date patterns | 80 |  |
| `registerView.csvDoc.col.email` | String (required) - a valid email address | Register subjects page · CSV column description | 60 |  |
| `registerView.csvDoc.col.phone` | String (optional) - phone number in ###-###-#### format | Register subjects page · CSV column description; keep ###-###-#### | 60 |  |
| `registerView.csvDoc.col.xid` | String (optional) - external ID for the subject | Register subjects page · CSV column description | 60 |  |
| `registerView.csvDoc.col.surveyId` | Integer (required) - the ID of the survey to register the subject onto; the department must have that survey | Register subjects page · CSV column description; follows the bold column name | 120 |  |
| `registerView.apiDoc.intro` | You can also add subjects programmatically using the REST API endpoints. | Register subjects page (API instructions) · paragraph | 100 |  |
| `registerView.apiDoc.single.h` | 1. Single subject registration | Register subjects page (API instructions) · heading | 40 |  |
| `registerView.apiDoc.endpoint` | Endpoint: | Register subjects page (API instructions) · heading | 20 | identical |
| `registerView.apiDoc.authentication` | Authentication: | Register subjects page (API instructions) · heading | 20 |  |
| `registerView.apiDoc.contentType` | Content-Type: | Register subjects page (API instructions) · heading; HTTP header name | 20 | identical |
| `registerView.apiDoc.requestBodyExample` | Request body example: | Register subjects page (API instructions) · heading | 40 |  |
| `registerView.apiDoc.bulk.h` | 2. Bulk subject registration | Register subjects page (API instructions) · heading | 40 |  |
| `registerView.apiDoc.requestBodyArray` | Request body example (array of subjects): | Register subjects page (API instructions) · heading | 60 |  |
| `registerView.apiDoc.csvUpload.h` | 3. CSV file upload (REST API) | Register subjects page (API instructions) · heading | 40 |  |
| `registerView.apiDoc.auth.importerRole` | Requires a Bearer token with the elicit_importer role and no other ElicitSurvey role, for a client entered on the Import Clients page | Register subjects page (API instructions) · paragraph; role name and "Bearer" stay as written; Import Clients is the menu item mainLayout.nav.importClients | 160 |  |
| `registerView.apiDoc.requestBody` | Request body: | Register subjects page (API instructions) · heading | 20 |  |
| `registerView.apiDoc.requestBodyFile` | Form field 'file' containing a CSV file with subject data | Register subjects page (API instructions) · paragraph; 'file' is the field name | 80 |  |
| `registerView.apiDoc.csvFormat` | CSV file format: | Register subjects page (API instructions) · heading | 30 |  |
| `registerView.apiDoc.columnRequirements` | Column requirements: | Register subjects page (API instructions) · paragraph | 30 |  |
| `registerView.apiDoc.columnRequirementsList` | • surveyId: Integer (required) - the survey to register onto; the department must have it • departmentId: Integer (required) - valid department ID • xid: String (optional) - external ID for the subject • firstName: String (required) - the subject's first name • lastName: String (required) - the subject's last name • middleName: String (optional) - the subject's middle name • dob: Date (optional) - format yyyy-MM-dd or MM/dd/yyyy • email: String (required) - a valid email address • phone: String (optional) - format ###-###-#### | Register subjects page (API instructions) · preformatted list, one column per line; keep column names, • and | 600 |  |
| `registerView.apiDoc.csvExample` | CSV example: | Register subjects page (API instructions) · heading | 30 |  |
| `registerView.apiDoc.webUpload.h` | 4. CSV file upload (web interface) | Register subjects page (API instructions) · heading | 40 |  |
| `registerView.apiDoc.webUpload.p` | You can also upload a CSV file using the upload component above in the web interface. | Register subjects page (API instructions) · paragraph | 100 |  |
| `registerView.apiDoc.response.h` | Response format (all endpoints) | Register subjects page (API instructions) · heading | 40 |  |
| `registerView.apiDoc.response.single` | Response example (single subject): | Register subjects page (API instructions) · heading | 40 |  |
| `registerView.apiDoc.response.bulk` | Response example (bulk subjects): | Register subjects page (API instructions) · heading | 40 |  |
| `registerView.apiDoc.notes.h` | Important notes: | Register subjects page (API instructions) · heading | 30 |  |
| `registerView.apiDoc.notes.exclusion` | • XID exclusion: subjects with XIDs in the exclusion list are not created | Register subjects page (API instructions) · bullet paragraph; keep • and XID | 120 |  |
| `registerView.apiDoc.notes.duplicates` | • Duplicate detection: existing subjects (same XID and department) are identified | Register subjects page (API instructions) · bullet paragraph; keep • and XID | 120 |  |
| `registerView.apiDoc.notes.individual` | • Individual processing: in bulk requests, each subject is processed independently | Register subjects page (API instructions) · bullet paragraph; keep • | 120 |  |
| `registerView.apiDoc.notes.auth` | • Authentication: all endpoints require valid Bearer token authentication | Register subjects page (API instructions) · bullet paragraph; keep • and "Bearer" | 120 |  |
| `registerView.apiDoc.notes.departments` | • Departments: an import client registers subjects only in the departments its record on the Import Clients page is assigned to; a client with no active record there is refused | Register subjects page (API instructions) · bullet paragraph; keep • | 200 |  |
| `searchView.pageTitle` | Subject search | Subject search · browser tab title | 30 |  |
| `searchView.heading` | Subject search | Subject search · heading | 40 |  |
| `searchView.noUser.loggedIn` | You have successfully signed in with the identity provider. | Subject search (no matching user) · paragraph | 100 |  |
| `searchView.noUser.before` | Unfortunately, there is no user named | Subject search (no matching user) · text before the user name | 60 |  |
| `searchView.noUser.after` | in the application, or the user is inactive. | Subject search (no matching user) · text after the user name | 60 |  |
| `searchView.noUser.help` | Please ask an ElicitSurvey administrator for help. | Subject search (no matching user) · paragraph | 60 |  |
| `searchView.filter.departments` | Department(s) | Subject search · department filter label | 20 |  |
| `searchView.filter.allDepartments` | All departments | Subject search · department filter option selecting every department | 30 |  |
| `searchView.filter.autoRegistered` | Auto-registered | Subject search · department filter option, and the department column, for respondents Survey auto-registered from an access code (they have no department) | 30 |  |
| `searchView.filter.accessCode` | Access code | Subject search · filter field label | 20 |  |
| `searchView.filter.firstName` | First name | Subject search · filter field label | 20 |  |
| `searchView.filter.lastName` | Last name | Subject search · filter field label | 20 |  |
| `searchView.filter.email` | Email | Subject search · filter field label | 20 |  |
| `searchView.filter.phone` | Phone | Subject search · filter field label | 20 |  |
| `searchView.grid.accessCode` | Access code | Subject search · grid column header | 20 |  |
| `searchView.grid.department` | Department | Subject search · grid column header | 20 |  |
| `searchView.grid.firstName` | First name | Subject search · grid column header | 20 |  |
| `searchView.grid.middleName` | Middle name | Subject search · grid column header | 20 |  |
| `searchView.grid.lastName` | Last name | Subject search · grid column header | 20 |  |
| `searchView.grid.email` | Email | Subject search · grid column header | 20 |  |
| `searchView.grid.phone` | Phone | Subject search · grid column header | 20 |  |
| `searchView.grid.created` | Created | Subject search · grid column header (creation date) | 20 |  |
| `searchView.grid.status` | Status | Subject search · grid column header (survey status) | 20 |  |
| `searchView.grid.action` | Action | Subject search · grid column header | 20 |  |
| `searchView.action.placeholder` | Select action | Subject search · action dropdown placeholder | 20 |  |
| `searchView.action.btnSubmit` | Submit | Subject search · button that runs the chosen action | 15 |  |
| `searchView.action.sendEmail` | Send email | Subject search · action option | 20 | dynamic: key built as searchView.action.<action> |
| `searchView.action.printReports` | Print reports | Subject search · action option | 20 | dynamic: key built as searchView.action.<action> |
| `searchView.action.export` | Export | Subject search · action option | 20 | dynamic: key built as searchView.action.<action> |
| `searchView.action.emailSent` | Email sent successfully | Subject search · notification | 60 |  |
| `searchView.action.emailFailed` | Failed to send the email. Check the server logs for details. | Subject search · notification | 100 |  |
| `searchView.action.emailError` | Failed to send the email: {0} | Subject search · notification | 100 | params: {0} = technical error text |
| `searchView.action.reportsGenerated` | Reports generated successfully | Subject search · notification | 60 |  |
| `searchView.action.reportsError` | Failed to generate the reports: {0} | Subject search · notification | 100 | params: {0} = technical error text |
| `searchView.action.exportDownloading` | Export downloading... | Subject search · notification | 40 |  |
| `searchView.error.selectDepartments` | Please select one or more departments | Subject search · notification | 60 |  |
| `editDepartmentView.name` | Department name | Edit department · field label | 30 |  |
| `editDepartmentView.code` | Department code | Edit department · field label | 30 |  |
| `editDepartmentView.code.helper` | Short abbreviation for the department (e.g. CARD, HR) | Edit department · field helper text | 80 |  |
| `editDepartmentView.defaultMessageId` | Default message ID | Edit department · field label | 30 |  |
| `editDepartmentView.defaultMessageId.helper` | ID of an existing message template, sent on registration | Edit department · field helper text | 60 |  |
| `editDepartmentView.fromEmail` | From email | Edit department · field label | 30 |  |
| `editDepartmentView.fromEmail.helper` | Email address that appears as the sender of department communications | Edit department · field helper text | 100 |  |
| `editDepartmentView.surveys` | Surveys | Edit department page · label of the multi-select of surveys | 30 |  |
| `editDepartmentView.surveys.helper` | The surveys this department's subjects may be registered onto | Edit department page · helper text under the surveys multi-select | 80 |  |
| `editDepartmentView.surveys.item` | {0} (ID {1}) | Edit department page · one survey in the multi-select: its name and the ID a CSV file names it by | 60 | params: {0} = survey name, {1} = survey ID number; identical in languages that write ID as is |
| `editDepartmentView.btnCreate` | Create department | Edit department · primary button in create mode | 25 |  |
| `editDepartmentView.btnUpdate` | Update department | Edit department · primary button in edit mode | 25 |  |
| `editDepartmentView.title.create` | Create new department | Edit department · browser tab title in create mode | 40 |  |
| `editDepartmentView.title.edit` | Edit department: {0} | Edit department · browser tab title in edit mode | 40 | params: {0} = department name |
| `editDepartmentView.created` | Department created successfully | Edit department · notification | 60 |  |
| `editDepartmentView.updated` | Department updated successfully | Edit department · notification | 60 |  |
| `editDepartmentView.error.nameRequired` | Department name is required | Edit department · field error | 60 |  |
| `editDepartmentView.error.nameLength` | Department name must be 1-255 characters | Edit department · field error | 60 |  |
| `editDepartmentView.error.codeLength` | Department code must be 100 characters or less | Edit department · field error | 60 |  |
| `editDepartmentView.error.defaultMessageIdRequired` | Default message ID is required | Edit department · field error | 60 |  |
| `editDepartmentView.error.defaultMessageIdLength` | Default message ID must be 1-100 characters | Edit department · field error | 60 |  |
| `editDepartmentView.error.fromEmailRequired` | From email is required | Edit department · field error | 60 |  |
| `editDepartmentView.error.fromEmailInvalid` | Please enter a valid email address | Edit department · field error | 60 |  |
| `editDepartmentView.error.fromEmailLength` | From email must be 50 characters or less | Edit department · field error | 60 |  |
| `editDepartmentView.error.notFound` | Department not found | Edit department · notification | 40 |  |
| `editDepartmentView.error.invalidId` | Invalid department ID | Edit department · notification | 40 |  |
| `editDepartmentView.error.fixValidation` | Please fix the validation errors before saving | Edit department · notification | 80 |  |
| `editDepartmentView.error.nameExists` | Department name already exists. Please choose a different name. | Edit department · notification | 100 |  |
| `editDepartmentView.error.codeExists` | Department code already exists. Please choose a different code. | Edit department · notification | 100 |  |
| `editDepartmentView.error.nameOrCodeExists` | A department with this name or code already exists. | Edit department · notification | 100 |  |
| `editDepartmentView.error.save` | Error saving department: {0} | Edit department · notification | 100 | params: {0} = technical error text |
| `editUserView.username` | Username | Edit user · field label | 30 |  |
| `editUserView.firstName` | First name | Edit user · field label | 30 |  |
| `editUserView.lastName` | Last name | Edit user · field label | 30 |  |
| `editUserView.active` | Active | Edit user · checkbox label | 20 |  |
| `editUserView.departments` | Departments | Edit user · multi-select label | 30 |  |
| `editUserView.role` | Role | Edit user · dropdown label | 20 |  |
| `editUserView.role.heading` | Database role assignment | Edit user · section heading | 40 |  |
| `editUserView.role.info` | Sets this user's database role fallback. Choose the user's highest role; elicit_admin implies elicit_user. | Edit user · explanatory paragraph; elicit_admin and elicit_user are role identifiers, keep as written | 200 |  |
| `editUserView.saved` | User saved | Edit user · notification | 40 |  |
| `editUserView.error.usernameRequired` | Username is required | Edit user · field error | 60 |  |
| `editUserView.error.usernameLength` | Username must be 1-255 characters | Edit user · field error | 60 |  |
| `editUserView.error.firstNameRequired` | First name is required | Edit user · field error | 60 |  |
| `editUserView.error.firstNameLength` | First name must be 1-255 characters | Edit user · field error | 60 |  |
| `editUserView.error.lastNameRequired` | Last name is required | Edit user · field error | 60 |  |
| `editUserView.error.lastNameLength` | Last name must be 1-255 characters | Edit user · field error | 60 |  |
| `editUserView.error.notFound` | User not found | Edit user · notification | 40 |  |
| `editUserView.error.fixValidation` | Please fix the validation errors before saving | Edit user · notification | 80 |  |
| `editUserView.error.usernameExists` | A user with this username already exists. | Edit user · field error and notification | 80 |  |
| `editUserView.error.usernameIsImportClient` | An import client has this name. A name is a user or an import client, never both. | Edit user · field error and notification | 120 |  |
| `surveyDefinitionExportView.title` | Export survey definition | Export survey definition · heading | 40 |  |
| `surveyDefinitionExportView.intro` | Download a survey definition file (.elicit) for any survey installed here. The file carries the survey's structure only, never respondent data, and can be applied to another ElicitSurvey deployment through Apply Survey Definition or opened in the Author tool. | Export survey definition · paragraph; "Apply Survey Definition" names a console screen, "Author" is a product name | 400 |  |
| `surveyDefinitionExportView.revisionNote` | Every download is a fresh revision of the definition as it stands right now. To roll one revision out to several sites, download once and distribute that file rather than exporting again at each site. | Export survey definition · paragraph | 300 |  |
| `surveyDefinitionExportView.empty` | No survey is installed in this deployment, so there is nothing to export. | Export survey definition · paragraph shown when no survey is installed | 120 |  |
| `surveyDefinitionExportView.grid.name` | Name | Export survey definition · grid column header | 20 |  |
| `surveyDefinitionExportView.grid.title` | Title | Export survey definition · grid column header | 20 |  |
| `surveyDefinitionExportView.grid.surveyKey` | Survey key | Export survey definition · grid column header | 20 |  |
| `surveyDefinitionExportView.grid.installedRevision` | Installed revision | Export survey definition · grid column header | 25 |  |
| `surveyDefinitionExportView.grid.download` | Download | Export survey definition · grid column header | 20 |  |
| `surveyDefinitionExportView.notRecorded` | Not recorded | Export survey definition · grid cell when no revision is recorded | 20 |  |
| `surveyDefinitionExportView.btnDownload` | Download | Export survey definition · button | 15 |  |
| `surveyDefinitionExportView.downloadAriaLabel` | Download the definition of {0} | Export survey definition · download link accessible name | 60 | params: {0} = survey name |
| `surveyDefinitionExportView.grid.reportSchema` | Reporting schema | Export survey definition · grid column header: the survey's reporting schema name | 25 |  |
| `surveyDefinitionExportView.grid.rename` | Rename | Export survey definition · grid column header for the rename action | 20 |  |
| `surveyDefinitionExportView.notBuilt` | Not built yet | Export survey definition · grid cell when Survey has not built the survey's reporting schema yet | 25 |  |
| `surveyDefinitionExportView.btnRename` | Rename | Export survey definition · button opening the rename dialog | 20 |  |
| `surveyDefinitionExportView.renameAriaLabel` | Rename the reporting schema of {0} | Export survey definition · rename button accessible name | 70 | params: {0} = survey name |
| `editMessageTemplatesView.subject` | Subject | Edit message template · field label | 20 |  |
| `editMessageTemplatesView.body` | Body | Edit message template · field label | 20 |  |
| `editMessageTemplatesView.mimeType` | MIME type | Edit message template · dropdown label; MIME is a technical term | 20 |  |
| `editMessageTemplatesView.department` | Department | Edit message template · dropdown label | 20 |  |
| `editMessageTemplatesView.btnUpdate` | Update | Edit message template · primary button in edit mode | 15 |  |
| `editMessageTemplatesView.preview` | Message preview | Edit message template · heading of the live preview | 30 |  |
| `editMessageTemplatesView.saved` | Message template saved | Edit message template · notification | 40 |  |
| `editMessageTemplatesView.updated` | Message template updated | Edit message template · notification | 40 |  |
| `editMessageTemplatesView.error.subjectRequired` | Subject is required | Edit message template · field error | 60 |  |
| `editMessageTemplatesView.error.subjectLength` | Subject must be 1-255 characters | Edit message template · field error | 60 |  |
| `editMessageTemplatesView.error.bodyRequired` | Body is required | Edit message template · field error | 60 |  |
| `editMessageTemplatesView.error.bodyLength` | Body must be 1-6000 characters | Edit message template · field error | 60 |  |
| `editMessageTemplatesView.error.mimeTypeRequired` | MIME type is required | Edit message template · field error | 60 |  |
| `editMessageTemplatesView.error.departmentRequired` | Department is required | Edit message template · field error | 60 |  |
| `editMessageTemplatesView.error.fixValidation` | Please fix the validation errors | Edit message template · notification | 60 |  |
| `mainLayout.nav.searchSubjects` | Search Subjects | Navigation drawer · menu item | 25 |  |
| `mainLayout.nav.registerSubjects` | Register Subjects | Navigation drawer · menu item | 25 |  |
| `mainLayout.nav.admin` | Admin | Navigation drawer · section heading for administration items | 20 |  |
| `mainLayout.nav.departments` | Departments | Navigation drawer · menu item | 25 |  |
| `mainLayout.nav.messageTemplates` | Message Templates | Navigation drawer · menu item | 25 |  |
| `mainLayout.nav.users` | Users | Navigation drawer · menu item | 20 |  |
| `mainLayout.nav.importClients` | Import Clients | Navigation drawer · menu item; the machine clients of the registration API | 25 |  |
| `mainLayout.nav.importRespondent` | Import Respondent | Navigation drawer · menu item | 30 |  |
| `mainLayout.nav.applySurveyDefinition` | Apply Survey Definition | Navigation drawer · menu item | 30 |  |
| `mainLayout.nav.exportSurveyDefinition` | Export Survey Definition | Navigation drawer · menu item | 30 |  |
| `mainLayout.nav.manual` | Manual (PDF) | Navigation drawer · menu item opening the administrator's manual PDF in a new tab; PDF stays | 25 | identical |
| `mainLayout.header.manual` | Manual | Header · link opening the administrator's manual PDF in a new tab | 15 | identical |
| `mainLayout.header.manualTitle` | Open the administrator's manual (PDF) in a new tab | Header · tooltip of the manual link; PDF stays | 60 |  |
| `mainLayout.nav.logout` | Logout | Navigation drawer · menu item | 20 |  |
| `debugView.pageTitle` | Debug - ElicitSurvey Admin | Debug page (diagnostics, admins only) · browser tab title | 40 |  |
| `debugView.title` | Debug Information | Debug page (diagnostics) · heading | 40 |  |
| `debugView.user` | User: {0} | Debug page (diagnostics) · label in a monospace block | 40 | params: {0} = user name |
| `debugView.isAnonymous` | Is Anonymous: {0} | Debug page (diagnostics) · label | 40 | params: {0} = true/false |
| `debugView.roles` | Roles: {0} | Debug page (diagnostics) · label | 40 | params: {0} = role list identical |
| `debugView.authorizationMode` | Authorization Mode: {0} | Debug page (diagnostics) · label (where roles may come from) | 40 | params: {0} = OIDC or DATABASE, a setting value that stays as it is |
| `debugView.roleSource` | Role Source: {0} | Debug page (diagnostics) · label | 40 | params: {0} = source name |
| `debugView.hasAdminRole` | Has elicit_admin: {0} | Debug page (diagnostics) · label; elicit_admin is a technical role name, keep it | 40 | params: {0} = true/false |
| `debugView.hasUserRole` | Has elicit_user: {0} | Debug page (diagnostics) · label; elicit_user is a technical role name, keep it | 40 | params: {0} = true/false |
| `debugView.idToken` | ID Token: {0} | Debug page (diagnostics) · label | 40 | params: {0} = masked token |
| `debugView.idTokenUnavailable` | ID Token: Not available or resolvable | Debug page (diagnostics) · label | 60 |  |
| `debugView.idTokenError` | ID Token Error: {0} | Debug page (diagnostics) · label | 60 | params: {0} = technical error text |
| `debugView.accessToken` | Access Token: {0} | Debug page (diagnostics) · label | 40 | params: {0} = masked token |
| `debugView.accessTokenUnavailable` | Access Token: Not available or resolvable | Debug page (diagnostics) · label | 60 |  |
| `debugView.accessTokenError` | Access Token Error: {0} | Debug page (diagnostics) · label | 60 | params: {0} = technical error text |
| `departmentsView.grid.name` | Department Name | Departments screen · grid column header | 25 |  |
| `departmentsView.grid.code` | Code | Departments screen · grid column header | 15 |  |
| `departmentsView.grid.defaultMessageId` | Default Message ID | Departments screen · grid column header | 25 |  |
| `departmentsView.grid.fromEmail` | From Email | Departments screen · grid column header | 20 |  |
| `departmentsView.grid.surveys` | Surveys | Departments page · grid column header: the surveys each department registers onto | 20 |  |
| `departmentsView.newDepartment` | New Department | Departments screen · primary button | 25 |  |
| `messageTemplatesView.grid.id` | ID | Message templates screen · grid column header | 10 | identical |
| `messageTemplatesView.grid.department` | Department | Message templates screen · grid column header | 20 |  |
| `messageTemplatesView.grid.subject` | Subject | Message templates screen · grid column header (email subject) | 20 |  |
| `messageTemplatesView.grid.mimeType` | MIME Type | Message templates screen · grid column header; MIME is technical, keep it | 15 |  |
| `messageTemplatesView.newTemplate` | New Message Template | Message templates screen · primary button | 30 |  |
| `missingSurveyNotice.headline` | No survey is installed in this deployment. | Banner on every screen when no survey is installed · status text | 80 |  |
| `missingSurveyNotice.adminRemedy` | Apply a survey definition | Missing-survey banner · link to the Apply Survey Definition screen | 40 |  |
| `missingSurveyNotice.nonAdminRemedy` | Ask a system administrator to apply a survey definition before registering subjects. | Missing-survey banner · text for users who cannot apply a definition | 120 |  |
| `missingDepartmentDialog.title` | No department assigned | Blocking dialog shown when the signed-in account has no department · dialog title | 40 |  |
| `missingDepartmentDialog.admin.message` | Your account is not assigned to a department, so the console has nothing to show you. Create the first department to continue; it will be assigned to you automatically. | No-department dialog · body text for an administrator, who can create one | 200 |  |
| `missingDepartmentDialog.admin.action` | Add a department | No-department dialog · primary button leading to the Departments screen | 25 |  |
| `missingDepartmentDialog.user.message` | Your account is not assigned to a department, so the console has nothing to show you. Ask an administrator to assign you to one, then sign in again. | No-department dialog · body text for a user, who must ask an administrator | 200 |  |
| `missingDepartmentDialog.logout` | Logout | No-department dialog · button that signs the user out | 15 |  |
| `missingDepartmentDialog.manual` | Open the manual | No-department dialog · link opening the administrator's manual PDF in a new tab | 25 |  |
| `paginationControls.pageSize` | Page size | Grid pager · label next to the page size selector | 15 |  |
| `paginationControls.pageOf` | Page {0} of {1} | Grid pager · current page label | 20 | params: {0} = current page, {1} = page count |
| `paginationControls.firstPage` | Go to first page | Grid pager · accessible name of an icon button | 30 |  |
| `paginationControls.lastPage` | Go to last page | Grid pager · accessible name of an icon button | 30 |  |
| `paginationControls.nextPage` | Go to next page | Grid pager · accessible name of an icon button | 30 |  |
| `paginationControls.previousPage` | Go to previous page | Grid pager · accessible name of an icon button | 30 |  |
| `respondentImportView.title` | Import Respondent | Import respondent screen · heading | 30 |  |
| `respondentImportView.intro` | Upload a respondent export file (.elicit) produced by the "Export" action on the Search Subjects grid to import that respondent into this instance. | Import respondent screen · paragraph; "Export" and "Search Subjects" name UI items | 200 |  |
| `respondentImportView.upload` | Upload | Import respondent screen · upload button | 15 |  |
| `respondentImportView.importSuccessful` | Import Successful | Import respondent screen · result dialog title | 30 |  |
| `respondentImportView.importFailed` | Import Failed | Import respondent screen · result dialog title | 30 |  |
| `respondentImportView.recordsImported` | Records imported: {0} | Import respondent screen · result summary line | 40 | params: {0} = count |
| `respondentImportView.errors` | Errors: | Import respondent screen · result summary heading | 15 |  |
| `surveyDefinitionApplyView.title` | Apply Survey Definition | Apply survey definition screen · heading | 30 |  |
| `surveyDefinitionApplyView.intro` | Upload a survey definition file (.elicit) exported from the Author tool. You do not need to say whether this is a new survey or a revision of one already here — the file identifies itself, and this instance works out which it is. | Apply survey definition screen · paragraph; Author is the product name of the authoring tool | 300 |  |
| `surveyDefinitionApplyView.revisionNote` | A revision older than the one already installed is refused. Reverting to an earlier revision is a database restore, not an upload. | Apply survey definition screen · paragraph | 200 |  |
| `surveyDefinitionApplyView.upload` | Upload | Apply survey definition screen · upload button | 15 |  |
| `surveyDefinitionApplyView.applyFailed` | Apply Failed | Apply survey definition screen · result dialog title | 30 |  |
| `surveyDefinitionApplyView.newSurveyInstalled` | New Survey Installed | Apply survey definition screen · result dialog title | 30 |  |
| `surveyDefinitionApplyView.surveyUpdated` | Survey Updated | Apply survey definition screen · result dialog title | 30 |  |
| `surveyDefinitionApplyView.surveyKey` | Survey key: {0} | Apply survey definition screen · result summary line | 40 | params: {0} = survey key (identifier) |
| `surveyDefinitionApplyView.inNoDepartment` | This survey is in no department yet. Add it to a department on the Departments page before registering subjects onto it. | Apply survey definition page · result line after a new survey is installed | 140 |  |
| `surveyDefinitionApplyView.recordsInstalled` | Records installed: {0} | Apply survey definition screen · result summary line | 40 | params: {0} = count |
| `surveyDefinitionApplyView.countsHeader` | created / versioned / unchanged / retired: | Apply survey definition screen · heading above per-table counts in that order | 60 |  |
| `surveyDefinitionApplyView.errors` | Errors: | Apply survey definition screen · result summary heading | 15 |  |
| `surveyDefinitionApplyView.siteServices` | Site services to map: | Apply Survey Definition result · heading over the site services still to be mapped; the apply succeeded | 60 |  |
| `unauthorizedView.title` | Access Restricted | Access restricted screen · heading | 30 |  |
| `unauthorizedView.message` | You are authenticated but do not have the required permissions to access this application. Please contact your administrator to request access with the 'elicit_user' or 'elicit_admin' role. | Access restricted screen · paragraph; elicit_user and elicit_admin are technical role names, keep them | 200 |  |
| `unauthorizedView.logout` | Logout | Access restricted screen · button | 15 |  |
| `usersView.info.databaseMode` | Departments are assigned through this interface. A user's role is assigned here too, on the Edit User screen, unless the identity provider supplies one (elicit_admin, elicit_user or elicit_importer), which then takes precedence. | Users screen · explanatory paragraph when roles are managed in the console unless the identity provider supplies one; elicit_admin, elicit_user and elicit_importer are role names, keep them untranslated | 240 |  |
| `usersView.info.oidcMode` | Roles are assigned in the OpenID Connect (OIDC) identity provider: elicit_admin, elicit_user or elicit_importer. Departments are assigned through this interface. | Users screen · explanatory paragraph when roles come from the identity provider; elicit_admin, elicit_user and elicit_importer are role names, keep them untranslated | 200 |  |
| `usersView.grid.username` | Username | Users screen · grid column header | 15 |  |
| `usersView.grid.firstName` | First Name | Users screen · grid column header | 15 |  |
| `usersView.grid.lastName` | Last Name | Users screen · grid column header | 15 |  |
| `usersView.grid.active` | Active | Users screen · grid column header | 15 |  |
| `usersView.grid.department` | Department | Users screen · grid column header | 20 |  |
| `usersView.addUser` | Add User | Users screen · primary button | 20 |  |
| `importClientsView.pageTitle` | Import clients | Import clients screen · browser tab title | 30 |  |
| `importClientsView.info` | An import client is a system that registers subjects through the registration API. Enter the name its tokens carry and the departments it may register into. The elicit_importer role is assigned in the identity provider, and an import client has no access to this console. | Import clients screen · explanatory paragraph; elicit_importer is a role identifier, keep as written | 320 |  |
| `importClientsView.grid.name` | Name | Import clients screen · grid column header | 15 |  |
| `importClientsView.grid.description` | Description | Import clients screen · grid column header | 20 |  |
| `importClientsView.grid.active` | Active | Import clients screen · grid column header | 15 |  |
| `importClientsView.grid.departments` | Departments | Import clients screen · grid column header | 20 |  |
| `importClientsView.add` | Add Import Client | Import clients screen · primary button | 30 |  |
| `editImportClientView.pageTitle` | Import client | Edit import client · browser tab title | 30 |  |
| `editImportClientView.name` | Name | Edit import client · field label | 30 |  |
| `editImportClientView.name.helper` | The principal name in the tokens of the client. For a Keycloak service account: service-account-<client id> | Edit import client · helper text under the name field; service-account-<client id> is a pattern, keep "service-account-" as written | 140 |  |
| `editImportClientView.description` | Description | Edit import client · field label | 30 |  |
| `editImportClientView.active` | Active | Edit import client · checkbox label | 20 |  |
| `editImportClientView.departments` | Departments | Edit import client · multi-select label | 30 |  |
| `editImportClientView.delete` | Delete | Edit import client · button, also the confirm button of the delete dialog | 15 |  |
| `editImportClientView.delete.title` | Delete import client? | Edit import client · confirmation dialog title | 40 |  |
| `editImportClientView.delete.text` | {0} will no longer be able to register subjects. The subjects it registered are kept. | Edit import client · confirmation dialog text | 140 | params: {0} = the import client's name |
| `editImportClientView.saved` | Import client saved | Edit import client · notification | 40 |  |
| `editImportClientView.deleted` | Import client deleted | Edit import client · notification | 40 |  |
| `editImportClientView.error.nameRequired` | Name is required | Edit import client · field error | 60 |  |
| `editImportClientView.error.nameLength` | Name must be 1-100 characters | Edit import client · field error | 60 |  |
| `editImportClientView.error.descriptionLength` | Description must be 255 characters or less | Edit import client · field error | 70 |  |
| `editImportClientView.error.notFound` | Import client not found | Edit import client · notification | 40 |  |
| `editImportClientView.error.fixValidation` | Please fix the validation errors before saving | Edit import client · notification | 80 |  |
| `editImportClientView.error.nameIsUser` | A user has this name. A name is a user or an import client, never both. | Edit import client · field error and notification | 120 |  |
| `editImportClientView.error.nameExists` | An import client with this name already exists. | Edit import client · field error and notification | 80 |  |
| `loginView.redirecting` | Redirecting to sign-in… | Sign-in redirect page (shown briefly) · text | 40 |  |
| `logoutView.signingOut` | Signing out… | Sign-out page (shown briefly) · text | 40 |  |
| `reporting.error.pdf` | Failed to generate PDF: {0} | Subject report · notification | 100 | params: {0} = technical error text |
| `reporting.error.forbidden` | Access forbidden - License validation may have failed. Please check your license configuration. | Subject report · error text | 160 |  |
| `reporting.error.serviceHttp` | Service error (HTTP {0}) | Subject report · error text | 100 | params: {0} = HTTP status number |
| `reporting.error.unavailable` | The report could not be retrieved. The details are in the application log. | Subject report · error text | 120 |  |
| `reporting.error.title` | Error - {0} | Subject report · error card title | 60 | params: {0} = report name; may be identical |
| `reporting.error.html` | <div style="color: red; padding: 20px; border: 1px solid red; background-color: #ffe6e6;"><h3>Report Generation Error</h3><p><strong>Service:</strong> {0}</p><p><strong>Error:</strong> {1}</p>{2}</div> | Subject report · error card body | 400 | html params: {0} = report name, {1} = error text, {2} = optional hint paragraph; keep the style attribute |
| `reporting.error.licenseHint` | <p><em>If this is a license error, please ensure your PREMM5 license is valid and properly configured.</em></p> | Subject report · error card hint | 200 | html |
| `reporting.error.pdfText` | Report Generation Error - Service: {0} - Error: {1}{2} | Subject report PDF · error paragraph (plain text) | 200 | params: {0} = report name, {1} = error text, {2} = optional hint |
| `reporting.error.pdfLicenseHint` | - If this is a license error, please ensure your PREMM5 license is valid and properly configured. | Subject report PDF · appended hint; keep the leading " - " | 160 |  |
| `common.listAnd` | {0} and {1} | Any notice · joins two items of a short list | 20 | params: {0} = first item, {1} = second item |
| `common.none` | none | System screens · value shown when nothing is set | 15 |  |
| `common.unknown` | unknown | System screens · value shown when a brand field is missing | 15 |  |
| `mainLayout.nav.system` | System | Navigation drawer · section heading for setup and diagnostics screens | 20 |  |
| `mainLayout.nav.systemOverview` | Overview | Navigation drawer · menu item | 25 |  |
| `mainLayout.nav.systemDatabase` | Database | Navigation drawer · menu item | 25 |  |
| `mainLayout.nav.systemBranding` | Branding | Navigation drawer · menu item | 25 |  |
| `mainLayout.nav.systemEmail` | Email | Navigation drawer · menu item | 25 |  |
| `mainLayout.nav.systemConnections` | Connections | Navigation drawer · menu item | 25 |  |
| `mainLayout.nav.systemOidc` | OIDC | Navigation drawer · menu item (the sign-in diagnostics page; OIDC is a protocol name) | 25 | identical |
| `system.grid.item` | Item | System screens · grid column header (the name of a row) | 20 |  |
| `system.grid.value` | Value | System screens · grid column header | 20 |  |
| `system.grid.state` | State | System screens · grid column header (a status badge) | 20 |  |
| `system.grid.detail` | Detail | System screens · grid column header | 20 |  |
| `system.badge.ok` | OK | System screens · status badge for a passed check | 12 | identical |
| `system.badge.failed` | Failed | System screens · status badge for a failed check | 12 |  |
| `system.badge.notChecked` | Not checked | System screens · status badge for a check not yet run | 15 |  |
| `system.badge.present` | Present | System screens · status badge for a setting that is set | 12 |  |
| `system.badge.absent` | Absent | System screens · status badge for a setting that is missing | 12 |  |
| `system.milliseconds` | {0} ms | System screens · duration in milliseconds | 12 | params: {0} = number; identical where "ms" is the usual abbreviation |
| `defaultAccountNotice.instruction.one` | The database migrations seeded the default account {0}. Rename it before this deployment goes live: open Admin > Users and change the username, and when elicit.authorization.mode=DATABASE rename the matching account in the identity provider to the same value. | Console-wide banner · warning that one seeded default account still exists | 400 | params: {0} = the quoted account name; keep Admin > Users and elicit.authorization.mode=DATABASE as they are |
| `defaultAccountNotice.instruction.many` | The database migrations seeded the default accounts {0}. Rename them before this deployment goes live: open Admin > Users and change the username, and when elicit.authorization.mode=DATABASE rename the matching account in the identity provider to the same value. | Console-wide banner · warning that several seeded default accounts still exist | 400 | params: {0} = the quoted account names joined with common.listAnd; keep Admin > Users and elicit.authorization.mode=DATABASE as they are |
| `defaultAccountNotice.openUsers` | Open Users | Console-wide banner · link to the Users screen | 20 |  |
| `systemOverviewView.pageTitle` | System Overview | System overview · browser tab title | 40 |  |
| `systemOverviewView.title` | System Overview | System overview · page heading | 40 |  |
| `systemOverviewView.intro` | What this deployment is running, whether it is healthy, and the setup work still outstanding. Settings are shown as present or absent, never by value; they are startup configuration and cannot be changed here. | System overview · introductory paragraph | 300 |  |
| `systemOverviewView.running` | Running | System overview · section heading (what is running) | 30 |  |
| `systemOverviewView.row.application` | Application | System overview · row label (application name) | 25 |  |
| `systemOverviewView.row.version` | Version | System overview · row label | 25 |  |
| `systemOverviewView.row.built` | Built | System overview · row label (build time) | 25 |  |
| `systemOverviewView.row.profile` | Profile | System overview · row label (runtime profile) | 25 |  |
| `systemOverviewView.row.started` | Started | System overview · row label (start time) | 25 |  |
| `systemOverviewView.row.uptime` | Uptime | System overview · row label | 25 |  |
| `systemOverviewView.uptime.days` | {0} d {1} h {2} min | System overview · uptime value | 30 | params: {0} = days, {1} = hours, {2} = minutes; identical where the abbreviations are the same |
| `systemOverviewView.uptime.hours` | {0} h {1} min | System overview · uptime value | 30 | params: {0} = hours, {1} = minutes; identical where the abbreviations are the same |
| `systemOverviewView.uptime.minutes` | {0} min {1} s | System overview · uptime value | 30 | params: {0} = minutes, {1} = seconds; identical where the abbreviations are the same |
| `systemOverviewView.health` | Health | System overview · section heading | 30 |  |
| `systemOverviewView.area.applicationDatabase` | Application database connection | System overview · health row, link to the Database screen | 40 |  |
| `systemOverviewView.area.ownerDatabase` | Owner database connection | System overview · health row, link to the Database screen | 40 |  |
| `systemOverviewView.area.branding` | Branding | System overview · health row, link to the Branding screen | 40 |  |
| `systemOverviewView.area.email` | Email | System overview · health row, link to the Email screen | 40 |  |
| `systemOverviewView.area.connections` | Connections | System overview · health row, link to the Connections screen | 40 |  |
| `systemOverviewView.connectionsSummary.one` | {0} outbound target configured; open Connections to check it | System overview · health detail when exactly one outbound target is configured | 80 | params: {0} = the number 1 |
| `systemOverviewView.connectionsSummary.many` | {0} outbound targets configured; open Connections to check them | System overview · health detail for several (or zero) outbound targets | 80 | params: {0} = count |
| `systemOverviewView.grid.area` | Area | System overview · grid column header | 20 |  |
| `systemOverviewView.requiredSettings` | Required settings | System overview · section heading | 30 |  |
| `systemOverviewView.grid.setting` | Setting | System overview · grid column header (property name) | 20 |  |
| `systemOverviewView.grid.suppliedBy` | Supplied by | System overview · grid column header (environment variable) | 20 |  |
| `systemOverviewView.grid.purpose` | Purpose | System overview · grid column header | 20 |  |
| `systemOverviewView.setting.datasourcePassword` | password of the application database user | System overview · purpose of a required setting | 60 |  |
| `systemOverviewView.setting.ownerPassword` | password of the owner database user that runs migrations | System overview · purpose of a required setting | 60 |  |
| `systemOverviewView.setting.oidcSecret` | client secret registered with the identity provider | System overview · purpose of a required setting | 60 |  |
| `systemOverviewView.setting.mailerFrom` | sender address of every invitation and reminder | System overview · purpose of a required setting | 60 |  |
| `systemOverviewView.setting.serviceToken` | service token the ElicitSurvey services authenticate their calls to each other with | System overview · purpose of a required setting | 90 |  |
| `systemOverviewView.outstanding` | Setup still outstanding | System overview · section heading | 30 |  |
| `systemOverviewView.nothingOutstanding` | Nothing outstanding. | System overview · text when no setup work remains | 30 |  |
| `systemOverviewView.warning.noSurvey` | No survey is installed. Apply a survey definition before registering subjects. | System overview · outstanding setup item | 120 |  |
| `systemOverviewView.warning.noSenderAddress` | No department has a sender address, so invitations have no From address. | System overview · outstanding setup item | 120 |  |
| `systemOverviewView.warning.noAccessCodeTemplate` | No message template contains the <ACCESS_CODE> placeholder, so no invitation can carry a survey link. | System overview · outstanding setup item | 140 | keep <ACCESS_CODE> as it is |
| `systemOverviewView.warning.noDepartment` | No department exists. Create one on the Departments screen before registering subjects. | System overview · outstanding setup item | 120 |  |
| `systemOverviewView.warning.noMessageTemplate` | No message template exists, so registering a subject sends no invitation. Create one on the Message Templates screen. | System overview · outstanding setup item | 140 |  |
| `systemOverviewView.warning.legacySetting` | The setting {0} is configured but no longer read; use {1} instead. | System overview · outstanding setup item | 120 | params: {0} = old property name, {1} = new property name |
| `systemOverviewView.warning.revealTokensIgnored` | The setting elicit.debug.reveal-tokens is on but is honored only in development mode; tokens stay masked. | System overview · outstanding setup item; keep the property name as written | 140 |  |
| `systemOverviewView.warning.devServiceToken` | The service token is the development value. Generate one for this site (openssl rand -hex 32) and set SURVEY_SERVICE_TOKEN to it on every ElicitSurvey service. | System overview · outstanding setup item; the command and the variable name stay | 220 |  |
| `systemOverviewView.remedy.users` | Open Users | System overview · link after a setup item | 25 |  |
| `systemOverviewView.remedy.applySurveyDefinition` | Apply a survey definition | System overview · link after a setup item | 30 |  |
| `systemOverviewView.remedy.departments` | Open Departments | System overview · link after a setup item | 25 |  |
| `systemOverviewView.remedy.messageTemplates` | Open Message Templates | System overview · link after a setup item | 30 |  |
| `systemOverviewView.remedy.branding` | Open Branding | System overview · link after a setup item | 30 |  |
| `systemDatabaseView.pageTitle` | System Database | System database · browser tab title | 40 |  |
| `systemDatabaseView.title` | Database | System database · page heading | 30 |  |
| `systemDatabaseView.intro` | The application connection serves the console; the owner connection runs the migrations. Readiness probes only the first, so a wrong owner password shows up here and nowhere else. | System database · introductory paragraph | 300 |  |
| `systemDatabaseView.connections` | Connections | System database · section heading | 30 |  |
| `systemDatabaseView.grid.connection` | Connection | System database · grid column header | 20 |  |
| `systemDatabaseView.grid.configuredUser` | Configured user | System database · grid column header (database user from configuration) | 20 |  |
| `systemDatabaseView.grid.connectedAs` | Connected as | System database · grid column header (database user reported by the server) | 20 |  |
| `systemDatabaseView.grid.roundTrip` | Round trip | System database · grid column header (probe duration) | 20 |  |
| `systemDatabaseView.connection.application` | Application | System database · name of the connection the console reads through | 20 |  |
| `systemDatabaseView.connection.owner` | Owner | System database · name of the connection that runs migrations | 20 |  |
| `systemDatabaseView.migrations` | Migrations | System database · section heading | 30 |  |
| `systemDatabaseView.grid.module` | Module | System database · grid column header | 20 |  |
| `systemDatabaseView.grid.historyTable` | History table | System database · grid column header | 20 |  |
| `systemDatabaseView.grid.latestVersion` | Latest version | System database · grid column header | 20 |  |
| `systemDatabaseView.grid.applied` | Applied | System database · grid column header (when the latest migration ran) | 20 |  |
| `systemDatabaseView.version.notInstalled` | not installed | System database · version cell when a module has no history table | 20 |  |
| `systemDatabaseView.version.none` | none | System database · version cell when the history table is empty | 20 |  |
| `systemDatabaseView.badge.notInstalled` | Not installed | System database · status badge | 15 |  |
| `systemDatabaseView.badge.empty` | Empty | System database · status badge | 15 |  |
| `systemDatabaseView.content` | Content | System database · section heading (what is stored) | 30 |  |
| `systemDatabaseView.row.durableSequences` | Kimball durable-key sequences | System database · row label; Kimball is a data-warehouse design name | 40 |  |
| `systemDatabaseView.row.surveysInstalled` | Surveys installed | System database · row label | 40 |  |
| `systemDatabaseView.row.consoleUsers` | Console users | System database · row label | 40 |  |
| `systemDatabaseView.row.seededAccounts` | Seeded default accounts still present | System database · row label | 40 |  |
| `systemDatabaseView.seededAccounts.none` | none | System database · value when no seeded account remains | 15 |  |
| `systemDatabaseView.seededAccounts.present` | {0} (rename them, see Users) | System database · value listing the seeded accounts | 60 | params: {0} = account names |
| `systemDatabaseView.durableSequences.exists` | survey.{0} exists | System database · detail of a passed check | 60 | params: {0} = sequence name; keep the survey. prefix |
| `systemDatabaseView.durableSequences.missing` | survey.{0} is missing: the Survey module has not applied its V3 migrations, and the Admin and Family History migrations depend on it | System database · detail of a failed check | 200 | params: {0} = sequence name; keep the survey. prefix; Survey, Admin and Family History are module names |
| `systemBrandingView.pageTitle` | System Branding | System branding · browser tab title | 40 |  |
| `systemBrandingView.title` | Branding | System branding · page heading | 30 |  |
| `systemBrandingView.intro` | The brand resolves from the mounted directory first, then the local directory, then the default packaged with the application. Each asset is listed on its own, because a partial mount renders with the wrong fonts and no error. | System branding · introductory paragraph | 300 |  |
| `systemBrandingView.reload` | Reload brand | System branding · button | 20 |  |
| `systemBrandingView.reloaded` | Brand cache discarded; the result below is freshly resolved. | System branding · notification after reloading | 80 |  |
| `systemBrandingView.resolution` | Resolution | System branding · section heading (how the brand was found) | 30 |  |
| `systemBrandingView.row.configuredPath` | Configured path (brand.file.system.path) | System branding · row label; keep the property name in parentheses | 50 |  |
| `systemBrandingView.row.localPath` | Local path (brand.local.path) | System branding · row label; keep the property name in parentheses | 50 |  |
| `systemBrandingView.path.exists` | {0} (exists) | System branding · path value | 100 | params: {0} = directory path |
| `systemBrandingView.path.notFound` | {0} (not found) | System branding · path value | 100 | params: {0} = directory path |
| `systemBrandingView.row.metadataFile` | Metadata file | System branding · row label | 30 |  |
| `systemBrandingView.row.brandName` | Brand name | System branding · row label | 30 |  |
| `systemBrandingView.row.organization` | Organization | System branding · row label | 30 |  |
| `systemBrandingView.row.brandVersion` | Brand version | System branding · row label | 30 |  |
| `systemBrandingView.row.inUse` | In use (cached) | System branding · row label (the brand currently applied) | 30 |  |
| `systemBrandingView.inUse` | {0} [{1}] | System branding · value | 60 | params: {0} = brand display name, {1} = brand key; identical (punctuation only) |
| `systemBrandingView.row.summary` | Summary | System branding · row label | 30 |  |
| `systemBrandingView.summary.mounted` | Mounted brand at {0} | System branding · summary line | 80 | params: {0} = directory path |
| `systemBrandingView.summary.mountedNamed` | Mounted brand: {0} at {1} | System branding · summary line | 80 | params: {0} = brand name, {1} = directory path |
| `systemBrandingView.summary.local` | Local brand directory {0} | System branding · summary line | 80 | params: {0} = directory path |
| `systemBrandingView.summary.embedded` | Embedded default theme; no brand directory at {0} | System branding · summary line | 80 | params: {0} = directory path |
| `systemBrandingView.assets` | Assets | System branding · section heading | 30 |  |
| `systemBrandingView.grid.asset` | Asset | System branding · grid column header | 20 |  |
| `systemBrandingView.grid.path` | Path | System branding · grid column header | 20 |  |
| `systemBrandingView.grid.source` | Source | System branding · grid column header (where the asset came from) | 20 |  |
| `systemBrandingView.grid.location` | Location | System branding · grid column header | 20 |  |
| `systemBrandingView.source.mounted` | Mounted | System branding · source badge (from the mounted directory) | 15 |  |
| `systemBrandingView.source.local` | Local | System branding · source badge (from the local directory) | 15 | identical in Romance languages |
| `systemBrandingView.source.embedded` | Embedded default | System branding · source badge (packaged default) | 20 |  |
| `systemBrandingView.source.absent` | Absent | System branding · source badge | 15 |  |
| `systemBrandingView.source.unreadable` | Unreadable | System branding · source badge | 15 |  |
| `systemBrandingView.asset.colorStylesheet` | color stylesheet | System branding · what an asset is for | 30 |  |
| `systemBrandingView.asset.typographyStylesheet` | typography stylesheet | System branding · what an asset is for | 30 |  |
| `systemBrandingView.asset.themeStylesheet` | theme stylesheet | System branding · what an asset is for | 30 |  |
| `systemBrandingView.asset.horizontalLogo` | horizontal logo | System branding · what an asset is for | 30 |  |
| `systemBrandingView.asset.headerIcon` | header icon | System branding · what an asset is for | 30 |  |
| `systemBrandingView.asset.favicon` | favicon | System branding · what an asset is for (the browser tab icon) | 30 | identical |
| `systemBrandingView.asset.notFound` | not found in any location | System branding · asset location when nothing was found | 40 |  |
| `systemBrandingView.asset.unreadable` | {0} exists but cannot be read | System branding · asset location when the file cannot be read | 80 | params: {0} = file path |
| `systemBrandingView.logoPreview` | Logo preview | System branding · section heading | 30 |  |
| `systemBrandingView.warnings` | Logo warnings | System branding · section heading | 30 |  |
| `systemBrandingView.warning.iconMissing` | The brand supplies its own favicon but names no header icon (logos.icon in brand-config.json), so the header shows the ElicitSurvey mark beside the favicon of the site. Put the mark of the brand under images/ and name it as logos.icon. | System branding and overview · warning; keep logos.icon, brand-config.json and images/ untranslated | 260 |  |
| `systemBrandingView.warning.namedFileMissing` | brand-config.json names {0}, which the mounted brand does not hold. The file of the default brand is shown instead. | System branding and overview · warning; {0} is a path such as images/icon.svg; keep brand-config.json untranslated | 160 |  |
| `systemBrandingView.logoAlt` | Brand logo | System branding · logo image alternative text | 30 |  |
| `systemEmailView.pageTitle` | System Email | System email · browser tab title | 40 |  |
| `systemEmailView.title` | Email | System email · page heading | 30 |  |
| `systemEmailView.intro` | These are the mail settings the service started with; they cannot be changed here. The test message is sent by the same service, sender and timeout that invitations use, so a passing test means invitations will send. | System email · introductory paragraph | 300 |  |
| `systemEmailView.effectiveSettings` | Effective settings | System email · section heading | 30 |  |
| `systemEmailView.grid.setting` | Setting | System email · grid column header | 20 |  |
| `systemEmailView.row.sender` | Sender (quarkus.mailer.from) | System email · row label; keep the property name in parentheses | 50 |  |
| `systemEmailView.row.host` | Host (quarkus.mailer.host) | System email · row label; keep the property name in parentheses | 50 |  |
| `systemEmailView.row.port` | Port (quarkus.mailer.port) | System email · row label; keep the property name in parentheses | 50 |  |
| `systemEmailView.row.tls` | TLS (quarkus.mailer.tls) | System email · row label; TLS is a protocol name; keep the property name in parentheses | 50 | identical |
| `systemEmailView.row.startTls` | STARTTLS (quarkus.mailer.start-tls) | System email · row label; STARTTLS is a protocol name; keep the property name in parentheses | 50 | identical |
| `systemEmailView.row.authMethods` | Authentication methods (quarkus.mailer.auth-methods) | System email · row label; keep the property name in parentheses | 60 |  |
| `systemEmailView.row.username` | Username (quarkus.mailer.username) | System email · row label; keep the property name in parentheses | 50 |  |
| `systemEmailView.row.password` | Password (quarkus.mailer.password) | System email · row label; keep the property name in parentheses | 50 |  |
| `systemEmailView.row.mock` | Mocked (quarkus.mailer.mock) | System email · row label (mail is discarded instead of sent); keep the property name in parentheses | 50 |  |
| `systemEmailView.value.present` | present | System email · value: the setting is set (its value is never shown) | 15 |  |
| `systemEmailView.value.absent` | absent | System email · value: the setting is missing | 15 |  |
| `systemEmailView.value.relayDefault` | not set (relay default) | System email · value when no authentication methods are configured | 30 |  |
| `systemEmailView.summary.noSender` | No sender address configured (quarkus.mailer.from) | System overview · email summary when no sender is configured; keep the property name | 60 |  |
| `systemEmailView.summary.from` | From {0} via {1} | System overview · email summary | 60 | params: {0} = sender address, {1} = host:port |
| `systemEmailView.summary.fromTls` | From {0} via {1} with TLS | System overview · email summary, TLS in use | 60 | params: {0} = sender address, {1} = host:port |
| `systemEmailView.summary.mocked` | {0} (mocked) | System overview · email summary wrapper when mail is mocked | 70 | params: {0} = the summary |
| `systemEmailView.sendTest` | Send a test message | System email · section heading | 30 |  |
| `systemEmailView.recipient` | Recipient | System email · email field label | 20 |  |
| `systemEmailView.recipient.invalid` | Enter a valid email address | System email · email field validation message | 40 |  |
| `systemEmailView.send` | Send test email | System email · button | 20 |  |
| `systemEmailView.sendingDisabled` | Sending is disabled because no sender address is configured. Set quarkus.mailer.from and restart the service. | System email · explanation under the disabled button; keep the property name | 150 |  |
| `systemEmailView.recipientRequired` | Enter a valid recipient address first. | System email · notification | 60 |  |
| `systemEmailView.sent` | Test email sent to {0} ({1}). | System email · notification | 100 | params: {0} = recipient address, {1} = technical detail |
| `systemEmailView.failed` | Test email failed: {0} | System email · notification | 100 | params: {0} = technical error text |
| `systemConnectionsView.pageTitle` | System Connections | System connections · browser tab title | 40 |  |
| `systemConnectionsView.title` | Connections | System connections · page heading | 30 |  |
| `systemConnectionsView.intro` | Each outbound dependency this deployment will call, read from the same stored rows and settings the runtime uses. A check sends one read-only request and gives up after {0} seconds; post-survey actions are never invoked and no report is generated. | System connections · introductory paragraph | 300 | params: {0} = timeout in seconds |
| `systemConnectionsView.empty` | No outbound targets are configured or stored yet. | System connections · text when there is nothing to check | 60 |  |
| `systemConnectionsView.checkAll` | Check all | System connections · button | 15 |  |
| `systemConnectionsView.check` | Check | System connections · button in a grid row | 12 |  |
| `systemConnectionsView.grid.dependency` | Dependency | System connections · grid column header (kind of dependency) | 20 |  |
| `systemConnectionsView.grid.source` | Source | System connections · grid column header (where the address comes from) | 20 |  |
| `systemConnectionsView.grid.address` | Address | System connections · grid column header | 20 |  |
| `systemConnectionsView.grid.time` | Time | System connections · grid column header (probe duration) | 20 |  |
| `systemConnectionsView.group.identityProvider` | Identity provider | System connections · kind of dependency | 25 |  |
| `systemConnectionsView.group.reportService` | Report service | System connections · kind of dependency | 25 |  |
| `systemConnectionsView.group.postSurveyAction` | Post-survey action | System connections · kind of dependency (a webhook called after a survey) | 25 |  |
| `systemConnectionsView.group.mailRelay` | Mail relay | System connections · kind of dependency | 25 |  |
| `systemConnectionsView.group.telemetryCollector` | Telemetry collector | System connections · kind of dependency | 25 |  |
| `systemConnectionsView.result.timedOut` | timed out after {0} s | System connections · check detail | 40 | params: {0} = seconds |
| `systemConnectionsView.result.interrupted` | interrupted | System connections · check detail | 20 |  |
| `systemConnectionsView.result.discoveryServed` | discovery document served at {0} | System connections · check detail | 80 | params: {0} = address |
| `systemConnectionsView.result.notDiscovery` | HTTP {0} from {1} is not an OIDC discovery document; check the realm address | System connections · check detail; OIDC is a protocol name | 120 | params: {0} = HTTP status code, {1} = address |
| `systemConnectionsView.result.reachableForbidden` | reachable, HTTP 403: license validation may have failed | System connections · check detail | 80 |  |
| `systemConnectionsView.result.reachable` | reachable, HTTP {0} | System connections · check detail | 40 | params: {0} = HTTP status code |
| `systemConnectionsView.result.noHostPort` | address {0} has no host and port | System connections · check detail | 60 | params: {0} = address |
| `systemConnectionsView.result.connected` | connected to {0}:{1} | System connections · check detail | 40 | params: {0} = host, {1} = port |
| `definition.line` | Line {0}: {1} | Apply Survey Definition page · prefix naming the line of the file | 900 | params: {0} = line number, {1} = what is wrong on that line |
| `definition.badHeader` | File does not start with valid format header (expected # {0}) | Apply Survey Definition page · why a line of the definition file was refused; continues definition.line | 200 | params: {0} = the format marker, kept as written |
| `definition.noColon` | Invalid format, missing colon separator | Apply Survey Definition page · why a line of the definition file was refused; continues definition.line | 120 |  |
| `definition.multipleSurveys` | Multiple survey records found; only one supported per file | Apply Survey Definition page · why a line of the definition file was refused; continues definition.line | 160 |  |
| `definition.beforeSurvey` | Cannot insert {0} before survey | Apply Survey Definition page · why a line of the definition file was refused; continues definition.line | 140 | params: {0} = record name, kept as written |
| `definition.unknownTable` | Unknown table: {0} | Apply Survey Definition page · why a line of the definition file was refused; continues definition.line | 120 | params: {0} = record name |
| `definition.importFailedAtLine` | Import failed at line {0}: {1} | Apply Survey Definition page · the import stopped at one line | 900 | params: {0} = line number, {1} = what is wrong on that line |
| `definition.updateFailedAtLine` | Update failed at line {0}: {1} | Apply Survey Definition page · the update stopped at one line | 900 | params: {0} = line number, {1} = what is wrong on that line |
| `definition.noHeader` | File does not contain valid format header | Apply Survey Definition page · the file was refused | 120 |  |
| `definition.noSurveysRecord` | File does not contain a surveys record | Apply Survey Definition page · the file was refused; surveys is a record name and stays | 120 |  |
| `definition.readFailed` | Failed to read file: {0} | Apply Survey Definition page · the file could not be read | 400 | params: {0} = the system message, in English |
| `definition.fieldCount` | {0} requires {1} fields, got {2} | Apply Survey Definition page · why a line of the definition file was refused; continues definition.line | 160 | params: {0} = record name, kept as written, {1} = fields required, {2} = fields found |
| `definition.badPostSurveyActionMethod` | post_survey_actions: unsupported method {0}; use POST, GET or PUT | Apply Survey Definition page · why a post-survey action line was refused; continues definition.line; POST, GET, PUT and post_survey_actions stay | 120 | params: {0} = the method in the file |
| `definition.externalIdNeedsHttps` | Refused: these post-survey actions send the External ID to an address that is not https: {0}. Change their addresses to https in the authoring tool and export again. | Apply Survey Definition page · why a whole definition file was refused; https stays | 220 | params: {0} = comma-separated action names |
| `definition.keyExists` | A survey with survey_key {0} already exists in this instance (id={1}); use Update instead of Import to apply changes to it. | Apply Survey Definition page · importing a survey that is already installed; survey_key stays | 320 | params: {0} = survey key, {1} = survey id |
| `definition.invalidValue` | Invalid {0} in file: {1} | Apply Survey Definition page · why a line of the definition file was refused; continues definition.line | 300 | params: {0} = field name, kept as written, {1} = the value found |
| `definition.translationNotTranslatable` | translations row targets a field that carries no respondent-facing text: {0} | Apply Survey Definition page · why a line of the definition file was refused; continues definition.line; translations is a record name and stays | 240 | params: {0} = table and field name, kept as written |
| `definition.translationEmpty` | translations row for {0} has an empty value; a removed translation is a closed effective_to, not a blank | Apply Survey Definition page · why a line of the definition file was refused; continues definition.line; translations and effective_to stay | 300 | params: {0} = table and field name, kept as written |
| `definition.translationMissing` | translations row has no {0} | Apply Survey Definition page · why a line of the definition file was refused; continues definition.line; translations is a record name and stays | 140 | params: {0} = field name, kept as written |
| `definition.targetNotFound` | Target survey not found: {0} | Apply Survey Definition page · the survey to update no longer exists | 120 | params: {0} = survey id |
| `definition.revisionRegression` | This file''s revision ({0}) predates the newest revision already applied to this survey here ({1}). Applying it would open new versions carrying older content rather than reverting anything. Apply the newer file instead; reverting this deployment to the earlier revision is an operational restore (prior database backup plus the prior image), not an update. | Apply Survey Definition page · an older file was applied over a newer one | 700 | params: {0} = the file revision, {1} = the newest revision already applied |
| `definition.noSurveyKeyUpdate` | This file predates stable-key assignment and carries no survey_key to match against — import it as a new survey (UC-014), or re-export the target survey (UC-013) to see its current key before retrying. | Apply Survey Definition page · updating from a file that has no survey key; survey_key stays | 420 |  |
| `definition.keyMismatch` | This file''s survey_key ({0}) does not match the selected survey''s key ({1}); it does not belong to survey {2}. | Apply Survey Definition page · the file belongs to another survey; survey_key stays | 320 | params: {0} = the key in the file, {1} = the selected survey key, {2} = the selected survey id |
| `definition.urlPathInvalid` | The survey''s address path "{0}" is not valid: use lowercase letters, digits, - and _, starting with a letter or digit, at most 63 characters. | Apply Survey Definition page · the file's address path is malformed | 320 | params: {0} = the path in the file |
| `definition.urlPathReserved` | The survey''s address path "{0}" is reserved by the Survey application; choose another in Author. | Apply Survey Definition page · the file's address path is a name the Survey application uses itself | 320 | params: {0} = the path in the file |
| `definition.urlPathTaken` | The address path "{0}" already belongs to the survey {1} (id={2}) in this instance; give this survey another path in Author. | Apply Survey Definition page · another installed survey already has this address path | 320 | params: {0} = the path, {1} = the name of the survey that has it, {2} = that survey's id |
| `definition.noElementKey` | {0} row has no element_key to match against — this file predates stable-key assignment and cannot be applied via Update. | Apply Survey Definition page · why a line of the definition file was refused; continues definition.line; element_key stays | 320 | params: {0} = record name, kept as written |
| `definition.invalidElementKey` | Invalid element_key in {0} row: {1} | Apply Survey Definition page · why a line of the definition file was refused; continues definition.line; element_key stays | 300 | params: {0} = record name, kept as written, {1} = the value found |
| `definition.emptyHeader` | File carries an empty "{0}" header | Apply Survey Definition page · why a line of the definition file was refused; continues definition.line | 140 | params: {0} = header name, kept as written |
| `definition.unparseableHeader` | Unparseable "{0}" header value: {1} | Apply Survey Definition page · why a line of the definition file was refused; continues definition.line | 240 | params: {0} = header name, kept as written, {1} = the value found |
| `definition.noSourceId` | Expected non-null source id for {0} | Apply Survey Definition page · why a line of the definition file was refused; continues definition.line | 200 | params: {0} = record and reference name, kept as written |
| `definition.noIdMapping` | No ID mapping found for {0} source_id={1} | Apply Survey Definition page · why a line of the definition file was refused; continues definition.line; source_id stays | 240 | params: {0} = record and reference name, kept as written, {1} = the id in the file |
| `definition.fileEmpty` | File is empty | Apply Survey Definition page · the uploaded file was refused | 60 |  |
| `definition.fileTooLarge` | File exceeds the {0}MB limit | Apply Survey Definition page · the uploaded file was refused | 100 | params: {0} = size limit in MB |
| `definition.noSurveyKey` | This file carries no survey_key, so it cannot be matched against the surveys already installed here. Import it explicitly as a new survey if that is what you intend. | Apply Survey Definition page · the uploaded file was refused; survey_key stays | 360 |  |
| `definition.installed` | Installed as a new survey | Apply Survey Definition page · result line after a first install | 80 |  |
| `definition.applied` | Applied to existing survey {0} | Apply Survey Definition page · result line after an update | 100 | params: {0} = survey id |
| `definition.surveysMalformed` | The surveys record is malformed: expected at least 2 fields, got {0} | Apply Survey Definition page · the uploaded file was refused; surveys is a record name and stays | 200 | params: {0} = fields found |
| `definition.notExport` | This file contains no surveys record, so it is not a survey definition export. | Apply Survey Definition page · the uploaded file was refused; surveys is a record name and stays | 220 |  |
| `reportingRebuild.rebuilt` | Reporting schema rebuilt. | Apply Survey Definition page · result line: the reporting schema was rebuilt | 80 |  |
| `reportingRebuild.notRebuilt` | Reporting schema not rebuilt: {0} | Apply Survey Definition page · result line: the reporting schema was not rebuilt | 500 | params: {0} = the reason |
| `reportingRebuild.noAnswer` | no answer from {0} within {1} s | Apply Survey Definition page · reason the reporting schema was not rebuilt; continues reportingRebuild.notRebuilt | 200 | params: {0} = the Survey application address, {1} = seconds waited |
| `reportingRebuild.interrupted` | interrupted while waiting for {0} | Apply Survey Definition page · reason the reporting schema was not rebuilt; continues reportingRebuild.notRebuilt | 200 | params: {0} = the Survey application address |
| `reportingRename.title` | Rename the reporting schema of {0} | Rename reporting schema dialog · dialog title | 70 | params: {0} = survey name |
| `reportingRename.current` | Current name: {0} | Rename reporting schema dialog · line naming the schema as it is now | 60 | params: {0} = the current schema name (a database identifier, untranslated) |
| `reportingRename.warning` | Queries, saved reports and BI connections outside ElicitSurvey that name the current schema stop working after the rename. Nothing inside ElicitSurvey is affected: every module reads the name from the survey. | Rename reporting schema dialog · warning shown before the administrator confirms | 300 |  |
| `reportingRename.nameLabel` | New schema name | Rename reporting schema dialog · text field label | 30 |  |
| `reportingRename.btnCancel` | Cancel | Rename reporting schema dialog · footer button | 15 |  |
| `reportingRename.btnRename` | Rename | Rename reporting schema dialog · footer button confirming the rename | 15 |  |
| `reportingRename.nameRequired` | A schema name is required. | Rename reporting schema dialog · field error when the name is empty | 60 |  |
| `reportingRename.namePattern` | Use 1 to 63 lower-case letters, digits and underscores, not starting with a digit. | Rename reporting schema dialog · field error when the name is not a lower-case identifier of at most 63 characters | 120 |  |
| `reportingRename.nameReserved` | The name {0} is reserved. | Rename reporting schema dialog · field error when the name is one PostgreSQL or ElicitSurvey reserves | 60 | params: {0} = the typed name |
| `reportingRename.renamed` | The reporting schema of {0} is now {1}. | Rename reporting schema dialog · success notification | 100 | params: {0} = survey name, {1} = the new schema name |
| `reportingRename.refusedInvalid` | Survey refused the name: {0} | Rename reporting schema dialog · Survey refused the name (HTTP 400) | 200 | params: {0} = Survey's reason, in English |
| `reportingRename.refusedTaken` | The name is already in use: {0} | Rename reporting schema dialog · Survey refused the name because another survey or schema has it (HTTP 409) | 200 | params: {0} = Survey's reason, in English |
| `reportingRename.refusedUnbuilt` | The survey has no reporting schema yet; apply its definition first. | Rename reporting schema dialog · Survey has not built the survey's schema yet (HTTP 409) | 120 |  |
| `reportingRename.refusedUnknown` | Survey does not know this survey; apply its definition first. | Rename reporting schema dialog · Survey has no survey with this key (HTTP 404) | 120 |  |
| `reportingRename.failed` | The reporting schema was not renamed: {0} | Rename reporting schema dialog · Survey could not be reached or failed | 200 | params: {0} = the reason |
| `respondentImport.legacyFormat` | This file is in the {0} format, which carries identifiers specific to the instance that produced it and cannot be imported. Re-export the respondent from the source instance (which now produces {1}). | Respondent import page · why a line of the respondent file was refused; continues definition.line | 420 | params: {0} = the old format marker, {1} = the current format marker, both kept as written |
| `respondentImport.unsupportedFormat` | Unsupported export format {0} (expected # {1}) | Respondent import page · why a line of the respondent file was refused; continues definition.line | 200 | params: {0} = the marker found, {1} = the marker expected |
| `respondentImport.beforeRespondent` | Cannot insert {0} before respondent | Respondent import page · why a line of the respondent file was refused; continues definition.line | 140 | params: {0} = record name, kept as written |
| `respondentImport.badSubjectIndex` | Invalid subject index for message: {0} | Respondent import page · why a line of the respondent file was refused; continues definition.line | 140 | params: {0} = the index found |
| `respondentImport.noPsa` | No post_survey_action named ''{0}'' found for survey {1} (id {2}) in this instance | Respondent import page · why a line of the respondent file was refused; continues definition.line; post_survey_action stays | 300 | params: {0} = action name, {1} = survey name, {2} = survey id |
| `respondentImport.invalidSurveyKey` | Invalid survey_key ''{0}''; expected a UUID | Respondent import page · why a line of the respondent file was refused; continues definition.line; survey_key and UUID stay | 200 | params: {0} = the value found |
| `respondentImport.noSurvey` | No survey with survey_key {0} exists in this instance; apply the survey definition (UC-018) first | Respondent import page · why a line of the respondent file was refused; continues definition.line; survey_key stays | 300 | params: {0} = survey key |
| `respondentImport.accessCodeExists` | Access code ''{0}'' already exists on survey {1} (id {2}) in this instance; the import was not performed | Respondent import page · why a line of the respondent file was refused; continues definition.line | 320 | params: {0} = access code, {1} = survey name, {2} = survey id |
| `respondentImport.noDepartmentCode` | Subject has no department code; the export is incomplete | Respondent import page · why a line of the respondent file was refused; continues definition.line | 160 |  |
| `respondentImport.noDepartment` | No department with code ''{0}'' exists in this instance; create the department before importing | Respondent import page · why a line of the respondent file was refused; continues definition.line | 260 | params: {0} = department code |
| `respondentImport.invalidKey` | Invalid {0} key ''{1}''; expected a UUID | Respondent import page · why a line of the respondent file was refused; continues definition.line; UUID stays | 200 | params: {0} = element name, kept as written, {1} = the value found |
| `respondentImport.noVersion` | No {0} with key {1} version {2} in this instance; update the survey definition (UC-017) so the source survey''s versions exist here | Respondent import page · why a line of the respondent file was refused; continues definition.line | 360 | params: {0} = element name, kept as written, {1} = its key, {2} = its version |
| `respondentImport.multipleVersions` | Multiple {0} rows carry key {1} version {2} in this instance; the survey definition is inconsistent | Respondent import page · why a line of the respondent file was refused; continues definition.line | 300 | params: {0} = element name, kept as written, {1} = its key, {2} = its version |
| `respondentImport.noDisplayKey` | Dependent has no {0} display_key; the export is incomplete | Respondent import page · why a line of the respondent file was refused; continues definition.line; display_key stays | 200 | params: {0} = upstream or downstream |
| `respondentImport.noAnswer` | No answer with display_key ''{0}'' was imported for this respondent; the dependent''s {1} reference cannot be resolved | Respondent import page · why a line of the respondent file was refused; continues definition.line; display_key stays | 320 | params: {0} = the display key, {1} = upstream or downstream |
| `respondentImport.notInteger` | Invalid {0} ''{1}''; expected an integer | Respondent import page · why a line of the respondent file was refused; continues definition.line | 200 | params: {0} = field name, kept as written, {1} = the value found |
| `csvImport.unexpected` | failed to process this record due to an unexpected error | Register page, CSV import · why a line of the CSV file was refused; continues definition.line | 160 |  |
| `csvImport.badFormat` | Invalid CSV format. Expected at least 8 fields: surveyId,departmentId,xid,firstName,lastName,middleName,dob,email,phone | Register page, CSV import · why a line of the CSV file was refused; the field names stay | 260 |  |
| `csvImport.badDate` | Invalid date format. Use yyyy-MM-dd or MM/dd/yyyy | Register page, CSV import · why a line of the CSV file was refused; the date patterns stay | 140 |  |
| `csvImport.firstNameRequired` | First name is required | Register page, CSV import · why a line of the CSV file was refused | 60 |  |
| `csvImport.lastNameRequired` | Last name is required | Register page, CSV import · why a line of the CSV file was refused | 60 |  |
| `csvImport.emailRequired` | Email is required | Register page, CSV import · why a line of the CSV file was refused | 60 |  |
| `csvImport.badDepartmentId` | Invalid department ID format | Register page, CSV import · why a line of the CSV file was refused | 80 |  |
| `csvImport.badSurveyId` | Invalid survey ID format | Register page and registration API, CSV import · why a line was refused; continues definition.line | 50 |  |
| `csvImport.surveyMissing` | Rejected: every row must name its survey in the first column, surveyId. Nothing was imported. Lines without it: {0} | Register page and registration API, CSV import · warning when a row has no survey ID; surveyId is the column name, keep it | 160 | params: {0} = comma-separated line numbers |
| `csvImport.departmentNotPermitted` | You are not assigned to department {0} | Register page, CSV import · why a line of the CSV file was refused; continues definition.line | 80 | params: {0} = department ID number |
| `csvImport.surveyNotOffered` | Department {0} does not register subjects onto survey {1} | Register page and registration API, CSV import · why a line was refused; continues definition.line | 80 | params: {0} = department ID number, {1} = survey ID number |
| `registerView.csvImport.outcome.new` | New Subject | Register page, CSV import · what became of one imported row | 40 |  |
| `registerView.csvImport.outcome.existing` | Existing Subject | Register page, CSV import · what became of one imported row | 40 |  |
| `registerView.csvImport.outcome.excluded` | Excluded Subject | Register page, CSV import · what became of one imported row | 40 |  |
| `accessCode.noUniqueCode` | Unable to generate a unique access code | Register page, CSV import · error on one imported row | 100 |  |
| `accessCode.invalidDepartment` | invalid departmentid | Register page, CSV import · error on one imported row: the department has no default message | 80 |  |
| `accessCode.invalidTemplate` | Invalid message template ID: {0} | Register page, CSV import · error on one imported row | 120 | params: {0} = the template id found |
| `systemEmailView.result.noSender` | no sender address is configured (quarkus.mailer.from) | System email page · why a test email was not sent; the setting name stays | 140 |  |
| `systemEmailView.result.accepted` | accepted by {0}:{1} | System email page · the mail relay accepted a test email | 120 | params: {0} = relay host, {1} = relay port |
| `systemEmailView.result.noAnswer` | no answer from {0}:{1} within {2} s | System email page · the mail relay did not answer a test email | 160 | params: {0} = relay host, {1} = relay port, {2} = seconds waited |
| `systemConnectionsView.group.surveyApplication` | Survey application | System connections page · Dependency column | 40 |  |
| `systemConnectionsView.source.surveyUrl` | elicit.survey.url (reporting schema rebuild) | System connections page · Source column; the setting name stays | 100 |  |
| `systemDatabaseView.module.survey` | Survey | System database page · Module column; the name of the Survey application | 30 | identical |
| `systemDatabaseView.module.admin` | Admin | System database page · Module column; the name of the Admin application | 30 | identical |
| `systemDatabaseView.module.fhhs` | Family History | System database page · Module column; the Family History report module | 40 |  |
| `system.build.unknown` | unknown | System overview · version or build time when the build did not record it | 30 |  |
| `searchView.status.notStarted` | Not Started | Search page · Status column | 30 |  |
| `searchView.status.inProgress` | In Progress | Search page · Status column | 30 |  |
| `searchView.status.finished` | Finished | Search page · Status column | 30 |  |
| `reportingRebuild.disabled` | Reporting ETL is disabled (elicit.etl.enabled=false) | Apply Survey Definition page · reason the reporting schema was not rebuilt; continues reportingRebuild.notRebuilt; the setting name stays | 160 |  |
| `serviceToken.notConfigured` | service token not configured (SURVEY_SERVICE_TOKEN is not set) | Apply Survey Definition result, rename dialog, report error block · reason a call to another ElicitSurvey service was not made; continues reportingRebuild.notRebuilt; the variable name stays | 160 |  |
| `serviceToken.refused` | the service refused the service token; SURVEY_SERVICE_TOKEN must have the same value on both services | Apply Survey Definition result, rename dialog, report error block · reason a call to another ElicitSurvey service failed; continues reportingRebuild.notRebuilt; the variable name stays | 200 |  |
| `siteServices.unmapped` | Site service ''{0}'' is not mapped: set {1} ({2}) | Report error block, Connections result · why a report was not requested or an address not checked; the setting and variable names stay | 160 | params: {0} = service name, {1} = setting name, {2} = environment variable |
| `siteServices.badMapping` | Site service ''{0}'' is mapped wrongly: {1} ({2}) must be an absolute http or https address with a host and no user information, query or fragment | Report error block, Connections result, Apply Survey Definition result · why a site service's configured address cannot be used; the setting and variable names, http and https stay | 240 | params: {0} = service name, {1} = setting name, {2} = environment variable |
| `siteServices.malformed` | The address names a site service in a form that is not understood: write {0} followed by nothing or a path beginning with / | Report error block, Connections result · why an address that names a site service is refused | 180 | params: {0} = the form {service:<name>}, which stays |
| `siteServices.unmappedAtApply` | Site service ''{0}'' is not mapped on this console: set {1} ({2}) on every module that calls it, Admin and Survey for a report and Survey for a post-survey action | Apply Survey Definition result · one line under surveyDefinitionApplyView.siteServices; Admin and Survey are module names and stay | 260 | params: {0} = service name, {1} = setting name, {2} = environment variable |
| `siteServices.malformedAtApply` | The address {0} names a site service in a form that is not understood: write {1} followed by nothing or a path beginning with / | Apply Survey Definition result · one line under surveyDefinitionApplyView.siteServices | 260 | params: {0} = the address as the definition writes it, {1} = the form {service:<name>}, which stays |
| `mainLayout.nav.participation` | Participation | Navigation drawer · menu item | 25 |  |
| `participationView.title` | Participation | Participation page · page heading and browser tab title | 40 |  |
| `participationView.intro` | How one survey is doing in your departments: who was registered, started and finished, and how finished respondents answered the questions the survey's author marked for this report. Every figure is a count; no respondent is shown. | Participation page · explanation under the heading | 300 |  |
| `participationView.empty` | No survey is installed yet, so there is no participation to show. | Participation page · shown instead of the page when no survey is installed | 120 |  |
| `participationView.filter.survey` | Survey | Participation page · filter label | 25 |  |
| `participationView.filter.departments` | Departments | Participation page · filter label | 25 |  |
| `participationView.filter.allDepartments` | All departments | Participation page · department filter entry that selects every department of the user | 30 |  |
| `participationView.filter.autoRegistered` | Auto-registered | Participation page · department filter option and department-table row for respondents Survey auto-registered from an access code (they have no department) | 30 |  |
| `participationView.filter.from` | Registered from | Participation page · date filter label: first registration day | 25 |  |
| `participationView.filter.to` | Registered to | Participation page · date filter label: last registration day, inclusive | 25 |  |
| `participationView.filter.rangeInvalid` | The end date is before the start date. | Participation page · date filter error | 80 |  |
| `participationView.download.csv` | Download CSV | Participation page · button | 25 |  |
| `participationView.download.pdf` | Download PDF | Participation page · button | 25 |  |
| `participationView.section.participation` | Participation | Participation page and exports · section heading | 40 |  |
| `participationView.section.departments` | By department | Participation page and exports · section heading | 40 |  |
| `participationView.section.weeks` | By week | Participation page and exports · section heading | 40 |  |
| `participationView.section.questions` | Marked questions | Participation page and exports · section heading: the questions the survey author marked for this report | 40 |  |
| `participationView.suppressionNote` | Counts from 1 to {0} are shown as "< {1}", and the rates built on them are withheld, so that a narrow filter cannot single out a respondent. | Participation page and exports · note under the first heading | 220 | params: {0} = largest suppressed count, {1} = the threshold |
| `participationView.noWeeks` | Nobody in this filter has been registered yet. | Participation page and exports · shown instead of the weekly table | 120 |  |
| `participationView.noMarks` | The author of this survey has marked no questions for this report. Marks are made on the Reports page of the authoring tool and arrive with the survey definition. | Participation page and exports · shown when the survey has no marked questions | 240 |  |
| `participationView.questionsNote` | Among finished respondents. Presented counts each time a question was shown, once per repeat; Reach is the share of finished respondents who were shown it. Free-text answers are counted, never shown. | Participation page and exports · note under the marked questions heading | 260 |  |
| `participationView.noQuestions` | This mark covers no question that holds an answer. | Participation page and exports · shown on a card with no question | 100 |  |
| `participationView.metric.registered` | Registered | Participation page and exports · measure and column header | 20 |  |
| `participationView.metric.notStarted` | Not started | Participation page and exports · measure and column header; same state as the Search page | 20 |  |
| `participationView.metric.inProgress` | In progress | Participation page and exports · measure and column header; same state as the Search page | 20 |  |
| `participationView.metric.finished` | Finished | Participation page and exports · measure and column header; same state as the Search page | 20 |  |
| `participationView.metric.started` | Started | Participation page and exports · measure and column header: in progress plus finished | 20 |  |
| `participationView.metric.startRate` | Start rate | Participation page and exports · measure and column header: started / registered | 20 |  |
| `participationView.metric.completionRate` | Completion rate | Participation page and exports · measure and column header: finished / started | 20 |  |
| `participationView.metric.overallRate` | Overall rate | Participation page and exports · measure and column header: finished / registered | 20 |  |
| `participationView.col.measure` | Measure | Participation page and exports · column header | 20 |  |
| `participationView.col.value` | Value | Participation page and exports · column header | 20 |  |
| `participationView.col.department` | Department | Participation page and exports · column header | 20 |  |
| `participationView.col.week` | Week of | Participation page and exports · column header: the Monday a week starts on | 20 |  |
| `participationView.question.presented` | Presented | Participation page and exports · column header: times a question was shown | 20 |  |
| `participationView.question.respondents` | Respondents | Participation page and exports · column header: respondents shown the question | 20 |  |
| `participationView.question.answered` | Answered | Participation page and exports · column header | 20 |  |
| `participationView.question.responseRate` | Response rate | Participation page and exports · column header: answered / presented | 20 |  |
| `participationView.question.reach` | Reach | Participation page and exports · column header: respondents shown it / finished | 20 |  |
| `participationView.dist.option` | Option | Participation page and exports · column header: an answer option | 20 |  |
| `participationView.dist.count` | Count | Participation page and exports · column header | 20 |  |
| `participationView.dist.share` | Share | Participation page and exports · column header: count / answered | 20 |  |
| `participationView.dist.notListed` | {0} (not a current option) | Participation page and exports · a stored answer no current option carries | 80 | params: {0} = the stored value |
| `participationView.dist.statistic` | Statistic | Participation page and exports · column header | 20 |  |
| `participationView.dist.n` | Answers | Participation page and exports · statistic: how many answers | 20 |  |
| `participationView.dist.min` | Minimum | Participation page and exports · statistic | 20 |  |
| `participationView.dist.q1` | First quartile | Participation page and exports · statistic | 20 |  |
| `participationView.dist.median` | Median | Participation page and exports · statistic | 20 |  |
| `participationView.dist.q3` | Third quartile | Participation page and exports · statistic | 20 |  |
| `participationView.dist.max` | Maximum | Participation page and exports · statistic | 20 |  |
| `participationView.dist.earliest` | Earliest | Participation page and exports · statistic: earliest date answered | 20 |  |
| `participationView.dist.latest` | Latest | Participation page and exports · statistic: latest date answered | 20 |  |
| `participationView.checkbox.yes` | Yes | Participation page and exports · a checkbox answer | 10 |  |
| `participationView.checkbox.no` | No | Participation page and exports · a checkbox answer | 10 | identical |
| `participationView.export.registered` | Registered between | Participation exports · filter line label | 30 |  |
| `participationView.export.range` | {0} and {1} | Participation exports · filter line value | 60 | params: {0} = first day or "any", {1} = last day or "any" |
| `participationView.export.any` | any date | Participation exports · an open end of the date range | 20 |  |
| `participationView.export.threshold` | Smallest count shown | Participation exports · filter line label: the suppression threshold | 30 |  |
| `participationView.export.pdfTitle` | Participation: {0} | Participation PDF · document title | 80 | params: {0} = survey name |
| `participationView.metric.stalled` | Stalled (no activity in {0} days) | Participation page and exports · measure and column header: respondents in progress who have gone quiet | 40 | params: {0} = number of days |
| `participationView.chart.funnel` | Registered, started and finished | Participation page and PDF · accessible name of the funnel chart | 80 |  |
| `participationView.chart.weeks` | Registered, started and finished per week | Participation page and PDF · accessible name of the weekly chart | 80 |  |
| `participationView.chart.options` | Answers per option: {0} | Participation page and PDF · accessible name of a question's option chart | 120 | params: {0} = the question text |
| `participationView.chart.dropOff` | Respondents in progress by the step where they stopped | Participation page and PDF · accessible name of the drop-off chart | 100 |  |
| `participationView.section.progress` | Progress | Participation page and exports · section heading: where respondents stop and how long steps take | 40 |  |
| `participationView.progress.step` | Step {0} | Participation page and exports · a step that has no name | 20 | params: {0} = the step number |
| `participationView.progress.notRecorded` | Not recorded | Participation page and exports · drop-off row: respondents whose pages were not recorded | 30 |  |
| `participationView.progress.wholeSurvey` | Whole survey (first access to finish) | Participation page and exports · time row for the whole survey | 50 |  |
| `participationView.progress.stoppedTitle` | Where respondents in progress stopped | Participation page and exports · table caption | 60 |  |
| `participationView.progress.timeTitle` | Time spent by finished respondents | Participation page and exports · table caption | 60 |  |
| `participationView.progress.colStep` | Step | Participation page and exports · column header | 20 |  |
| `participationView.progress.colStopped` | Stopped here | Participation page and exports · column header | 20 |  |
| `participationView.progress.colMeasured` | Respondents | Participation page and exports · column header: how many respondents a time was measured on | 20 |  |
| `participationView.progress.note` | A respondent in progress stopped at the step of the last page they were shown. A step takes the time from its first page to the first page of the next step; the whole survey runs from first access to finish. | Participation page and exports · note under the progress heading | 260 |  |
| `participationView.progress.noteUnmeasured` | A respondent in progress stopped at the step of the last page they were shown. A step takes the time from its first page to the first page of the next step; the whole survey runs from first access to finish. {0} finished respondents took the survey before pages were recorded and are left out of the time per step, though not of the whole survey. | Participation page and exports · note under the progress heading when some respondents predate page recording | 340 | params: {0} = a count, possibly "< 5" |
| `participationView.duration.underMinute` | < 1 min | Participation page and exports · a duration under a minute | 12 | identical in es-419 |
| `participationView.duration.minutes` | {0} min | Participation page and exports · a duration | 12 | params: {0} = minutes identical in es-419 |
| `participationView.duration.hoursMinutes` | {0} h {1} min | Participation page and exports · a duration | 16 | params: {0} = hours, {1} = minutes identical in es-419 |
| `participationView.duration.daysHours` | {0} d {1} h | Participation page and exports · a duration | 16 | params: {0} = days, {1} = hours identical in es-419 |
| `debugView.signIn` | Signed In Through: {0} | Debug page (diagnostics) · label | 40 | params: {0} = one of the two debugView.signIn.* values |
| `debugView.signIn.provider` | identity provider | Debug page (diagnostics) · value of Signed In Through | 30 |  |
| `debugView.signIn.header` | trusted proxy header {0} | Debug page (diagnostics) · value of Signed In Through (a proxy in front of the console signed the person in) | 40 | params: {0} = a header name such as X-Forwarded-User, stays as it is |
| `systemOverviewView.warning.proxyHeaderBroadTrust` | {0} is set while the trusted proxies are still the default (loopback and every private range): any machine there can name a user. Set {1} to the proxy''s address. | System overview · outstanding item | 220 | params: {0} and {1} = environment variable names, stay as they are |
| `signedOutPage.title` | Signed out | Signed-out page (behind a trusted proxy) · heading and browser tab title | 30 |  |
| `signedOutPage.message` | You have signed out of Admin. The sign-in in front of it may still remember you: close the browser to sign out of that too, or sign in again here. | Signed-out page · paragraph; the sign-in in front of it is the site's gatekeeper, such as a password prompt | 240 |  |
| `signedOutPage.signInAgain` | Sign in again | Signed-out page · button | 25 |  |

## English source file

```properties
common.language=Language
common.logoAlt={0} logo
common.appTitle={0} {1}
common.appTitle.default=ElicitSurvey {0}
common.appType.admin=Admin
common.save=Save
common.cancel=Cancel
common.close=Close
common.edit=Edit
common.search=Search
common.yes=Yes
common.no=No
registerView.pageTitle=Register subjects
registerView.firstName=First name
registerView.lastName=Last name
registerView.middleName=Middle name
registerView.dob=Date of birth
registerView.datePicker.today=Today
registerView.email=Email
registerView.phone=Phone
registerView.xid=External ID
registerView.error.departmentRequired=Department is required
registerView.error.surveyRequired=Survey is required
registerView.error.firstNameRequired=First name is required
registerView.error.lastNameRequired=Last name is required
registerView.error.firstNameTooLong=First name can be at most {0} characters
registerView.error.lastNameTooLong=Last name can be at most {0} characters
registerView.error.middleNameTooLong=Middle name can be at most {0} characters
registerView.error.dobPast=Date of birth must be in the past
registerView.error.emailInvalid=Enter a valid email address
registerView.error.emailTooLong=Email address can be at most {0} characters
registerView.error.phoneFormat=Phone must be ###-###-####
registerView.error.duplicateXid=Duplicate entry: a subject with the external ID {0} already exists for this department.
registerView.error.databaseTitle=Database error
registerView.error.database=Database error: {0}
registerView.btnUpdate=Update subject
registerView.btnUploadCsv=Upload CSV
registerView.upload.dropFile=Drop a CSV file here
registerView.upload.error.tooBig=The file is too big (5 MB maximum)
registerView.upload.error.wrongType=Only .csv files can be uploaded
registerView.upload.error.tooMany=Upload one file at a time
registerView.csvImport.successTitle=CSV import succeeded
registerView.csvImport.errorTitle=CSV import error
registerView.csvImport.summary.heading=Successfully imported {0} subjects:
registerView.csvImport.summary.headingOne=Successfully imported 1 subject:
registerView.csvImport.summary.subject={0} — {1}
registerView.csvImport.summary.xid=xid {0}
registerView.csvImport.summary.accessCode=access code {0}
registerView.csvImport.errorsHeading=Errors:
registerView.csvImport.lineErrorsHeading=Import completed with errors:
registerView.apiDoc.title=REST API instructions
registerView.error.subjectNotFound=Subject not found.
registerView.error.notYourDepartment=This subject belongs to a department you are not assigned to. Nothing was changed.
registerView.error.surveyNotOffered=This department does not register subjects onto that survey. Choose one of its surveys.
registerView.csvImport.failed=The file could not be imported. The details are in the application log.
registerView.csvConfirm.title=Import these subjects?
registerView.csvConfirm.intro=The file will register {0} subject(s):
registerView.csvConfirm.group={0} — {1}: {2}
registerView.csvConfirm.refused=These {0} line(s) will be refused:
registerView.csvConfirm.import=Import
registerView.unknownDepartment=Unknown
registerView.error.excludedXid=External ID {0} is in the exclude list for department {1}
registerView.subjectSaved=Subject saved
registerView.error.fixValidation=Please fix the validation errors
registerView.error.accessCode=Error generating a new access code. Please try again
registerView.subjectUpdated=Subject updated
registerView.survey=Survey
registerView.department=Department
registerView.csvDoc.title=CSV file structure
registerView.intro.methods=You can register subjects individually using the form, a REST API, or by uploading a CSV file with multiple subjects.
registerView.intro.clickBelow=Click below to see the required CSV file format and examples:
registerView.csvDoc.columnsIntro=The CSV file should contain the following columns in order:
registerView.csvDoc.comments=All rows starting with a '#' character are treated as comments and ignored.
registerView.csvDoc.columnDescriptions=Column descriptions:
registerView.csvDoc.example=Example CSV data:
registerView.csvDoc.col.departmentId=Integer (required) - must be a valid department ID for the user
registerView.csvDoc.col.firstName=String (required) - the subject's first name
registerView.csvDoc.col.lastName=String (required) - the subject's last name
registerView.csvDoc.col.middleName=String (optional) - the subject's middle name
registerView.csvDoc.col.dob=Date (optional) - date of birth in yyyy-MM-dd or MM/dd/yyyy format
registerView.csvDoc.col.email=String (required) - a valid email address
registerView.csvDoc.col.phone=String (optional) - phone number in ###-###-#### format
registerView.csvDoc.col.xid=String (optional) - external ID for the subject
registerView.csvDoc.col.surveyId=Integer (required) - the ID of the survey to register the subject onto; the department must have that survey
registerView.apiDoc.intro=You can also add subjects programmatically using the REST API endpoints.
registerView.apiDoc.single.h=1. Single subject registration
registerView.apiDoc.endpoint=Endpoint:
registerView.apiDoc.authentication=Authentication:
registerView.apiDoc.contentType=Content-Type:
registerView.apiDoc.requestBodyExample=Request body example:
registerView.apiDoc.bulk.h=2. Bulk subject registration
registerView.apiDoc.requestBodyArray=Request body example (array of subjects):
registerView.apiDoc.csvUpload.h=3. CSV file upload (REST API)
registerView.apiDoc.auth.importerRole=Requires a Bearer token with the elicit_importer role and no other ElicitSurvey role, for a client entered on the Import Clients page
registerView.apiDoc.requestBody=Request body:
registerView.apiDoc.requestBodyFile=Form field 'file' containing a CSV file with subject data
registerView.apiDoc.csvFormat=CSV file format:
registerView.apiDoc.columnRequirements=Column requirements:
registerView.apiDoc.columnRequirementsList=• surveyId: Integer (required) - the survey to register onto; the department must have it
• departmentId: Integer (required) - valid department ID
• xid: String (optional) - external ID for the subject
• firstName: String (required) - the subject's first name
• lastName: String (required) - the subject's last name
• middleName: String (optional) - the subject's middle name
• dob: Date (optional) - format yyyy-MM-dd or MM/dd/yyyy
• email: String (required) - a valid email address
• phone: String (optional) - format ###-###-####
registerView.apiDoc.csvExample=CSV example:
registerView.apiDoc.webUpload.h=4. CSV file upload (web interface)
registerView.apiDoc.webUpload.p=You can also upload a CSV file using the upload component above in the web interface.
registerView.apiDoc.response.h=Response format (all endpoints)
registerView.apiDoc.response.single=Response example (single subject):
registerView.apiDoc.response.bulk=Response example (bulk subjects):
registerView.apiDoc.notes.h=Important notes:
registerView.apiDoc.notes.exclusion=• XID exclusion: subjects with XIDs in the exclusion list are not created
registerView.apiDoc.notes.duplicates=• Duplicate detection: existing subjects (same XID and department) are identified
registerView.apiDoc.notes.individual=• Individual processing: in bulk requests, each subject is processed independently
registerView.apiDoc.notes.auth=• Authentication: all endpoints require valid Bearer token authentication
registerView.apiDoc.notes.departments=• Departments: an import client registers subjects only in the departments its record on the Import Clients page is assigned to; a client with no active record there is refused
searchView.pageTitle=Subject search
searchView.heading=Subject search
searchView.noUser.loggedIn=You have successfully signed in with the identity provider.
searchView.noUser.before=Unfortunately, there is no user named
searchView.noUser.after=in the application, or the user is inactive.
searchView.noUser.help=Please ask an ElicitSurvey administrator for help.
searchView.filter.departments=Department(s)
searchView.filter.allDepartments=All departments
searchView.filter.autoRegistered=Auto-registered
searchView.filter.accessCode=Access code
searchView.filter.firstName=First name
searchView.filter.lastName=Last name
searchView.filter.email=Email
searchView.filter.phone=Phone
searchView.grid.accessCode=Access code
searchView.grid.department=Department
searchView.grid.firstName=First name
searchView.grid.middleName=Middle name
searchView.grid.lastName=Last name
searchView.grid.email=Email
searchView.grid.phone=Phone
searchView.grid.created=Created
searchView.grid.status=Status
searchView.grid.action=Action
searchView.action.placeholder=Select action
searchView.action.btnSubmit=Submit
searchView.action.sendEmail=Send email
searchView.action.printReports=Print reports
searchView.action.export=Export
searchView.action.emailSent=Email sent successfully
searchView.action.emailFailed=Failed to send the email. Check the server logs for details.
searchView.action.emailError=Failed to send the email: {0}
searchView.action.reportsGenerated=Reports generated successfully
searchView.action.reportsError=Failed to generate the reports: {0}
searchView.action.exportDownloading=Export downloading...
searchView.error.selectDepartments=Please select one or more departments
editDepartmentView.name=Department name
editDepartmentView.code=Department code
editDepartmentView.code.helper=Short abbreviation for the department (e.g. CARD, HR)
editDepartmentView.defaultMessageId=Default message ID
editDepartmentView.defaultMessageId.helper=ID of an existing message template, sent on registration
editDepartmentView.fromEmail=From email
editDepartmentView.fromEmail.helper=Email address that appears as the sender of department communications
editDepartmentView.surveys=Surveys
editDepartmentView.surveys.helper=The surveys this department's subjects may be registered onto
editDepartmentView.surveys.item={0} (ID {1})
editDepartmentView.btnCreate=Create department
editDepartmentView.btnUpdate=Update department
editDepartmentView.title.create=Create new department
editDepartmentView.title.edit=Edit department: {0}
editDepartmentView.created=Department created successfully
editDepartmentView.updated=Department updated successfully
editDepartmentView.error.nameRequired=Department name is required
editDepartmentView.error.nameLength=Department name must be 1-255 characters
editDepartmentView.error.codeLength=Department code must be 100 characters or less
editDepartmentView.error.defaultMessageIdRequired=Default message ID is required
editDepartmentView.error.defaultMessageIdLength=Default message ID must be 1-100 characters
editDepartmentView.error.fromEmailRequired=From email is required
editDepartmentView.error.fromEmailInvalid=Please enter a valid email address
editDepartmentView.error.fromEmailLength=From email must be 50 characters or less
editDepartmentView.error.notFound=Department not found
editDepartmentView.error.invalidId=Invalid department ID
editDepartmentView.error.fixValidation=Please fix the validation errors before saving
editDepartmentView.error.nameExists=Department name already exists. Please choose a different name.
editDepartmentView.error.codeExists=Department code already exists. Please choose a different code.
editDepartmentView.error.nameOrCodeExists=A department with this name or code already exists.
editDepartmentView.error.save=Error saving department: {0}
editUserView.username=Username
editUserView.firstName=First name
editUserView.lastName=Last name
editUserView.active=Active
editUserView.departments=Departments
editUserView.role=Role
editUserView.role.heading=Database role assignment
editUserView.role.info=Sets this user's database role fallback. Choose the user's highest role; elicit_admin implies elicit_user.
editUserView.saved=User saved
editUserView.error.usernameRequired=Username is required
editUserView.error.usernameLength=Username must be 1-255 characters
editUserView.error.firstNameRequired=First name is required
editUserView.error.firstNameLength=First name must be 1-255 characters
editUserView.error.lastNameRequired=Last name is required
editUserView.error.lastNameLength=Last name must be 1-255 characters
editUserView.error.notFound=User not found
editUserView.error.fixValidation=Please fix the validation errors before saving
editUserView.error.usernameExists=A user with this username already exists.
editUserView.error.usernameIsImportClient=An import client has this name. A name is a user or an import client, never both.
surveyDefinitionExportView.title=Export survey definition
surveyDefinitionExportView.intro=Download a survey definition file (.elicit) for any survey installed here. The file carries the survey's structure only, never respondent data, and can be applied to another ElicitSurvey deployment through Apply Survey Definition or opened in the Author tool.
surveyDefinitionExportView.revisionNote=Every download is a fresh revision of the definition as it stands right now. To roll one revision out to several sites, download once and distribute that file rather than exporting again at each site.
surveyDefinitionExportView.empty=No survey is installed in this deployment, so there is nothing to export.
surveyDefinitionExportView.grid.name=Name
surveyDefinitionExportView.grid.title=Title
surveyDefinitionExportView.grid.surveyKey=Survey key
surveyDefinitionExportView.grid.installedRevision=Installed revision
surveyDefinitionExportView.grid.download=Download
surveyDefinitionExportView.notRecorded=Not recorded
surveyDefinitionExportView.btnDownload=Download
surveyDefinitionExportView.downloadAriaLabel=Download the definition of {0}
surveyDefinitionExportView.grid.reportSchema=Reporting schema
surveyDefinitionExportView.grid.rename=Rename
surveyDefinitionExportView.notBuilt=Not built yet
surveyDefinitionExportView.btnRename=Rename
surveyDefinitionExportView.renameAriaLabel=Rename the reporting schema of {0}
editMessageTemplatesView.subject=Subject
editMessageTemplatesView.body=Body
editMessageTemplatesView.mimeType=MIME type
editMessageTemplatesView.department=Department
editMessageTemplatesView.btnUpdate=Update
editMessageTemplatesView.preview=Message preview
editMessageTemplatesView.saved=Message template saved
editMessageTemplatesView.updated=Message template updated
editMessageTemplatesView.error.subjectRequired=Subject is required
editMessageTemplatesView.error.subjectLength=Subject must be 1-255 characters
editMessageTemplatesView.error.bodyRequired=Body is required
editMessageTemplatesView.error.bodyLength=Body must be 1-6000 characters
editMessageTemplatesView.error.mimeTypeRequired=MIME type is required
editMessageTemplatesView.error.departmentRequired=Department is required
editMessageTemplatesView.error.fixValidation=Please fix the validation errors
mainLayout.nav.searchSubjects=Search Subjects
mainLayout.nav.registerSubjects=Register Subjects
mainLayout.nav.admin=Admin
mainLayout.nav.departments=Departments
mainLayout.nav.messageTemplates=Message Templates
mainLayout.nav.users=Users
mainLayout.nav.importClients=Import Clients
mainLayout.nav.importRespondent=Import Respondent
mainLayout.nav.applySurveyDefinition=Apply Survey Definition
mainLayout.nav.exportSurveyDefinition=Export Survey Definition
mainLayout.nav.manual=Manual (PDF)
mainLayout.header.manual=Manual
mainLayout.header.manualTitle=Open the administrator's manual (PDF) in a new tab
mainLayout.nav.logout=Logout
debugView.pageTitle=Debug - ElicitSurvey Admin
debugView.title=Debug Information
debugView.user=User: {0}
debugView.isAnonymous=Is Anonymous: {0}
debugView.roles=Roles: {0}
debugView.authorizationMode=Authorization Mode: {0}
debugView.roleSource=Role Source: {0}
debugView.hasAdminRole=Has elicit_admin: {0}
debugView.hasUserRole=Has elicit_user: {0}
debugView.idToken=ID Token: {0}
debugView.idTokenUnavailable=ID Token: Not available or resolvable
debugView.idTokenError=ID Token Error: {0}
debugView.accessToken=Access Token: {0}
debugView.accessTokenUnavailable=Access Token: Not available or resolvable
debugView.accessTokenError=Access Token Error: {0}
departmentsView.grid.name=Department Name
departmentsView.grid.code=Code
departmentsView.grid.defaultMessageId=Default Message ID
departmentsView.grid.fromEmail=From Email
departmentsView.grid.surveys=Surveys
departmentsView.newDepartment=New Department
messageTemplatesView.grid.id=ID
messageTemplatesView.grid.department=Department
messageTemplatesView.grid.subject=Subject
messageTemplatesView.grid.mimeType=MIME Type
messageTemplatesView.newTemplate=New Message Template
missingSurveyNotice.headline=No survey is installed in this deployment.
missingSurveyNotice.adminRemedy=Apply a survey definition
missingSurveyNotice.nonAdminRemedy=Ask a system administrator to apply a survey definition before registering subjects.
missingDepartmentDialog.title=No department assigned
missingDepartmentDialog.admin.message=Your account is not assigned to a department, so the console has nothing to show you. Create the first department to continue; it will be assigned to you automatically.
missingDepartmentDialog.admin.action=Add a department
missingDepartmentDialog.user.message=Your account is not assigned to a department, so the console has nothing to show you. Ask an administrator to assign you to one, then sign in again.
missingDepartmentDialog.logout=Logout
missingDepartmentDialog.manual=Open the manual
paginationControls.pageSize=Page size
paginationControls.pageOf=Page {0} of {1}
paginationControls.firstPage=Go to first page
paginationControls.lastPage=Go to last page
paginationControls.nextPage=Go to next page
paginationControls.previousPage=Go to previous page
respondentImportView.title=Import Respondent
respondentImportView.intro=Upload a respondent export file (.elicit) produced by the "Export" action on the Search Subjects grid to import that respondent into this instance.
respondentImportView.upload=Upload
respondentImportView.importSuccessful=Import Successful
respondentImportView.importFailed=Import Failed
respondentImportView.recordsImported=Records imported: {0}
respondentImportView.errors=Errors:
surveyDefinitionApplyView.title=Apply Survey Definition
surveyDefinitionApplyView.intro=Upload a survey definition file (.elicit) exported from the Author tool. You do not need to say whether this is a new survey or a revision of one already here — the file identifies itself, and this instance works out which it is.
surveyDefinitionApplyView.revisionNote=A revision older than the one already installed is refused. Reverting to an earlier revision is a database restore, not an upload.
surveyDefinitionApplyView.upload=Upload
surveyDefinitionApplyView.applyFailed=Apply Failed
surveyDefinitionApplyView.newSurveyInstalled=New Survey Installed
surveyDefinitionApplyView.surveyUpdated=Survey Updated
surveyDefinitionApplyView.surveyKey=Survey key: {0}
surveyDefinitionApplyView.inNoDepartment=This survey is in no department yet. Add it to a department on the Departments page before registering subjects onto it.
surveyDefinitionApplyView.recordsInstalled=Records installed: {0}
surveyDefinitionApplyView.countsHeader=created / versioned / unchanged / retired:
surveyDefinitionApplyView.errors=Errors:
surveyDefinitionApplyView.siteServices=Site services to map:
unauthorizedView.title=Access Restricted
unauthorizedView.message=You are authenticated but do not have the required permissions to access this application. Please contact your administrator to request access with the 'elicit_user' or 'elicit_admin' role.
unauthorizedView.logout=Logout
usersView.info.databaseMode=Departments are assigned through this interface. A user's role is assigned here too, on the Edit User screen, unless the identity provider supplies one (elicit_admin, elicit_user or elicit_importer), which then takes precedence.
usersView.info.oidcMode=Roles are assigned in the OpenID Connect (OIDC) identity provider: elicit_admin, elicit_user or elicit_importer. Departments are assigned through this interface.
usersView.grid.username=Username
usersView.grid.firstName=First Name
usersView.grid.lastName=Last Name
usersView.grid.active=Active
usersView.grid.department=Department
usersView.addUser=Add User
importClientsView.pageTitle=Import clients
importClientsView.info=An import client is a system that registers subjects through the registration API. Enter the name its tokens carry and the departments it may register into. The elicit_importer role is assigned in the identity provider, and an import client has no access to this console.
importClientsView.grid.name=Name
importClientsView.grid.description=Description
importClientsView.grid.active=Active
importClientsView.grid.departments=Departments
importClientsView.add=Add Import Client
editImportClientView.pageTitle=Import client
editImportClientView.name=Name
editImportClientView.name.helper=The principal name in the tokens of the client. For a Keycloak service account: service-account-<client id>
editImportClientView.description=Description
editImportClientView.active=Active
editImportClientView.departments=Departments
editImportClientView.delete=Delete
editImportClientView.delete.title=Delete import client?
editImportClientView.delete.text={0} will no longer be able to register subjects. The subjects it registered are kept.
editImportClientView.saved=Import client saved
editImportClientView.deleted=Import client deleted
editImportClientView.error.nameRequired=Name is required
editImportClientView.error.nameLength=Name must be 1-100 characters
editImportClientView.error.descriptionLength=Description must be 255 characters or less
editImportClientView.error.notFound=Import client not found
editImportClientView.error.fixValidation=Please fix the validation errors before saving
editImportClientView.error.nameIsUser=A user has this name. A name is a user or an import client, never both.
editImportClientView.error.nameExists=An import client with this name already exists.
loginView.redirecting=Redirecting to sign-in…
logoutView.signingOut=Signing out…
reporting.error.pdf=Failed to generate PDF: {0}
reporting.error.forbidden=Access forbidden - License validation may have failed. Please check your license configuration.
reporting.error.serviceHttp=Service error (HTTP {0})
reporting.error.unavailable=The report could not be retrieved. The details are in the application log.
reporting.error.title=Error - {0}
reporting.error.html=<div style="color: red; padding: 20px; border: 1px solid red; background-color: #ffe6e6;"><h3>Report Generation Error</h3><p><strong>Service:</strong> {0}</p><p><strong>Error:</strong> {1}</p>{2}</div>
reporting.error.licenseHint=<p><em>If this is a license error, please ensure your PREMM5 license is valid and properly configured.</em></p>
reporting.error.pdfText=Report Generation Error - Service: {0} - Error: {1}{2}
reporting.error.pdfLicenseHint=- If this is a license error, please ensure your PREMM5 license is valid and properly configured.
common.listAnd={0} and {1}
common.none=none
common.unknown=unknown
mainLayout.nav.system=System
mainLayout.nav.systemOverview=Overview
mainLayout.nav.systemDatabase=Database
mainLayout.nav.systemBranding=Branding
mainLayout.nav.systemEmail=Email
mainLayout.nav.systemConnections=Connections
mainLayout.nav.systemOidc=OIDC
system.grid.item=Item
system.grid.value=Value
system.grid.state=State
system.grid.detail=Detail
system.badge.ok=OK
system.badge.failed=Failed
system.badge.notChecked=Not checked
system.badge.present=Present
system.badge.absent=Absent
system.milliseconds={0} ms
defaultAccountNotice.instruction.one=The database migrations seeded the default account {0}. Rename it before this deployment goes live: open Admin > Users and change the username, and when elicit.authorization.mode=DATABASE rename the matching account in the identity provider to the same value.
defaultAccountNotice.instruction.many=The database migrations seeded the default accounts {0}. Rename them before this deployment goes live: open Admin > Users and change the username, and when elicit.authorization.mode=DATABASE rename the matching account in the identity provider to the same value.
defaultAccountNotice.openUsers=Open Users
systemOverviewView.pageTitle=System Overview
systemOverviewView.title=System Overview
systemOverviewView.intro=What this deployment is running, whether it is healthy, and the setup work still outstanding. Settings are shown as present or absent, never by value; they are startup configuration and cannot be changed here.
systemOverviewView.running=Running
systemOverviewView.row.application=Application
systemOverviewView.row.version=Version
systemOverviewView.row.built=Built
systemOverviewView.row.profile=Profile
systemOverviewView.row.started=Started
systemOverviewView.row.uptime=Uptime
systemOverviewView.uptime.days={0} d {1} h {2} min
systemOverviewView.uptime.hours={0} h {1} min
systemOverviewView.uptime.minutes={0} min {1} s
systemOverviewView.health=Health
systemOverviewView.area.applicationDatabase=Application database connection
systemOverviewView.area.ownerDatabase=Owner database connection
systemOverviewView.area.branding=Branding
systemOverviewView.area.email=Email
systemOverviewView.area.connections=Connections
systemOverviewView.connectionsSummary.one={0} outbound target configured; open Connections to check it
systemOverviewView.connectionsSummary.many={0} outbound targets configured; open Connections to check them
systemOverviewView.grid.area=Area
systemOverviewView.requiredSettings=Required settings
systemOverviewView.grid.setting=Setting
systemOverviewView.grid.suppliedBy=Supplied by
systemOverviewView.grid.purpose=Purpose
systemOverviewView.setting.datasourcePassword=password of the application database user
systemOverviewView.setting.ownerPassword=password of the owner database user that runs migrations
systemOverviewView.setting.oidcSecret=client secret registered with the identity provider
systemOverviewView.setting.mailerFrom=sender address of every invitation and reminder
systemOverviewView.setting.serviceToken=service token the ElicitSurvey services authenticate their calls to each other with
systemOverviewView.outstanding=Setup still outstanding
systemOverviewView.nothingOutstanding=Nothing outstanding.
systemOverviewView.warning.noSurvey=No survey is installed. Apply a survey definition before registering subjects.
systemOverviewView.warning.noSenderAddress=No department has a sender address, so invitations have no From address.
systemOverviewView.warning.noAccessCodeTemplate=No message template contains the <ACCESS_CODE> placeholder, so no invitation can carry a survey link.
systemOverviewView.warning.noDepartment=No department exists. Create one on the Departments screen before registering subjects.
systemOverviewView.warning.noMessageTemplate=No message template exists, so registering a subject sends no invitation. Create one on the Message Templates screen.
systemOverviewView.warning.legacySetting=The setting {0} is configured but no longer read; use {1} instead.
systemOverviewView.warning.revealTokensIgnored=The setting elicit.debug.reveal-tokens is on but is honored only in development mode; tokens stay masked.
systemOverviewView.warning.devServiceToken=The service token is the development value. Generate one for this site (openssl rand -hex 32) and set SURVEY_SERVICE_TOKEN to it on every ElicitSurvey service.
systemOverviewView.remedy.users=Open Users
systemOverviewView.remedy.applySurveyDefinition=Apply a survey definition
systemOverviewView.remedy.departments=Open Departments
systemOverviewView.remedy.messageTemplates=Open Message Templates
systemOverviewView.remedy.branding=Open Branding
systemDatabaseView.pageTitle=System Database
systemDatabaseView.title=Database
systemDatabaseView.intro=The application connection serves the console; the owner connection runs the migrations. Readiness probes only the first, so a wrong owner password shows up here and nowhere else.
systemDatabaseView.connections=Connections
systemDatabaseView.grid.connection=Connection
systemDatabaseView.grid.configuredUser=Configured user
systemDatabaseView.grid.connectedAs=Connected as
systemDatabaseView.grid.roundTrip=Round trip
systemDatabaseView.connection.application=Application
systemDatabaseView.connection.owner=Owner
systemDatabaseView.migrations=Migrations
systemDatabaseView.grid.module=Module
systemDatabaseView.grid.historyTable=History table
systemDatabaseView.grid.latestVersion=Latest version
systemDatabaseView.grid.applied=Applied
systemDatabaseView.version.notInstalled=not installed
systemDatabaseView.version.none=none
systemDatabaseView.badge.notInstalled=Not installed
systemDatabaseView.badge.empty=Empty
systemDatabaseView.content=Content
systemDatabaseView.row.durableSequences=Kimball durable-key sequences
systemDatabaseView.row.surveysInstalled=Surveys installed
systemDatabaseView.row.consoleUsers=Console users
systemDatabaseView.row.seededAccounts=Seeded default accounts still present
systemDatabaseView.seededAccounts.none=none
systemDatabaseView.seededAccounts.present={0} (rename them, see Users)
systemDatabaseView.durableSequences.exists=survey.{0} exists
systemDatabaseView.durableSequences.missing=survey.{0} is missing: the Survey module has not applied its V3 migrations, and the Admin and Family History migrations depend on it
systemBrandingView.pageTitle=System Branding
systemBrandingView.title=Branding
systemBrandingView.intro=The brand resolves from the mounted directory first, then the local directory, then the default packaged with the application. Each asset is listed on its own, because a partial mount renders with the wrong fonts and no error.
systemBrandingView.reload=Reload brand
systemBrandingView.reloaded=Brand cache discarded; the result below is freshly resolved.
systemBrandingView.resolution=Resolution
systemBrandingView.row.configuredPath=Configured path (brand.file.system.path)
systemBrandingView.row.localPath=Local path (brand.local.path)
systemBrandingView.path.exists={0} (exists)
systemBrandingView.path.notFound={0} (not found)
systemBrandingView.row.metadataFile=Metadata file
systemBrandingView.row.brandName=Brand name
systemBrandingView.row.organization=Organization
systemBrandingView.row.brandVersion=Brand version
systemBrandingView.row.inUse=In use (cached)
systemBrandingView.inUse={0} [{1}]
systemBrandingView.row.summary=Summary
systemBrandingView.summary.mounted=Mounted brand at {0}
systemBrandingView.summary.mountedNamed=Mounted brand: {0} at {1}
systemBrandingView.summary.local=Local brand directory {0}
systemBrandingView.summary.embedded=Embedded default theme; no brand directory at {0}
systemBrandingView.assets=Assets
systemBrandingView.grid.asset=Asset
systemBrandingView.grid.path=Path
systemBrandingView.grid.source=Source
systemBrandingView.grid.location=Location
systemBrandingView.source.mounted=Mounted
systemBrandingView.source.local=Local
systemBrandingView.source.embedded=Embedded default
systemBrandingView.source.absent=Absent
systemBrandingView.source.unreadable=Unreadable
systemBrandingView.asset.colorStylesheet=color stylesheet
systemBrandingView.asset.typographyStylesheet=typography stylesheet
systemBrandingView.asset.themeStylesheet=theme stylesheet
systemBrandingView.asset.horizontalLogo=horizontal logo
systemBrandingView.asset.headerIcon=header icon
systemBrandingView.asset.favicon=favicon
systemBrandingView.asset.notFound=not found in any location
systemBrandingView.asset.unreadable={0} exists but cannot be read
systemBrandingView.logoPreview=Logo preview
systemBrandingView.warnings=Logo warnings
systemBrandingView.warning.iconMissing=The brand supplies its own favicon but names no header icon (logos.icon in brand-config.json), so the header shows the ElicitSurvey mark beside the favicon of the site. Put the mark of the brand under images/ and name it as logos.icon.
systemBrandingView.warning.namedFileMissing=brand-config.json names {0}, which the mounted brand does not hold. The file of the default brand is shown instead.
systemBrandingView.logoAlt=Brand logo
systemEmailView.pageTitle=System Email
systemEmailView.title=Email
systemEmailView.intro=These are the mail settings the service started with; they cannot be changed here. The test message is sent by the same service, sender and timeout that invitations use, so a passing test means invitations will send.
systemEmailView.effectiveSettings=Effective settings
systemEmailView.grid.setting=Setting
systemEmailView.row.sender=Sender (quarkus.mailer.from)
systemEmailView.row.host=Host (quarkus.mailer.host)
systemEmailView.row.port=Port (quarkus.mailer.port)
systemEmailView.row.tls=TLS (quarkus.mailer.tls)
systemEmailView.row.startTls=STARTTLS (quarkus.mailer.start-tls)
systemEmailView.row.authMethods=Authentication methods (quarkus.mailer.auth-methods)
systemEmailView.row.username=Username (quarkus.mailer.username)
systemEmailView.row.password=Password (quarkus.mailer.password)
systemEmailView.row.mock=Mocked (quarkus.mailer.mock)
systemEmailView.value.present=present
systemEmailView.value.absent=absent
systemEmailView.value.relayDefault=not set (relay default)
systemEmailView.summary.noSender=No sender address configured (quarkus.mailer.from)
systemEmailView.summary.from=From {0} via {1}
systemEmailView.summary.fromTls=From {0} via {1} with TLS
systemEmailView.summary.mocked={0} (mocked)
systemEmailView.sendTest=Send a test message
systemEmailView.recipient=Recipient
systemEmailView.recipient.invalid=Enter a valid email address
systemEmailView.send=Send test email
systemEmailView.sendingDisabled=Sending is disabled because no sender address is configured. Set quarkus.mailer.from and restart the service.
systemEmailView.recipientRequired=Enter a valid recipient address first.
systemEmailView.sent=Test email sent to {0} ({1}).
systemEmailView.failed=Test email failed: {0}
systemConnectionsView.pageTitle=System Connections
systemConnectionsView.title=Connections
systemConnectionsView.intro=Each outbound dependency this deployment will call, read from the same stored rows and settings the runtime uses. A check sends one read-only request and gives up after {0} seconds; post-survey actions are never invoked and no report is generated.
systemConnectionsView.empty=No outbound targets are configured or stored yet.
systemConnectionsView.checkAll=Check all
systemConnectionsView.check=Check
systemConnectionsView.grid.dependency=Dependency
systemConnectionsView.grid.source=Source
systemConnectionsView.grid.address=Address
systemConnectionsView.grid.time=Time
systemConnectionsView.group.identityProvider=Identity provider
systemConnectionsView.group.reportService=Report service
systemConnectionsView.group.postSurveyAction=Post-survey action
systemConnectionsView.group.mailRelay=Mail relay
systemConnectionsView.group.telemetryCollector=Telemetry collector
systemConnectionsView.result.timedOut=timed out after {0} s
systemConnectionsView.result.interrupted=interrupted
systemConnectionsView.result.discoveryServed=discovery document served at {0}
systemConnectionsView.result.notDiscovery=HTTP {0} from {1} is not an OIDC discovery document; check the realm address
systemConnectionsView.result.reachableForbidden=reachable, HTTP 403: license validation may have failed
systemConnectionsView.result.reachable=reachable, HTTP {0}
systemConnectionsView.result.noHostPort=address {0} has no host and port
systemConnectionsView.result.connected=connected to {0}:{1}
definition.line=Line {0}: {1}
definition.badHeader=File does not start with valid format header (expected # {0})
definition.noColon=Invalid format, missing colon separator
definition.multipleSurveys=Multiple survey records found; only one supported per file
definition.beforeSurvey=Cannot insert {0} before survey
definition.unknownTable=Unknown table: {0}
definition.importFailedAtLine=Import failed at line {0}: {1}
definition.updateFailedAtLine=Update failed at line {0}: {1}
definition.noHeader=File does not contain valid format header
definition.noSurveysRecord=File does not contain a surveys record
definition.readFailed=Failed to read file: {0}
definition.fieldCount={0} requires {1} fields, got {2}
definition.badPostSurveyActionMethod=post_survey_actions: unsupported method {0}; use POST, GET or PUT
definition.externalIdNeedsHttps=Refused: these post-survey actions send the External ID to an address that is not https: {0}. Change their addresses to https in the authoring tool and export again.
definition.keyExists=A survey with survey_key {0} already exists in this instance (id={1}); use Update instead of Import to apply changes to it.
definition.invalidValue=Invalid {0} in file: {1}
definition.translationNotTranslatable=translations row targets a field that carries no respondent-facing text: {0}
definition.translationEmpty=translations row for {0} has an empty value; a removed translation is a closed effective_to, not a blank
definition.translationMissing=translations row has no {0}
definition.targetNotFound=Target survey not found: {0}
definition.revisionRegression=This file''s revision ({0}) predates the newest revision already applied to this survey here ({1}). Applying it would open new versions carrying older content rather than reverting anything. Apply the newer file instead; reverting this deployment to the earlier revision is an operational restore (prior database backup plus the prior image), not an update.
definition.noSurveyKeyUpdate=This file predates stable-key assignment and carries no survey_key to match against — import it as a new survey (UC-014), or re-export the target survey (UC-013) to see its current key before retrying.
definition.keyMismatch=This file''s survey_key ({0}) does not match the selected survey''s key ({1}); it does not belong to survey {2}.
definition.urlPathInvalid=The survey''s address path "{0}" is not valid: use lowercase letters, digits, - and _, starting with a letter or digit, at most 63 characters.
definition.urlPathReserved=The survey''s address path "{0}" is reserved by the Survey application; choose another in Author.
definition.urlPathTaken=The address path "{0}" already belongs to the survey {1} (id={2}) in this instance; give this survey another path in Author.
definition.noElementKey={0} row has no element_key to match against — this file predates stable-key assignment and cannot be applied via Update.
definition.invalidElementKey=Invalid element_key in {0} row: {1}
definition.emptyHeader=File carries an empty "{0}" header
definition.unparseableHeader=Unparseable "{0}" header value: {1}
definition.noSourceId=Expected non-null source id for {0}
definition.noIdMapping=No ID mapping found for {0} source_id={1}
definition.fileEmpty=File is empty
definition.fileTooLarge=File exceeds the {0}MB limit
definition.noSurveyKey=This file carries no survey_key, so it cannot be matched against the surveys already installed here. Import it explicitly as a new survey if that is what you intend.
definition.installed=Installed as a new survey
definition.applied=Applied to existing survey {0}
definition.surveysMalformed=The surveys record is malformed: expected at least 2 fields, got {0}
definition.notExport=This file contains no surveys record, so it is not a survey definition export.
reportingRebuild.rebuilt=Reporting schema rebuilt.
reportingRebuild.notRebuilt=Reporting schema not rebuilt: {0}
reportingRebuild.noAnswer=no answer from {0} within {1} s
reportingRebuild.interrupted=interrupted while waiting for {0}
reportingRename.title=Rename the reporting schema of {0}
reportingRename.current=Current name: {0}
reportingRename.warning=Queries, saved reports and BI connections outside ElicitSurvey that name the current schema stop working after the rename. Nothing inside ElicitSurvey is affected: every module reads the name from the survey.
reportingRename.nameLabel=New schema name
reportingRename.btnCancel=Cancel
reportingRename.btnRename=Rename
reportingRename.nameRequired=A schema name is required.
reportingRename.namePattern=Use 1 to 63 lower-case letters, digits and underscores, not starting with a digit.
reportingRename.nameReserved=The name {0} is reserved.
reportingRename.renamed=The reporting schema of {0} is now {1}.
reportingRename.refusedInvalid=Survey refused the name: {0}
reportingRename.refusedTaken=The name is already in use: {0}
reportingRename.refusedUnbuilt=The survey has no reporting schema yet; apply its definition first.
reportingRename.refusedUnknown=Survey does not know this survey; apply its definition first.
reportingRename.failed=The reporting schema was not renamed: {0}
respondentImport.legacyFormat=This file is in the {0} format, which carries identifiers specific to the instance that produced it and cannot be imported. Re-export the respondent from the source instance (which now produces {1}).
respondentImport.unsupportedFormat=Unsupported export format {0} (expected # {1})
respondentImport.beforeRespondent=Cannot insert {0} before respondent
respondentImport.badSubjectIndex=Invalid subject index for message: {0}
respondentImport.noPsa=No post_survey_action named ''{0}'' found for survey {1} (id {2}) in this instance
respondentImport.invalidSurveyKey=Invalid survey_key ''{0}''; expected a UUID
respondentImport.noSurvey=No survey with survey_key {0} exists in this instance; apply the survey definition (UC-018) first
respondentImport.accessCodeExists=Access code ''{0}'' already exists on survey {1} (id {2}) in this instance; the import was not performed
respondentImport.noDepartmentCode=Subject has no department code; the export is incomplete
respondentImport.noDepartment=No department with code ''{0}'' exists in this instance; create the department before importing
respondentImport.invalidKey=Invalid {0} key ''{1}''; expected a UUID
respondentImport.noVersion=No {0} with key {1} version {2} in this instance; update the survey definition (UC-017) so the source survey''s versions exist here
respondentImport.multipleVersions=Multiple {0} rows carry key {1} version {2} in this instance; the survey definition is inconsistent
respondentImport.noDisplayKey=Dependent has no {0} display_key; the export is incomplete
respondentImport.noAnswer=No answer with display_key ''{0}'' was imported for this respondent; the dependent''s {1} reference cannot be resolved
respondentImport.notInteger=Invalid {0} ''{1}''; expected an integer
csvImport.unexpected=failed to process this record due to an unexpected error
csvImport.badFormat=Invalid CSV format. Expected at least 8 fields: surveyId,departmentId,xid,firstName,lastName,middleName,dob,email,phone
csvImport.badDate=Invalid date format. Use yyyy-MM-dd or MM/dd/yyyy
csvImport.firstNameRequired=First name is required
csvImport.lastNameRequired=Last name is required
csvImport.emailRequired=Email is required
csvImport.badDepartmentId=Invalid department ID format
csvImport.badSurveyId=Invalid survey ID format
csvImport.surveyMissing=Rejected: every row must name its survey in the first column, surveyId. Nothing was imported. Lines without it: {0}
csvImport.departmentNotPermitted=You are not assigned to department {0}
csvImport.surveyNotOffered=Department {0} does not register subjects onto survey {1}
registerView.csvImport.outcome.new=New Subject
registerView.csvImport.outcome.existing=Existing Subject
registerView.csvImport.outcome.excluded=Excluded Subject
accessCode.noUniqueCode=Unable to generate a unique access code
accessCode.invalidDepartment=invalid departmentid
accessCode.invalidTemplate=Invalid message template ID: {0}
systemEmailView.result.noSender=no sender address is configured (quarkus.mailer.from)
systemEmailView.result.accepted=accepted by {0}:{1}
systemEmailView.result.noAnswer=no answer from {0}:{1} within {2} s
systemConnectionsView.group.surveyApplication=Survey application
systemConnectionsView.source.surveyUrl=elicit.survey.url (reporting schema rebuild)
systemDatabaseView.module.survey=Survey
systemDatabaseView.module.admin=Admin
systemDatabaseView.module.fhhs=Family History
system.build.unknown=unknown
searchView.status.notStarted=Not Started
searchView.status.inProgress=In Progress
searchView.status.finished=Finished
reportingRebuild.disabled=Reporting ETL is disabled (elicit.etl.enabled=false)
serviceToken.notConfigured=service token not configured (SURVEY_SERVICE_TOKEN is not set)
serviceToken.refused=the service refused the service token; SURVEY_SERVICE_TOKEN must have the same value on both services
siteServices.unmapped=Site service ''{0}'' is not mapped: set {1} ({2})
siteServices.badMapping=Site service ''{0}'' is mapped wrongly: {1} ({2}) must be an absolute http or https address with a host and no user information, query or fragment
siteServices.malformed=The address names a site service in a form that is not understood: write {0} followed by nothing or a path beginning with /
siteServices.unmappedAtApply=Site service ''{0}'' is not mapped on this console: set {1} ({2}) on every module that calls it, Admin and Survey for a report and Survey for a post-survey action
siteServices.malformedAtApply=The address {0} names a site service in a form that is not understood: write {1} followed by nothing or a path beginning with /
mainLayout.nav.participation=Participation
participationView.title=Participation
participationView.intro=How one survey is doing in your departments: who was registered, started and finished, and how finished respondents answered the questions the survey's author marked for this report. Every figure is a count; no respondent is shown.
participationView.empty=No survey is installed yet, so there is no participation to show.
participationView.filter.survey=Survey
participationView.filter.departments=Departments
participationView.filter.allDepartments=All departments
participationView.filter.autoRegistered=Auto-registered
participationView.filter.from=Registered from
participationView.filter.to=Registered to
participationView.filter.rangeInvalid=The end date is before the start date.
participationView.download.csv=Download CSV
participationView.download.pdf=Download PDF
participationView.section.participation=Participation
participationView.section.departments=By department
participationView.section.weeks=By week
participationView.section.questions=Marked questions
participationView.suppressionNote=Counts from 1 to {0} are shown as "< {1}", and the rates built on them are withheld, so that a narrow filter cannot single out a respondent.
participationView.noWeeks=Nobody in this filter has been registered yet.
participationView.noMarks=The author of this survey has marked no questions for this report. Marks are made on the Reports page of the authoring tool and arrive with the survey definition.
participationView.questionsNote=Among finished respondents. Presented counts each time a question was shown, once per repeat; Reach is the share of finished respondents who were shown it. Free-text answers are counted, never shown.
participationView.noQuestions=This mark covers no question that holds an answer.
participationView.metric.registered=Registered
participationView.metric.notStarted=Not started
participationView.metric.inProgress=In progress
participationView.metric.finished=Finished
participationView.metric.started=Started
participationView.metric.startRate=Start rate
participationView.metric.completionRate=Completion rate
participationView.metric.overallRate=Overall rate
participationView.col.measure=Measure
participationView.col.value=Value
participationView.col.department=Department
participationView.col.week=Week of
participationView.question.presented=Presented
participationView.question.respondents=Respondents
participationView.question.answered=Answered
participationView.question.responseRate=Response rate
participationView.question.reach=Reach
participationView.dist.option=Option
participationView.dist.count=Count
participationView.dist.share=Share
participationView.dist.notListed={0} (not a current option)
participationView.dist.statistic=Statistic
participationView.dist.n=Answers
participationView.dist.min=Minimum
participationView.dist.q1=First quartile
participationView.dist.median=Median
participationView.dist.q3=Third quartile
participationView.dist.max=Maximum
participationView.dist.earliest=Earliest
participationView.dist.latest=Latest
participationView.checkbox.yes=Yes
participationView.checkbox.no=No
participationView.export.registered=Registered between
participationView.export.range={0} and {1}
participationView.export.any=any date
participationView.export.threshold=Smallest count shown
participationView.export.pdfTitle=Participation: {0}
participationView.metric.stalled=Stalled (no activity in {0} days)
participationView.chart.funnel=Registered, started and finished
participationView.chart.weeks=Registered, started and finished per week
participationView.chart.options=Answers per option: {0}
participationView.chart.dropOff=Respondents in progress by the step where they stopped
participationView.section.progress=Progress
participationView.progress.step=Step {0}
participationView.progress.notRecorded=Not recorded
participationView.progress.wholeSurvey=Whole survey (first access to finish)
participationView.progress.stoppedTitle=Where respondents in progress stopped
participationView.progress.timeTitle=Time spent by finished respondents
participationView.progress.colStep=Step
participationView.progress.colStopped=Stopped here
participationView.progress.colMeasured=Respondents
participationView.progress.note=A respondent in progress stopped at the step of the last page they were shown. A step takes the time from its first page to the first page of the next step; the whole survey runs from first access to finish.
participationView.progress.noteUnmeasured=A respondent in progress stopped at the step of the last page they were shown. A step takes the time from its first page to the first page of the next step; the whole survey runs from first access to finish. {0} finished respondents took the survey before pages were recorded and are left out of the time per step, though not of the whole survey.
participationView.duration.underMinute=< 1 min
participationView.duration.minutes={0} min
participationView.duration.hoursMinutes={0} h {1} min
participationView.duration.daysHours={0} d {1} h
debugView.signIn=Signed In Through: {0}
debugView.signIn.provider=identity provider
debugView.signIn.header=trusted proxy header {0}
systemOverviewView.warning.proxyHeaderBroadTrust={0} is set while the trusted proxies are still the default (loopback and every private range): any machine there can name a user. Set {1} to the proxy''s address.
signedOutPage.title=Signed out
signedOutPage.message=You have signed out of Admin. The sign-in in front of it may still remember you: close the browser to sign out of that too, or sign in again here.
signedOutPage.signInAgain=Sign in again
```
