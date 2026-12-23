// The page only calls the REST API: all the rules are in the Java services.
// The API is in English, the texts shown to the user are in Italian.

const STATUS = {
    ARRIVED: {label: "Arrivato", plural: "Arrivati", icon: "car", next: "ACCEPTED", action: "Accetta"},
    ACCEPTED: {label: "Accettato", plural: "Accettati", icon: "clipboard", next: "IN_PROGRESS", action: "Inizia lavoro"},
    IN_PROGRESS: {label: "In lavorazione", plural: "In lavorazione", icon: "wrench", next: "READY", action: "Segna pronto"},
    READY: {label: "Pronto", plural: "Pronti", icon: "key", next: "COLLECTED", action: "Segna ritirato"},
    COLLECTED: {label: "Ritirato", plural: "Ritirati"}
};
const STATUS_ORDER = Object.keys(STATUS);

const ERRORS = {
    "Tax code already registered": "Questo codice fiscale è già registrato",
    "License plate already registered": "Questa targa è già registrata",
    "Owner not found": "Proprietario non trovato",
    "Vehicle not found": "Nessun veicolo con questa targa",
    "Visit not found": "Ingresso non trovato",
    "The vehicle is already in the garage": "Il veicolo è già in officina",
    "The date cannot be in the future": "Scegli una data non futura",
    "Invalid date, use yyyy-MM-dd": "Data non valida"
};
const FIELDS = {
    licensePlate: "targa", brand: "marca", model: "modello", ownerId: "proprietario", firstName: "nome",
    lastName: "cognome", taxCode: "codice fiscale", phone: "telefono", email: "email"
};

const MAX_TASKS = 8; // rows shown on the home page
const TIME_ZONE = "Europe/Rome";
const dayFormat = new Intl.DateTimeFormat("it-IT", {day: "numeric", month: "short", year: "numeric", timeZone: TIME_ZONE});
const timeFormat = new Intl.DateTimeFormat("it-IT", {hour: "2-digit", minute: "2-digit", timeZone: TIME_ZONE});
const longDate = new Intl.DateTimeFormat("it-IT", {weekday: "long", day: "numeric", month: "long", year: "numeric", timeZone: "UTC"});
const isoDay = new Intl.DateTimeFormat("en-CA", {timeZone: TIME_ZONE});
const relativeDay = new Intl.RelativeTimeFormat("it", {numeric: "auto"});

const byId = id => document.getElementById(id);
const formatPlate = plate => plate.replace(/^([A-Z]{2})(\d{3})([A-Z]{2})$/, "$1 $2 $3");
const cleanPlate = text => text.replaceAll(" ", "").toUpperCase();
const daysAgo = date => relativeDay.format(Math.round((new Date(isoDay.format(new Date(date))) - new Date(isoDay.format(new Date()))) / 864e5), "day");


let present = [];     // visits of the vehicles in the garage now
let boardVisits = []; // visits shown on the board, now or on the chosen day
let allVehicles = [];
let allOwners = [];
let dragged = null;   // visit moved with the mouse

async function api(path, method = "GET", data) {
    const options = {method};
    if (data) {
        options.headers = {"Content-Type": "application/json"};
        options.body = JSON.stringify(data);
    }
    const response = await fetch(path, options).catch(() => {
        throw new Error("L'app non risponde: controlla che sia avviata");
    });
    const body = await response.json().catch(() => null);
    if (!response.ok) throw new Error(errorText(body, response.status));
    return body;
}

function errorText(body, code) {
    if (body?.error?.startsWith("Cannot move")) return "Lo stato era già cambiato: ho aggiornato la lista";
    if (body?.error) return ERRORS[body.error] ?? body.error;
    if (body?.violations) {
        const fields = body.violations.map(v => v.field.split(".").pop()).map(field => FIELDS[field] ?? field);
        return `Controlla questi campi: ${[...new Set(fields)].join(", ")}`;
    }
    return `Operazione non riuscita (errore ${code})`;
}

let messageTimer;
function showMessage(text, isError = false) {
    clearTimeout(messageTimer);
    byId("message").textContent = text;
    byId("message").classList.toggle("error", isError);
    byId("message").hidden = false;
    messageTimer = setTimeout(() => byId("message").hidden = true, isError ? 7000 : 3500);
}

// textContent never runs HTML, so data typed by users is always shown as plain text
function element(tag, text, className) {
    const node = document.createElement(tag);
    if (text !== undefined) node.textContent = text;
    if (className) node.className = className;
    return node;
}

function group(...children) {
    const node = element("div");
    node.append(...children);
    return node;
}

/** Uses one of the symbols defined at the top of index.html. */
function icon(name) {
    const namespace = "http://www.w3.org/2000/svg";
    const svg = document.createElementNS(namespace, "svg");
    const use = document.createElementNS(namespace, "use");
    use.setAttribute("href", `#i-${name}`);
    svg.setAttribute("aria-hidden", "true");
    svg.append(use);
    return svg;
}

/** The brand is not repeated when it was also typed in the model. */
const carName = ({brand, model}) => model.toLowerCase().startsWith(brand.toLowerCase()) ? model : `${brand} ${model}`;
const ownerName = owner => `${owner.firstName} ${owner.lastName}`;
const plural = (count, one, many) => `${count} ${count === 1 ? one : many}`;
const withStatus = status => present.filter(visit => visit.status === status);

// ---------- data ----------

async function refresh() {
    const [now, vehicles, owners, week] = await Promise.all([api("/vehicles/present"), api("/vehicles"), api("/owners"), loadWeek()]);
    present = now;
    allVehicles = vehicles;
    allOwners = owners;
    renderHome(week);
    renderVehicles();
    renderOwners(owners);
    renderOptions(vehicles, owners);
    updateArrival();
    await loadBoard();
}

/** The API answers for one day at a time, so the chart asks for each of the last 7 days. */
function loadWeek() {
    const today = new Date(isoDay.format(new Date()));
    const days = [6, 5, 4, 3, 2, 1, 0].map(ago => new Date(today - ago * 864e5).toISOString().slice(0, 10));
    return Promise.all(days.map(async day => ({day, count: (await api(`/vehicles/present?date=${day}`)).length})));
}

async function loadBoard() {
    const day = byId("day").value;
    boardVisits = day ? await api(`/vehicles/present?date=${day}`) : present;
    renderBoard(day);
}

// ---------- home ----------

function renderHome(week) {
    const hour = Number(new Intl.DateTimeFormat("en-GB", {hour: "numeric", hourCycle: "h23", timeZone: TIME_ZONE}).format(new Date()));
    byId("greeting").textContent = hour < 5 || hour >= 18 ? "Buonasera," : hour < 13 ? "Buongiorno," : "Buon pomeriggio,";

    byId("total").textContent = present.length;
    byId("total-label").textContent = present.length === 1 ? "veicolo" : "veicoli";
    byId("hero-note").textContent = heroNote();
    byId("stats").replaceChildren(...STATUS_ORDER.filter(status => status !== "COLLECTED").map(stat));

    // the closest to collection first, then the ones that arrived first
    const tasks = present.toSorted((a, b) => STATUS_ORDER.indexOf(b.status) - STATUS_ORDER.indexOf(a.status));
    byId("tasks").replaceChildren(...(tasks.length ? tasks.slice(0, MAX_TASKS).map(taskRow)
        : [element("li", "Nessun veicolo in officina. Usa «Nuovo arrivo» per aggiungerne uno.", "none")]));

    byId("tasks-more").textContent = tasks.length > MAX_TASKS ? `Vedi tutti (${tasks.length})` : "Apri la lavagna";

    const max = Math.max(1, ...week.map(item => item.count));
    byId("week").replaceChildren(...week.map((item, index) => weekBar(item, max, index === week.length - 1)));
}

function heroNote() {
    const ready = withStatus("READY");
    if (ready.length === 0) return "Nessun veicolo aspetta il ritiro.";
    if (ready.length > 1) return `${ready.length} veicoli sono pronti e aspettano il ritiro.`;
    const {vehicle} = ready[0];
    return `${carName(vehicle)} di ${ownerName(vehicle.owner)}: pronta per il ritiro.`;
}

function stat(status) {
    const inStatus = withStatus(status);
    const link = element("a", undefined, "stat");
    link.href = "#lavagna";
    link.dataset.status = status;
    if (inStatus.length === 0) link.dataset.empty = "";

    const name = element("b", STATUS[status].plural);
    name.prepend(icon(STATUS[status].icon));
    link.append(element("strong", inStatus.length),
        group(name, element("small", statSummary(inStatus))),
        element("span", undefined, "button go"));
    link.onclick = event => {
        event.preventDefault();
        run(() => showColumn(status));
    };
    return link;
}

/** One vehicle: its name and arrival. More than one: all the names, from the one that arrived first. */
function statSummary(inStatus) {
    if (inStatus.length === 0) return "Nessun veicolo";
    if (inStatus.length > 1) return inStatus.map(visit => carName(visit.vehicle)).join(", ");
    return `${carName(inStatus[0].vehicle)}, ${daysAgo(inStatus[0].arrivedAt)}`;
}

/** Opens the board as it is now and highlights the column of the status. */
async function showColumn(status) {
    byId("day").value = "";
    await loadBoard();
    const opened = new Promise(resolve => addEventListener("hashchange", resolve, {once: true}));
    location.hash = "lavagna";
    await opened;
    const node = byId("board").querySelector(`[data-status="${status}"]`);
    node.scrollIntoView({block: "nearest"});
    node.classList.add("highlight");
    setTimeout(() => node.classList.remove("highlight"), 2500);
}

function taskRow(visit) {
    const {vehicle} = visit;
    const {owner} = vehicle;
    const item = element("li");
    item.dataset.status = visit.status;
    item.append(plateButton(vehicle),
        group(element("strong", carName(vehicle)), element("small", owner.phone ? `${ownerName(owner)}, ${owner.phone}` : ownerName(owner))),
        group(element("span", STATUS[visit.status].label, "state"), element("small", `${visit.description ?? "Lavoro non indicato"}, ${daysAgo(visit.arrivedAt)}`)),
        nextButton(visit));
    return item;
}

function plateButton(vehicle) {
    const plate = element("button", formatPlate(vehicle.licensePlate), "plate");
    plate.type = "button";
    plate.setAttribute("aria-label", `Storico di ${vehicle.licensePlate}`);
    plate.onclick = () => run(() => showHistory(vehicle.licensePlate));
    return plate;
}

function historyButton(vehicle) {
    const button = element("button", "Vedi storico");
    button.type = "button";
    button.setAttribute("aria-label", `Vedi storico di ${vehicle.licensePlate}`);
    button.onclick = () => run(() => showHistory(vehicle.licensePlate));
    return button;
}

/** Button that moves the visit to the next status; collection asks for confirmation. */
function nextButton(visit) {
    const {next, action} = STATUS[visit.status];
    const button = element("button", action, "primary step");
    button.type = "button";
    button.onclick = () => next === "COLLECTED" ? askCollection(visit) : changeStatus(visit, next, button);
    return button;
}

function weekBar({day, count}, max, isToday) {
    const date = new Date(day);
    const button = element("button", undefined, isToday ? "today" : "");
    button.type = "button";
    button.setAttribute("aria-label", `${longDate.format(date)}: ${plural(count, "veicolo", "veicoli")}`);
    const bar = element("span", count, "bar");
    const fill = element("i");
    fill.style.setProperty("--h", `${count / max * 82}%`);
    bar.append(fill);
    button.append(bar, element("span", isToday ? "Oggi" : new Intl.DateTimeFormat("it-IT", {weekday: "short", timeZone: "UTC"}).format(date)));
    button.onclick = () => {
        byId("day").value = isToday ? "" : day;
        run(loadBoard);
        location.hash = "lavagna";
    };
    return button;
}

// ---------- board ----------

function renderBoard(day) {
    const count = plural(boardVisits.length, "veicolo", "veicoli");
    byId("list-title").textContent = day ? "In officina quel giorno" : "In officina adesso";
    byId("list-note").textContent = day ? `${longDate.format(new Date(day))}: ${count}. Lo stato mostrato è quello attuale.` : `${count}. Trascina una scheda per cambiare stato.`;
    byId("now").hidden = !day;

    const statuses = day ? STATUS_ORDER : STATUS_ORDER.filter(status => status !== "COLLECTED");
    byId("board").replaceChildren(...statuses.map(status => column(status, !day)));
}

function column(status, canChange) {
    const inStatus = boardVisits.filter(visit => visit.status === status);
    const node = element("section", undefined, "column");
    node.dataset.status = status;

    const title = element("h3", STATUS[status].plural);
    title.append(element("span", inStatus.length));
    const list = element("ul");
    list.append(...inStatus.map(visit => card(visit, canChange)));
    node.append(title, inStatus.length ? list : element("p", "Nessun veicolo", "none"));

    node.ondragover = event => {
        if (!canMove(dragged, status)) return;
        event.preventDefault();
        node.classList.add("over");
    };
    node.ondragleave = event => {
        if (!node.contains(event.relatedTarget)) node.classList.remove("over");
    };
    node.ondrop = event => {
        event.preventDefault();
        if (canMove(dragged, status)) changeStatus(dragged, status);
    };
    return node;
}

/** Same rule as VisitStatus.java, used only to highlight the columns: the API always checks again. */
function canMove(visit, status) {
    return visit !== null && (STATUS[visit.status].next === status || (status === "ACCEPTED" && canGoBack(visit)));
}

const canGoBack = visit => visit.status === "IN_PROGRESS" || visit.status === "READY";

function card(visit, canChange) {
    const {vehicle} = visit;
    const {owner} = vehicle;
    const item = element("li", undefined, "card");

    item.append(plateButton(vehicle),
        element("strong", carName(vehicle)),
        element("p", `${owner.firstName} ${owner.lastName}`));
    if (owner.phone) item.append(element("p", owner.phone));
    item.append(element("p", visit.description ?? "Lavoro non indicato", "work"),
        element("p", `Arrivo: ${daysAgo(visit.arrivedAt)}`));

    if (canChange) {
        item.append(moves(visit));
        makeDraggable(item, visit);
    }
    return item;
}

function moves(visit) {
    const node = group(nextButton(visit));
    node.className = "moves";
    if (canGoBack(visit)) {
        const back = element("button", "Rimetti in accettazione");
        back.dataset.back = "";
        back.type = "button";
        back.onclick = () => changeStatus(visit, "ACCEPTED", back);
        node.append(back);
    }
    return node;
}

function makeDraggable(item, visit) {
    item.draggable = STATUS_ORDER.slice(0, 4).some(status => canMove(visit, status));
    item.ondragstart = event => {
        dragged = visit;
        event.dataTransfer.setData("text/plain", visit.vehicle.licensePlate);
        event.dataTransfer.effectAllowed = "move";
        item.classList.add("dragging");
        document.querySelectorAll(".column").forEach(node => node.classList.toggle("can-drop", canMove(visit, node.dataset.status)));
    };
    item.ondragend = () => {
        dragged = null;
        item.classList.remove("dragging");
        document.querySelectorAll(".column").forEach(node => node.classList.remove("can-drop", "over"));
    };
}

// ---------- actions ----------

function changeStatus(visit, status, button) {
    if (button) button.disabled = true;
    return run(async () => {
        try {
            await api(`/visits/${visit.id}/status`, "PUT", {status});
            showMessage(`${formatPlate(visit.vehicle.licensePlate)}: ${STATUS[status].label.toLowerCase()}`);
        } finally {
            if (button) button.disabled = false;
            await refresh();
        }
    });
}

function askCollection(visit) {
    const {vehicle} = visit;
    byId("collect-text").textContent = `${carName(vehicle)} (${formatPlate(vehicle.licensePlate)}) uscirà dall'officina e resterà solo nello storico. Non si può annullare.`;
    byId("collect-confirm").onclick = async () => {
        await changeStatus(visit, "COLLECTED", byId("collect-confirm"));
        byId("collect-dialog").close();
    };
    byId("collect-dialog").showModal();
}

async function showHistory(text) {
    const licensePlate = cleanPlate(text);
    const [history, vehicles] = await Promise.all([api(`/vehicles/${encodeURIComponent(licensePlate)}/history`), api("/vehicles")]);
    const vehicle = vehicles.find(v => v.licensePlate === licensePlate);

    byId("history-vehicle").replaceChildren(element("div", formatPlate(licensePlate), "plate"),
        group(element("strong", carName(vehicle)), element("br"), `${vehicle.owner.firstName} ${vehicle.owner.lastName}`));
    byId("history-title").textContent = `Storico: ${plural(history.length, "ingresso", "ingressi")}`;
    byId("history").replaceChildren(...history.map(historyItem));
    byId("history-empty").hidden = history.length > 0;
    byId("history-dialog").showModal();
}

/** One visit: the work done, its status and the date of each step, with a dash for the steps still to do. */
function historyItem(visit) {
    const item = element("li");
    item.dataset.status = visit.status;
    const steps = element("dl");
    for (const [label, date] of [["Arrivo", visit.arrivedAt], ["Inizio lavoro", visit.startedAt], ["Fine lavoro", visit.finishedAt], ["Ritiro", visit.collectedAt]]) {
        const step = group(element("dt", label), element("dd", date ? dayFormat.format(new Date(date)) : "–"));
        if (date) step.append(element("dd", `ore ${timeFormat.format(new Date(date))}`));
        step.classList.toggle("done", Boolean(date));
        steps.append(step);
    }
    item.append(element("h3", visit.description ?? "Lavoro non indicato"), element("span", STATUS[visit.status].label, "state"), steps);
    return item;
}

// ---------- vehicles and owners ----------

function tableRow(...cells) {
    const row = element("tr");
    row.append(...cells.map(cell => {
        const node = element("td");
        node.append(cell ?? "–");
        return node;
    }));
    return row;
}

/** True if every word is in the plate, in the name of the car or in the name of the owner. */
function matches(vehicle, words) {
    const text = `${vehicle.licensePlate} ${formatPlate(vehicle.licensePlate)} ${vehicle.brand} ${vehicle.model} ${ownerName(vehicle.owner)}`.toLowerCase();
    return words.every(word => text.includes(word));
}

/** Shows the vehicles that match the search field, all of them when it is empty. */
function renderVehicles() {
    const words = byId("vehicle-filter").value.toLowerCase().split(" ");
    const found = allVehicles.filter(vehicle => matches(vehicle, words));
    const total = plural(allVehicles.length, "veicolo registrato", "veicoli registrati");
    byId("vehicles-note").textContent = found.length === allVehicles.length ? `${total}.` : `${found.length} di ${total}.`;
    byId("vehicles-none").hidden = found.length > 0 || allVehicles.length === 0;
    byId("vehicles").replaceChildren(...found.map(vehicle => {
        const visit = present.find(item => item.vehicle.id === vehicle.id);
        const state = element("span", visit ? STATUS[visit.status].label : "Non in officina", "state");
        if (visit) state.dataset.status = visit.status;
        return tableRow(plateButton(vehicle), carName(vehicle), ownerName(vehicle.owner), state, historyButton(vehicle));
    }));
}

function renderOwners(owners) {
    byId("owners-note").textContent = plural(owners.length, "proprietario registrato", "proprietari registrati");
    byId("owners").replaceChildren(...owners.map(owner => tableRow(ownerName(owner), owner.taxCode, owner.phone, owner.email)));
}

function renderOptions(vehicles, owners) {
    const option = (value, text) => Object.assign(element("option", text), {value});
    const outside = vehicles.filter(v => !present.some(visit => visit.vehicle.id === v.id));
    byId("arrival-plates").replaceChildren(...outside.map(v => option(v.licensePlate, `${carName(v)}, ${ownerName(v.owner)}`)));
    const chosen = byId("arrival-owner").value;
    byId("arrival-owner").replaceChildren(option("", "Nuovo proprietario"), ...owners.map(o => option(o.id, `${o.lastName} ${o.firstName}`)));
    byId("arrival-owner").value = owners.some(o => String(o.id) === chosen) ? chosen : "";
    byId("owner-options").replaceChildren(...owners.map(o => option(o.id, `${o.lastName} ${o.firstName}`)));
    byId("plates").replaceChildren(...vehicles.map(v => option(v.licensePlate, carName(v))));
}

// ---------- arrival of a vehicle ----------

const findVehicle = text => allVehicles.find(vehicle => vehicle.licensePlate === cleanPlate(text));

/** Shows the owner of a known vehicle, or asks for the data of a new one. */
function updateArrival(plateIsComplete = false) {
    const input = byId("arrival-plate");
    const plate = cleanPlate(input.value);
    const vehicle = findVehicle(plate);
    const inGarage = vehicle && present.some(visit => visit.vehicle.id === vehicle.id);
    const info = byId("arrival-info");

    info.hidden = !vehicle;
    info.classList.toggle("error", Boolean(inGarage));
    if (vehicle) {
        const {owner} = vehicle;
        info.textContent = inGarage ? `${carName(vehicle)} di ${ownerName(owner)} è già in officina.`
            : `${carName(vehicle)} di ${ownerName(owner)}${owner.phone ? `, ${owner.phone}` : ""}`;
    }
    input.setCustomValidity(inGarage ? "Questo veicolo è già in officina" : "");

    const fields = byId("new-vehicle");
    const isNew = plate !== "" && !vehicle && (plateIsComplete || plate.length >= 7 || !fields.hidden);
    fields.hidden = fields.disabled = !isNew;
    byId("new-owner").hidden = byId("new-owner").disabled = byId("arrival-owner").value !== "";
}

/** A new vehicle needs its owner first, so the calls are made one after the other. */
async function registerArrival(data) {
    const licensePlate = cleanPlate(data.licensePlate);
    if (!findVehicle(licensePlate)) {
        if (!data.ownerId) {
            const {firstName, lastName, taxCode, phone} = data;
            const owner = await api("/owners", "POST", {firstName, lastName, taxCode, phone});
            // if a later call fails, the owner is already selected for the next attempt
            allOwners.push(owner);
            renderOptions(allVehicles, allOwners);
            byId("arrival-owner").value = owner.id;
            updateArrival();
            data.ownerId = owner.id;
        }
        const {brand, model, ownerId} = data;
        allVehicles.push(await api("/vehicles", "POST", {licensePlate, brand, model, ownerId}));
        updateArrival();
    }
    await api("/visits", "POST", {licensePlate, description: data.description});
}

byId("arrival-plate").oninput = () => updateArrival();
byId("arrival-plate").onchange = () => updateArrival(true);
byId("arrival-owner").onchange = () => updateArrival();

// ---------- page ----------

function showView() {
    const views = [...document.querySelectorAll("[data-view]")];
    const name = views.some(view => view.dataset.view === location.hash.slice(1)) ? location.hash.slice(1) : "home";
    views.forEach(view => view.hidden = view.dataset.view !== name);
    document.querySelectorAll("nav a").forEach(link => {
        if (link.hash === `#${name}`) link.setAttribute("aria-current", "page");
        else link.removeAttribute("aria-current");
    });
    scrollTo(0, 0);
}

async function run(task) {
    try {
        await task();
    } catch (error) {
        showMessage(error.message, true);
    }
}

document.querySelectorAll("[data-open]").forEach(button => button.onclick = () => byId(button.dataset.open).showModal());
document.querySelectorAll("[data-close]").forEach(button => button.onclick = () => button.closest("dialog").close());
// the history has nothing to fill in, so a click outside closes it too
byId("history-dialog").onclick = event => {
    if (event.target === byId("history-dialog")) event.target.close();
};

document.querySelectorAll("dialog form").forEach(form => form.onsubmit = async event => {
    event.preventDefault();
    const error = form.querySelector(".form-error");
    const submit = form.querySelector("button:not([type=button])");
    // empty optional fields are not sent
    const data = Object.fromEntries([...new FormData(form)].filter(([, value]) => value.trim() !== ""));
    error.textContent = "";
    submit.disabled = true;
    try {
        await (form.id === "arrival-form" ? registerArrival(data) : api(form.dataset.path, "POST", data));
        form.reset();
        form.closest("dialog").close();
        byId("vehicle-filter").value = ""; // or a new vehicle could stay hidden
        await run(async () => {
            await refresh();
            showMessage(form.dataset.done);
        });
    } catch (e) {
        error.textContent = e.message;
    } finally {
        submit.disabled = false;
    }
});

byId("history-form").onsubmit = event => {
    event.preventDefault();
    const field = event.target.licensePlate;
    if (!field.value.trim()) {
        field.focus();
        return;
    }
    run(async () => {
        await showHistory(field.value);
        event.target.reset();
    });
};
// the list changes while typing; the button and Enter leave the field, which closes the keyboard of a phone
byId("vehicle-filter").oninput = renderVehicles;
byId("filter-form").onsubmit = event => {
    event.preventDefault();
    const field = byId("vehicle-filter");
    if (field.value.trim()) field.blur();
    else field.focus();
};
byId("day").max = isoDay.format(new Date());
byId("day").onchange = () => run(loadBoard);
// the calendar opens from the whole field, not only from its small icon
byId("day").onclick = () => byId("day").showPicker?.();
byId("now").onclick = () => {
    byId("day").value = "";
    run(loadBoard);
};
addEventListener("hashchange", showView);

showView();
run(refresh);
