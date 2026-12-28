"use strict";
const $ = id => document.getElementById(id);
const esc = value => String(value ?? "").replace(/[&<>"']/g, c => ({"&":"&amp;","<":"&lt;",">":"&gt;",'"':"&quot;","'":"&#39;"}[c]));

const glyphs = {
  Home:"f015", Tasks:"f058", Calendar:"f073", More:"f00a",
  Habits:"f44b", Goals:"f140", Schedule:"f017", Analytics:"f080",
  "Life Coach":"f0d0", Reminders:"f0f3", Journal:"f044", Tags:"f292",
  Areas:"f5fd", Settings:"f013", Data:"f1c0",
  plus:"f067", back:"f060", next:"f061", search:"f002", filter:"f0b0",
  sort:"f160", check:"f00c", checkSquare:"f14a", bell:"f0f3", clock:"f017",
  layers:"f5fd", sun:"f185", moon:"f186", wifi:"f1eb", signal:"f012",
  battery:"f240", sound:"f028", play:"f04b", undo:"f0e2", repeat:"f021",
  user:"f007", close:"f00d"
};

const icon = name => `<i class="fa" aria-hidden="true">&#x${glyphs[name] || glyphs.Tasks};</i>`;
const btn = (label, action, cls = "", symbol = "") =>
  `<button type="button" data-act="${esc(action)}" class="${cls}">${symbol ? icon(symbol) : ""}${esc(label)}</button>`;
const iconBtn = (label, action, symbol, cls = "", dot = false) =>
  `<button type="button" class="icon-btn ${cls}" data-act="${esc(action)}" aria-label="${esc(label)}" title="${esc(label)}">${icon(symbol)}${dot ? `<span class="dot" aria-hidden="true"></span>` : ""}</button>`;
const chip = (text, cls = "", symbol = "") =>
  `<span class="chip ${cls}">${symbol ? icon(symbol) : ""}${esc(text)}</span>`;
const card = (body, cls = "") => `<article class="card ${cls}">${body}</article>`;
const options = (arr, val) => arr.map(x => `<option ${x === val ? "selected" : ""}>${esc(x)}</option>`).join("");
const select = (name, label, arr, val) =>
  `<label class="fieldlabel">${esc(label)}<select name="${name}">${options(arr, val)}</select></label>`;
const field = (name, label, type = "text", value = "", required = false, placeholder = "") =>
  `<label class="fieldlabel">${esc(label)}<input class="field" name="${name}" type="${type}" value="${esc(value)}" placeholder="${esc(placeholder)}" ${required ? "required" : ""}></label>`;
const toggle = (name, label, on) =>
  `<label class="switchrow"><span>${esc(label)}</span><input type="checkbox" role="switch" name="${name}" ${on ? "checked" : ""}></label>`;
const segments = (arr, current, key) =>
  `<div class="segments" role="tablist">${arr.map(x => btn(x, key + ":" + x, x === current ? "selected" : "")).join("")}</div>`;

const area = [
  "AI Engineering",
  "Health & Physique",
  "Business & Studio",
  "Music Composition",
  "Mental Recovery",
  "Grooming & Skin"
];
const today = "2026-12-27";
const priorities = ["Low", "Medium", "High", "Urgent"];

const tasks = [
  ["Optimize vector database latency", "Benchmark sub-50ms retrieval across production indexes.", 0, "High", today, "08:30", true, ["AI", "Backend"], "In Progress"],
  ["Full body strength training", "Squat 4x6, overhead press 3x8, and mobility work.", 1, "High", today, "17:30", false, ["Fitness", "Strength"], "In Progress"],
  ["Prepare client proposal deck", "Outline deliverables, milestones, and pricing tiers.", 2, "Medium", "2026-12-26", "15:00", false, ["Business", "Slides"], "Overdue"],
  ["Nightly mental wind-down", "No screens 45 minutes before sleep.", 4, "Low", today, "22:00", false, ["Recovery"], "Upcoming"]
].map(([title, notes, a, priority, date, time, done, tags, state]) => ({
  title, notes, area: area[a], priority, date, time, done, tags, state
}));

const habits = [
  ["AI deep work", 0, 4, 5, true, ["Focus"]],
  ["Workout & mobility", 1, 2, 4, false, ["Fitness"]],
  ["Music composition practice", 3, 3, 5, true, ["Creative"]],
  ["Meditation & wind down", 4, 4, 6, true, ["Recovery"]],
  ["Business client outreach", 2, 1, 2, false, ["Growth"]]
].map(([title, a, count, target, done, tags]) => ({
  title, area: area[a], count, target, done, tags
}));

const data = {
  Tasks: tasks,
  Habits: habits,
  Goals: [
    { title: "Deploy production AI agent systems", notes: "Ship automated evaluation and monitoring pipeline.", area: area[0], progress: 70, date: "2027-01-30", tags: ["AI"] },
    { title: "Compose 4-track orchestral EP", notes: "Finish strings arrangement and final mix.", area: area[3], progress: 45, date: "2027-03-15", tags: ["Music"] }
  ],
  Schedule: [
    ["AI Architecture Sprint", 0, "08:30", "11:30", "Core retrieval and caching design."],
    ["Resistance Training", 1, "17:30", "18:45", "Lower body strength session."],
    ["Music Deep Work Session", 3, "19:30", "21:30", "Track 2 orchestration."]
  ].map(([title, a, time, end, notes]) => ({ title, area: area[a], date: today, time, end, notes })),
  Reminders: [
    { title: "Morning AI Deep Work", notes: "Silence notifications and start sprint.", date: today, time: "08:30", area: area[0], priority: "High", done: true },
    { title: "Music Studio Focus Block", notes: "Warm up keys and review melody sketches.", date: today, time: "19:30", area: area[3], priority: "Medium", done: false }
  ],
  Journal: [
    { title: "Evening Music Block Intentions", notes: "Balance felt clearer today. Planned the evening music block at 7:30 PM instead of letting work drift late.", area: area[3], date: today, tags: ["Reflection"] }
  ]
};

const names = {
  Tasks: "task",
  Habits: "habit",
  Goals: "goal",
  Schedule: "time block",
  Reminders: "reminder",
  Journal: "note"
};

const tools = {
  Reminders: "Alerts and schedules",
  Tasks: "Action items",
  Habits: "Daily habits",
  Calendar: "Time tracking",
  Goals: "Milestones",
  Schedule: "Time blocks",
  Analytics: "Stats and progress",
  "Life Coach": "Balance & guidance",
  Journal: "Notes",
  Tags: "Tags and items"
};

const routes = [
  "Home", "Tasks", "Tasks + Filters", "Habits", "Calendar", "More",
  "Settings", "New reminder",
  ...Object.keys(tools).filter(k => !["Tasks", "Habits", "Calendar"].includes(k)),
  "Areas", "Data"
];

let route = "Home";
let historyStack = [];
let formType = "";
let draft = {};
let homeTab = "Active";
let filter = false;
let sorting = false;
let reverse = false;
let query = "";
let status = "Active";
let areaFilter = "All areas";
let priority = "All priorities";
let due = "All dates";
let selectedDate = today;
let calendarMode = "Month";
let context = "";
let themeMode = "Light";
let hour24 = false;
let volumeMode = "System";
let volume = 80;
let sound = "Standard chime";
let customAudio = null;
let playing = null;
let noticeTimer;

const dateObj = d => new Date(d + "T12:00:00");
const iso = d => `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, "0")}-${String(d.getDate()).padStart(2, "0")}`;
const dateText = d => dateObj(d).toLocaleDateString("en-GB", { day: "numeric", month: "short" });

function clock(t) {
  if (!t) return "";
  const [h, m] = t.split(":");
  return hour24 ? t : `${+h % 12 || 12}:${m} ${+h >= 12 ? "PM" : "AM"}`;
}

function notify(msg) {
  $("notice").textContent = msg;
  clearTimeout(noticeTimer);
  noticeTimer = setTimeout(() => ($("notice").textContent = ""), 2000);
}

function priorityClass(p) {
  return (p || "Medium").toLowerCase();
}

function resetFilters() {
  query = "";
  status = "Active";
  areaFilter = "All areas";
  priority = "All priorities";
  due = "All dates";
  filter = false;
  sorting = false;
  reverse = false;
}

function rememberRoute() {
  historyStack.push({ route, formType, draft, context });
}

function go(next, push = true) {
  if (push && next !== route) rememberRoute();
  formType = "";
  resetFilters();
  route = next === "Tasks + Filters" ? "Tasks" : next;
  filter = next === "Tasks + Filters";
  sorting = filter;
  if (next === "Tasks + Filters") status = "All";
  if (next === "New reminder") {
    formType = "Reminders";
    draft = {};
  }
  render();
}

function back() {
  const prev = historyStack.pop();
  if (!prev) {
    go("Home", false);
    return;
  }
  resetFilters();
  ({ route, formType, draft, context } = prev);
  render();
}

function openForm(type, values = {}) {
  rememberRoute();
  formType = type;
  draft = values;
  route = "New " + names[type];
  render();
}

function theme(mode) {
  themeMode = mode;
  const light = mode === "Light" || (mode === "System" && matchMedia("(prefers-color-scheme: light)").matches);
  document.documentElement.dataset.theme = light ? "light" : "dark";
  $("theme-select").value = mode;
  $("appearance").innerHTML = icon(light ? "moon" : "sun");
  $("appearance").title = light ? "Dark theme" : "Light theme";
}

const tile = (title, sub, action, symbol) =>
  `<button type="button" class="tile" data-act="${esc(action)}"><span class="tile-icon">${icon(symbol)}</span><span><strong>${esc(title)}</strong>${sub ? `<small>${esc(sub)}</small>` : ""}</span></button>`;

const emptyState = (title, desc) => card(`<h3>${esc(title)}</h3><p class="card-desc">${esc(desc)}</p>`);

function categorySummary(name) {
  const areaTasks = tasks.filter(t => t.area === name);
  const areaHabits = habits.filter(h => h.area === name);
  const total = areaTasks.length + areaHabits.length;
  const done = areaTasks.filter(t => t.done).length + areaHabits.filter(h => h.done).length;
  const pct = total ? Math.round((done * 100) / total) : 0;
  return { name, total, done, pct };
}

function categoryCard(name) {
  const c = categorySummary(name);
  return `
    <button type="button" class="category-card" data-act="area:${esc(c.name)}">
      <div class="category-banner">
        <strong>${esc(c.name)}</strong>
        <small>${c.total} ${c.total === 1 ? "Item" : "Items"}</small>
      </div>
      <div class="category-body">
        <div class="category-meta">
          <span>${c.pct}%</span>
          <span>${c.done}/${c.total} done</span>
        </div>
        <div class="bar-track"><span class="bar-fill" style="width:${c.pct}%"></span></div>
      </div>
    </button>
  `;
}

function renderTaskCard(t, showReminderBtn = false) {
  const i = tasks.indexOf(t);
  const overdue = !t.done && t.date < today;
  const statusLabel = overdue ? "Overdue" : (t.state || "In Progress");
  const tagChips = [chip(t.area), ...(t.tags || []).map(tag => chip(tag))].join("");

  const footer = t.done
    ? `<button type="button" class="card-footer-done" data-act="toggletask:${i}">${icon("checkSquare")} Completed</button>`
    : `<div class="card-footer">
        <span class="card-footer-status ${overdue ? "late" : ""}">${icon("clock")} ${esc(statusLabel)}</span>
        <span class="card-footer-right">
          <span>Due ${esc(dateText(t.date))}${t.time ? " · " + esc(clock(t.time)) : ""}</span>
          ${showReminderBtn ? btn("Remind", "link:" + i, "compact", "bell") : ""}
        </span>
      </div>`;

  return card(`
    <div class="card-top">
      <label class="card-title-wrap">
        <input type="checkbox" data-check="${i}" ${t.done ? "checked" : ""}>
        <h3 class="${t.done ? "done" : ""}">${esc(t.title)}</h3>
      </label>
      ${chip(t.priority, priorityClass(t.priority))}
    </div>
    ${t.notes ? `<p class="card-desc">${esc(t.notes)}</p>` : ""}
    <div class="chips">${tagChips}</div>
    ${footer}
  `);
}

function home() {
  const visibleTasks = tasks.filter(t => (homeTab === "Completed" ? t.done : !t.done));
  const doneCount = tasks.filter(t => t.done).length;
  const habitsDone = habits.filter(h => h.done).length;
  const remindersDone = data.Reminders.filter(r => r.done).length;

  return `
    <div class="section-head">
      <h2>Categories</h2>
      ${btn("View all", "go:Areas", "text-link")}
    </div>
    <div class="category-grid">
      ${area.slice(0, 2).map(categoryCard).join("")}
    </div>

    <div class="section-head">
      <h2>My tasks</h2>
      ${btn("View all", "go:Tasks", "text-link")}
    </div>
    ${segments(["Active", "Completed"], homeTab, "hometab")}
    <div class="stack">
      ${visibleTasks.map(t => renderTaskCard(t, false)).join("") || emptyState(`No ${homeTab.toLowerCase()} tasks`, "Add a new task or switch tabs.")}
    </div>

    <div class="section-head">
      <h2>Overview</h2>
      ${btn("Calendar", "go:Calendar", "text-link")}
    </div>
    <div class="stat-grid">
      <button type="button" class="stat-card" data-act="go:Tasks"><span>${icon("Tasks")} Tasks</span><strong>${doneCount}/${tasks.length}</strong><small>${tasks.filter(t => !t.done && t.date < today).length} overdue</small></button>
      <button type="button" class="stat-card" data-act="go:Habits"><span>${icon("Habits")} Habits</span><strong>${habitsDone}/${habits.length}</strong><small>Today</small></button>
      <button type="button" class="stat-card" data-act="go:Reminders"><span>${icon("Reminders")} Reminders</span><strong>${remindersDone}/${data.Reminders.length}</strong><small>Completed</small></button>
      <button type="button" class="stat-card" data-act="go:Schedule"><span>${icon("Schedule")} Schedule</span><strong>${data.Schedule.length}</strong><small>Time blocks</small></button>
    </div>
  `;
}

function record(r, x) {
  const i = data[r].indexOf(x);
  if (r === "Tasks") return renderTaskCard(x, true);

  if (r === "Habits") {
    const pct = Math.min(100, Math.round((x.count * 100) / x.target));
    return card(`
      <div class="card-top">
        <div>
          <h3>${esc(x.title)}</h3>
          <small>${x.target} sessions / week</small>
        </div>
        ${chip(`${x.count}/${x.target}`, pct >= 80 ? "good" : "accent")}
      </div>
      <div class="chips">${chip(x.area)}${(x.tags || []).map(tag => chip(tag)).join("")}</div>
      <div class="bar-track"><span class="bar-fill" style="width:${pct}%"></span></div>
      ${x.done
        ? `<button type="button" class="card-footer-done" data-act="habit:${i}">${icon("checkSquare")} Completed today</button>`
        : `<div class="card-footer">
            <span class="card-footer-status">${icon("clock")} ${pct}% weekly target</span>
            ${btn("Check in", "habit:" + i, "compact", "check")}
          </div>`}
    `);
  }

  if (r === "Goals") {
    return card(`
      <div class="card-top">
        <h3>${esc(x.title)}</h3>
        ${chip(x.progress + "%", x.progress >= 70 ? "good" : "accent")}
      </div>
      ${x.notes ? `<p class="card-desc">${esc(x.notes)}</p>` : ""}
      <div class="chips">${chip(x.area)}${(x.tags || []).map(tag => chip(tag)).join("")}</div>
      <div class="bar-track"><span class="bar-fill" style="width:${x.progress}%"></span></div>
      <div class="card-footer">
        <span class="card-footer-status">${icon("Goals")} Milestone</span>
        <span>Target ${x.date ? esc(dateText(x.date)) : "Ongoing"}</span>
      </div>
    `);
  }

  if (r === "Reminders") {
    return card(`
      <div class="card-top">
        <h3 class="${x.done ? "done" : ""}">${esc(x.title)}</h3>
        ${chip(x.priority || "Medium", priorityClass(x.priority))}
      </div>
      ${x.notes ? `<p class="card-desc">${esc(x.notes)}</p>` : ""}
      <div class="chips">${chip(x.area)}</div>
      ${x.done
        ? `<button type="button" class="card-footer-done" data-act="complete:${i}">${icon("checkSquare")} Completed</button>`
        : `<div class="card-footer">
            <span class="card-footer-status">${icon("bell")} ${esc(clock(x.time))}</span>
            ${btn("Complete", "complete:" + i, "compact", "check")}
          </div>`}
    `);
  }

  if (r === "Schedule") {
    return card(`
      <div class="card-top">
        <h3>${esc(x.title)}</h3>
        ${chip(clock(x.time), "accent", "clock")}
      </div>
      ${x.notes ? `<p class="card-desc">${esc(x.notes)}</p>` : ""}
      <div class="chips">${chip(x.area)}</div>
      <div class="card-footer">
        <span class="card-footer-status">${icon("Calendar")} ${esc(dateText(x.date))}</span>
        <span>${esc(clock(x.time))}${x.end ? " – " + esc(clock(x.end)) : ""}</span>
      </div>
    `);
  }

  return card(`
    <div class="card-top">
      <h3>${esc(x.title)}</h3>
      ${chip(x.area || "Note")}
    </div>
    ${x.notes ? `<p class="card-desc">${esc(x.notes)}</p>` : ""}
    ${(x.tags || []).length ? `<div class="chips">${x.tags.map(tag => chip(tag)).join("")}</div>` : ""}
    ${x.date ? `<div class="card-footer"><span class="card-footer-status">${icon("Journal")} Entry</span><span>${esc(dateText(x.date))}</span></div>` : ""}
  `);
}

function listItems() {
  const supportsStatus = ["Tasks", "Habits", "Reminders"].includes(route);
  let list = data[route].filter(x =>
    [x.title, x.notes, x.area, ...(x.tags || [])].join(" ").toLowerCase().includes(query.toLowerCase()) &&
    (areaFilter === "All areas" || x.area === areaFilter) &&
    (!supportsStatus || status === "All" || Boolean(x.done) === (status === "Completed")) &&
    (priority === "All priorities" || x.priority === priority) &&
    (due === "All dates" || (x.date && (due === "Today" ? x.date === today : due === "Upcoming" ? x.date >= today : x.date < today && !x.done)))
  );
  if (reverse) list = list.toReversed();
  return list.map(x => record(route, x)).join("") || emptyState("No items found", "Try a different search or filter.");
}

function listing() {
  const supportsStatus = ["Tasks", "Habits", "Reminders"].includes(route);
  return `
    <div class="controls">
      <label class="search">
        ${icon("search")}
        <input class="field" name="query" aria-label="Search ${route}" value="${esc(query)}" placeholder="Search ${route.toLowerCase()}">
      </label>
      ${iconBtn("Filters", "filter", "filter", filter ? "selected" : "neutral")}
      ${iconBtn("Sort", "sort", "sort", sorting ? "selected" : "neutral")}
    </div>
    ${supportsStatus ? segments(["Active", "Completed", "All"], status, "status") : ""}
    ${filter ? card(`
      <div class="grid">
        ${select("areaFilter", "Category", ["All areas", ...area], areaFilter)}
        ${route === "Tasks" ? select("priorityFilter", "Priority", ["All priorities", ...priorities], priority) : ""}
      </div>
      ${route === "Tasks" ? select("dateFilter", "Due date", ["All dates", "Today", "Upcoming", "Overdue"], due) : ""}
    `) : ""}
    ${sorting ? card(`
      <div class="between">
        <small>Order</small>
        ${btn(reverse ? "Oldest first" : "Newest first", "reverse", "compact", "sort")}
      </div>
    `) : ""}
    <div id="items">${listItems()}</div>
  `;
}

function calendar() {
  const date = dateObj(selectedDate);
  const first = new Date(date);
  first.setDate(1);
  const start = new Date(calendarMode === "Week" ? date : first);
  start.setDate(start.getDate() - ((start.getDay() + 6) % 7));
  const n = calendarMode === "Week" ? 7 : Math.ceil((((first.getDay() + 6) % 7) + new Date(date.getFullYear(), date.getMonth() + 1, 0).getDate()) / 7) * 7;
  const events = data.Schedule.filter(x => x.date === selectedDate);
  const list = tasks.filter(t => t.date === selectedDate);
  const days = Array.from({ length: n }, (_, i) => {
    const d = new Date(start);
    d.setDate(d.getDate() + i);
    return btn(d.getDate(), "date:" + iso(d), iso(d) === selectedDate ? "selected" : d.getMonth() !== date.getMonth() ? "disabled-day" : "");
  }).join("");

  return `
    ${segments(["Month", "Week", "Day", "Agenda"], ["Month", "Week", "Day", "Agenda"].includes(calendarMode) ? calendarMode : "Month", "calmode")}
    <div class="date-nav">
      ${iconBtn("Previous", "move:-1", "back", "neutral")}
      <input aria-label="Calendar date" type="date" name="calendarDate" class="field" value="${selectedDate}">
      ${iconBtn("Next", "move:1", "next", "neutral")}
    </div>
    ${["Month", "Week"].includes(calendarMode) ? card(`
      <div class="between">
        <h2>${date.toLocaleDateString("en-GB", { month: "long", year: "numeric" })}</h2>
        ${btn("Today", "date:" + today, "text-link")}
      </div>
      <div class="week">
        ${["Mo", "Tu", "We", "Th", "Fr", "Sa", "Su"].map(x => `<small>${x}</small>`).join("")}
        ${days}
      </div>
    `) : ""}
    ${card(`
      <div class="card-top">
        <div>
          <span class="eyebrow">${date.toLocaleDateString("en-GB", { weekday: "long", month: "short", day: "numeric" })}</span>
          <h3>Daily summary</h3>
        </div>
        ${chip(`${list.filter(t => t.done).length}/${list.length} tasks`, "accent")}
      </div>
      <div class="chips">
        ${chip(`${events.length} time blocks`, "", "Schedule")}
        ${chip(`${habits.filter(h => h.done).length}/${habits.length} habits`, "good", "Habits")}
      </div>
    `)}
    <div class="section-head">
      <h2>Time blocks</h2>
      ${btn("Add block", "new:Schedule", "text-link")}
    </div>
    ${events.map(x => record("Schedule", x)).join("") || emptyState("No time blocks", "No scheduled sessions for this day.")}
    ${["Day", "Agenda"].includes(calendarMode) ? `
      <div class="section-head"><h2>Tasks</h2></div>
      ${list.map(x => renderTaskCard(x, false)).join("") || emptyState("No tasks due", "Nothing due on this date.")}
    ` : ""}
  `;
}

function more() {
  return `
    <div class="section-head"><h2>Tools</h2></div>
    <div class="grid">${Object.entries(tools).map(([k, v]) => tile(k, v, "go:" + k, k)).join("")}</div>
    <div class="section-head"><h2>Categories</h2>${btn("View all", "go:Areas", "text-link")}</div>
    <div class="grid">${area.map(x => tile(x, "", "area:" + x, "Areas")).join("")}</div>
    <div class="section-head"><h2>Manage</h2></div>
    <div class="stack">
      ${tile("Settings", "Theme, volume, vibration", "go:Settings", "Settings")}
      ${tile("Data", "Datasets, import, export", "go:Data", "Data")}
      ${tile("Areas", "Life pillars and categories", "go:Areas", "Areas")}
    </div>
  `;
}

function editor() {
  const r = formType;
  const when = draft.date || selectedDate;
  return `
    <form id="editor">
      ${card(`
        ${field("title", "Title", "text", draft.title || "", true, "Enter " + names[r] + " title")}
        <label class="fieldlabel">Description (optional)<textarea class="field" name="notes" rows="3" placeholder="Enter details...">${esc(draft.notes || "")}</textarea></label>
        ${["Tasks", "Reminders"].includes(r) ? `
          <div class="grid">
            ${field("date", "Due date", "date", when, true)}
            ${field("time", "Time", "time", draft.time || "19:30", true)}
          </div>
          <div class="grid">
            ${select("priority", "Priority", priorities, draft.priority || "Medium")}
            ${select("area", "Category", area, draft.area || area[0])}
          </div>
        ` : r === "Schedule" ? `
          ${field("date", "Date", "date", when, true)}
          <div class="grid">
            ${field("time", "Start time", "time", draft.time || "19:30", true)}
            ${field("end", "End time", "time", "20:30", true)}
          </div>
          ${select("area", "Category", area, draft.area || area[0])}
        ` : `
          ${r === "Goals" ? field("date", "Target date", "date", when, true) : ""}
          ${select("area", "Category", area, draft.area || area[0])}
        `}
        ${r === "Tasks" ? field("tags", "Tags", "text", "", false, "Design, Focus") : ""}
        ${r === "Habits" ? field("target", "Sessions per week", "number", "5", true) : ""}
        ${r === "Tasks" ? toggle("recurring", "Recurring task", false) : ""}
        ${r === "Reminders" ? `
          ${select("repeat", "Repeat", ["Once", "Daily", "Weekdays", "Weekly", "Monthly"], "Once")}
          ${toggle("alarm", "Alarm sound", true)}
          ${toggle("vibration", "Vibration", true)}
          ${toggle("snooze", "Snooze", true)}
          ${select("style", "Alert style", ["Standard Alert", "Full Screen Alarm"], "Standard Alert")}
        ` : ""}
      `)}
    </form>
  `;
}

function settings() {
  return `
    ${card(`
      <h2>App theme</h2>
      ${segments(["System", "Light", "Dark"], themeMode, "theme")}
      ${toggle("hour24", "24-hour time", hour24)}
    `)}
    ${card(`
      <h2>Sound</h2>
      ${segments(["System", "Custom"], volumeMode, "volume")}
      ${volumeMode === "Custom" ? `<label class="fieldlabel"><span>Volume (<b id="vol-val">${volume}</b>%)</span><input type="range" name="volume" value="${volume}"></label>` : `<p class="card-desc">Uses device volume.</p>`}
      ${select("sound", "Alert sound", ["Standard chime", "Alarm melody", "Musical Ringtone", ...(customAudio ? [customAudio.name] : [])], sound)}
      <div class="row">${btn("Preview sound", "play", "tone", "play")}</div>
      <label class="fieldlabel">Custom audio<input type="file" accept="audio/*" class="field" name="audio"></label>
    `)}
  `;
}

function secondary() {
  if (route === "Areas") {
    return `<div class="category-grid">${area.map(categoryCard).join("")}</div>`;
  }

  if (route === "Workspace") {
    const items = Object.keys(data).flatMap(k => data[k].filter(x => x.area === context).map(x => tile(x.title, k, "go:" + k, k)));
    return items.join("") || emptyState("No items yet", "Nothing assigned to this category.");
  }

  if (route === "Tags") {
    return `<div class="grid">${["AI", "Fitness", "Business", "Music", "Recovery"].map(x => tile("#" + x, "View items", "tag:" + x, "Tags")).join("")}</div>`;
  }

  if (route === "Tag") {
    const matches = Object.values(data).flat().filter(x => (x.tags || []).some(t => t.toLowerCase() === context.toLowerCase()) || (x.area || "").toLowerCase().includes(context.toLowerCase()));
    return matches.map(x => card(`
      <div class="card-top">
        <h3>${esc(x.title)}</h3>
        ${chip(x.area || "Item")}
      </div>
      ${x.notes ? `<p class="card-desc">${esc(x.notes)}</p>` : ""}
    `)).join("") || emptyState("No items found", "No items with this tag.");
  }

  if (route === "Data") {
    return `
      ${card(`
        <span class="eyebrow">Active dataset</span>
        <h2>Demo</h2>
        <div class="grid">${Object.entries(data).map(([k, v]) => tile(k, `${v.length} items`, "go:" + k, k)).join("")}</div>
      `)}
      ${card(`
        <h2>Export</h2>
        <p class="card-desc">Download a copy of the current preview dataset.</p>
        <div class="row">${btn("Export JSON", "export", "primary", "Data")}</div>
      `)}
    `;
  }

  if (route === "Life Coach") {
    const nextTask = tasks.find(t => !t.done);
    return card(`
      <span class="eyebrow">Today</span>
      <h2>Next best action</h2>
      <p class="card-desc">Focus on your highest priority open item to keep momentum steady.</p>
      ${nextTask ? tile(nextTask.title, `${nextTask.area} · ${nextTask.priority}`, "go:Tasks", "Tasks") : `<p class="card-desc">All tasks completed.</p>`}
    `);
  }

  return card(`
    <span class="eyebrow">Overview</span>
    <h2>Activity</h2>
    <div class="grid">${Object.entries(data).map(([k, v]) => tile(k, `${v.length} items`, "go:" + k, k)).join("")}</div>
  `);
}

function renderHeader() {
  const isRoot = !formType && ["Home", "Tasks", "Calendar", "More"].includes(route);
  const pendingReminders = data.Reminders.some(r => !r.done);

  if (isRoot) {
    $("bar").innerHTML = `
      <div class="head-user">
        <span class="avatar">LM</span>
        <div class="head-user-text">
          <span>Welcome back</span>
          <strong>LifeMaxxing</strong>
        </div>
      </div>
      <div class="head-actions">
        ${iconBtn("Search", "go:Tasks + Filters", "search")}
        ${iconBtn("Reminders", "go:Reminders", "bell", "", pendingReminders)}
      </div>
    `;
    return;
  }

  const title = formType
    ? "Create " + names[formType]
    : route === "Workspace"
      ? context
      : route === "Tag"
        ? "#" + context
        : route;

  const right = formType
    ? btn("Clear", "clear", "text-link")
    : data[route]
      ? iconBtn("Add " + names[route], "new:" + route, "plus")
      : "";

  $("bar").innerHTML = `
    ${iconBtn("Back", "back", "back", "neutral")}
    <h1 class="head-title">${esc(title)}</h1>
    <div class="head-actions">${right}</div>
  `;
}

function renderDock(current) {
  if (formType) {
    $("dock").className = "formbar";
    $("dock").innerHTML = `${btn("Cancel", "back")}<button class="primary" form="editor" id="save" disabled>Create ${esc(names[formType])}</button>`;
    return;
  }
  $("dock").className = "";
  const nav = [
    ["Home", "Home", "Home"],
    ["Calendar", "Calendar", "Calendar"],
    ["+", "Create", "plus"],
    ["Tasks", "Tasks", "Tasks"],
    ["More", "More", "More"]
  ];
  $("dock").innerHTML = nav.map(([id, label, sym]) =>
    id === "+"
      ? `<button type="button" class="fab" data-act="create" aria-label="Create">${icon("plus")}</button>`
      : `<button type="button" data-act="go:${id}" class="${current === id ? "current" : ""}" ${current === id ? 'aria-current="page"' : ""}>${icon(sym)}<span>${label}</span></button>`
  ).join("");
}

function render() {
  const current = ["Home", "Tasks", "Calendar"].includes(route) ? route : "More";
  renderHeader();
  const content = formType
    ? editor()
    : route === "Home"
      ? home()
      : data[route]
        ? listing()
        : route === "Calendar"
          ? calendar()
          : route === "More"
            ? more()
            : route === "Settings"
              ? settings()
              : secondary();

  $("page").innerHTML = `<div class="stack">${content}</div>`;
  renderDock(current);
  $("jump").value = formType
    ? (formType === "Reminders" ? "New reminder" : formType)
    : route === "Tasks" && filter
      ? "Tasks + Filters"
      : route === "Workspace"
        ? "Areas"
        : route === "Tag"
          ? "Tags"
          : route;
  if (formType) validate();
  $("page").scrollTop = 0;
}

function validate() {
  const f = $("editor");
  if (!f) return;
  $("save").disabled = !f.elements.title.value.trim() || !f.checkValidity();
}

document.addEventListener("submit", e => {
  if (e.target.id !== "editor") return;
  e.preventDefault();
  const v = Object.fromEntries(new FormData(e.target));
  v.title = v.title.trim();
  if (!v.title) return;
  if (formType === "Schedule" && v.end <= v.time) {
    notify("End time must be after start time");
    return;
  }
  const dest = formType;
  const parsedTags = v.tags ? v.tags.split(",").map(s => s.trim()).filter(Boolean) : [];
  data[dest].unshift({
    ...v,
    tags: parsedTags,
    state: "In Progress",
    done: false,
    count: 0,
    target: Number(v.target || 1),
    progress: 0
  });
  go(dest, false);
  notify("Saved");
});

document.addEventListener("input", e => {
  if (e.target.name === "query") {
    query = e.target.value;
    $("items").innerHTML = listItems();
  }
  if (e.target.name === "volume") {
    volume = +e.target.value;
    const out = $("vol-val");
    if (out) out.textContent = String(volume);
  }
  if (e.target.form?.id === "editor") validate();
});

document.addEventListener("change", e => {
  const t = e.target;
  const v = t.value;
  if (t.id === "jump") {
    go(v);
    return;
  }
  if (t.hasAttribute("data-check")) {
    tasks[+t.dataset.check].done = t.checked;
    const pos = $("page").scrollTop;
    render();
    $("page").scrollTop = pos;
    return;
  }
  switch (t.name) {
    case "areaFilter": areaFilter = v; break;
    case "priorityFilter": priority = v; break;
    case "dateFilter": due = v; break;
    case "calendarDate": if (!v) return; selectedDate = v; break;
    case "hour24": hour24 = t.checked; break;
    case "volume": volume = +v; break;
    case "sound": sound = v; return;
    case "audio":
      if (!t.files.length) return;
      if (customAudio) URL.revokeObjectURL(customAudio.url);
      customAudio = { name: t.files[0].name, url: URL.createObjectURL(t.files[0]) };
      sound = customAudio.name;
      break;
    default: return;
  }
  render();
});

async function play() {
  if (playing) {
    playing.pause();
    playing = null;
  }
  if (customAudio && sound === customAudio.name) {
    playing = new Audio(customAudio.url);
    playing.volume = volumeMode === "Custom" ? volume / 100 : 1;
    await playing.play();
    return;
  }
  const ac = new AudioContext();
  const o = ac.createOscillator();
  const g = ac.createGain();
  o.frequency.value = { "Standard chime": 660, "Alarm melody": 880, "Musical Ringtone": 523 }[sound] || 660;
  g.gain.setValueAtTime(0.12 * (volumeMode === "Custom" ? volume / 100 : 1), ac.currentTime);
  g.gain.linearRampToValueAtTime(0, ac.currentTime + 0.45);
  o.connect(g).connect(ac.destination);
  o.start();
  o.stop(ac.currentTime + 0.45);
  o.onended = () => ac.close();
}

document.addEventListener("click", e => {
  const el = e.target.closest("[data-act]");
  if (!el) return;
  const [act, arg] = el.dataset.act.split(":");
  const pos = $("page").scrollTop;

  switch (act) {
    case "go": go(arg); return;
    case "back": back(); return;
    case "area": context = arg; go("Workspace"); return;
    case "tag": context = arg; go("Tag"); return;
    case "create": $("sheet").showModal(); return;
    case "new":
      if ($("sheet").open) $("sheet").close();
      openForm(arg);
      return;
    case "link": openForm("Reminders", tasks[+arg]); return;
    case "clear": draft = {}; render(); return;
    case "hometab": homeTab = arg; break;
    case "toggletask": tasks[+arg].done = !tasks[+arg].done; break;
    case "calmode": calendarMode = arg; break;
    case "filter": filter = !filter; break;
    case "sort": sorting = !sorting; break;
    case "reverse": reverse = !reverse; break;
    case "status": status = arg; break;
    case "habit": {
      const h = habits[+arg];
      h.done = !h.done;
      h.count = Math.max(0, h.count + (h.done ? 1 : -1));
      break;
    }
    case "complete": data.Reminders[+arg].done = !data.Reminders[+arg].done; break;
    case "theme": theme(arg); break;
    case "volume": volumeMode = arg; break;
    case "play": play().catch(() => notify("Sound could not play")); return;
    case "date": selectedDate = arg; break;
    case "move": {
      const d = dateObj(selectedDate);
      if (calendarMode === "Month") {
        d.setDate(1);
        d.setMonth(d.getMonth() + Number(arg));
      } else {
        d.setDate(d.getDate() + Number(arg) * (calendarMode === "Week" ? 7 : 1));
      }
      selectedDate = iso(d);
      break;
    }
    case "export": {
      const url = URL.createObjectURL(new Blob([JSON.stringify(data, null, 2)], { type: "application/json" }));
      const a = document.createElement("a");
      a.href = url;
      a.download = "lifemaxxing-preview.json";
      a.click();
      setTimeout(() => URL.revokeObjectURL(url), 1000);
      notify("Exported");
      return;
    }
    default: return;
  }
  render();
  $("page").scrollTop = pos;
});

$("signal").innerHTML = icon("signal") + icon("wifi") + icon("battery");
$("jump").innerHTML = options(routes, "Home");
$("choices").innerHTML = Object.entries(names)
  .map(([k, v]) => tile(v[0].toUpperCase() + v.slice(1), "", "new:" + k, k))
  .join("");
$("dismiss").innerHTML = icon("close");
$("dismiss").onclick = () => $("sheet").close();
$("appearance").onclick = () => {
  theme(document.documentElement.dataset.theme === "dark" ? "Light" : "Dark");
  if (route === "Settings") render();
};
$("theme-select").addEventListener("change", e => {
  theme(e.target.value);
  if (route === "Settings") render();
});
matchMedia("(prefers-color-scheme: light)").addEventListener("change", () => {
  if (themeMode === "System") theme("System");
});

theme(themeMode);
render();
