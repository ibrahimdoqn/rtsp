"use strict";

const TEXT = {
  tr: {
    allCameras: "Tüm kameralar", ptz: "Kamerayı çevir", ptzPad: "Yön tekerleği: basılı tutup sürükleyin; klavyede ok tuşları", opticalZoom: "Optik zoom", speed: "Hız", slow: "Yavaş", medium: "Orta", fast: "Hızlı", network: "Ağ", download2: "Anlık indirme", upload2: "Anlık yükleme", rxTotal: "Toplam gelen", txTotal: "Toplam giden", appShare: "Nöbet: {0}", connection: "Bağlantı", wifi: "Wi-Fi", ethernet: "Kablolu", otherNet: "Diğer", noNet: "Bağlantı yok", signal: "Wi-Fi sinyali", good: "iyi", fair: "orta", weak: "zayıf", linkSpeed: "Bağlantı hızı", ipAddress: "IP adresi", processor: "İşlemci", cpuTotal: "Toplam kullanım", cpuApp: "Nöbet kullanımı", cpuClock: "Çekirdek hızları", bootTime: "Kutunun açık kalma süresi", storage: "Boş depolama", sinceBoot: "Toplamlar kutu açıldığından beri sayılır.", presets: "Kayıtlı konumlar", savePreset: "Konumu kaydet", presetName: "Bu konuma bir ad verin:", noPresets: "Henüz kayıtlı konum yok.", onvif: "ONVIF (PTZ)", onvifHost: "ONVIF IP adresi", onvifNote: "Bu kameranın PTZ komutları buraya gider. Boş bırakılırsa PTZ kapalıdır.", ptzProfile: "PTZ profili", connect: "Bağlan", noPtzFound: "Aygıtta PTZ profili yok.", connecting: "Bağlanılıyor…", connected: "Bağlandı: {0} PTZ profili.", noPtz: "PTZ yok", savedProfile: "Kayıtlı ({0})", reloadStreams: "Akışları yenile", reloadingStreams: "Akışlar yenileniyor…", maxZoom: "En fazla zoom", liveElsewhere: "Akış başka bir cihazda oynatılıyor.", watchHere: "Burada izle", mapHint: "Bir kameraya dokunun: TV onu tam ekran gösterir.", tapZoom: "Açmak için dokunun", pickOne: "Bir kamera seçin.", tvOn: "TV bağlı", tvOff: "TV kapalı",
    zoomArea: "Zoom alanı", zoomIn: "Yakınlaştır", zoomOut: "Uzaklaştır", reset: "Sıfırla", camera: "Kamera",
    zoomHintTouch: "İki parmakla yakınlaştırın · Parmağınızla kaydırın · Çift dokunuş: tam görüntü.", zoomHint: "Fare tekerleği: imlecin olduğu yeri büyütür · Sürükle: kaydır · Sağ tık: tam görüntü.",
    liveStarting: "Canlı önizleme açılıyor…", liveWaiting: "Önizleme, TV görüntüyü açınca başlar.", liveFailed: "Canlı önizleme alınamadı, yeniden deneniyor.",
    liveUnsupported: "Bu tarayıcı bu yayını oynatamıyor.",
    general: "Genel", streams: "Yayınlar", advanced: "Gelişmiş", testHint: "Bağlantıyı deneyin: çözünürlük, kodek ve fps gösterilir.",
    box: "Kutu", logsNote: "Şifreler gizlenir.", download: "İndir", logsTitle: "Günlükler", chooseFile: "Dosya seç", optional: "isteğe bağlı",
    prevCam: "Önceki kamera", nextCam: "Sonraki kamera",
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
    version: "Sürüm", experimental: "Deneysel", playback: "Oynatma yöntemi", playbacks: { IMMEDIATE: "Hemen göster", CATCH_UP: "Hızlanıp yetiş", VLC_LOWEST: "En düşük gecikme", VLC: "Akıcı" }, engine: "Oynatıcı", playbackNote: "Gecikme veya takılma olursa diğerini deneyin.", composite: "Izgara GPU Çizimi", gridSize: "Çizim çözünürlüğü", gridSizeNote: "Yüksek değer kutuyu daha çok ısıtır.", gridMethod: "Yüzey türü", gridMethods: ["Normal", "Saydamlıksız"], gridMethodNote: "Allwinner kutuda 1440p yalnızca saydamlıksız düzgün görünür.", gridFps: "Kare hızı", gridFpsNote: "Kutu ısınıyorsa düşürün.", screenRate: "Native", compositeNote: "4'lü ızgarada dört görüntü GPU ile tek yüzeyde çizilir.", duration: "{0} gün {1} sa", hours: "{0} sa {1} dk", minutes: "{0} dk", backupTitle: "Yedekleme", uptime: "Çalışma süresi", memory: "Uygulama belleği", freeMemory: "Boş bellek",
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
      onvif_password_needed: "ONVIF adresi değişti: ONVIF şifresini yeniden yazın.", onvif_auth: "ONVIF kullanıcı adı veya şifresi yanlış.", onvif_unreachable: "ONVIF aygıtına ulaşılamıyor: IP ve portu kontrol edin.", onvif_failed: "ONVIF aygıtı komutu kabul etmedi (ayrıntı günlükte).", onvif_host: "Yerel ağdaki geçerli bir IP adresi ve port yazın.", no_ptz: "Bu kamerada PTZ tanımlı değil.", preset_name: "Konuma bir ad verin.",
      bad_file: "Bu dosya geçerli bir Nöbet yedeği değil.",
      name: "Kameraya 1-60 karakterlik bir ad verin.", main_url: "Ana akış adresi rtsp:// ile başlayan geçerli bir adres olmalı.",
      sub_url: "Alt akış adresi geçersiz.", password_needed: "Adres değişti: şifreyi yeniden yazın.", username: "Kullanıcı adında ':' olamaz.", port: "Port 1024-65535 arasında olmalı.",
      too_many: "Daha fazla kamera eklenemez.", no_overlay: "Duvarı uzaktan açmak için “üzerinde göster” izni gerekli (kılavuza bakın).", other: "İşlem yapılamadı ({0}).",
    },
  },
  en: {
    allCameras: "All cameras", ptz: "Move camera", ptzPad: "Direction wheel: hold and drag; arrow keys on a keyboard", opticalZoom: "Optical zoom", speed: "Speed", slow: "Slow", medium: "Medium", fast: "Fast", network: "Network", download2: "Download now", upload2: "Upload now", rxTotal: "Total received", txTotal: "Total sent", appShare: "Nöbet: {0}", connection: "Connection", wifi: "Wi-Fi", ethernet: "Wired", otherNet: "Other", noNet: "No connection", signal: "Wi-Fi signal", good: "good", fair: "fair", weak: "weak", linkSpeed: "Link speed", ipAddress: "IP address", processor: "Processor", cpuTotal: "Total usage", cpuApp: "Nöbet usage", cpuClock: "Core speeds", bootTime: "Box uptime", storage: "Free storage", sinceBoot: "Totals are counted since the box started.", presets: "Saved positions", savePreset: "Save position", presetName: "Name this position:", noPresets: "No saved positions yet.", onvif: "ONVIF (PTZ)", onvifHost: "ONVIF IP address", onvifNote: "This camera's PTZ commands go here. Leave empty for no PTZ.", ptzProfile: "PTZ profile", connect: "Connect", noPtzFound: "The device has no PTZ profile.", connecting: "Connecting…", connected: "Connected: {0} PTZ profiles.", noPtz: "No PTZ", savedProfile: "Saved ({0})", reloadStreams: "Reload streams", reloadingStreams: "Reloading streams…", maxZoom: "Maximum zoom", liveElsewhere: "The stream is playing on another device.", watchHere: "Watch here", mapHint: "Tap a camera: the TV shows it full screen.", tapZoom: "Tap to open", pickOne: "Pick a camera.", tvOn: "TV connected", tvOff: "TV closed",
    zoomArea: "Zoom area", zoomIn: "Zoom in", zoomOut: "Zoom out", reset: "Reset", camera: "Camera",
    zoomHintTouch: "Pinch to zoom · Drag to pan · Double tap: full picture.", zoomHint: "Mouse wheel: zoom at the pointer · Drag: pan · Right click: full picture.",
    liveStarting: "Starting live preview…", liveWaiting: "The preview starts once the TV shows the picture.", liveFailed: "No live preview, retrying.",
    liveUnsupported: "This browser cannot play this stream.",
    general: "General", streams: "Streams", advanced: "Advanced", testHint: "Try the connection: resolution, codec and fps are shown.",
    box: "Box", logsNote: "Passwords are hidden.", download: "Download", logsTitle: "Logs", chooseFile: "Choose file", optional: "optional",
    prevCam: "Previous camera", nextCam: "Next camera",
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
    version: "Version", experimental: "Experimental", playback: "Playback method", playbacks: { IMMEDIATE: "Show at once", CATCH_UP: "Speed up", VLC_LOWEST: "Lowest delay", VLC: "Smooth" }, engine: "Player", playbackNote: "Try another if there is delay or stutter.", composite: "Grid GPU drawing", gridSize: "Drawing resolution", gridSizeNote: "Higher values heat the box more.", gridMethod: "Surface type", gridMethods: ["Normal", "Opaque"], gridMethodNote: "On Allwinner boxes 1440p only looks right with Opaque.", gridFps: "Frame rate", gridFpsNote: "Lower it if the box runs hot.", screenRate: "Native", compositeNote: "The four pictures of the 2x2 grid are drawn by the GPU on one surface.", duration: "{0} d {1} h", hours: "{0} h {1} min", minutes: "{0} min", backupTitle: "Backup", uptime: "Uptime", memory: "App memory", freeMemory: "Free memory",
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
      onvif_password_needed: "The ONVIF address changed: type the ONVIF password again.", onvif_auth: "Wrong ONVIF user name or password.", onvif_unreachable: "Cannot reach the ONVIF device: check IP and port.", onvif_failed: "The ONVIF device rejected the command (see the log).", onvif_host: "Enter a valid local IP address and port.", no_ptz: "No PTZ profile is selected for this camera.", preset_name: "Give the position a name.",
      bad_file: "This is not a valid Nöbet backup.",
      name: "Give the camera a name of 1-60 characters.", main_url: "The main stream address must be a valid rtsp:// address.",
      sub_url: "The sub stream address is invalid.", password_needed: "The address changed: type the password again.", username: "The user name cannot contain ':'.", port: "Port must be 1024-65535.",
      too_many: "No more cameras can be added.", no_overlay: "Opening the wall remotely needs the 'display over other apps' permission (see the guide).", other: "Could not complete ({0}).",
    },
  },
};

let lang = "tr", tab = "tv", config = null, status = { cameras: {}, tv: null, system: null }, events = null;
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

// Logo ana sayfaya (TV sekmesi) döner; TV'deki görünümü değiştirmez.
document.getElementById("home").addEventListener("click", () => {
  tab = "tv";
  live.claim();
  render();
  updateLive();
  window.scrollTo(0, 0);
});

function render() {
  liveUpdaters = [];
  const tabs = document.getElementById("tabs");
  tabs.replaceChildren(...["tv", "cameras", "status", "settings"].map((name) =>
    el("button", { type: "button", role: "tab", "aria-selected": String(tab === name), onclick: () => { tab = name; if (name === "tv") live.claim(); render(); updateLive(); } }, icon({ tv: "tv", cameras: "cam", status: "test", settings: "gear" }[name] || "tv"), el("span", {}, t(name)))));
  const views = { cameras: cameraList, tv: tvView, status: statusView, settings: settingsView };
  main.replaceChildren(...[views[tab]()].flat());
  if (tab !== "tv") { live.want(null); ptz.stop(); }
}

function updateLive() {
  const banner = document.getElementById("banner");
  const system = status.system;
  const bannerKey = [lang, system?.safeMode, system?.overlayAllowed].join();
  if (bannerKey === banner.dataset.key) {
    // aynı uyarı: düğme yerinde kalsın
  } else if (system && system.safeMode) {
    banner.replaceChildren(t("safeMode") + " ", el("button", { onclick: () => run(() => api("POST", "safe-mode/clear")) }, t("resume")));
  } else if (system && !system.overlayAllowed) {
    banner.replaceChildren(t("noOverlay"));
  }
  banner.dataset.key = bannerKey;
  banner.hidden = !system || (!system.safeMode && system.overlayAllowed);
  const pill = document.getElementById("tvState");
  const on = !!status.tv?.foreground;
  pill.replaceChildren(el("i", { class: "dot " + (on ? "PLAYING" : "") }), t(on ? "tvOn" : "tvOff"));
  liveUpdaters.forEach((f) => f());
}

function describe(s) {
  if (!s || !s.width) return "";
  return `${s.width}x${s.height} ${s.codec}${s.fps ? `, ${Math.round(s.fps * 10) / 10} fps` : ""}`;
}

const ICONS = {
  left: "M15 6l-6 6 6 6", right: "M9 6l6 6-6 6", up: "M6 15l6-6 6 6", down: "M6 9l6 6 6-6", plus: "M12 5v14M5 12h14", minus: "M5 12h14",
  edit: "M4 20h4L19 9l-4-4L4 16zM13 7l4 4", power: "M12 3v9M7 6.5a8 8 0 1 0 10 0", copy: "M9 9h11v11H9zM15 9V4H4v11h5",
  trash: "M4 7h16M9 7V4h6v3M6 7l1 13h10l1-13M10 11v6M14 11v6", refresh: "M20 11a8 8 0 1 0-2 6M20 4v7h-7", test: "M3 12h4l2-6 4 12 2-6h6",
  link: "M10 14l4-4M8 11l-3 3a3.5 3.5 0 0 0 5 5l3-3M16 13l3-3a3.5 3.5 0 0 0-5-5l-3 3", pin: "M12 21s7-6 7-11a7 7 0 0 0-14 0c0 5 7 11 7 11zM12 7v6M9 10h6",
  reset: "M4 12a8 8 0 1 0 2-5M4 4v5h5", grid: "M4 4h7v7H4zM13 4h7v7h-7zM4 13h7v7H4zM13 13h7v7h-7z", tv: "M3 5h18v12H3zM8 21h8M12 17v4",
  cam: "M3 7h12v10H3zM15 11l6-3v8l-6-3", gear: "M4 7h10M18 7h2M14 4v6M4 17h2M10 17h10M10 14v6", download: "M12 4v11M7 11l5 5 5-5M5 20h14",
  upload: "M12 20V9M7 13l5-5 5 5M5 4h14", play: "M7 5l12 7-12 7z", check: "M5 12l5 5 9-10", close: "M6 6l12 12M18 6L6 18",
};
function icon(name) {
  const svg = document.createElementNS("http://www.w3.org/2000/svg", "svg");
  svg.setAttribute("viewBox", "0 0 24 24");
  svg.setAttribute("aria-hidden", "true");
  svg.setAttribute("class", "ic");
  const path = document.createElementNS("http://www.w3.org/2000/svg", "path");
  path.setAttribute("d", ICONS[name]);
  svg.append(path);
  return svg;
}
const tiled = (name, label, onclick) => keyed(button("", onclick, "sm tile"), name, label);
const tiledWide = (name, label, onclick, extra = "") => keyed(button("", onclick, extra), name, label);
const keyed = (node, name, label) => { node.replaceChildren(icon(name), ...(label ? [el("span", {}, label)] : [])); return node; };
function button(label, onclick, extra = "", props = {}) {
  return el("button", { type: "button", class: "btn " + extra, onclick, ...props }, label);
}

function row(label, control, note) {
  return el("div", { class: "row" },
    el("div", { class: "grow" }, el("div", { class: "t" }, label), note && el("div", { class: "s" }, note)), control);
}

function toggle(label, checked) {
  return el("input", { type: "checkbox", class: "sw", checked, "aria-label": label });
}

/** Etiketli giriş satırı. Satırın neresine dokunulursa dokunulsun alan odaklanır ve klavye açılır. */
function field(label, input) {
  return el("div", { class: "row field", onclick: (e) => { if (e.target !== input) input.focus(); } },
    el("label", { class: "k", for: input.id }, label), input);
}

function cameraList() {
  const list = config.cameras.map(cameraRow);
  return [
    el("div", { class: "head" }, el("h1", {}, t("cameras")), keyed(button("", () => cameraForm({}), "fill"), "plus", t("add"))),
    list.length ? el("div", { class: "card" }, list) : el("p", { class: "hint" }, t("empty")),
    list.length > 1 && el("p", { class: "hint" }, t("drag")),
  ].filter(Boolean);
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
function cameraRow(camera) {
  const dot = el("span", { class: "dot" });
  const state = el("div", { class: "s" });
  const item = el("div", { class: "row cam" + (camera.enabled ? "" : " off"), "data-id": camera.id, draggable: "true",
    ondragstart: (e) => { dragged = camera.id; e.dataTransfer.effectAllowed = "move"; e.dataTransfer.setData("text/plain", camera.id); item.classList.add("dragging"); },
    ondragend: () => { dragged = null; item.classList.remove("dragging"); },
    ondragover: (e) => { if (dragged) e.preventDefault(); },
    ondrop: (e) => {
      e.preventDefault();
      if (!dragged || dragged === camera.id) return;
      const ids = config.cameras.map((c) => c.id);
      const to = ids.indexOf(camera.id);
      ids.splice(to, 0, ids.splice(ids.indexOf(dragged), 1)[0]);
      saveOrder(ids);
    } },
    el("span", { class: "num", title: t("drag"), "aria-hidden": "true" }, String(config.cameras.indexOf(camera) + 1)),
    el("div", { class: "grow" }, el("div", { class: "t" }, dot, camera.name), el("div", { class: "s url" }, camera.mainUrl), state),
    el("div", { class: "acts" },
      el("div", { class: "moves" },
        keyed(button("", () => moveCamera(camera.id, -1, ".up"), "sm up only", { "aria-label": t("up"), title: t("up"), disabled: config.cameras[0] === camera }), "up"),
        keyed(button("", () => moveCamera(camera.id, 1, ".down"), "sm down only", { "aria-label": t("down"), title: t("down"), disabled: config.cameras[config.cameras.length - 1] === camera }), "down")),
      keyed(button("", () => cameraForm(camera), "sm tile"), "edit", t("edit")),
      tiled("power", t(camera.enabled ? "disable" : "enable"), () => run(async () => { await api("PUT", "cameras/" + camera.id, { ...camera, enabled: !camera.enabled }); await reload(); updateLive(); })),
      tiled("copy", t("copy"), () => run(async () => { await api("POST", `cameras/${camera.id}/duplicate`); await reload(); updateLive(); })),
      keyed(button("", () => removeCamera(camera), "sm tile red"), "trash", t("remove"))));
  liveUpdaters.push(() => {
    const s = status.cameras[camera.id];
    dot.className = "dot " + (s && camera.enabled ? s.state : "");
    const parts = [!camera.enabled ? t("disabled") : s ? t(s.state) : t("notShown"), describe(s)];
    if (s && s.error) parts.push(errorText(s.error));
    // Teknik ayrıntı ekranı doldurmasın; üzerine gelince görünür ve günlükte yazar.
    state.title = s?.detail || "";
    state.textContent = parts.filter(Boolean).join(" · ");
    state.className = s && s.error ? "s err" : "s";
  });
  return item;
}

function removeCamera(camera) {
  if (!confirm(t("confirmDelete", camera.name))) return;
  run(async () => {
    await api("DELETE", "cameras/" + camera.id);
    await reload();
    updateLive();
    toast(t("deleted"), { label: t("undo"), run: () => run(async () => { await api("POST", `cameras/${camera.id}/restore`); await reload(); updateLive(); }) });
  });
}

function select(values, current) {
  return el("select", {}, values.map((v) => el("option", { value: v, selected: v === current }, t(v))));
}

function cameraForm(c) {
  const isNew = !c.id;
  // Telefon klavyesi adres ve kullanıcı adını büyük harfle başlatmasın veya düzeltmesin.
  const text = (value, props) => el("input", { type: "text", value: value || "", autocomplete: "off", autocorrect: "off", autocapitalize: "none", spellcheck: "false", enterkeyhint: "next", ...props });
  const f = {
    name: text(c.name, { id: "f-name", maxlength: "60", required: true, autocapitalize: "sentences" }),
    mainUrl: text(c.mainUrl, { id: "f-main", inputmode: "url", placeholder: "rtsp://192.168.1.20:554/…", required: true }),
    subUrl: text(c.subUrl, { id: "f-sub", inputmode: "url", placeholder: t("optional") }),
    username: text(c.username, { id: "f-user" }),
    password: el("input", { id: "f-pass", type: "password", enterkeyhint: "done", autocomplete: "new-password", placeholder: c.sifreVar ? t("keep") : "" }),
    clearPassword: toggle(t("clearPassword"), false),
    transport: select(["TCP", "AUTO", "UDP"], c.transport || "TCP"),
    latency: select(["LOW", "BALANCED", "STABLE"], c.latency || "BALANCED"),
    gridStream: select(["SUB", "MAIN"], c.gridStream || "SUB"),
    fullStream: select(["MAIN", "SUB"], c.fullStream || "MAIN"),
    audio: toggle(t("audio"), !!c.audio),
    enabled: toggle(t("enabled"), c.enabled !== false),
    onvifHost: text(c.onvifHost, { id: "f-ohost", inputmode: "url", placeholder: t("optional") }),
    onvifPort: el("input", { id: "f-oport", type: "number", inputmode: "numeric", min: "1", max: "65535", value: String(c.onvifPort || 80) }),
    onvifUser: text(c.onvifUser, { id: "f-ouser" }),
    onvifPassword: el("input", { id: "f-opass", type: "password", enterkeyhint: "done", autocomplete: "new-password", placeholder: c.onvifSifreVar ? t("keep") : "" }),
    ptzProfile: el("select", { "aria-label": t("ptzProfile") }, el("option", { value: c.ptzProfile || "" }, c.ptzProfile ? t("savedProfile", c.ptzProfile) : t("noPtz"))),
  };
  const values = () => ({
    id: c.id, name: f.name.value, mainUrl: f.mainUrl.value, subUrl: f.subUrl.value, username: f.username.value,
    password: f.password.value, clearPassword: f.clearPassword.checked, transport: f.transport.value,
    latency: f.latency.value, gridStream: f.gridStream.value, fullStream: f.fullStream.value,
    audio: f.audio.checked, enabled: f.enabled.checked,
    onvifHost: f.onvifHost.value.trim(), onvifPort: Number(f.onvifPort.value) || 80, onvifUser: f.onvifUser.value,
    onvifPassword: f.onvifPassword.value, ptzProfile: f.ptzProfile.value,
  });
  const result = el("p", { role: "status", class: "hint" });
  const problem = el("p", { role: "alert", class: "hint err" });
  const test = (field) => async () => {
    result.className = "hint";
    result.textContent = t("testing");
    problem.textContent = "";
    try {
      const v = values();
      const { result: r, decodable } = await api("POST", "test", { ...v, mainUrl: v[field] });
      if (!r.ok) {
        result.className = "hint err";
        result.textContent = errorText(r.error) + (r.detail ? ` — ${r.detail}` : "");
      } else {
        result.className = decodable ? "hint good" : "hint err";
        result.textContent = [t("testOk"), describe(r), r.audio ? t("sound") : "", decodable ? "" : t("notDecodable")].filter(Boolean).join(" · ");
      }
    } catch (e) {
      result.className = "hint err";
      result.textContent = e.text || t("offline");
    }
  };
  // ONVIF: bağlanınca aygıtın PTZ profilleri listelenir; ilki seçilir.
  const ptzResult = el("p", { role: "status", class: "hint" });
  let checked = c.ptzProfile ? [c.onvifHost, c.onvifPort, c.onvifUser, ""].join("|") : "";
  const ptzKey = () => [f.onvifHost.value.trim(), Number(f.onvifPort.value) || 80, f.onvifUser.value, f.onvifPassword.value].join("|");
  const connect = async () => {
    ptzResult.className = "hint";
    ptzResult.textContent = t("connecting");
    try {
      const { profiles } = await api("POST", "onvif/test", values());
      const usable = profiles.filter((p) => p.ptz);
      const before = f.ptzProfile.value;
      f.ptzProfile.replaceChildren(el("option", { value: "" }, t("noPtz")), ...usable.map((p) => el("option", { value: p.token }, p.name)));
      f.ptzProfile.value = usable.some((p) => p.token === before) ? before : usable[0]?.token || "";
      checked = ptzKey();
      ptzResult.className = usable.length ? "hint good" : "hint err";
      ptzResult.textContent = usable.length ? t("connected", usable.length) : t("noPtzFound");
      return true;
    } catch (e) {
      ptzResult.className = "hint err";
      ptzResult.textContent = e.text || t("offline");
      return false;
    }
  };
  const choice = (label, input) => { input.setAttribute("aria-label", label); return row(label, el("label", { class: "select compact wide" }, input)); };
  const dialog = el("dialog", { "aria-label": t(isNew ? "add" : "edit") });
  const form = el("form", {},
    el("div", { class: "dh" }, el("button", { type: "button", onclick: () => dialog.close() }, t("cancel")),
      el("span", {}, t(isNew ? "add" : "edit")), el("button", { type: "submit" }, t("save"))),
    el("div", { class: "db" },
      problem,
      el("h2", {}, t("general")),
      el("div", { class: "card" }, field(t("name"), f.name), row(t("enabled"), f.enabled)),
      el("h2", {}, t("stream")),
      el("div", { class: "card" }, field(t("MAIN"), f.mainUrl), field(t("SUB"), f.subUrl),
        field(t("username"), f.username), field(t("camPassword"), f.password),
        c.sifreVar && row(t("clearPassword"), f.clearPassword),
        el("div", { class: "row actions" }, el("span", { class: "s" }, t("testHint")),
          el("div", { class: "pair" }, keyed(button("", test("mainUrl")), "test", t("test")), keyed(button("", test("subUrl")), "test", t("testSub"))))),
      result,
      el("h2", {}, t("onvif")),
      el("div", { class: "card" }, field(t("onvifHost"), f.onvifHost), field(t("port"), f.onvifPort),
        field(t("username"), f.onvifUser), field(t("camPassword"), f.onvifPassword),
        choice(t("ptzProfile"), f.ptzProfile),
        el("div", { class: "row actions" }, el("span", { class: "s" }, t("onvifNote")),
          el("div", { class: "pair" }, keyed(button("", connect), "link", t("connect"))))),
      ptzResult,
      el("h2", {}, t("advanced")),
      el("div", { class: "card" }, choice(t("transport"), f.transport), choice(t("latency"), f.latency),
        choice(t("gridStream"), f.gridStream), choice(t("fullStream"), f.fullStream), row(t("audio"), f.audio))));
  form.addEventListener("submit", (e) => {
    e.preventDefault();
    problem.textContent = "";
    run(async () => {
      // Adres yazılıp "Bağlan" denmeden kaydedilirse önce bağlanılır; yoksa PTZ sessizce kapalı kalırdı.
      if (f.onvifHost.value.trim() && ptzKey() !== checked && !(await connect())) {
        problem.textContent = ptzResult.textContent;
        dialog.scrollTop = 0;
        return;
      }
      try {
        await api(isNew ? "POST" : "PUT", isNew ? "cameras" : "cameras/" + c.id, values());
      } catch (error) {
        problem.textContent = error.text || t("offline");
        dialog.scrollTop = 0;
        return;
      }
      dialog.close();
      await reload();
      updateLive();
      toast(t("saved"));
    });
  });
  // Klavyedeki "ileri" tuşu formu erkenden kaydetmesin, sonraki alana geçsin.
  const order = [f.name, f.mainUrl, f.subUrl, f.username, f.password];
  order.forEach((input, i) => input.addEventListener("keydown", (e) => {
    if (e.key !== "Enter") return;
    e.preventDefault();
    if (order[i + 1]) order[i + 1].focus(); else input.blur();
  }));
  dialog.append(form);
  dialog.addEventListener("close", () => dialog.remove());
  document.body.append(dialog);
  dialog.showModal();
}

const SLOTS = { SINGLE: 1, DUAL: 2, QUAD: 4, ONE_PLUS_THREE: 4 };

const view = (action, id) => run(() => api("POST", "view", { action, id }));

/** Canlı önizleme: yalnızca istenen kamera için ve sayfa görünürken akış açık tutulur. */
const live = (() => {
  const video = el("video", { muted: true, autoplay: true, playsinline: true });
  video.muted = true;
  let id = null, abort = null, retry = null, onState = () => {}, state = "off";
  // Yayın tek sayfaya gider. Yeni açılan sayfa hakkı alır; eskisi kendiliğinden geri almaz.
  const me = Math.random().toString(36).slice(2);
  // Hak isteği yalnızca kullanıcı hareketinden hemen sonra geçerlidir; boşta duran sayfa hak kapmaz.
  let claimUntil = Date.now() + 8000, streaming = false;
  const report = (next) => { state = next; onState(next); };

  async function play(current, signal) {
    report("starting");
    const response = await fetch(`/api/live/${current}?client=${me}${Date.now() < claimUntil ? "&claim=1" : ""}`, { signal });
    claimUntil = 0;
    if (!response.ok) {
      report(response.status === 409 ? "waiting" : response.status === 423 ? "elsewhere" : "failed");
      return response.status !== 423;
    }
    const type = response.headers.get("content-type");
    const Source = window.MediaSource || window.ManagedMediaSource;
    if (!Source || !Source.isTypeSupported(type)) {
      response.body.cancel();
      report("unsupported");
      return false;
    }
    const source = new Source();
    video.disableRemotePlayback = true;
    const url = URL.createObjectURL(source);
    video.src = url;
    await new Promise((resolve) => source.addEventListener("sourceopen", resolve, { once: true }));
    URL.revokeObjectURL(url);
    const buffer = source.addSourceBuffer(type);
    const done = () => new Promise((resolve, reject) => {
      buffer.addEventListener("updateend", resolve, { once: true });
      buffer.addEventListener("error", reject, { once: true });
    });
    const reader = response.body.getReader();
    streaming = true;
    for (;;) {
      const chunk = await reader.read();
      if (chunk.done || signal.aborted) return true;
      let wait = done();
      buffer.appendBuffer(chunk.value);
      await wait;
      const ranges = buffer.buffered;
      if (!ranges.length) continue;
      const start = ranges.start(0), end = ranges.end(ranges.length - 1);
      // Gecikme birikmesin, bellek şişmesin.
      if (video.currentTime < start || end - video.currentTime > 2) video.currentTime = Math.max(start, end - 0.4);
      if (video.paused) video.play().catch(() => {});
      if (video.readyState >= 2) report("playing");
      if (end - start > 20) {
        wait = done();
        buffer.remove(start, end - 10);
        await wait;
      }
    }
  }

  function begin() {
    const current = id;
    const controller = abort = new AbortController();
    play(current, controller.signal).catch(() => {
      if (!controller.signal.aborted) report("failed");
    }).then((again) => {
      controller.abort();
      streaming = false;
      if (again === false || id !== current || abort !== controller) return;
      retry = setTimeout(begin, 2000);
    });
  }

  function stop() {
    clearTimeout(retry);
    streaming = false;
    if (abort) abort.abort();
    abort = null;
    if (video.src) {
      video.removeAttribute("src");
      video.load();
    }
  }

  return {
    video,
    watch(listener) { onState = listener; },
    get state() { return state; },
    /** Kullanıcı bu sayfada bir şey yaptı: yayın buraya gelsin. */
    claim() {
      if (streaming) return;
      claimUntil = Date.now() + 8000;
      if (state === "elsewhere") id = null;
    },
    want(next) {
      const target = document.visibilityState === "visible" ? next : null;
      if (target === id) return;
      stop();
      id = target;
      report(id ? "starting" : "off");
      if (id) begin();
    },
  };
})();
document.addEventListener("visibilitychange", () => updateLive());
addEventListener("pagehide", () => live.want(null));

const maxZoom = () => config.settings.maxZoom || 3;
const clamp = (v, a, b) => Math.min(b, Math.max(a, v));

/** Basılı tutulduğu sürece kamerayı çevirir; bırakınca, sayfa gizlenince veya sekme değişince durur. */
const ptz = (() => {
  let id = null, vector = [0, 0, 0], sending = false, dirty = false, timer = null, failed = false;
  const moving = () => vector.some((v) => v !== 0);
  async function flush() {
    if (sending) { dirty = true; return; }
    if (!id) return;
    sending = true;
    dirty = false;
    const [pan, tilt, zoom] = vector;
    try {
      await api("POST", "ptz", { id, pan, tilt, zoom });
    } catch (e) {
      if (!failed && e.text) toast(e.text);
      failed = true;
    }
    sending = false;
    if (dirty) setTimeout(flush, 120);
  }
  function set(camera, next) {
    const rounded = next.map((v) => Math.round(v * 20) / 20);
    if (camera === id && rounded.every((v, i) => v === vector[i])) return;
    if (!moving()) failed = false;
    id = camera;
    vector = rounded;
    clearInterval(timer);
    // Kutu, yenilenmeyen hareketi iki saniyede durdurur.
    timer = moving() ? setInterval(flush, 800) : null;
    flush();
  }
  const stop = () => { if (id && moving()) set(id, [0, 0, 0]); };
  addEventListener("pagehide", stop);
  addEventListener("blur", stop);
  document.addEventListener("visibilitychange", stop);
  return { set, stop };
})();

/** Kamera çevirme paneli. [camera] seçili kameranın kimliğini verir. */
function ptzPanel(camera) {
  const steps = [["slow", 0.3], ["medium", 0.6], ["fast", 1]];
  let chosen = steps.find(([name]) => name === localStorage.getItem("ptzStep")) || steps[2];
  const speed = el("div", { class: "speed", role: "radiogroup", "aria-label": t("speed") }, steps.map((step) =>
    el("button", { type: "button", role: "radio", "aria-checked": String(step === chosen), onclick: (e) => {
      chosen = step;
      localStorage.setItem("ptzStep", step[0]);
      for (const other of speed.children) other.setAttribute("aria-checked", String(other === e.currentTarget));
    } }, t(step[0]))));
  const rate = () => chosen[1];
  const knob = el("div", { class: "knob", "aria-hidden": "true" });
  const pad = el("div", { class: "pad-wheel", tabindex: "0", role: "application", "aria-label": t("ptzPad"), title: t("ptzPad") },
    ["up", "right", "down", "left"].map((d) => el("span", { class: "arrow " + d, "aria-hidden": "true" })), knob);
  let held = null;
  const push = (e) => {
    const r = pad.getBoundingClientRect();
    let x = (e.clientX - r.left) / r.width * 2 - 1, y = (e.clientY - r.top) / r.height * 2 - 1;
    const length = Math.hypot(x, y);
    if (length > 1) { x /= length; y /= length; }
    knob.style.transform = `translate(${x * r.width * 0.28}px, ${y * r.height * 0.28}px)`;
    // Ortaya yakın dokunuş hareket ettirmez; yön belli olunca seçilen hızla döner.
    if (length < 0.22) return ptz.set(camera(), [0, 0, 0]);
    const n = Math.max(length, 0.0001);
    let pan = x / Math.min(n, 1), tilt = -y / Math.min(n, 1);
    const unit = Math.hypot(pan, tilt);
    pan /= unit; tilt /= unit;
    // Neredeyse yatay veya dikey itişte diğer eksen oynamasın.
    if (Math.abs(pan) < 0.38) pan = 0;
    if (Math.abs(tilt) < 0.38) tilt = 0;
    ptz.set(camera(), [pan * rate(), tilt * rate(), 0]);
  };
  const release = () => { held = null; knob.style.transform = ""; pad.classList.remove("active"); ptz.stop(); };
  pad.addEventListener("pointerdown", (e) => { if (e.button) return; held = e.pointerId; pad.setPointerCapture(held); pad.classList.add("active"); push(e); });
  pad.addEventListener("pointermove", (e) => { if (e.pointerId === held) push(e); });
  pad.addEventListener("pointerup", release);
  pad.addEventListener("pointercancel", release);
  pad.addEventListener("lostpointercapture", release);
  pad.addEventListener("contextmenu", (e) => e.preventDefault());
  const keys = { ArrowLeft: [-1, 0], ArrowRight: [1, 0], ArrowUp: [0, 1], ArrowDown: [0, -1] };
  pad.addEventListener("keydown", (e) => {
    if (!keys[e.key]) return;
    e.preventDefault();
    ptz.set(camera(), [keys[e.key][0] * rate(), keys[e.key][1] * rate(), 0]);
  });
  pad.addEventListener("keyup", release);

  const hold = (label, direction, name) => {
    const node = el("button", { type: "button", class: "btn hold", "aria-label": name, title: name }, label);
    node.addEventListener("pointerdown", (e) => { if (e.button) return; node.setPointerCapture(e.pointerId); ptz.set(camera(), [0, 0, direction * rate()]); });
    for (const type of ["pointerup", "pointercancel", "lostpointercapture"]) node.addEventListener(type, ptz.stop);
    node.addEventListener("contextmenu", (e) => e.preventDefault());
    node.addEventListener("keydown", (e) => { if (e.key === "Enter" || e.key === " ") { e.preventDefault(); ptz.set(camera(), [0, 0, direction * rate()]); } });
    node.addEventListener("keyup", ptz.stop);
    return node;
  };

  const chips = el("div", { class: "chips" });
  let loadedFor = null;
  const load = async (id) => {
    chips.replaceChildren();
    let list = [];
    try { list = (await api("GET", `ptz/${id}/presets`)).presets; } catch (e) { if (e.text) toast(e.text); }
    if (loadedFor !== id) return;
    chips.replaceChildren(
      ...list.map((p) => button(p.name, () => run(() => api("POST", `ptz/${id}/preset`, { token: p.token })), "sm")),
      ...(list.length ? [] : [el("span", { class: "s" }, t("noPresets"))]),
      keyed(button("", () => {
        const name = prompt(t("presetName"));
        if (name && name.trim()) run(async () => { await api("POST", `ptz/${id}/preset/save`, { name }); toast(t("saved")); await load(id); });
      }, "sm add", { "aria-label": t("savePreset"), title: t("savePreset") }), "pin", t("save")));
  };

  const zoomKey = (direction, name, symbol) => keyed(hold("", direction, name), symbol, "");
  const node = el("div", { class: "card pad ptz" },
    el("div", { class: "ptz-title" }, t("ptz")),
    el("div", { class: "ptz-mid" }, pad,
      el("div", { class: "rocker", role: "group", "aria-label": t("opticalZoom") },
        zoomKey(1, `${t("opticalZoom")} +`, "plus"), el("span", {}, "ZOOM"), zoomKey(-1, `${t("opticalZoom")} −`, "minus"))),
    el("div", { class: "s" }, t("speed")), speed,
    el("div", { class: "s" }, t("presets")), chips);
  node.hidden = true;
  return {
    node,
    show(id) {
      node.hidden = !id;
      if (id === loadedFor) return;
      ptz.stop();
      loadedFor = id;
      if (id) load(id);
    },
  };
}

function tvView() {
  const s = config.screen;
  const enabled = config.cameras.filter((c) => c.enabled);
  let shown = null; // TV'nin tek başına gösterdiği kameranın kimliği
  let z = 1, x = 0, y = 0, touched = 0, sendTimer = null, liveState = live.state;

  const picker = el("select", { "aria-label": t("camera") });
  const prev = keyed(button("", () => step(-1), "round only", { "aria-label": t("prevCam"), title: t("prevCam") }), "left");
  const next = keyed(button("", () => step(1), "round only", { "aria-label": t("nextCam"), title: t("nextCam") }), "right");
  const frame = el("div", { class: "frame" });
  const badge = el("div", { class: "badge" });
  const message = el("span", {});
  const map = el("div", { class: "map" });
  const hint = el("p", { class: "hint" });
  const zbar = el("div", { class: "zbar" });
  const back = keyed(button("", () => view("WALL"), "back"), "grid", t("layout"));
  const open = keyed(button("", () => run(() => api("POST", "tv/open")), "fill"), "tv", t("openTv"));
  const here = keyed(button("", () => { live.claim(); updateLive(); }, "fill"), "play", t("watchHere"));
  const overlay = el("div", { class: "overlay" }, message, open, here);
  here.hidden = true;
  open.hidden = true;
  badge.hidden = true;
  back.hidden = true;
  map.hidden = true;
  frame.hidden = true;
  const stage = el("div", { class: "stage", tabindex: "0", "aria-label": t("zoomArea") }, live.video, map, overlay, frame, badge, back);
  const out = keyed(button("", () => zoomAt(z - 0.5), "round only", { "aria-label": t("zoomOut") }), "minus");
  const into = keyed(button("", () => zoomAt(z + 0.5), "round only", { "aria-label": t("zoomIn") }), "plus");
  const range = el("input", { type: "range", min: "1", max: String(maxZoom()), step: "0.5", value: "1", "aria-label": "Zoom" });
  const value = el("span", { class: "zval" });
  const reset = keyed(button("", () => { z = 1; changed(); }, ""), "reset", t("reset"));

  // Seçim: tek dokunuşla istenen kameraya geçilir; TV kapalıysa önce açılır.
  const jump = (id) => run(async () => {
    live.claim();
    if (id === "") return api("POST", "view", { action: "WALL" });
    if (!status.tv?.foreground) await api("POST", "tv/open");
    await api("POST", "view", { action: "FULLSCREEN", id });
  });
  picker.addEventListener("change", () => jump(picker.value));
  function step(by) {
    // Düzen görünümünde oklar sayfa çevirir, tek kamerada sonraki kameraya geçer.
    if (!shown && (status.tv?.layout ?? s.layout) !== "SINGLE") return view(by > 0 ? "NEXT" : "PREVIOUS");
    if (!enabled.length) return;
    const at = enabled.findIndex((c) => c.id === (shown || picker.value));
    jump(enabled[(at < 0 ? (by > 0 ? 0 : enabled.length - 1) : (at + by + enabled.length) % enabled.length)].id);
  }

  function draw() {
    x = clamp(x, 0, 1 - 1 / z);
    y = clamp(y, 0, 1 - 1 / z);
    const on = !!shown && z > 1.001;
    frame.hidden = !on;
    Object.assign(frame.style, { left: x * 100 + "%", top: y * 100 + "%", width: 100 / z + "%", height: 100 / z + "%" });
    value.textContent = z.toFixed(1) + "×";
    range.max = String(maxZoom());
    range.value = String(z);
    range.disabled = out.disabled = into.disabled = !shown;
    reset.disabled = !on;
    stage.classList.toggle("zoomed", on);
    stage.classList.toggle("locked", !shown);
  }

  // Sürüklerken her hareket değil, en çok saniyede on iki güncelleme gönderilir.
  function changed() {
    draw();
    touched = Date.now();
    if (sendTimer || !shown) return;
    sendTimer = setTimeout(() => {
      sendTimer = null;
      if (shown) run(() => api("POST", "zoom", { id: shown, z, x, y }));
    }, 80);
  }

  // Büyütme 0,5 adımlarla ilerler.
  const stepped = (level) => clamp(Math.round(level * 2) / 2, 1, maxZoom());

  function zoomAt(level, px = x + 0.5 / z, py = y + 0.5 / z) {
    if (!shown) return;
    level = stepped(level);
    x = px - (px - x) * z / level;
    y = py - (py - y) * z / level;
    z = level;
    changed();
  }

  // Beyaz çerçeve imlecin üstüne ortalanır; kenara yakınsa kenara dayanır (sınırlamayı draw yapar).
  function zoomToward(level, [px, py]) {
    if (!shown) return;
    z = stepped(level);
    x = px - 0.5 / z;
    y = py - 0.5 / z;
    changed();
  }

  const point = (e) => {
    const r = stage.getBoundingClientRect();
    return [(e.clientX - r.left) / r.width, (e.clientY - r.top) / r.height];
  };
  const pointers = new Map();
  let scrolled = 0;
  stage.addEventListener("wheel", (e) => {
    if (!shown) return;
    e.preventDefault();
    // Farenin bir tık'ı bir adımdır; dokunmatik yüzeyin küçük hareketleri birikir.
    scrolled += e.deltaY * (e.deltaMode === 1 ? 33 : 1);
    if (Math.abs(scrolled) < 50) return;
    const next = z - Math.sign(scrolled) * 0.5;
    scrolled = 0;
    zoomToward(next, point(e));
  }, { passive: false });
  stage.addEventListener("contextmenu", (e) => { e.preventDefault(); z = 1; changed(); });
  let last = null, pinch = 0, pinchFrom = 1, tap = 0;
  stage.addEventListener("pointerdown", (e) => {
    if (e.button || !shown || e.target.closest("button")) return;
    stage.setPointerCapture(e.pointerId);
    pointers.set(e.pointerId, point(e));
    last = point(e);
    stage.classList.add("drag");
    if (pointers.size === 1 && e.pointerType === "touch") {
      if (Date.now() - tap < 300) { z = 1; changed(); }
      tap = Date.now();
    }
  });
  stage.addEventListener("pointermove", (e) => {
    if (!pointers.has(e.pointerId)) return;
    const p = point(e);
    pointers.set(e.pointerId, p);
    if (pointers.size === 2) {
      const [a, b] = [...pointers.values()];
      const distance = Math.hypot(a[0] - b[0], a[1] - b[1]);
      if (!pinch) { pinch = distance; pinchFrom = z; }
      const next = stepped(pinchFrom * distance / pinch);
      if (next !== z) zoomToward(next, [(a[0] + b[0]) / 2, (a[1] + b[1]) / 2]);
      return;
    }
    x += p[0] - last[0];
    y += p[1] - last[1];
    last = p;
    changed();
  });
  const release = (e) => {
    pointers.delete(e.pointerId);
    pinch = 0;
    last = [...pointers.values()][0] || null;
    stage.classList.remove("drag");
  };
  stage.addEventListener("pointerup", release);
  stage.addEventListener("pointercancel", release);
  stage.addEventListener("keydown", (e) => {
    const move = { ArrowLeft: [-0.1, 0], ArrowRight: [0.1, 0], ArrowUp: [0, -0.1], ArrowDown: [0, 0.1] }[e.key];
    if (move) { x += move[0] / z; y += move[1] / z; changed(); }
    else if (e.key === "+") zoomAt(z + 0.5);
    else if (e.key === "-") zoomAt(z - 0.5);
    else if (e.key === "Escape") { z = 1; changed(); }
    else return;
    e.preventDefault();
  });
  zbar.append(out, range, into, value, reset);
  range.addEventListener("input", () => zoomAt(Number(range.value)));

  // Alan, videonun en-boy oranını alır; çerçeve görüntüyle birebir örtüşür.
  live.video.onresize = () => {
    if (live.video.videoWidth) stage.style.aspectRatio = `${live.video.videoWidth} / ${live.video.videoHeight}`;
  };

  const overlayText = () => {
    const tv = status.tv;
    if (!tv?.foreground) return t("tvClosed");
    if (!shown) return tv.layout === "SINGLE" || !enabled.length ? t("pickOne") : "";
    return { starting: t("liveStarting"), waiting: t("liveWaiting"), elsewhere: t("liveElsewhere"), failed: t("liveFailed"), unsupported: t("liveUnsupported") }[liveState] || "";
  };
  const showOverlay = () => {
    const text = overlayText();
    message.textContent = text;
    overlay.hidden = !text;
    open.hidden = !!status.tv?.foreground;
    here.hidden = !status.tv?.foreground || !shown || liveState !== "elsewhere";
  };
  live.watch((state) => { liveState = state; showOverlay(); });

  const mover = ptzPanel(() => shown);
  let options = "", cells = "";
  liveUpdaters.push(() => {
    const tv = status.tv;
    const on = !!tv?.foreground;
    const grid = (on ? tv.layout : s.layout) !== "SINGLE";
    const now = !on ? null : tv.fullscreen || (tv.layout === "SINGLE" ? tv.visible[0] : null) || null;
    const list = [...(grid || !now ? [["", t("allCameras")]] : []), ...enabled.map((c) => [c.id, c.name])];
    if (JSON.stringify(list) !== options) {
      options = JSON.stringify(list);
      picker.replaceChildren(...list.map(([id, name]) => el("option", { value: id }, name)));
    }
    if (document.activeElement !== picker || picker.value !== (now || "")) picker.value = now || "";
    if (now !== shown) {
      shown = now;
      z = 1; x = 0; y = 0;
      touched = 0;
    }
    // Sayfa sonradan açıldıysa veya başka cihaz değiştirdiyse TV'deki büyütme alınır.
    if (shown && !pointers.size && Date.now() - touched > 1500 && tv.zoom) {
      const mine = tv.zoom.id === shown;
      z = mine ? tv.zoom.z : 1; x = mine ? tv.zoom.x : 0; y = mine ? tv.zoom.y : 0;
    }
    badge.textContent = enabled.find((c) => c.id === shown)?.name || "";
    badge.hidden = !shown;

    // Tek kamera seçili değilken alanda TV'deki düzen, kamera adlarıyla görünür.
    const layoutNow = on ? tv.layout : s.layout;
    const mapped = !shown && layoutNow !== "SINGLE" && enabled.length > 0;
    const ids = on && tv.visible.length ? tv.visible : enabled.slice(0, SLOTS[layoutNow]).map((c) => c.id);
    const key = mapped ? layoutNow + JSON.stringify(ids) : "";
    if (key !== cells) {
      cells = key;
      map.className = "map " + layoutNow;
      map.replaceChildren(...(mapped ? ids : []).map((id) => el("button", { type: "button", class: "cell", onclick: () => jump(id) },
        el("span", {}, enabled.find((c) => c.id === id)?.name || ""), el("small", {}, t("tapZoom")))));
    }
    // Bağlanamayan kamera kutusunda hata yazar.
    [...map.children].forEach((cell, i) => {
      const state = on ? status.cameras[ids[i]] : null;
      const bad = !!state?.error && state.state !== "PLAYING";
      cell.classList.toggle("bad", bad);
      cell.lastChild.textContent = bad ? errorText(state.error) : t(state?.state === "CONNECTING" ? "CONNECTING" : "tapZoom");
    });
    map.hidden = !mapped;
    zbar.hidden = mapped;
    back.hidden = !shown || layoutNow === "SINGLE";
    if (!shown) stage.style.aspectRatio = "";
    hint.textContent = t(mapped ? "mapHint" : matchMedia("(pointer: coarse)").matches ? "zoomHintTouch" : "zoomHint");

    const paging = mapped && on && enabled.length > SLOTS[layoutNow];
    prev.disabled = next.disabled = mapped ? !paging : enabled.length < 2;
    for (const [node, name] of [[prev, mapped ? "prevPage" : "prevCam"], [next, mapped ? "nextPage" : "nextCam"]]) {
      node.title = t(name);
      node.setAttribute("aria-label", t(name));
    }
    live.want(shown);
    const current = enabled.find((c) => c.id === shown);
    mover.show(current?.onvifHost && current.ptzProfile ? shown : null);
    restart.disabled = !on;
    draw();
    showOverlay();
  });

  const names = toggle(t("showNames"), s.showNames);
  const rotate = toggle(t("rotate"), s.rotationEnabled);
  const seconds = el("input", { id: "f-sec", type: "number", inputmode: "numeric", min: "5", max: "3600", value: String(s.rotationSeconds), "aria-label": t("seconds") });
  let chosen = s.layout;
  const save = () => run(async () => {
    await api("PUT", "screen", { layout: chosen, rotationEnabled: rotate.checked, rotationSeconds: Number(seconds.value) || 15, showNames: names.checked });
    await reload();
    updateLive();
    toast(t("saved"));
  });
  // Düzen seçilince TV tam ekrandan çıkar ve yeni düzen görünür.
  const choose = (name) => run(async () => {
    chosen = name;
    await save();
    if (status.tv?.foreground) await api("POST", "view", { action: "WALL" });
  });
  const picks = el("div", { class: "picker", role: "radiogroup", "aria-label": t("layout") },
    Object.keys(SLOTS).map((name) => el("button", { type: "button", role: "radio", "aria-checked": String(name === s.layout), "aria-label": t(name), title: t(name), onclick: () => choose(name) },
      el("span", { class: "snap " + name, "aria-hidden": "true" }, Array.from({ length: SLOTS[name] }, (_, i) => el("i", {}, String(i + 1)))))));
  [rotate, seconds, names].forEach((input) => input.addEventListener("change", save));

  // TV'deki bütün oynatıcılar kapatılıp yeniden açılır.
  const restart = tiledWide("refresh", t("reloadStreams"), () => run(async () => {
    await api("POST", "view", { action: "RELOAD" });
    toast(t("reloadingStreams"));
  }), "block");

  return el("div", { class: "tv" },
    el("div", {}, el("div", { class: "card pad" },
      el("div", { class: "tools" }, el("label", { class: "select" }, picker), prev, next),
      stage,
      zbar,
      hint), mover.node),
    el("aside", {},
      el("h2", {}, t("view")),
      el("div", { class: "card" },
        el("div", { class: "layouts" }, el("div", { class: "top" }, t("layout"), el("span", {}, t(s.layout))), picks),
        row(t("rotate"), rotate),
        s.rotationEnabled && field(t("seconds"), seconds),
        row(t("showNames"), names)),
      restart));
}

const amount = (bytes) => bytes >= 1e9 ? `${(bytes / 1e9).toFixed(2)} GB` : `${(bytes / 1e6).toFixed(bytes >= 1e7 ? 0 : 1)} MB`;
const rateText = (bytes) => bytes >= 125000 ? `${(bytes * 8 / 1e6).toFixed(1)} Mbit/s` : `${Math.round(bytes * 8 / 1000)} kbit/s`;
const span = (up) => up >= 86400 ? t("duration", Math.floor(up / 86400), Math.floor(up / 3600) % 24)
  : up >= 3600 ? t("hours", Math.floor(up / 3600), Math.floor(up / 60) % 60)
    : t("minutes", Math.floor(up / 60));
const statCards = (list) => list.filter(Boolean).map(([v, k, note]) =>
  el("div", { class: "card pad stat" }, el("b", { class: v.length > 10 ? "long" : "" }, v), el("span", {}, k), note && el("span", {}, note)));

function statusView() {
  const stats = el("div", { class: "stats" });
  const net = el("div", { class: "stats" });
  const netRows = el("div", { class: "card" });
  const cpu = el("div", { class: "stats" });
  const cpuTitle = el("h2", {}, t("processor"));
  const value = (text) => el("span", { class: "s" }, text);
  const streams = el("div", { class: "card" });
  const version = el("span", { class: "s" });
  const boot = value(""), storage = value("");
  const box = el("div", { class: "card" }, row(t("version"), version), row(t("bootTime"), boot), row(t("storage"), storage), row(t("logsTitle"), el("a", { class: "btn", href: "/api/logs", download: "nobet-gunluk.txt" }, icon("download"), el("span", {}, t("download"))), t("logsNote")));
  let drawn = "";
  liveUpdaters.push(() => {
    const s = status.system;
    if (!s) return;
    const key = JSON.stringify([s, status.cameras]);
    if (key === drawn) return;
    drawn = key;
    stats.replaceChildren(...statCards([
      [span(s.uptimeSeconds), t("uptime")],
      [`${s.appMemoryMb} MB`, t("memory")],
      s.temperature != null && [`${s.temperature.toFixed(1)} °C`, t("temperature")],
      [`${s.freeMemoryMb} MB`, t("freeMemory")],
      s.screen && [s.screen, t("display")],
    ]));
    // Okunamayan değerin kartı hiç çizilmez.
    net.replaceChildren(...statCards([
      s.rxRate != null && [rateText(s.rxRate), t("download2")],
      s.txRate != null && [rateText(s.txRate), t("upload2")],
      s.rxTotal != null && [amount(s.rxTotal), t("rxTotal"), s.appRx != null && t("appShare", amount(s.appRx))],
      s.txTotal != null && [amount(s.txTotal), t("txTotal"), s.appTx != null && t("appShare", amount(s.appTx))],
    ]));
    const quality = s.wifiRssi == null ? "" : t(s.wifiRssi >= -60 ? "good" : s.wifiRssi >= -72 ? "fair" : "weak");
    netRows.replaceChildren(...[
      row(t("connection"), value(t({ wifi: "wifi", ethernet: "ethernet", other: "otherNet" }[s.network] || "noNet") + (s.wifiMhz ? ` · ${s.wifiMhz > 4900 ? "5" : "2,4"} GHz` : ""))),
      s.wifiRssi != null && row(t("signal"), value(`${s.wifiRssi} dBm · ${quality}`)),
      s.wifiMbps != null && row(t("linkSpeed"), value(`${s.wifiMbps} Mbit/s`)),
      s.ip && row(t("ipAddress"), value(s.ip)),
    ].filter(Boolean));
    cpu.replaceChildren(...statCards([
      s.cpuPercent != null && [`%${s.cpuPercent}`, t("cpuTotal")],
      s.appCpuPercent != null && [`%${s.appCpuPercent}`, t("cpuApp")],
      s.cpuMhz?.length && [`${Math.max(...s.cpuMhz)} MHz`, t("cpuClock"), s.cpuMhz.join(" · ")],
    ]));
    cpuTitle.hidden = !cpu.childElementCount;
    boot.textContent = span(s.bootSeconds);
    storage.textContent = s.freeStorageMb >= 1024 ? `${(s.freeStorageMb / 1024).toFixed(1)} GB` : `${s.freeStorageMb} MB`;
    streams.replaceChildren(...config.cameras.map((c) => {
      const k = status.cameras[c.id];
      const text = k ? [t(k.stream), describe(k) || (k.error ? errorText(k.error) : t(k.state)), k.decoder ? k.decoder + (k.software ? ` (${t("software")})` : "") : ""].filter(Boolean).join(" · ") : t("notShown");
      return el("div", { class: "row" }, el("i", { class: "dot " + (k ? k.state : "") }),
        el("div", { class: "grow", title: k?.detail || "" }, el("div", { class: "t" }, c.name), el("div", { class: k?.error ? "s err" : "s" }, text),
          k && el("div", { class: "s" }, `${t("reconnects")}: ${k.reconnects} · ${t("dropped")}: ${k.dropped}`)));
    }));
    version.textContent = s.version;
  });
  return [el("h1", {}, t("status")), stats,
    el("h2", {}, t("network")), net, netRows, el("p", { class: "hint" }, t("sinceBoot")),
    cpuTitle, cpu,
    config.cameras.length > 0 && el("h2", {}, t("streams")),
    config.cameras.length > 0 && streams, el("h2", {}, t("box")), box].filter(Boolean);
}

function settingsView() {
  const s = config.settings;
  const language = el("select", { "aria-label": t("language") }, [["tr", "Türkçe"], ["en", "English"]].map(([v, n]) => el("option", { value: v, selected: v === s.language }, n)));
  const port = el("input", { id: "f-port", type: "number", inputmode: "numeric", min: "1024", max: "65535", value: String(s.port) });
  const autostart = toggle(t("autostart"), s.autostart);
  const composite = toggle(t("composite"), s.composite);
  const sizes = [[1280, "720p"], [1920, "1080p"], [2560, "1440p"], [3840, "2160p (4K)"]];
  const gridSize = el("select", { "aria-label": t("gridSize") }, sizes.map(([v, n]) => el("option", { value: String(v), selected: v === (s.compositeWidth === 2544 ? 2560 : s.compositeWidth || 1920) }, n)));
  const gridFps = el("select", { "aria-label": t("gridFps") }, [0, 60, 30, 25, 20, 15].map((v) =>
    el("option", { value: String(v), selected: v === (s.compositeFps ?? 15) }, v ? `${v} fps` : t("screenRate"))));
  const gridMethod = el("select", { "aria-label": t("gridMethod") }, TEXT[lang].gridMethods.map((n, v) =>
    el("option", { value: String(v), selected: v === (s.compositeMethod === 0 ? 0 : 1) }, n)));
  const METHODS = { exo: ["IMMEDIATE", "CATCH_UP"], vlc: ["VLC_LOWEST", "VLC"] };
  const engineOf = (mode) => (METHODS.vlc.includes(mode) ? "vlc" : "exo");
  const mode = s.playback || "IMMEDIATE";
  const engine = el("select", { "aria-label": t("engine") }, [["exo", "ExoPlayer"], ["vlc", "VLC"]].map(([v, n]) =>
    el("option", { value: v, selected: v === engineOf(mode) }, n)));
  const playback = el("select", { "aria-label": t("playback") }, METHODS[engineOf(mode)].map((v) =>
    el("option", { value: v, selected: v === mode }, TEXT[lang].playbacks[v])));
  // Oynatıcı değişince yöntem, yeni oynatıcının ilk yöntemi olur; kayıttan önce listeye yazılır.
  engine.addEventListener("change", () => playback.replaceChildren(...METHODS[engine.value].map((v) =>
    el("option", { value: v }, TEXT[lang].playbacks[v]))));
  const limit = el("select", { "aria-label": t("maxZoom") }, [2, 3, 4, 6, 8].map((n) => el("option", { value: String(n), selected: n === maxZoom() }, n + "×")));
  const save = () => run(async () => {
    const newPort = Number(port.value);
    await api("PUT", "settings", { language: language.value, port: newPort, autostart: autostart.checked, maxZoom: Number(limit.value), composite: composite.checked, compositeWidth: Number(gridSize.value), compositeFps: Number(gridFps.value), compositeMethod: Number(gridMethod.value), playback: playback.value });
    if (newPort !== s.port) {
      const url = `http://${location.hostname}:${newPort}`;
      toast(t("portMoved", url));
      setTimeout(() => { location.href = url; }, 2500);
    } else {
      await reload();
      updateLive();
      toast(t("saved"));
    }
  });
  [language, port, autostart, limit, composite, gridSize, gridFps, gridMethod, engine, playback].forEach((input) => input.addEventListener("change", save));

  const file = el("input", { type: "file", accept: "application/json,.json", hidden: true });
  file.addEventListener("change", () => run(async () => {
    const chosen = file.files[0];
    file.value = "";
    if (!chosen || !confirm(t("restoreConfirm"))) return;
    await api("POST", "restore", { data: await chosen.text() });
    await reload();
    updateLive();
    toast(t("restored"));
  }));
  const download = () => run(async () => {
    const data = await api("POST", "backup", {});
    const link = el("a", { href: URL.createObjectURL(new Blob([JSON.stringify(data, null, 2)], { type: "application/json" })), download: "nobet-yedek.json" });
    link.click();
    URL.revokeObjectURL(link.href);
  });

  return [
    el("h1", {}, t("settings")),
    el("div", { class: "card" },
      row(t("language"), el("label", { class: "select compact wide" }, language)),
      row(t("autostart"), autostart),
      row(t("maxZoom"), el("label", { class: "select compact wide" }, limit)),
      el("div", { class: "row field inline", onclick: () => port.focus() }, el("label", { class: "k grow", for: "f-port" }, t("port")), port)),
    el("h2", {}, t("experimental")),
    el("div", { class: "card" },
      row(t("engine"), el("label", { class: "select compact wide" }, engine)),
      row(t("playback"), el("label", { class: "select compact wide" }, playback), t("playbackNote")),
      row(t("composite"), composite, t("compositeNote")),
      s.composite && row(t("gridSize"), el("label", { class: "select compact wide" }, gridSize), t("gridSizeNote")),
      s.composite && row(t("gridMethod"), el("label", { class: "select compact wide" }, gridMethod), t("gridMethodNote")),
      s.composite && row(t("gridFps"), el("label", { class: "select compact wide" }, gridFps), t("gridFpsNote"))),
    el("h2", {}, t("backupTitle")),
    el("div", { class: "card" },
      row(t("backup"), tiledWide("download", t("download"), download), t("backupNote")),
      row(t("restore"), tiledWide("upload", t("chooseFile"), () => file.click())), file),
  ];
}

// Kutuya ilk anda ulaşılamazsa sayfa boş kalmasın.
(function boot() {
  start().catch((e) => { console.error(e); setTimeout(boot, 3000); });
})();
