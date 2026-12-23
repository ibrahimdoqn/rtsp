"use strict";

const TEXT = {
  tr: {
    tv: "TV", cameras: "Kameralar", status: "Durum", settings: "Ayarlar",
    add: "Kamera ekle", edit: "Düzenle", remove: "Sil", copy: "Kopyala", disable: "Kapat", enable: "Aç",
    up: "Yukarı taşı", down: "Aşağı taşı", drag: "Sıralamak için sürükleyin; klavyede Alt + yön tuşu",
    empty: "Henüz kamera yok.", disabled: "Kapalı", notShown: "Ekranda değil",
    PLAYING: "Oynuyor", CONNECTING: "Bağlanıyor", WAITING: "Yeniden denenecek",
    confirmDelete: "“{0}” silinsin mi?", deleted: "Kamera silindi.", undo: "Geri al",
    name: "Ad", mainUrl: "Ana akış adresi", subUrl: "Alt akış adresi (isteğe bağlı)", username: "Kullanıcı adı",
    camPassword: "Şifre", keep: "Kayıtlı şifre korunur", clearPassword: "Kayıtlı şifreyi sil",
    transport: "Taşıma", AUTO: "Otomatik", TCP: "TCP", UDP: "UDP",
    latency: "Gecikme", LOW: "Düşük gecikme", BALANCED: "Dengeli", STABLE: "Kararlı",
    audio: "Sesi aç (yalnızca tam ekranda)", enabled: "Kamera açık",
    gridStream: "Izgarada", fullStream: "Tam ekranda", MAIN: "Ana akış", SUB: "Alt akış",
    test: "Ana akışı test et", testSub: "Alt akışı test et", testing: "Deneniyor…", save: "Kaydet", cancel: "Vazgeç",
    testOk: "Bağlantı tamam", sound: "ses var",
    notDecodable: "Bu cihaz bu çözünürlüğü donanımla çözemeyebilir. Alt akış kullanmayı deneyin.",
    layout: "Düzen", SINGLE: "Tek kamera", DUAL: "2'li", QUAD: "4'lü", ONE_PLUS_THREE: "1 büyük + 3 küçük",
    rotate: "Kameralar arasında sırayla gez", seconds: "Süre (saniye)", showNames: "TV'de kamera adlarını göster",
    pick: "Kameraya geç", onTv: "TV'de şu an", wall: "Duvara dön", tvHint: "Tam ekran için bir kameraya dokunun.", tvClosed: "Duvar şu an TV'de açık değil.",
    openTv: "Duvarı TV'de aç", prevPage: "Önceki", nextPage: "Sonraki", page: "Sayfa {0} / {1}", view: "Görünüm",
    version: "Sürüm", duration: "{0} gün {1} sa {2} dk", backupTitle: "Yedekleme", uptime: "Çalışma süresi", memory: "Uygulama belleği", freeMemory: "Boş bellek",
    temperature: "Sıcaklık", display: "Ekran çıkışı", unknown: "Bilinmiyor",
    stream: "Yayın", reconnects: "Yeniden bağlanma", dropped: "Düşen kare", decoder: "Çözücü", software: "yazılım",
    logs: "Günlükleri indir", language: "Dil", port: "Port", autostart: "Kutu açılınca başlat",
    saved: "Kaydedildi.", portMoved: "Port değişti. Yeni adres: {0}",
    backup: "Yedek al", restore: "Geri yükle", backupNote: "Kamera listesi ve ayarlar yedeklenir; kamera şifreleri dosyaya yazılmaz.",
    file: "Yedek dosyası", restoreConfirm: "Mevcut kamera listesi yedektekiyle değiştirilsin mi?", restored: "Yedek geri yüklendi.",
    safeMode: "Uygulama art arda kapandığı için yayınlar açılmadı (güvenli mod). Sorunlu kamerayı kapatıp yayınları yeniden başlatın.",
    resume: "Yayınları başlat",
    noOverlay: "“Diğer uygulamaların üzerinde göster” izni yok: kutu açılınca ekran kendiliğinden gelmeyebilir.",
    offline: "Kutuya ulaşılamıyor.",
    err: {
      UNREACHABLE: "Kameraya ulaşılamıyor", AUTH: "Kullanıcı adı veya şifre yanlış", UNSUPPORTED: "Bu yayın çözülemiyor",
      NOT_FOUND: "Kamerada bu yayın yolu yok", FROZEN: "Görüntü dondu", BAD_ADDRESS: "Adres geçersiz",
      bad_file: "Bu dosya geçerli bir Nöbet yedeği değil.",
      name: "Kameraya 1-60 karakterlik bir ad verin.", main_url: "Ana akış adresi rtsp:// ile başlayan geçerli bir adres olmalı.",
      sub_url: "Alt akış adresi geçersiz.", password_needed: "Kamera adresi değişti: şifreyi yeniden yazın.", username: "Kullanıcı adında ':' olamaz.", port: "Port 1024-65535 arasında olmalı.",
      too_many: "Daha fazla kamera eklenemez.", no_overlay: "Duvarı uzaktan açmak için “üzerinde göster” izni gerekli (kılavuza bakın).", other: "İşlem yapılamadı ({0}).",
    },
  },
  en: {
    tv: "TV", cameras: "Cameras", status: "Status", settings: "Settings",
    add: "Add camera", edit: "Edit", remove: "Delete", copy: "Duplicate", disable: "Turn off", enable: "Turn on",
    up: "Move up", down: "Move down", drag: "Drag to reorder; Alt + arrow keys on a keyboard",
    empty: "No cameras yet.", disabled: "Off", notShown: "Not on screen",
    PLAYING: "Playing", CONNECTING: "Connecting", WAITING: "Retrying soon",
    confirmDelete: "Delete “{0}”?", deleted: "Camera deleted.", undo: "Undo",
    name: "Name", mainUrl: "Main stream address", subUrl: "Sub stream address (optional)", username: "User name",
    camPassword: "Password", keep: "Saved password is kept", clearPassword: "Remove saved password",
    transport: "Transport", AUTO: "Automatic", TCP: "TCP", UDP: "UDP",
    latency: "Latency", LOW: "Low latency", BALANCED: "Balanced", STABLE: "Stable",
    audio: "Play audio (full screen only)", enabled: "Camera on",
    gridStream: "In grid", fullStream: "In full screen", MAIN: "Main stream", SUB: "Sub stream",
    test: "Test main stream", testSub: "Test sub stream", testing: "Testing…", save: "Save", cancel: "Cancel",
    testOk: "Connection OK", sound: "has audio",
    notDecodable: "This device may not decode this resolution in hardware. Try the sub stream.",
    layout: "Layout", SINGLE: "Single camera", DUAL: "2-up", QUAD: "4-up", ONE_PLUS_THREE: "1 large + 3 small",
    rotate: "Cycle through cameras", seconds: "Interval (seconds)", showNames: "Show camera names on TV",
    pick: "Jump to camera", onTv: "On the TV now", wall: "Back to wall", tvHint: "Tap a camera to show it full screen.", tvClosed: "The wall is not open on the TV.",
    openTv: "Open the wall on the TV", prevPage: "Previous", nextPage: "Next", page: "Page {0} / {1}", view: "View",
    version: "Version", duration: "{0} d {1} h {2} min", backupTitle: "Backup", uptime: "Uptime", memory: "App memory", freeMemory: "Free memory",
    temperature: "Temperature", display: "Display output", unknown: "Unknown",
    stream: "Stream", reconnects: "Reconnects", dropped: "Dropped frames", decoder: "Decoder", software: "software",
    logs: "Download logs", language: "Language", port: "Port", autostart: "Start when the box boots",
    saved: "Saved.", portMoved: "Port changed. New address: {0}",
    backup: "Back up", restore: "Restore", backupNote: "Cameras and settings are saved; camera passwords are not written to the file.",
    file: "Backup file", restoreConfirm: "Replace the current camera list with the backup?", restored: "Backup restored.",
    safeMode: "The app closed repeatedly, so streams were not started (safe mode). Turn off the faulty camera, then start the streams.",
    resume: "Start streams",
    noOverlay: "“Display over other apps” is not granted: the screen may not appear by itself after boot.",
    offline: "Cannot reach the box.",
    err: {
      UNREACHABLE: "Camera unreachable", AUTH: "Wrong user name or password", UNSUPPORTED: "This stream cannot be decoded",
      NOT_FOUND: "No such stream path on the camera", FROZEN: "Picture froze", BAD_ADDRESS: "Invalid address",
      bad_file: "This is not a valid Nöbet backup.",
      name: "Give the camera a name of 1-60 characters.", main_url: "The main stream address must be a valid rtsp:// address.",
      sub_url: "The sub stream address is invalid.", password_needed: "The camera address changed: type the password again.", username: "The user name cannot contain ':'.", port: "Port must be 1024-65535.",
      too_many: "No more cameras can be added.", no_overlay: "Opening the wall remotely needs the 'display over other apps' permission (see the guide).", other: "Could not complete ({0}).",
    },
  },
};

let lang = "tr", tab = "tv", config = null, status = { cameras: {}, tv: null, system: null }, events = null;
let editing = null; // düzenlenen kamera: null | {} (yeni) | kamera
let liveUpdaters = [];

const t = (key, ...args) => (TEXT[lang][key] ?? key).replace(/\{(\d)\}/g, (_, i) => args[i]);
const errorText = (code, ...args) => (TEXT[lang].err[code] ?? TEXT[lang].err.other).replace("{0}", args[0] ?? code);
const main = document.getElementById("main");

/** Güvenli DOM kurucu: metinler hiçbir zaman HTML olarak yorumlanmaz. */
function el(tag, props = {}, ...children) {
  const node = document.createElement(tag);
  for (const [key, value] of Object.entries(props)) {
    if (value === undefined || value === null || value === false) continue;
    if (key.startsWith("on")) node.addEventListener(key.slice(2), value);
    else if (key === "class") node.className = value;
    else if (key in node && typeof value !== "string") node[key] = value;
    else node.setAttribute(key, value === true ? "" : value);
  }
  node.append(...children.flat().filter((c) => c !== null && c !== undefined && c !== false));
  return node;
}

async function api(method, path, body) {
  let response;
  try {
    response = await fetch("/api/" + path, {
      method,
      headers: method === "GET" ? {} : { "X-Nobet": "1", "Content-Type": "application/json" },
      body: body === undefined ? undefined : JSON.stringify(body),
    });
  } catch (e) {
    toast(t("offline"));
    throw e;
  }
  const data = await response.json().catch(() => ({}));
  if (!response.ok) {
    const error = new Error(data.error);
    error.text = errorText(data.error);
    throw error;
  }
  return data;
}

let toastTimer;
function toast(message, action) {
  const box = document.getElementById("toast");
  box.replaceChildren(message, ...(action ? [el("button", { onclick: () => { box.hidden = true; action.run(); } }, action.label)] : []));
  box.hidden = false;
  clearTimeout(toastTimer);
  toastTimer = setTimeout(() => { box.hidden = true; }, action ? 7000 : 3500);
}

/** İsteği çalıştırır; hatayı kullanıcıya gösterir. */
async function run(task) {
  try { await task(); } catch (e) { if (e.text) toast(e.text); else console.error(e); }
}

async function start() {
  if (events) { events.close(); events = null; }
  await reload();
  status = await api("GET", "status");
  events = new EventSource("/api/events");
  events.onmessage = (e) => { status = JSON.parse(e.data); updateLive(); };
  updateLive();
}

async function reload() {
  config = await api("GET", "config");
  lang = TEXT[config.settings.language] ? config.settings.language : "tr";
  document.documentElement.lang = lang;
  render();
}

function render() {
  liveUpdaters = [];
  const tabs = document.getElementById("tabs");
  tabs.replaceChildren(...["tv", "cameras", "status", "settings"].map((name) =>
    el("button", { class: "ghost", "aria-current": tab === name ? "page" : undefined, onclick: () => { tab = name; editing = null; render(); updateLive(); } }, t(name))));
  const views = { cameras: editing ? cameraForm : cameraList, tv: tvView, status: statusView, settings: settingsView };
  main.replaceChildren(...[views[tab]()].flat());
}

function updateLive() {
  const banner = document.getElementById("banner");
  const system = status.system;
  if (system && system.safeMode) {
    banner.replaceChildren(t("safeMode") + " ", el("button", { onclick: () => run(() => api("POST", "safe-mode/clear")) }, t("resume")));
  } else if (system && !system.overlayAllowed) {
    banner.replaceChildren(t("noOverlay"));
  }
  banner.hidden = !system || (!system.safeMode && system.overlayAllowed);
  liveUpdaters.forEach((f) => f());
}

function describe(s) {
  if (!s || !s.width) return "";
  return `${s.width}x${s.height} ${s.codec}${s.fps ? `, ${Math.round(s.fps * 10) / 10} fps` : ""}`;
}

function cameraList() {
  const list = config.cameras.map(cameraCard);
  return [
    el("div", { class: "row" }, el("h1", { class: "grow" }, t("cameras")),
      el("button", { class: "primary", onclick: () => { editing = {}; render(); } }, t("add"))),
    list.length ? list : el("p", { class: "muted" }, t("empty")),
  ].flat();
}

async function saveOrder(ids) {
  await run(async () => { await api("PUT", "order", { ids }); await reload(); });
}

function moveCamera(id, delta, focusSelector) {
  const ids = config.cameras.map((c) => c.id);
  const from = ids.indexOf(id), to = from + delta;
  if (to < 0 || to >= ids.length) return;
  ids.splice(to, 0, ids.splice(from, 1)[0]);
  saveOrder(ids).then(() => document.querySelector(`[data-id="${id}"] ${focusSelector}`)?.focus());
}

let dragged = null;
function cameraCard(camera) {
  const dot = el("span", { class: "dot" });
  const state = el("span", { class: "muted" });
  const detail = el("p", { class: "muted" });
  const card = el("div", { class: "card" + (camera.enabled ? "" : " off"), "data-id": camera.id },
    el("div", { class: "row" },
      el("span", { class: "handle", tabindex: "0", title: t("drag"), "aria-label": t("drag"), draggable: "true",
        onkeydown: (e) => {
          if (!e.altKey || (e.key !== "ArrowUp" && e.key !== "ArrowDown")) return;
          e.preventDefault();
          moveCamera(camera.id, e.key === "ArrowUp" ? -1 : 1, ".handle");
        },
        ondragstart: (e) => { dragged = camera.id; e.dataTransfer.effectAllowed = "move"; e.dataTransfer.setData("text/plain", camera.id); card.classList.add("dragging"); },
        ondragend: () => { dragged = null; card.classList.remove("dragging"); } }, "⠿"),
      dot, el("h2", {}, camera.name), el("span", { class: "grow" }, state),
      el("button", { "aria-label": t("up"), title: t("up"), onclick: () => moveCamera(camera.id, -1, "button") }, "↑"),
      el("button", { "aria-label": t("down"), title: t("down"), onclick: () => moveCamera(camera.id, 1, "button") }, "↓")),
    el("p", { class: "muted url" }, camera.mainUrl),
    detail,
    el("div", { class: "row" },
      el("button", { onclick: () => { editing = camera; render(); } }, t("edit")),
      el("button", { onclick: () => run(async () => { await api("PUT", "cameras/" + camera.id, { ...camera, enabled: !camera.enabled }); await reload(); }) }, t(camera.enabled ? "disable" : "enable")),
      el("button", { onclick: () => run(async () => { await api("POST", `cameras/${camera.id}/duplicate`); await reload(); }) }, t("copy")),
      el("button", { class: "danger", onclick: () => removeCamera(camera) }, t("remove"))));
  card.addEventListener("dragover", (e) => { if (dragged) e.preventDefault(); });
  card.addEventListener("drop", (e) => {
    e.preventDefault();
    if (!dragged || dragged === camera.id) return;
    const ids = config.cameras.map((c) => c.id);
    const to = ids.indexOf(camera.id);
    ids.splice(to, 0, ids.splice(ids.indexOf(dragged), 1)[0]);
    saveOrder(ids);
  });
  liveUpdaters.push(() => {
    const s = status.cameras[camera.id];
    dot.className = "dot " + (s && camera.enabled ? s.state : "");
    state.textContent = !camera.enabled ? t("disabled") : s ? t(s.state) : t("notShown");
    const parts = [describe(s)];
    if (s && s.error) parts.push(errorText(s.error) + (s.detail ? ` — ${s.detail}` : ""));
    detail.textContent = parts.filter(Boolean).join(" · ");
    detail.className = s && s.error ? "error" : "muted";
  });
  return card;
}

function removeCamera(camera) {
  if (!confirm(t("confirmDelete", camera.name))) return;
  run(async () => {
    await api("DELETE", "cameras/" + camera.id);
    await reload();
    toast(t("deleted"), { label: t("undo"), run: () => run(async () => { await api("POST", `cameras/${camera.id}/restore`); await reload(); }) });
  });
}

function select(values, current) {
  return el("select", {}, values.map((v) => el("option", { value: v, selected: v === current }, t(v))));
}

function cameraForm() {
  const c = editing;
  const isNew = !c.id;
  const f = {
    name: el("input", { value: c.name || "", maxlength: "60", required: true }),
    mainUrl: el("input", { value: c.mainUrl || "", placeholder: "rtsp://192.168.1.20:554/…", required: true, autocomplete: "off", spellcheck: "false" }),
    subUrl: el("input", { value: c.subUrl || "", autocomplete: "off", spellcheck: "false" }),
    username: el("input", { value: c.username || "", autocomplete: "off" }),
    password: el("input", { type: "password", autocomplete: "new-password", placeholder: c.sifreVar ? t("keep") : "" }),
    clearPassword: el("input", { type: "checkbox" }),
    transport: select(["TCP", "AUTO", "UDP"], c.transport || "TCP"),
    latency: select(["LOW", "BALANCED", "STABLE"], c.latency || "BALANCED"),
    gridStream: select(["SUB", "MAIN"], c.gridStream || "SUB"),
    fullStream: select(["MAIN", "SUB"], c.fullStream || "MAIN"),
    audio: el("input", { type: "checkbox", checked: !!c.audio }),
    enabled: el("input", { type: "checkbox", checked: c.enabled !== false }),
  };
  const values = () => ({
    id: c.id, name: f.name.value, mainUrl: f.mainUrl.value, subUrl: f.subUrl.value, username: f.username.value,
    password: f.password.value, clearPassword: f.clearPassword.checked, transport: f.transport.value,
    latency: f.latency.value, gridStream: f.gridStream.value, fullStream: f.fullStream.value,
    audio: f.audio.checked, enabled: f.enabled.checked,
  });
  const result = el("p", { role: "status" });
  const test = (field) => async () => {
    result.className = "muted";
    result.textContent = t("testing");
    try {
      const v = values();
      const { result: r, decodable } = await api("POST", "test", { ...v, mainUrl: v[field] });
      if (!r.ok) {
        result.className = "error";
        result.textContent = errorText(r.error) + (r.detail ? ` — ${r.detail}` : "");
      } else {
        result.className = decodable ? "ok" : "error";
        result.textContent = [t("testOk"), describe(r), r.audio ? t("sound") : "", decodable ? "" : t("notDecodable")].filter(Boolean).join(" · ");
      }
    } catch (e) {
      result.className = "error";
      result.textContent = e.text || t("offline");
    }
  };
  const close = () => { editing = null; render(); updateLive(); };
  const form = el("form", { class: "card" },
    el("h1", {}, t(isNew ? "add" : "edit")),
    el("label", {}, t("name"), f.name),
    el("label", {}, t("mainUrl"), f.mainUrl),
    el("label", {}, t("subUrl"), f.subUrl),
    el("div", { class: "grid2" },
      el("label", {}, t("username"), f.username),
      el("label", {}, t("camPassword"), f.password),
      el("label", {}, t("transport"), f.transport),
      el("label", {}, t("latency"), f.latency),
      el("label", {}, t("gridStream"), f.gridStream),
      el("label", {}, t("fullStream"), f.fullStream)),
    c.sifreVar && el("label", { class: "check" }, f.clearPassword, t("clearPassword")),
    el("label", { class: "check" }, f.audio, t("audio")),
    el("label", { class: "check" }, f.enabled, t("enabled")),
    el("div", { class: "row" },
      el("button", { type: "button", onclick: test("mainUrl") }, t("test")),
      el("button", { type: "button", onclick: test("subUrl") }, t("testSub"))),
    result,
    el("div", { class: "row" },
      el("button", { class: "primary" }, t("save")),
      el("button", { type: "button", onclick: close }, t("cancel"))));
  form.addEventListener("submit", (e) => {
    e.preventDefault();
    run(async () => {
      await api(isNew ? "POST" : "PUT", isNew ? "cameras" : "cameras/" + c.id, values());
      editing = null;
      await reload();
      updateLive();
      toast(t("saved"));
    });
  });
  return form;
}

const SLOTS = { SINGLE: 1, DUAL: 2, QUAD: 4, ONE_PLUS_THREE: 4 };

const view = (action, id) => run(() => api("POST", "view", { action, id }));

function tvView() {
  const s = config.screen;
  const byId = new Map(config.cameras.map((c) => [c.id, c]));

  // Canlı bölüm: TV'nin o an gösterdiği kutucuklar.
  const preview = el("div", { class: "preview" });
  const note = el("p", { class: "muted" });
  const pageLabel = el("span", { class: "muted" });
  const prev = el("button", { onclick: () => view("PREVIOUS") }, "‹ " + t("prevPage"));
  const next = el("button", { onclick: () => view("NEXT") }, t("nextPage") + " ›");
  const wall = el("button", { class: "primary", onclick: () => view("WALL") }, t("wall"));
  const open = el("button", { class: "primary", onclick: () => run(() => api("POST", "tv/open")) }, t("openTv"));
  let drawn = "";

  // Tek dokunuşla istenen kameraya geçiş; TV kapalıysa önce açılır.
  const jump = (camera) => run(async () => {
    if (!status.tv?.foreground) await api("POST", "tv/open");
    await api("POST", "view", { action: "FULLSCREEN", id: camera.id });
  });
  const picks = config.cameras.filter((c) => c.enabled).map((camera) =>
    el("button", { class: "pick", "data-pick": camera.id, onclick: () => jump(camera) }, camera.name));
  const picker = el("div", { class: "picks", role: "group", "aria-label": t("pick") }, picks);
  picker.hidden = picks.length < 2;

  const tile = (camera) => {
    if (!camera) return el("div", { class: "tile empty" }, "—");
    const s = status.cameras[camera.id];
    const problem = s && s.error && s.state !== "PLAYING";
    return el("button", { class: "tile", "data-id": camera.id, onclick: () => view(status.tv?.fullscreen ? "WALL" : "FULLSCREEN", camera.id) },
      el("span", { class: "tile-name" }, el("span", { class: "dot " + (s ? s.state : "") }), camera.name),
      el("span", { class: problem ? "tile-info error" : "tile-info" }, problem ? errorText(s.error) : describe(s) || (s ? t(s.state) : "")));
  };

  liveUpdaters.push(() => {
    const tv = status.tv;
    const enabled = config.cameras.filter((c) => c.enabled);
    const live = tv && tv.foreground;
    const layout = live ? (tv.fullscreen ? "SINGLE" : tv.layout) : s.layout;
    const ids = live ? (tv.fullscreen ? [tv.fullscreen] : tv.visible) : enabled.slice(0, SLOTS[s.layout]).map((c) => c.id);
    const key = JSON.stringify([layout, ids, ids.map((id) => status.cameras[id] && [status.cameras[id].state, status.cameras[id].error, describe(status.cameras[id])])]);
    // Odak kaybolmasın diye yalnızca değişince yeniden çizilir.
    if (key !== drawn) {
      drawn = key;
      const focused = document.activeElement?.closest?.(".preview [data-id]")?.dataset.id;
      preview.className = "preview " + layout;
      preview.replaceChildren(...Array.from({ length: SLOTS[layout] }, (_, i) => tile(byId.get(ids[i]))));
      if (focused) preview.querySelector(`[data-id="${focused}"]`)?.focus();
    }
    for (const button of picks) {
      const id = button.dataset.pick;
      const shown = live && (tv.fullscreen ? tv.fullscreen === id : tv.layout === "SINGLE" && tv.visible[0] === id);
      button.setAttribute("aria-pressed", String(!!shown));
    }
    note.textContent = live ? (tv.fullscreen ? "" : t("tvHint")) : t("tvClosed");
    const paged = live && !tv.fullscreen && tv.pageCount > 1;
    const stepping = live && tv.fullscreen && enabled.length > 1;
    prev.hidden = next.hidden = !(paged || stepping);
    pageLabel.textContent = paged ? t("page", tv.page + 1, tv.pageCount) : "";
    wall.hidden = !(live && tv.fullscreen);
    open.hidden = !!live;
  });

  const rotate = el("input", { type: "checkbox", checked: s.rotationEnabled });
  const seconds = el("input", { type: "number", min: "5", max: "3600", value: String(s.rotationSeconds) });
  const names = el("input", { type: "checkbox", checked: s.showNames });
  const layouts = el("div", { class: "segments", role: "group", "aria-label": t("layout") });
  let layout = s.layout;
  const save = () => run(async () => {
    await api("PUT", "screen", { layout, rotationEnabled: rotate.checked, rotationSeconds: Number(seconds.value) || 15, showNames: names.checked });
    await reload();
    updateLive();
    toast(t("saved"));
  });
  layouts.append(...Object.keys(SLOTS).map((name) => el("button", { type: "button", class: "segment", "aria-pressed": String(name === s.layout),
    onclick: () => { layout = name; save(); } },
    el("span", { class: "icon " + name, "aria-hidden": "true" }, Array.from({ length: SLOTS[name] }, () => el("i"))), t(name))));
  [rotate, seconds, names].forEach((input) => input.addEventListener("change", save));

  return [
    el("section", { class: "card" }, el("h2", {}, t("onTv")), picker, preview, note,
      el("div", { class: "row" }, prev, pageLabel, next, wall, open)),
    el("section", { class: "card" }, el("h2", {}, t("view")), layouts,
      el("label", { class: "check" }, rotate, t("rotate")),
      el("label", {}, t("seconds"), seconds),
      el("label", { class: "check" }, names, t("showNames"))),
  ];
}

function statusView() {
  const info = el("table");
  const table = el("table");
  liveUpdaters.push(() => {
    const s = status.system;
    if (!s) return;
    const up = s.uptimeSeconds;
    const rows = [
      [t("version"), s.version],
      [t("uptime"), t("duration", Math.floor(up / 86400), Math.floor(up / 3600) % 24, Math.floor(up / 60) % 60)],
      [t("memory"), `${s.appMemoryMb} MB`], [t("freeMemory"), `${s.freeMemoryMb} MB`],
      [t("temperature"), s.temperature == null ? t("unknown") : `${s.temperature.toFixed(1)} °C`],
      [t("display"), s.screen || t("unknown")],
    ];
    info.replaceChildren(...rows.map(([k, v]) => el("tr", {}, el("th", {}, k), el("td", {}, v))));
    table.replaceChildren(
      el("tr", {}, [t("name"), t("stream"), t("reconnects"), t("dropped"), t("decoder")].map((h) => el("th", {}, h))),
      ...config.cameras.map((c) => {
        const k = status.cameras[c.id];
        return el("tr", {}, el("td", {}, c.name),
          el("td", {}, k ? `${t(k.stream)}: ${describe(k) || (k.error ? errorText(k.error) : t(k.state))}` : t("notShown")),
          el("td", {}, k ? String(k.reconnects) : "—"), el("td", {}, k ? String(k.dropped) : "—"),
          el("td", {}, k && k.decoder ? k.decoder + (k.software ? ` (${t("software")})` : "") : "—"));
      }));
  });
  return [
    el("div", { class: "card scroll" }, info),
    el("div", { class: "card scroll" }, table),
    el("div", { class: "row" }, el("a", { class: "button", href: "/api/logs", download: "nobet-gunluk.txt" }, t("logs"))),
  ];
}

function settingsView() {
  const s = config.settings;
  const language = el("select", {}, [["tr", "Türkçe"], ["en", "English"]].map(([v, n]) => el("option", { value: v, selected: v === s.language }, n)));
  const port = el("input", { type: "number", min: "1024", max: "65535", value: String(s.port) });
  const autostart = el("input", { type: "checkbox", checked: s.autostart });
  const general = el("form", { class: "card" }, el("h2", {}, t("settings")),
    el("label", {}, t("language"), language), el("label", {}, t("port"), port),
    el("label", { class: "check" }, autostart, t("autostart")),
    el("div", { class: "row" }, el("button", { class: "primary" }, t("save"))));
  general.addEventListener("submit", (e) => {
    e.preventDefault();
    run(async () => {
      const newPort = Number(port.value);
      await api("PUT", "settings", { language: language.value, port: newPort, autostart: autostart.checked });
      if (newPort !== s.port) {
        const url = `http://${location.hostname}:${newPort}`;
        toast(t("portMoved", url));
        setTimeout(() => { location.href = url; }, 2500);
      } else {
        await reload();
        toast(t("saved"));
      }
    });
  });

  const file = el("input", { type: "file", accept: "application/json,.json" });
  const backup = el("div", { class: "card" }, el("h2", {}, t("backupTitle")),
    el("p", { class: "muted" }, t("backupNote")),
    el("div", { class: "row" }, el("button", { onclick: () => run(async () => {
      const data = await api("POST", "backup", {});
      const link = el("a", { href: URL.createObjectURL(new Blob([JSON.stringify(data, null, 2)], { type: "application/json" })), download: "nobet-yedek.json" });
      link.click();
      URL.revokeObjectURL(link.href);
    }) }, t("backup"))),
    el("label", {}, t("file"), file),
    el("div", { class: "row" }, el("button", { onclick: () => run(async () => {
      if (!file.files[0] || !confirm(t("restoreConfirm"))) return;
      await api("POST", "restore", { data: await file.files[0].text() });
      await reload();
      toast(t("restored"));
    }) }, t("restore"))));
  return [general, backup];
}

run(start);
