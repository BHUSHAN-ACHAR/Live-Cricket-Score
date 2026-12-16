// Team 06 Frontend Controller — Connects to Java Backend (http://localhost:8080/api/*)
let backendOnline = false;

document.querySelectorAll(".tab-btn").forEach(btn => {
  btn.addEventListener("click", () => {
    document.querySelectorAll(".tab-btn").forEach(b => b.classList.remove("active"));
    document.querySelectorAll(".tab-panel").forEach(p => p.classList.remove("active"));
    btn.classList.add("active");
    document.getElementById("tab-" + btn.dataset.tab).classList.add("active");
  });
});

async function apiGet(url) {
  const res = await fetch(url);
  if (!res.ok) throw new Error("HTTP " + res.status);
  return res.json();
}

async function apiRequest(url, method, payload) {
  const res = await fetch(url, {
    method,
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(payload)
  });
  const data = await res.json();
  if (!res.ok) throw new Error(data.error || "Request failed");
  return data;
}

// 1. LIVE SCOREBOARD POLLING
async function refreshLive() {
  const pill = document.getElementById("connection-status");
  try {
    const data = await apiGet("/api/live");
    backendOnline = true;
    pill.textContent = "● Java Backend Connected";
    pill.className = "status-pill online";

    document.getElementById("score-runs").textContent = data.runs;
    document.getElementById("score-wickets").textContent = data.wickets;
    document.getElementById("score-overs").textContent = data.overs;
    document.getElementById("score-crr").textContent = data.runRate.toFixed(2);
    document.getElementById("thread-status").textContent = "Thread Monitor: " + data.threadStatus;

    const ul = document.getElementById("commentary-list");
    ul.innerHTML = data.commentary.map(line => `<li>${line}</li>`).join("");
  } catch (e) {
    backendOnline = false;
    pill.textContent = "Backend Offline (Start Java Server)";
    pill.className = "status-pill offline";
  }
}

document.getElementById("btn-start-sim").addEventListener("click", async () => {
  const fb = document.getElementById("event-feedback");
  try {
    await apiRequest("/api/simulation/start", "POST", {});
    fb.className = "feedback ok";
    fb.textContent = "MatchSimulatorThreads + CommentaryThread started in Java!";
    refreshLive();
  } catch (e) {
    fb.className = "feedback err";
    fb.textContent = "Start the Java backend first (see README.md).";
  }
});

document.getElementById("btn-send-event").addEventListener("click", async () => {
  const rawEvent = document.getElementById("raw-event-input").value;
  const fb = document.getElementById("event-feedback");
  try {
    const res = await apiRequest("/api/event", "POST", { rawEvent });
    fb.className = "feedback ok";
    fb.textContent = "Parsed: " + res.parsed;
    refreshLive();
  } catch (e) {
    fb.className = "feedback err";
    fb.textContent = e.message;
  }
});

// 2. SQUAD, MVP & PLAYER REMOVAL
async function refreshSquad() {
  try {
    const data = await apiGet("/api/squad");
    document.getElementById("squad-count").textContent = `${data.count}/${data.maxSize}`;
    document.getElementById("squad-budget").textContent = `${data.spentBudget.toFixed(1)} / ${data.maxBudget.toFixed(1)} L`;

    const tbody = document.getElementById("squad-tbody");
    tbody.innerHTML = data.players.map(p => `
      <tr>
        <td>#${p.rank}</td>
        <td><strong>${p.name}</strong></td>
        <td><code>${p.classType}</code></td>
        <td>${p.role}</td>
        <td>${p.runs} / ${p.wickets}</td>
        <td>${p.price.toFixed(1)}L</td>
        <td><strong>${p.mvpScore.toFixed(2)}</strong></td>
        <td>
          <button class="btn danger" onclick="removePlayer('${p.name.replace(/'/g, "\\'")}')">Remove</button>
        </td>
      </tr>
    `).join("");
  } catch (_) {}
}

window.removePlayer = async (name) => {
  const alertBox = document.getElementById("squad-alert");
  try {
    await apiRequest("/api/squad", "DELETE", { name });
    alertBox.className = "feedback ok";
    alertBox.textContent = `Removed ${name} & refunded budget!`;
    refreshSquad();
  } catch (err) {
    alertBox.className = "feedback err";
    alertBox.textContent = err.message;
  }
};

document.getElementById("squad-form").addEventListener("submit", async (e) => {
  e.preventDefault();
  const alertBox = document.getElementById("squad-alert");
  try {
    await apiRequest("/api/squad", "POST", {
      name: document.getElementById("p-name").value,
      classType: document.getElementById("p-class").value,
      role: document.getElementById("p-role").value,
      runs: document.getElementById("p-runs").value,
      wickets: document.getElementById("p-wickets").value,
      price: document.getElementById("p-price").value
    });
    alertBox.className = "feedback ok";
    alertBox.textContent = "Player added & Rankable leaderboard updated!";
    document.getElementById("p-name").value = "";
    refreshSquad();
  } catch (err) {
    alertBox.className = "feedback err";
    alertBox.textContent = err.message;
  }
});

// 3. 2D ARRAY MATRIX & RECURSIVE KNOCKOUT
async function refreshMatrix() {
  try {
    const data = await apiGet("/api/matrix");
    const tbody = document.getElementById("matrix-tbody");
    tbody.innerHTML = data.matrix.map((row, tIdx) => `
      <tr>
        <td><strong>${row.team}</strong></td>
        ${row.rounds.map((val, rIdx) => `
          <td><input class="matrix-input" type="number" min="0" value="${val}"
              onchange="updateMatrixCell(${tIdx}, ${rIdx}, this.value)" /></td>
        `).join("")}
        <td><strong>${row.total}</strong></td>
      </tr>
    `).join("");
  } catch (_) {}
}

window.updateMatrixCell = async (team, round, score) => {
  try {
    await apiRequest("/api/matrix", "POST", { team, round, score });
    refreshMatrix();
  } catch (e) {
    alert(e.message);
  }
};

document.getElementById("btn-run-knockout").addEventListener("click", async () => {
  try {
    const data = await apiGet("/api/knockout");
    document.getElementById("champion-banner").textContent = "🏆 Recursive Knockout Champion: " + data.champion;
    document.getElementById("bracket-matches").innerHTML = data.matches.map(m => `
      <div class="bracket-item">
        <strong>[${m.round}]</strong> ${m.teamA} (${m.scoreA}) vs ${m.teamB} (${m.scoreB}) → <strong>Winner: ${m.winner}</strong>
      </div>
    `).join("");
    document.getElementById("recursion-stack").textContent = data.callStack.join("\n");
  } catch (_) {}
});

refreshLive();
refreshSquad();
refreshMatrix();
setInterval(refreshLive, 1500);
