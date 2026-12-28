const el = id => document.getElementById(id);
let socket = null;

function setState(state, text) {
  el("status").textContent = text;
  const open = state === "open";
  const busy = state !== "closed";
  el("name").disabled = busy;
  el("connect").disabled = busy;
  el("disconnect").disabled = !busy || state === "closing";
  el("message").disabled = !open;
  el("send").disabled = !open;
}

function addMessage(text, type = "message") {
  const item = document.createElement("div");
  item.className = type;
  item.textContent = text; // Never interpret chat text as HTML.
  el("messages").append(item);

  // Keep the local display bounded.
  while (el("messages").children.length > 200) {
    el("messages").firstElementChild.remove();
  }

  el("messages").scrollTop = el("messages").scrollHeight;
}

el("connectForm").addEventListener("submit", event => {
  event.preventDefault();
  if (socket) return;

  const name = el("name").value.trim();
  if (!/^[\p{L}\p{N} _-]{1,24}$/u.test(name)) {
    el("status").textContent = "שם לא תקין";
    return;
  }

  const url = new URL("chat", location.href);
  url.protocol = location.protocol === "https:" ? "wss:" : "ws:";
  url.searchParams.set("name", name);

  setState("connecting", "מתחבר...");
  const ws = new WebSocket(url);
  socket = ws;

  ws.onopen = () => {
    setState("open", "מחובר: " + name);
    addMessage("התחברת לשיחה", "system");
    el("message").focus();
  };

  ws.onmessage = event => {
    addMessage(event.data);
  };

  ws.onerror = () => {
    addMessage("שגיאת תקשורת", "system");
  };

  ws.onclose = event => {
    if (socket === ws) {
      socket = null;
      setState("closed", "מנותק (" + event.code + ")");
      addMessage("החיבור נסגר", "system");
    }
  };
});

el("disconnect").addEventListener("click", () => {
  if (socket) {
    setState("closing", "מתנתק...");
    socket.close();
  }
});

el("messageForm").addEventListener("submit", event => {
  event.preventDefault();
  const text = el("message").value.trim();
  if (!text || !socket ||
      socket.readyState !== WebSocket.OPEN) {
    return;
  }
  socket.send(text);
  el("message").value = "";
  el("message").focus();
});

setState("closed", "מנותק");

function updateViewport() {

    const viewport = window.visualViewport;

    const height = viewport
        ? viewport.height
        : window.innerHeight;

    const top = viewport
        ? viewport.offsetTop
        : 0;

    document.documentElement.style.setProperty(
        "--chat-height", height + "px"
    );

    document.documentElement.style.setProperty(
        "--chat-top", top + "px"
    );
}

window.addEventListener("resize", updateViewport);

if (window.visualViewport) {
    window.visualViewport.addEventListener(
        "resize", updateViewport
    );

    window.visualViewport.addEventListener(
        "scroll", updateViewport
    );
}

updateViewport();