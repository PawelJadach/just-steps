const COUNT_KEY = "juststeps.lastCount"
const DAY_KEY = "juststeps.lastDay"

const countEl = document.getElementById("count")
const statusEl = document.getElementById("status")
const addBtn = document.getElementById("add")

function todayKey() {
  const d = new Date()
  const y = d.getFullYear()
  const m = String(d.getMonth() + 1).padStart(2, "0")
  const day = String(d.getDate()).padStart(2, "0")
  return `${y}-${m}-${day}`
}

function loadCount() {
  if (localStorage.getItem(DAY_KEY) !== todayKey()) {
    localStorage.setItem(DAY_KEY, todayKey())
    localStorage.setItem(COUNT_KEY, "0")
    return 0
  }
  return Number(localStorage.getItem(COUNT_KEY) || "0")
}

function saveCount(n) {
  localStorage.setItem(DAY_KEY, todayKey())
  localStorage.setItem(COUNT_KEY, String(n))
}

let steps = loadCount()
let mockMode = true

function render() {
  countEl.textContent = String(steps)
}

function setMock(status) {
  mockMode = true
  statusEl.textContent = status
  addBtn.hidden = false
}

function setLive(status) {
  mockMode = false
  statusEl.textContent = status
  addBtn.hidden = true
}

addBtn.addEventListener("click", () => {
  if (!mockMode) return
  steps += 100
  saveCount(steps)
  render()
})

async function trySensorApi() {
  // Generic Sensor API (experimental; rarely available for steps).
  if (typeof StepCounter === "undefined") {
    setMock("Demo/mock — brak StepCounter w tej przeglądarce")
    return
  }
  try {
    const sensor = new StepCounter({ frequency: 1 })
    sensor.addEventListener("reading", () => {
      // Absolute readings vary by UA; treat as today's stub when present.
      steps = Math.max(steps, Math.floor(sensor.steps || 0))
      saveCount(steps)
      render()
    })
    sensor.start()
    setLive("Sensor API (eksperymentalnie)")
  } catch (err) {
    setMock(`Demo/mock — Sensor API niedostępne (${err && err.message ? err.message : "błąd"})`)
  }
}

render()
trySensorApi()

if ("serviceWorker" in navigator) {
  navigator.serviceWorker.register("./sw.js").catch(() => {})
}
