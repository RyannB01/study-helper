import { useState } from "react";
import type { StudyEvent } from "../types";
import EventCard from "./EventCard";

interface Props {
    events: StudyEvent[];
    onBack: () => void;
}

export default function ScheduleView({ events, onBack }: Props) {
    const [expandedIdx, setExpandedIdx] = useState<number | null>(null);

    // Group events by date
    const grouped = events.reduce<Record<string, StudyEvent[]>>((acc, e) => {
        if (!acc[e.date]) acc[e.date] = [];
        acc[e.date].push(e);
        return acc;
    }, {});

    const sortedDates = Object.keys(grouped).sort();

    const difficultyLabel = (d: number) =>
        d === 3 ? "Hard" : d === 2 ? "Medium" : "Easy";

    const difficultyColor = (d: number) =>
        d === 3 ? "text-red-400" : d === 2 ? "text-yellow-400" : "text-green-400";

    return (
        <div className="max-w-4xl mx-auto">
            {/* Header */}
            <div className="flex items-center justify-between mb-8">
                <div>
                    <h1 className="text-3xl font-bold mb-1">Your Study Plan</h1>
                    <p className="text-gray-400 text-sm">{events.length} sessions across {sortedDates.length} day{sortedDates.length !== 1 ? "s" : ""}</p>
                </div>
                <button
                    onClick={onBack}
                    className="text-sm text-gray-400 hover:text-white border border-gray-700 hover:border-gray-500 px-4 py-2 rounded-lg transition"
                >
                    ← Edit plan
                </button>
            </div>

            {/* Stats row */}
            <div className="grid grid-cols-3 gap-4 mb-8">
                <StatCard
                    label="Total sessions"
                    value={events.length.toString()}
                    icon="📚"
                />
                <StatCard
                    label="Hard topics"
                    value={events.filter((e) => e.difficulty === 3).length.toString()}
                    icon="🔥"
                />
                <StatCard
                    label="Days covered"
                    value={sortedDates.length.toString()}
                    icon="📅"
                />
            </div>

            {/* Schedule by date */}
            {sortedDates.length === 0 ? (
                <div className="flex flex-col items-center justify-center py-24 text-center">
                    <div className="text-5xl mb-4">📭</div>
                    <div className="text-gray-300 font-semibold text-lg mb-2">No upcoming sessions</div>
                    <div className="text-gray-500 text-sm">All scheduled slots have passed, or you haven't created a plan yet.</div>
                </div>
            ) : (
            <div className="space-y-8">
                {sortedDates.map((date) => (
                    <div key={date}>
                        {/* Date header */}
                        <div className="flex items-center gap-3 mb-4">
                            <div className="bg-blue-600 text-white text-xs font-bold px-3 py-1 rounded-full">
                                {formatDate(date)}
                            </div>
                            <div className="flex-1 h-px bg-gray-800" />
                            <span className="text-gray-500 text-xs">{grouped[date].length} session{grouped[date].length !== 1 ? "s" : ""}</span>
                        </div>

                        {/* Events */}
                        <div className="space-y-3">
                            {grouped[date].map((event, _i) => {
                                const globalIdx = events.indexOf(event);
                                return (
                                    <EventCard
                                        key={globalIdx}
                                        event={event}
                                        expanded={expandedIdx === globalIdx}
                                        onToggle={() =>
                                            setExpandedIdx(expandedIdx === globalIdx ? null : globalIdx)
                                        }
                                        difficultyLabel={difficultyLabel(event.difficulty)}
                                        difficultyColor={difficultyColor(event.difficulty)}
                                    />
                                );
                            })}
                        </div>
                    </div>
                ))}
            </div>
            )}
        </div>
    );
}

function StatCard({ label, value, icon }: { label: string; value: string; icon: string }) {
    return (
        <div className="bg-gray-900/60 border border-gray-800 rounded-xl p-4 flex items-center gap-4">
            <div className="text-2xl">{icon}</div>
            <div>
                <div className="text-2xl font-bold">{value}</div>
                <div className="text-gray-400 text-xs">{label}</div>
            </div>
        </div>
    );
}

function formatDate(dateStr: string) {
    const d = new Date(dateStr + "T00:00:00");
    return d.toLocaleDateString("en-US", { weekday: "short", month: "short", day: "numeric" });
}
