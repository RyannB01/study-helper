import type { StudyEvent } from "./types";

const BASE = "http://localhost:8080/api";

export async function generatePlan(
  topics: string[],
  interests: string[],
  freeSlots: string[]
): Promise<StudyEvent[]> {
  const res = await fetch(`${BASE}/generate`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ topics, interests, freeSlots }),
  });
  if (!res.ok) throw new Error(await res.text());
  return res.json();
}

export async function uploadSyllabus(
  file: File,
  freeSlots: string[],
  interests: string[]
): Promise<StudyEvent[]> {
  const form = new FormData();
  form.append("file", file);
  freeSlots.forEach((s) => form.append("freeSlots", s));
  interests.forEach((i) => form.append("interests", i));

  const res = await fetch(`${BASE}/upload`, { method: "POST", body: form });
  if (!res.ok) throw new Error(await res.text());
  return res.json();
}

export async function fetchAllSessions(): Promise<StudyEvent[]> {
  try {
    const res = await fetch(`${BASE}/sessions`);
    if (!res.ok) return [];
    return res.json();
  } catch {
    return [];
  }
}

export async function checkAuthStatus(): Promise<{ loggedIn: boolean; name?: string; email?: string }> {
  try {
    const res = await fetch(`${BASE}/auth/status`, { credentials: "include" });
    return res.json();
  } catch {
    return { loggedIn: false };
  }
}

export async function syncToCalendar(events: StudyEvent[]): Promise<string> {
  const auth = await checkAuthStatus();
  if (!auth.loggedIn) {
    window.location.href = "http://localhost:8080/oauth2/authorization/google";
    return "";
  }

  const res = await fetch(`${BASE}/sync`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    credentials: "include",
    body: JSON.stringify(events),
  });

  if (res.status === 401) {
    window.location.href = "http://localhost:8080/oauth2/authorization/google";
    return "";
  }

  if (!res.ok) throw new Error(await res.text());
  return res.text();
}
