import { useState, useEffect } from "react";
import type { StudyEvent } from "./types";
import { generatePlan, uploadSyllabus, syncToCalendar, checkAuthStatus, fetchAllSessions } from "./api";
import InputPanel from "./components/InputPanel";
import ScheduleView from "./components/ScheduleView";

type View = "input" | "schedule";

function isSlotPast(date: string, time: string): boolean {
  try {
    const [year, month, day] = date.split("-").map(Number);
    const match = time.match(/(\d+):(\d+)\s*(AM|PM)/i);
    if (!match) return false;
    let hours = parseInt(match[1]);
    const minutes = parseInt(match[2]);
    const period = match[3].toUpperCase();
    if (period === "PM" && hours !== 12) hours += 12;
    if (period === "AM" && hours === 12) hours = 0;
    const slotEnd = new Date(year, month - 1, day, hours + 1, minutes); // slot ends 1hr after start
    return new Date() > slotEnd;
  } catch {
    return false;
  }
}

export default function App() {
  const [view, setView] = useState<View>("input");
  const [events, setEvents] = useState<StudyEvent[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [syncing, setSyncing] = useState(false);
  const [syncMsg, setSyncMsg] = useState("");
  const [authUser, setAuthUser] = useState<string | null>(null);

  useEffect(() => {
    // Load all saved sessions from DB on startup — filter out past ones
    fetchAllSessions().then((sessions) => {
      const upcoming = sessions.filter((s) => !isSlotPast(s.date, s.time));
      setEvents(upcoming);
      if (upcoming.length > 0) setView("schedule");
    });

    // Restore cached auth name
    const cached = localStorage.getItem("authUser");
    if (cached) setAuthUser(cached);

    // Refresh auth status from server
    checkAuthStatus().then((s) => {
      if (s.loggedIn) {
        const name = s.name || s.email || "Google User";
        setAuthUser(name);
        localStorage.setItem("authUser", name);
      } else {
        localStorage.removeItem("authUser");
        setAuthUser(null);
      }
    });

    // Handle redirect back from Google OAuth
    const params = new URLSearchParams(window.location.search);
    if (params.get("auth") === "success") {
      window.history.replaceState({}, "", "/");
      const pending = sessionStorage.getItem("pendingSync");
      if (pending) {
        sessionStorage.removeItem("pendingSync");
        const pendingEvents: StudyEvent[] = JSON.parse(pending);
        setEvents(pendingEvents);
        setView("schedule");
        doSync(pendingEvents);
      }
    }
  }, []);

  async function doSync(eventsToSync: StudyEvent[]) {
    setSyncing(true);
    setSyncMsg("");
    try {
      const msg = await syncToCalendar(eventsToSync);
      if (msg) setSyncMsg(msg);
    } catch (e: unknown) {
      setSyncMsg("Sync failed: " + (e instanceof Error ? e.message : String(e)));
    } finally {
      setSyncing(false);
    }
  }

  async function handleGenerate(
    topics: string[],
    interests: string[],
    freeSlots: string[],
    file?: File
  ) {
    setLoading(true);
    setError("");
    try {
      const result = file
        ? await uploadSyllabus(file, freeSlots, interests)
        : await generatePlan(topics, interests, freeSlots);

      // Merge with existing events, no duplicates by id, filter past slots
      setEvents((prev) => {
        const existingIds = new Set(prev.map((e) => e.id));
        const newOnes = result
          .filter((e) => !existingIds.has(e.id))
          .filter((e) => !isSlotPast(e.date, e.time));
        return [...prev, ...newOnes];
      });
      setView("schedule");
    } catch (e: unknown) {
      setError(e instanceof Error ? e.message : "Something went wrong");
    } finally {
      setLoading(false);
    }
  }

  async function handleSync() {
    sessionStorage.setItem("pendingSync", JSON.stringify(events));
    await doSync(events);
  }

  return (
    <div className="min-h-screen bg-[#0f1117] text-gray-100 font-sans">
      {/* Nav */}
      <nav className="border-b border-gray-800 px-8 py-4 flex items-center justify-between">
        <div className="flex items-center gap-3">
          <div className="w-8 h-8 rounded-lg bg-blue-600 flex items-center justify-center text-sm font-bold">S</div>
          <span className="font-semibold text-lg tracking-tight">StudyPlanner AI</span>
        </div>

        <div className="flex gap-1">
          <button
            onClick={() => setView("input")}
            className={`px-4 py-1.5 rounded-md text-sm font-medium transition ${view === "input" ? "bg-gray-800 text-white" : "text-gray-400 hover:text-white"
              }`}
          >
            Plan
          </button>
          <button
            onClick={() => setView("schedule")}
            className={`px-4 py-1.5 rounded-md text-sm font-medium transition ${view === "schedule"
                ? "bg-gray-800 text-white"
                : "text-gray-400 hover:text-white"
              }`}
          >
            Schedule{" "}
            {events.length > 0 && (
              <span className="ml-1 bg-blue-600 text-white text-xs px-1.5 py-0.5 rounded-full">
                {events.length}
              </span>
            )}
          </button>
        </div>

        <div className="flex items-center gap-3">
          {authUser && (
            <span className="text-xs text-green-400 flex items-center gap-1">
              <span className="w-1.5 h-1.5 rounded-full bg-green-400 inline-block" />
              {authUser}
            </span>
          )}
          {events.length > 0 && view === "schedule" && (
            <button
              onClick={handleSync}
              disabled={syncing}
              className="flex items-center gap-2 bg-green-600 hover:bg-green-500 disabled:opacity-50 px-4 py-1.5 rounded-md text-sm font-medium transition"
            >
              {syncing ? <span className="animate-spin inline-block">⟳</span> : <span>📅</span>}
              {syncing ? "Syncing..." : "Sync to Google Calendar"}
            </button>
          )}
        </div>
      </nav>

      {/* Messages */}
      {syncMsg && (
        <div className={`mx-8 mt-4 px-4 py-3 rounded-lg text-sm ${syncMsg.toLowerCase().includes("fail")
            ? "bg-red-900/40 text-red-300 border border-red-800"
            : "bg-green-900/40 text-green-300 border border-green-800"
          }`}>
          {syncMsg}
        </div>
      )}
      {error && (
        <div className="mx-8 mt-4 px-4 py-3 rounded-lg text-sm bg-red-900/40 text-red-300 border border-red-800">
          {error}
        </div>
      )}

      <main className="px-8 py-8">
        {view === "input" ? (
          <InputPanel onGenerate={handleGenerate} loading={loading} />
        ) : (
          <ScheduleView events={events} onBack={() => setView("input")} />
        )}
      </main>
    </div>
  );
}
