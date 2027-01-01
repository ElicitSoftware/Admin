/*
 * The videos of docs/videos/tutorial_scripts.md, one function each: what the pointer and the keys
 * do while each line of the narration is spoken. A video's number is its section in that file.
 */
import path from 'node:path';
import { readFileSync } from 'node:fs';
import { respond } from './respondent.mjs';

export const BASE = (process.env.ADMIN_URL || 'http://localhost:8081').replace(/\/+$/, '');
export const MAIL = (process.env.MAILPIT_URL || 'http://localhost:8025').replace(/\/+$/, '');
const FIXTURES = path.resolve(import.meta.dirname, '../fixtures');
/** The survey the series installs: the umbrella's census sample, exported from Author. */
export const DEFINITION = process.env.VIDEO_DEFINITION || path.join(FIXTURES, 'census-household-survey.esurvey');
export const SUBJECTS = process.env.VIDEO_SUBJECTS || path.join(FIXTURES, 'subjects.csv');
export const SURVEY = 'Census Household Survey';
export const DEPARTMENT = 'Riverside Clinic';

// ---- Finding things on the console's screens ----------------------------------------------------------

const FIELDS = ['vaadin-text-field', 'vaadin-text-area', 'vaadin-email-field', 'vaadin-integer-field',
  'vaadin-number-field', 'vaadin-date-picker', 'vaadin-combo-box', 'vaadin-select',
  'vaadin-multi-select-combo-box', 'vaadin-checkbox'];

/** The search grid: nine columns of data, then Edit, then Action. */
const COLUMNS = 11;
const COL = { code: 0, first: 2, last: 4, status: 8, edit: 9, action: 10 };

export function ui(t) {
  const page = () => t.page;
  const body = () => page().locator('body');
  const u = {
    host: (label, scope = body()) =>
      scope.locator(FIELDS.map((tag) => `${tag}:has(> label:text-is("${label}"))`).join(',')).first(),
    field: (label, scope = body()) => u.host(label, scope).locator('input, textarea').first(),
    id: (id) => page().locator(`[id="${id}"]`).first(),
    button: (text, scope = body()) => scope.locator('vaadin-button:visible').filter({ hasText: text }).first(),
    nav: (text) => page().locator(`vaadin-side-nav-item:visible:text-is("${text}")`).first(),
    /** An entry of the navigation that holds others: Admin, System. */
    group: (text) => page().locator('vaadin-side-nav-item:visible')
      .filter({ hasText: new RegExp(`^\\s*${text}`) }).first(),
    cell: (text) => page().locator('vaadin-grid-cell-content:visible').filter({ hasText: text }).first(),
    note: (text) => page().locator('vaadin-notification-card').filter({ hasText: text }).first(),
    option: (text) => page().locator('vaadin-combo-box-item:visible, vaadin-multi-select-combo-box-item:visible, vaadin-select-item:visible')
      .filter({ hasText: text }).first(),
    text: (text) => page().getByText(text).first(),

    /** Opens a screen from the navigation, opening its group first when it is shut. */
    async open(group, item, ms = 800) {
      if (group && !(await u.nav(item).isVisible().catch(() => false))) {
        await t.clickOn(u.group(group), ms, [0.3, 0.5]);
      }
      await t.clickOn(u.nav(item), ms, [0.4, 0.5]);
      await t.settle(0.5);
    },
    /** Shuts a group of the navigation, off camera, so a take starts with it as a visitor finds it. */
    async shut(group) {
      const item = u.group(group);
      if ((await item.getAttribute('expanded').catch(() => null)) !== null) {
        await item.locator('[part="toggle-button"]').first().click().catch(() => {});
        await page().waitForTimeout(400);
      }
    },
    /** Opens a chooser and picks one of its values. */
    async pick(label, text, scope = body(), ms = 600) {
      await t.clickOn(u.field(label, scope), ms);
      await u.option(text).waitFor({ timeout: 8000 });
      await t.clickOn(u.option(text), 500);
    },
    /** Clicks a field and types into it. */
    async write(label, text, scope = body(), ms = 600, perKey) {
      await t.clickOn(u.field(label, scope), ms);
      await page().keyboard.press('ControlOrMeta+a');
      await t.type(text, perKey);
    },
    /** Leaves the field, which is when the console reads it. */
    async tab() {
      await page().keyboard.press('Tab');
      await t.settle(0.2);
    },
    async quiet() {
      await page().locator('vaadin-notification-card').first().waitFor({ state: 'detached', timeout: 12000 }).catch(() => {});
    },

    // ---- The search grid ----
    cells: () => page().locator('#subject-grid vaadin-grid-cell-content:visible'),
    /** Every row of the result: its block in the grid, access code, names and status. */
    async rows() {
      const texts = await u.cells().allInnerTexts();
      const rows = [];
      for (let block = 1; block * COLUMNS + COLUMNS <= texts.length; block++) {
        const at = (col) => texts[block * COLUMNS + col].trim();
        if (at(COL.code)) rows.push({ block, code: at(COL.code), first: at(COL.first), last: at(COL.last), status: at(COL.status) });
      }
      return rows;
    },
    at: (row, col) => u.cells().nth(row.block * COLUMNS + COL[col]),
    async search() {
      await t.clickOn(u.id('search-button'), 700);
      await t.settle(0.8);
    },
    /** Chooses an action on a subject's row; its Submit button then appears. */
    async action(row, name, ms = 800) {
      await t.clickOn(u.at(row, 'action').locator('vaadin-combo-box input'), ms);
      await u.option(name).waitFor({ timeout: 8000 });
      await t.clickOn(u.option(name), 500);
      await t.settle(0.5);
    },
    submit: () => page().locator('#subject-grid vaadin-button:visible').filter({ hasText: 'Submit' }).first(),
  };
  return u;
}

/** Signs in at the identity provider, off camera. */
export async function signIn(t, to = '/', user = 'admin', password = 'admin') {
  await t.page.goto(BASE + to, { waitUntil: 'domcontentloaded' });
  for (let i = 0; i < 40 && !t.page.url().includes('/protocol/openid-connect/') && !(await t.page.locator('vaadin-app-layout').count()); i++) {
    await t.page.waitForTimeout(300);
  }
  if (t.page.url().includes('/protocol/openid-connect/')) {
    await t.page.fill('#username', user);
    await t.page.fill('#password', password);
    await t.page.click('#kc-login');
  }
  await t.page.locator('vaadin-app-layout').first().waitFor({ timeout: 60000 });
  await t.idle();
  await t.page.waitForTimeout(1500);
  if (!t.page.url().endsWith(to)) await t.goto(BASE + to);
}

export const VIDEOS = {};

// ---- 2. Sign in and create the first department -------------------------------------------------------

VIDEOS[2] = async (t) => {
  const u = ui(t);
  await t.page.goto(BASE, { waitUntil: 'domcontentloaded' });
  await t.page.waitForURL(/openid-connect/);
  await t.page.waitForLoadState('networkidle');
  await t.begin(2);
  await t.hold(0.6);
  await t.say(1);
  await t.clickOn(t.page.locator('#username'), 800);
  await t.type('admin');
  await t.clickOn(t.page.locator('#password'), 500);
  await t.type('admin');
  await t.rest(0.2);
  await t.clickOn(t.page.locator('#kc-login'), 600);
  await u.id('missing-department-add').waitFor({ timeout: 60000 });
  await t.settle(1.0);

  await t.say(2);
  await t.glide(u.text('Your account is not assigned to a department'), 900, [0.3, 0.6]);
  await t.rest(0.3);

  await t.say(3);
  await t.glide(u.id('missing-department-add'), 900);
  await t.until(3.2);
  await t.click();
  await t.page.waitForURL(/\/departments$/);
  await t.settle(0.8);
  await t.clickOn(u.button('New Department'), 900);
  await t.page.waitForURL(/\/edit-department\//);
  await t.settle(0.6);
  await t.rest(0.2);

  await t.say(4);
  await u.write('Department name', DEPARTMENT);
  await u.tab();
  await u.write('Department code', 'RIV', undefined, 500);
  await u.tab();
  await t.rest(0.3);

  await t.say(5);
  await t.glide(u.field('Default message ID'), 800);
  await t.rest(0.3);

  await t.say(6);
  await u.write('From email', 'surveys@riverside.example.org', undefined, 600, 0.05);
  await u.tab();
  await t.rest(0.3);

  await t.say(7);
  await t.glide(u.id('edit-department-surveys'), 800, [0.4, 0.5]);
  await t.until(4.0);
  await t.clickOn(u.button('Create department'), 800);
  await t.page.waitForURL(/\/departments$/);
  await t.settle(0.8);
  await t.rest(0.3);

  await t.say(8);
  await t.glide(u.cell(DEPARTMENT), 900);
  await t.rest(0.8);
  await t.end();
};

// ---- 3. Write a message template ----------------------------------------------------------------------

const BODY = ['Hello,', '', 'You are invited to complete the Census Household Survey.',
  'Open http://localhost:8080 and enter your access code:', '', '<ACCESS_CODE>', '', 'Thank you,', 'Riverside Clinic'].join('\n');

VIDEOS[3] = async (t) => {
  const u = ui(t);
  await signIn(t);
  await u.shut('Admin');
  await t.begin(3);
  await t.hold(0.5);
  await t.say(1);
  await t.until(4.5);
  await u.open('Admin', 'Message Templates');
  await t.rest(0.3);

  await t.say(2);
  await t.clickOn(u.button('New Message Template'), 900);
  await t.page.waitForURL(/\/edit-message-template\//);
  await t.settle(0.6);
  await t.rest(0.2);

  await t.say(3);
  await u.pick('MIME type', 'text/plain');
  await t.until(3.2);
  await u.pick('Department', DEPARTMENT);
  await t.rest(0.3);

  await t.say(4);
  await u.write('Subject', `Your ${SURVEY} invitation`, undefined, 600, 0.045);
  await u.tab();
  await t.rest(0.3);

  await t.say(5);
  await t.clickOn(u.field('Body'), 600);
  await t.type(BODY, 0.033);
  await u.tab();
  await t.settle(0.6);
  await t.rest(0.3);

  await t.say(6);
  await t.glide(u.text('Message preview'), 900, [0.5, 4.5]);
  await t.rest(0.3);

  await t.say(7);
  await t.clickOn(u.button('Save'), 800);
  await t.page.waitForURL(/\/message-templates$/);
  await t.settle(0.8);
  await t.glide(u.cell('ID'), 800, [0.3, 2.6]);
  await t.rest(0.8);
  await t.end();
};

// ---- 4. Install a survey ------------------------------------------------------------------------------

VIDEOS[4] = async (t) => {
  const u = ui(t);
  await signIn(t);
  await u.shut('Admin');
  await t.begin(4);
  await t.hold(0.5);
  await t.say(1);
  await t.until(3.0);
  await t.glide(u.id('missing-survey-banner'), 900, [0.15, 0.5]);
  await t.rest(0.3);

  await t.say(2);
  await u.open('Admin', 'Apply Survey Definition');
  await t.rest(0.3);

  await t.say(3);
  const upload = t.page.locator('#survey-apply-upload vaadin-button').first();
  await t.glide(upload, 900);
  await t.until(2.2);
  await t.hold(0.15);
  await t.page.locator('#survey-apply-upload input[type=file]').setInputFiles(DEFINITION);
  pressed(t);
  const dialog = t.page.locator('vaadin-dialog[opened]');
  await dialog.waitFor({ state: 'attached', timeout: 180000 });
  await t.settle(0.8);
  await t.rest(0.3);

  await t.say(4);
  await t.glide(u.text('Installed as a new survey'), 900, [0.5, 0.5]);
  await t.until(3.5);
  await t.glide(u.text('Records installed'), 800, [0.6, 0.5]);
  await t.until(5.5);
  await t.glide(u.text('Reporting schema rebuilt'), 900, [0.6, 0.5]);
  await t.rest(0.3);

  await t.say(5);
  await t.glide(u.text('This survey is in no department yet'), 900, [0.5, 0.5]);
  await t.until(4.2);
  await t.clickOn(u.button('Close'), 800);
  await t.settle(0.4);
  await u.open('Admin', 'Departments');
  await t.rest(0.3);

  await t.say(6);
  await t.clickOn(t.page.locator('vaadin-grid vaadin-button').first(), 800);
  await t.page.waitForURL(/\/edit-department\//);
  await t.settle(0.6);
  const surveys = u.id('edit-department-surveys');
  await t.clickOn(surveys.locator('input').first(), 800);
  await u.option(SURVEY).waitFor();
  await t.clickOn(u.option(SURVEY), 600);
  await t.page.keyboard.press('Escape');
  await t.settle(0.3);
  await t.rest(0.3);

  await t.say(7);
  await t.clickOn(u.button('Update department'), 800);
  await t.page.waitForURL(/\/departments$/);
  await t.settle(0.8);
  await t.glide(u.cell(SURVEY), 900);
  await t.rest(0.8);
  await t.end();
};

/** A file chosen for upload: the button is shown pressed, the browser's file dialog is not. */
function pressed(t) {
  if (t.recording) t.sincePress = 0;
}

// ---- 5. Users and roles -------------------------------------------------------------------------------

VIDEOS[5] = async (t) => {
  const u = ui(t);
  await signIn(t);
  await u.shut('Admin');
  await t.begin(5);
  await t.hold(0.5);
  await t.say(1);
  await t.until(5.5);
  await u.open('Admin', 'Users');
  await t.rest(0.3);

  await t.say(2);
  await t.glide(u.cell('admin'), 900);
  await t.glide(u.cell('user'), 700);
  await t.until(5.0);
  await t.glide(u.id('default-account-banner'), 1000, [0.3, 0.5]);
  await t.rest(0.3);

  await t.say(3);
  await t.clickOn(u.button('Add User'), 900);
  await t.page.waitForURL(/\/edit-user\//);
  await t.settle(0.6);
  await u.write('Username', 'robin.patel');
  await u.tab();
  await u.write('First name', 'Robin', undefined, 500);
  await u.tab();
  await u.write('Last name', 'Patel', undefined, 500);
  await u.tab();
  await t.rest(0.3);

  await t.say(4);
  await t.glide(u.host('Active'), 800, [0.1, 0.5]);
  await t.rest(0.3);

  await t.say(5);
  await t.clickOn(u.field('Departments'), 700);
  await u.option(DEPARTMENT).waitFor();
  await t.clickOn(u.option(DEPARTMENT), 500);
  await t.page.keyboard.press('Escape');
  await t.settle(0.3);
  await t.rest(0.3);

  await t.say(6);
  await t.clickOn(u.field('Role'), 800);
  await u.option('survey_user').waitFor();
  await t.until(3.0);
  await t.glide(u.option('survey_user'), 600);
  await t.until(7.0);
  await t.glide(u.option('survey_admin'), 600);
  await t.until(9.5);
  await t.clickOn(u.option('survey_user'), 600);
  await t.rest(0.3);

  await t.say(7);
  await t.clickOn(u.button('Save'), 800);
  await t.page.waitForURL(/\/users$/);
  await t.settle(0.8);
  await t.glide(u.text('Departments are assigned through this interface'), 1000, [0.3, 0.5]);
  await t.rest(0.8);
  await t.end();
};

// ---- 6. Register a subject ----------------------------------------------------------------------------

VIDEOS[6] = async (t) => {
  const u = ui(t);
  await signIn(t);
  await u.shut('Admin');
  await t.begin(6);
  await t.hold(0.5);
  await t.say(1);
  await t.until(5.0);
  await u.open(null, 'Register Subjects');
  await t.rest(0.3);

  await t.say(2);
  await t.glide(u.field('Department'), 800);
  await t.glide(u.field('Survey'), 700);
  await t.rest(0.3);

  await t.say(3);
  await u.write('External ID', 'MRN0142');
  await u.tab();
  await t.rest(0.3);

  await t.say(4);
  await u.write('First name', 'Dana');
  await u.tab();
  await u.write('Last name', 'Winters', undefined, 500);
  await u.tab();
  await t.rest(0.3);

  await t.say(5);
  await u.write('Email', 'dana.winters@example.org', undefined, 800, 0.05);
  await u.tab();
  await t.rest(0.3);

  await t.say(6);
  await t.clickOn(u.id('register-save-button'), 800);
  await u.note('Subject saved').waitFor({ timeout: 30000 });
  await t.settle(0.5);
  await t.glide(u.note('Subject saved'), 800);
  await t.rest(0.3);

  await t.say(7);
  await u.open(null, 'Search Subjects');
  await u.search();
  const [row] = await u.rows();
  await t.glide(u.at(row, 'code'), 900);
  await t.until(4.0);
  await t.glide(u.at(row, 'status'), 900);
  await t.rest(0.8);
  await t.end();
};

// ---- 7. Register many with a CSV file -----------------------------------------------------------------

VIDEOS[7] = async (t) => {
  const u = ui(t);
  await signIn(t, '/register');
  await t.begin(7);
  await t.hold(0.5);
  await t.say(1);
  await t.until(3.0);
  const structure = t.page.locator('vaadin-details').filter({ hasText: 'CSV file structure' }).first();
  await t.clickOn(structure.locator('vaadin-details-summary'), 900, [0.2, 0.5]);
  await t.settle(0.5);
  await t.rest(0.3);

  await t.say(2);
  await t.glide(structure, 900, [0.2, 0.45]);
  await t.glide(structure, 3500, [0.8, 0.45]);
  await t.rest(0.3);

  await t.say(3);
  await t.glide(structure, 900, [0.4, 0.8]);
  await t.rest(0.3);

  await t.clickOn(structure.locator('vaadin-details-summary'), 800, [0.2, 0.5]);
  await t.settle(0.4);

  await t.say(4);
  const upload = t.page.locator('#register-csv-upload vaadin-button').first();
  await t.glide(upload, 900);
  await t.until(1.8);
  await t.hold(0.15);
  await t.page.locator('#register-csv-upload input[type=file]').setInputFiles(SUBJECTS);
  pressed(t);
  const confirm = t.page.locator('vaadin-confirm-dialog[opened]');
  await confirm.waitFor({ state: 'attached', timeout: 60000 });
  await t.settle(0.8);
  await t.rest(0.3);

  await t.say(5);
  await t.glide(t.page.locator('vaadin-confirm-dialog[opened] >> text=/subjects?/i').first(), 900, [0.5, 0.5]);
  await t.rest(0.3);

  await t.say(6);
  await t.clickOn(t.page.getByRole('button', { name: 'Import', exact: true }), 800);
  const result = t.page.locator('vaadin-dialog[opened]');
  await result.waitFor({ state: 'attached', timeout: 60000 });
  await t.settle(0.8);
  await t.glide(t.page.getByText('Successfully imported').first(), 900, [0.5, 2.2]);
  await t.rest(0.3);

  await t.say(7);
  await t.clickOn(u.button('Close'), 800);
  await t.settle(0.5);
  await t.rest(0.8);
  await t.end();
};

// ---- 8. Find subjects and watch progress --------------------------------------------------------------

/** Who answers the survey before video 8, off camera: `pages` stops a respondent in progress. */
const RESPONDENTS = [
  { last: 'Reyes', name: 'Jordan Reyes', age: 42, cars: ['Honda Civic'], people: ['Sam Reyes', 'Lee Reyes'] },
  { last: 'Nair', name: 'Priya Nair', age: 36, cars: ['Toyota Prius', 'Ford Transit'], people: ['Arun Nair'] },
  { last: 'Bell', name: 'Marcus Bell', age: 48, cars: ['Subaru Outback'], people: ['Tessa Bell', 'Jonah Bell', 'Ivy Bell'] },
  { last: 'Okafor', name: 'Nadia Okafor', age: 38, cars: ['Kia Soul'], people: ['Chidi Okafor'] },
  { last: 'Lindqvist', name: 'Theo Lindqvist', age: 57, cars: ['Volvo V60', 'Mazda 3'], people: ['Maja Lindqvist', 'Erik Lindqvist'] },
  { last: 'Marchetti', name: 'Elena Marchetti', age: 31, cars: ['Fiat 500'], people: ['Luca Marchetti'] },
  { last: 'Achebe', name: 'Samuel Achebe', age: 44, cars: ['Ford Focus'], people: ['Ada Achebe'], pages: 3 },
  { last: 'Kobayashi', name: 'Hana Kobayashi', age: 53, cars: ['Nissan Leaf'], people: ['Ken Kobayashi'], pages: 6 },
];

/** The access code of the subject with this last name, read from the search grid. */
async function accessCode(t, last) {
  const u = ui(t);
  await u.id('last-name-filter').locator('input').fill(last);
  await t.page.keyboard.press('Tab');
  await u.id('search-button').click();
  for (let i = 0; i < 30; i++) {
    await t.page.waitForTimeout(300);
    const rows = await u.rows();
    if (rows.length === 1 && rows[0].last === last) return rows[0];
  }
  throw new Error(`no subject named ${last} in the search`);
}

/** Has the people of RESPONDENTS answer the survey, in a browser of their own. */
async function answerSurveys(t) {
  const context = await t.browser.newContext();
  const page = await context.newPage();
  page.setDefaultTimeout(15000);
  for (const [seed, who] of RESPONDENTS.entries()) {
    const row = await accessCode(t, who.last);
    if (row.status !== 'Not Started') continue;
    await respond(page, row.code, { ...who, seed, email: `${who.name.toLowerCase().replace(' ', '.')}@example.org` },
      { pages: who.pages });
    await context.clearCookies();
  }
  await context.close();
}

async function clearSearch(t) {
  const u = ui(t);
  await u.id('last-name-filter').locator('input').fill('');
  await t.page.keyboard.press('Tab');
}

VIDEOS[8] = async (t) => {
  const u = ui(t);
  await signIn(t);
  await answerSurveys(t);
  await t.goto(BASE + '/');
  await t.begin(8);
  await t.hold(0.5);
  await t.say(1);
  await t.until(4.0);
  await t.glide(u.id('department-filter').or(t.page.locator('vaadin-multi-select-combo-box').first()), 900);
  await t.rest(0.3);

  await t.say(2);
  await t.clickOn(u.id('last-name-filter').locator('input'), 800);
  await t.type('Reyes');
  await u.search();
  await t.rest(0.4);

  await t.say(3);
  await t.clickOn(u.id('last-name-filter').locator('input'), 700);
  await t.page.keyboard.press('ControlOrMeta+a');
  await t.page.keyboard.press('Backspace');
  await t.settle(0.2);
  await u.search();
  await t.rest(0.4);

  await t.say(4);
  const status = t.page.locator('#subject-grid vaadin-grid-sorter').filter({ hasText: 'Status' }).first();
  await t.glide(status, 800);
  let rows = await u.rows();
  const first = (state) => rows.find((row) => row.status === state);
  await t.until(3.0);
  if (first('Not Started')) await t.glide(u.at(first('Not Started'), 'status'), 700);
  await t.until(7.5);
  if (first('In Progress')) await t.glide(u.at(first('In Progress'), 'status'), 700);
  await t.until(11.5);
  if (first('Finished')) await t.glide(u.at(first('Finished'), 'status'), 700);
  await t.rest(0.3);

  await t.say(5);
  await t.clickOn(status, 800);
  await t.settle(0.6);
  await t.until(2.5);
  const size = t.page.locator('vaadin-select:not([id="language-switcher"])').last();
  await t.clickOn(size, 900);
  const twentyFive = t.page.getByRole('option', { name: '25', exact: true }).first();
  await twentyFive.waitFor();
  await t.clickOn(twentyFive, 500);
  await t.settle(0.6);
  await t.rest(0.3);

  await t.say(6);
  rows = await u.rows();
  await t.glide(u.at(rows[2], 'status'), 900);
  await t.rest(0.3);

  await t.say(7);
  await t.glide(u.at(rows[1], 'edit'), 900);
  await t.until(4.5);
  await t.glide(u.at(rows[1], 'code'), 900);
  await t.rest(0.8);
  await t.end();
};

// ---- 9. Invite and remind -----------------------------------------------------------------------------

VIDEOS[9] = async (t) => {
  const u = ui(t);
  await signIn(t);
  const row = await accessCode(t, 'Gallagher');
  const mail = await t.context.newPage();
  await mail.goto(MAIL, { waitUntil: 'networkidle' });
  await t.page.bringToFront();
  await t.begin(9);
  await t.hold(0.5);
  await t.say(1);
  await t.glide(u.at(row, 'status'), 1000);
  await t.rest(0.3);

  await t.say(2);
  await t.until(4.0);
  await u.action(row, 'Send email');
  await t.rest(0.3);

  await t.say(3);
  await t.glide(u.submit(), 800);
  await t.until(3.0);
  await t.click();
  await u.note('Email sent').waitFor({ timeout: 30000 });
  await t.settle(0.6);
  await t.glide(u.note('Email sent'), 700);
  await t.rest(0.4);

  await t.say(4);
  await t.show(mail);
  await mail.reload({ waitUntil: 'networkidle' });
  await t.settle(0.6);
  const message = mail.locator('a[href^="/view/"]:visible').filter({ hasText: 'Gallagher' }).or(mail.locator('a[href^="/view/"]:visible')).first();
  await t.glide(message, 900);
  await t.until(5.0);
  await t.click();
  await t.settle(0.8);
  await t.rest(0.3);
  await t.look('mail');

  await t.say(5);
  await t.glide(mail.getByText('Your Census Household Survey invitation').first(), 900);
  await t.until(3.5);
  await t.glide(mail.getByText('surveys@riverside.example.org').first(), 800);
  await t.until(7.0);
  const frame = mail.frameLocator('iframe').first();
  await t.glide(mail.locator('iframe, .tab-content').first(), 900, [0.2, 0.45]);
  await t.rest(0.4);

  await t.say(6);
  await t.show(t.context.pages()[0]);
  await t.settle(0.4);
  await t.rest(0.8);
  await t.end();
};

// ---- 10. Print a respondent's reports -----------------------------------------------------------------

VIDEOS[10] = async (t) => {
  const u = ui(t);
  await signIn(t);
  await t.begin(10);
  await t.hold(0.5);
  await t.say(1);
  await t.clickOn(u.id('last-name-filter').locator('input'), 900);
  await t.type('Reyes');
  await u.search();
  const [row] = await u.rows();
  await t.glide(u.at(row, 'status'), 800);
  await t.rest(0.3);

  await t.say(2);
  await u.action(row, 'Print reports');
  await t.glide(u.submit(), 700);
  const download = t.page.waitForEvent('download', { timeout: 60000 }).catch(() => null);
  await t.rest(0.2);
  await t.click();

  await t.say(3);
  const file = await download;
  if (file && t.dry) await file.saveAs(`${t.work}/report.pdf`).catch(() => {});
  await u.note('Reports generated').waitFor({ timeout: 60000 }).catch(() => {});
  await t.settle(0.5);
  await t.glide(u.note('Reports generated'), 700).catch(() => {});
  await t.rest(0.4);

  await t.say(4);
  await t.glide(u.at(row, 'last'), 900);
  await t.rest(0.3);

  await t.say(5);
  await t.until(5.0);
  await u.open('System', 'Connections');
  await t.rest(0.8);
  await t.end();
};

// ---- 11. Participation --------------------------------------------------------------------------------

VIDEOS[11] = async (t) => {
  const u = ui(t);
  await signIn(t);
  await u.shut('System');
  await t.begin(11);
  await t.hold(0.5);
  await t.say(1);
  await t.until(2.0);
  await u.open(null, 'Participation');
  await t.settle(0.8);
  await t.rest(0.3);

  await t.say(2);
  const picker = u.id('participation-survey');
  if (!(await picker.locator('input').first().inputValue())) {
    await t.clickOn(picker.locator('input').first(), 800);
    await t.clickOn(u.option(SURVEY), 500);
    await t.settle(0.8);
  } else {
    await t.glide(picker, 800);
  }
  await t.until(2.5);
  await t.glide(u.id('participation-departments'), 700);
  await t.until(5.0);
  await t.glide(u.id('participation-from'), 700);
  await t.glide(u.id('participation-to'), 600);
  await t.rest(0.3);

  await t.say(3);
  const results = u.id('participation-results');
  await t.scrollTo(results.getByText('Measure').first(), 210);
  await t.glide(results.getByText('Registered', { exact: true }).last(), 800);
  await t.until(5.0);
  await t.glide(results.getByText('Completion rate').first(), 1500);
  await t.until(9.0);
  await t.glide(results.getByText('Stalled').first(), 900);
  await t.rest(0.3);
  await t.look('counts');

  await t.say(4);
  await t.glide(results.getByText('< 5').first(), 900);
  await t.rest(0.3);

  await t.say(5);
  await t.scrollTo(t.page.getByText('By department', { exact: true }).first(), 150, 1200);
  await t.look('department');
  await t.until(3.0);
  await t.scrollTo(t.page.getByText('By week', { exact: true }).first(), 150, 1200);
  await t.look('week');
  await t.until(5.5);
  await t.scrollTo(t.page.getByText('Progress', { exact: true }).first(), 150, 1500);
  await t.look('progress');
  await t.rest(0.3);

  await t.say(6);
  await t.scrollTo(t.page.getByText('Marked questions', { exact: true }).first(), 150, 1500);
  await t.look('marked');
  await t.until(6.0);
  await t.wheel(420, 2500);
  await t.look('marked2');
  await t.rest(0.3);

  await t.say(7);
  await t.wheel(-6000, 1500);
  await t.glide(u.id('participation-csv'), 800);
  await t.glide(u.id('participation-pdf'), 700);
  await t.rest(0.8);
  await t.end();
};

// ---- 12. Move a respondent between sites --------------------------------------------------------------

VIDEOS[12] = async (t) => {
  const u = ui(t);
  await signIn(t);
  await u.shut('Admin');
  const row = await accessCode(t, 'Bell');
  await t.begin(12);
  await t.hold(0.5);
  await t.say(1);
  await t.glide(u.at(row, 'last'), 1000);
  await t.rest(0.3);

  await t.say(2);
  await t.until(2.5);
  await u.action(row, 'Export');
  const download = t.page.waitForEvent('download', { timeout: 60000 }).then((d) => d.cancel()).catch(() => null);
  await t.clickOn(u.submit(), 700);
  await download;
  await t.settle(0.5);
  await t.rest(0.3);

  await t.say(3);
  await t.glide(u.at(row, 'code'), 900);
  await t.rest(0.3);

  await t.say(4);
  await t.until(2.0);
  await u.open('Admin', 'Import Respondent');
  await t.glide(t.page.locator('#respondent-import-upload vaadin-button').first(), 900);
  await t.rest(0.3);

  await t.say(5);
  await t.glide(u.text('Upload a respondent export file'), 900, [0.4, 0.5]);
  await t.rest(0.3);

  await t.say(6);
  await t.rest(0.8);
  await t.end();
};

// ---- 13. Export a definition and rename its reporting schema ------------------------------------------

VIDEOS[13] = async (t) => {
  const u = ui(t);
  await signIn(t);
  await u.shut('Admin');
  await t.begin(13);
  await t.hold(0.5);
  await t.say(1);
  await u.open('Admin', 'Export Survey Definition');
  const grid = t.page.locator('#survey-export-grid');
  await t.glide(grid.getByText('Survey key').first(), 900);
  await t.glide(grid.getByText('Reporting schema').first(), 1800);
  await t.rest(0.3);

  await t.say(2);
  const download = t.page.waitForEvent('download', { timeout: 60000 }).then((d) => d.cancel()).catch(() => null);
  await t.clickOn(grid.locator('vaadin-button, a').filter({ hasText: 'Download' }).first(), 900);
  await download;
  await t.rest(0.3);

  await t.say(3);
  await t.glide(u.text('Every download is a fresh revision'), 900, [0.3, 0.5]);
  await t.rest(0.3);

  await t.say(4);
  await t.glide(grid.getByText('report_census_household_survey').first(), 900);
  await t.until(5.5);
  await t.clickOn(grid.locator('vaadin-button').filter({ hasText: 'Rename' }).first(), 800);
  await t.page.locator('vaadin-dialog[opened]').waitFor({ state: 'attached' });
  await t.settle(0.6);
  await t.rest(0.3);

  await t.say(5);
  await t.clickOn(u.id('rename-reporting-schema-name').locator('input'), 700);
  await t.page.keyboard.press('ControlOrMeta+a');
  await t.type('report_census');
  await u.tab();
  await t.rest(0.3);

  await t.say(6);
  await t.glide(u.text('Queries, saved reports and BI connections'), 900, [0.4, 0.5]);
  await t.rest(0.3);

  await t.say(7);
  await t.clickOn(u.id('rename-reporting-schema-rename'), 800);
  await t.settle(0.8);
  await t.glide(grid.getByText('report_census').first(), 900);
  await t.rest(0.8);
  await t.end();
};

// ---- 14. The System screens ---------------------------------------------------------------------------

VIDEOS[14] = async (t) => {
  const u = ui(t);
  await signIn(t);
  await u.shut('Admin');
  await u.shut('System');
  await t.begin(14);
  await t.hold(0.5);
  await t.say(1);
  await t.until(5.0);
  await u.open('System', 'Overview');
  await t.rest(0.3);

  await t.say(2);
  await t.glide(u.text('Running'), 800);
  await t.until(2.0);
  await t.scrollTo(u.text('Health'), 170, 900);
  await t.glide(u.text('Health'), 600);
  await t.until(4.5);
  await t.scrollTo(u.text('Required settings'), 170, 900);
  await t.glide(u.text('Required settings'), 600);
  await t.rest(0.3);
  await t.look('settings');

  await t.say(3);
  await t.scrollTo(u.text('Setup still outstanding'), 170, 1000);
  await t.glide(u.text('Setup still outstanding'), 700, [0.5, 2.5]);
  await t.rest(0.3);
  await t.look('outstanding');

  await t.say(4);
  await u.open('System', 'Database');
  await t.until(3.5);
  await t.wheel(380, 1500);
  await t.rest(0.3);
  await t.look('database');

  await t.say(5);
  await u.open('System', 'Branding');
  await t.until(4.2);
  await u.open('System', 'Email');
  await t.until(7.5);
  await t.glide(u.button('Send test email'), 900);
  await t.rest(0.3);
  await t.look('email');

  await t.say(6);
  await u.open('System', 'Connections');
  await t.until(3.5);
  await t.clickOn(u.id('system-connections-check-all'), 800);
  await t.rest(1.5);
  await t.look('connections');

  await t.say(7);
  await u.open('System', 'OIDC');
  await t.until(4.0);
  await t.glide(u.text('Roles'), 900).catch(() => {});
  await t.rest(0.8);
  await t.end();
};

// ---- 15. Read the console in your language ------------------------------------------------------------

async function language(t, name, ms = 800) {
  const u = ui(t);
  await t.clickOn(u.id('language-switcher'), ms);
  const item = t.page.locator('vaadin-select-item:visible').filter({ hasText: name }).first();
  await item.waitFor();
  await t.clickOn(item, 600);
  await t.page.waitForLoadState('networkidle').catch(() => {});
  await t.settle(1.0);
}

VIDEOS[15] = async (t) => {
  const u = ui(t);
  await signIn(t);
  await t.begin(15);
  await t.hold(0.5);
  await t.say(1);
  await t.glide(u.id('language-switcher'), 1000);
  await t.rest(0.3);

  await t.say(2);
  await language(t, 'Español');
  await t.rest(0.3);

  await t.say(3);
  await t.glide(t.page.locator('vaadin-side-nav-item:visible').nth(1), 900, [0.4, 0.5]);
  await t.rest(0.3);

  await t.say(4);
  await t.until(1.5);
  await language(t, 'العربية');
  await t.rest(0.5);

  await t.say(5);
  await t.glide(t.page.locator('#subject-grid'), 900, [0.5, 0.2]);
  await t.until(6.0);
  await language(t, 'English');
  await t.rest(0.3);

  await t.say(6);
  await t.rest(0.8);
  await t.end();
};

// ---- 1. The console at a glance -----------------------------------------------------------------------

VIDEOS[1] = async (t) => {
  const u = ui(t);
  await signIn(t);
  await u.shut('Admin');
  await u.shut('System');
  await t.page.locator('[id="search-button"]').click();
  await t.page.waitForTimeout(1200);
  await t.begin(1);
  await t.hold(0.5);
  await t.say(1);
  await t.glide(t.page.locator('vaadin-app-layout [slot="navbar"]').getByText('Admin').first(), 1000);
  await t.rest(0.3);

  await t.say(2);
  await t.glide(u.nav('Search Subjects'), 900, [0.4, 0.5]);
  await t.until(3.2);
  await t.glide(u.nav('Register Subjects'), 600, [0.4, 0.5]);
  await t.glide(u.nav('Participation'), 600, [0.4, 0.5]);
  await t.rest(0.3);

  await t.say(3);
  await t.clickOn(u.group('Admin'), 800, [0.3, 0.5]);
  await t.settle(0.4);
  await t.glide(u.nav('Departments'), 700, [0.4, 0.5]);
  await t.glide(u.nav('Export Survey Definition'), 3200, [0.4, 0.5]);
  await t.rest(0.3);

  await t.say(4);
  await t.clickOn(u.group('System'), 800, [0.3, 0.1]);
  await t.settle(0.4);
  await t.glide(u.nav('Overview'), 700, [0.4, 0.5]);
  await t.glide(u.nav('OIDC'), 1500, [0.4, 0.5]);
  await t.rest(0.3);

  await t.say(5);
  await t.glide(t.page.locator('vaadin-app-layout [slot="navbar"]').getByText('Manual').first(), 1000);
  await t.until(2.2);
  await t.glide(u.id('language-switcher'), 700);
  await t.until(6.0);
  await t.glide(u.nav('Logout'), 1100, [0.4, 0.5]);
  await t.rest(0.3);

  await t.say(6);
  const rows = await u.rows();
  await t.glide(u.at(rows[0], 'last'), 1000);
  await t.until(6.5);
  await t.glide(u.at(rows[0], 'status'), 900);
  await t.until(10.0);
  await t.glide(u.at(rows[0], 'code'), 900);
  await t.rest(0.3);

  await t.say(7);
  await t.rest(0.8);
  await t.end();
};
