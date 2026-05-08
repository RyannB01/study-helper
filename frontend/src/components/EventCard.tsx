import { useState } from "react";
import type { StudyEvent } from "../types";

interface Props {
  event: StudyEvent;
  expanded: boolean;
  onToggle: () => void;
  difficultyLabel: string;
  difficultyColor: string;
}

function isSlotActive(date: string, time: string): boolean {
  try {
    const [year, month, day] = date.split("-").map(Number);
    const match = time.match(/(\d+):(\d+)\s*(AM|PM)/i);
    if (!match) return false;
    let hours = parseInt(match[1]);
    const minutes = parseInt(match[2]);
    const period = match[3].toUpperCase();
    if (period === "PM" && hours !== 12) hours += 12;
    if (period === "AM" && hours === 12) hours = 0;
    const slotTime = new Date(year, month - 1, day, hours, minutes);
    return new Date() >= slotTime;
  } catch {
    return false;
  }
}

export default function EventCard({ event, expanded, onToggle, difficultyLabel, difficultyColor }: Props) {
  const [flippedCard, setFlippedCard] = useState<number | null>(null);
  const active = isSlotActive(event.date, event.time);

  return (
    <div className={`border rounded-xl overflow-hidden transition-all ${
      active ? "bg-gray-900/60 border-gray-700" : "bg-gray-900/30 border-gray-800/60"
    }`}>
      {/* Card header */}
      <button
        onClick={onToggle}
        className="w-full flex items-center gap-4 px-5 py-4 hover:bg-gray-800/40 transition text-left"
      >
        <div className="text-xs text-gray-400 w-20 shrink-0 font-mono">{event.time}</div>

        <div className="flex-1 font-semibold text-sm">
          {event.displayTitle || event.title}
        </div>

        {/* Active indicator */}
        {active && (
          <span className="text-xs bg-blue-600/20 text-blue-400 border border-blue-700/40 px-2 py-0.5 rounded-full shrink-0">
            Now
          </span>
        )}

        <span className={`text-xs font-medium ${difficultyColor} shrink-0`}>
          {difficultyLabel}
        </span>

        <span className={`text-gray-500 text-xs transition-transform duration-200 ${expanded ? "rotate-180" : ""}`}>▼</span>
      </button>

      {/* Expanded content */}
      {expanded && (
        <div className="border-t border-gray-800 px-5 py-5 space-y-4">

          {/* Summary always shown */}
          {event.summary && (
            <div>
              <div className="text-xs text-gray-500 uppercase tracking-wider mb-2 font-medium">Summary</div>
              <p className="text-sm text-gray-300 leading-relaxed">{event.summary}</p>
            </div>
          )}

          {/* Resources + flashcards only unlock when slot time has arrived */}
          {active ? (
            <>
              {/* Resources */}
              <div>
                <div className="text-xs text-gray-500 uppercase tracking-wider mb-2 font-medium">Resources</div>
                <div className="flex flex-wrap gap-3">
                  {event.videoUrl && (
                    <a
                      href={event.videoUrl}
                      target="_blank"
                      rel="noopener noreferrer"
                      className="flex items-center gap-2 bg-red-900/30 border border-red-800/50 hover:border-red-600 text-red-300 px-3 py-1.5 rounded-lg text-xs font-medium transition"
                    >
                      ▶ Watch on YouTube
                    </a>
                  )}
                  {event.articleUrl && (
                    <a
                      href={event.articleUrl}
                      target="_blank"
                      rel="noopener noreferrer"
                      className="flex items-center gap-2 bg-blue-900/30 border border-blue-800/50 hover:border-blue-600 text-blue-300 px-3 py-1.5 rounded-lg text-xs font-medium transition"
                    >
                      📖 Read Article
                    </a>
                  )}
                </div>
              </div>

              {/* Flashcards */}
              {event.flashcards?.length > 0 && (
                <div>
                  <div className="text-xs text-gray-500 uppercase tracking-wider mb-3 font-medium">
                    Flashcards — click to flip
                  </div>
                  <div className="grid grid-cols-1 sm:grid-cols-3 gap-3">
                    {event.flashcards.map((card, i) => (
                      <div
                        key={i}
                        onClick={() => setFlippedCard(flippedCard === i ? null : i)}
                        className="cursor-pointer bg-gray-800 border border-gray-700 rounded-xl p-4 min-h-[90px] flex items-center justify-center transition select-none hover:border-gray-600"
                      >
                        <p className="text-xs text-center leading-relaxed text-gray-200">
                          {flippedCard === i ? card.answer : card.question}
                        </p>
                      </div>
                    ))}
                  </div>
                  <p className="text-xs text-gray-600 mt-2">
                    {flippedCard !== null ? "Showing answers — click to flip back" : "Showing questions — click to reveal answer"}
                  </p>
                </div>
              )}
            </>
          ) : (
            <div className="flex items-center gap-2 text-xs text-gray-500 bg-gray-800/40 border border-gray-700/40 rounded-lg px-4 py-3">
              <span>🔒</span>
              <span>Resources and flashcards unlock when this session starts at {event.time}</span>
            </div>
          )}
        </div>
      )}
    </div>
  );
}
