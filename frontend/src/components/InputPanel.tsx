import { useState } from "react";

interface Props {
  onGenerate: (
    topics: string[],
    interests: string[],
    freeSlots: string[],
    file?: File
  ) => void;
  loading: boolean;
}

export default function InputPanel({ onGenerate, loading }: Props) {
  const [mode, setMode] = useState<"manual" | "upload">("manual");
  const [topicInput, setTopicInput] = useState("");
  const [topics, setTopics] = useState<string[]>([]);
  const [interestInput, setInterestInput] = useState("");
  const [interests, setInterests] = useState<string[]>([]);
  const [file, setFile] = useState<File | null>(null);
  const [slots, setSlots] = useState<string[]>([]);
  const [slotDate, setSlotDate] = useState("");
  const [slotTime, setSlotTime] = useState("08:00 AM");

  const timeOptions = [
    "06:00 AM","07:00 AM","08:00 AM","09:00 AM","10:00 AM","11:00 AM",
    "12:00 PM","01:00 PM","02:00 PM","03:00 PM","04:00 PM","05:00 PM",
    "06:00 PM","07:00 PM","08:00 PM","09:00 PM",
  ];

  function addTag(
    val: string,
    list: string[],
    setList: (v: string[]) => void,
    setInput: (v: string) => void
  ) {
    const trimmed = val.trim();
    if (trimmed && !list.includes(trimmed)) setList([...list, trimmed]);
    setInput("");
  }

  function addSlot() {
    if (!slotDate) return;
    const slot = `${slotDate} ${slotTime}`;
    if (!slots.includes(slot)) setSlots([...slots, slot]);
  }

  function handleSubmit() {
    if (slots.length === 0) return;
    if (mode === "upload" && file) {
      onGenerate([], interests, slots, file);
    } else {
      onGenerate(topics, interests, slots);
    }
  }

  const canSubmit = slots.length > 0 && (mode === "upload" ? !!file : topics.length > 0 || interests.length > 0);

  return (
    <div className="max-w-3xl mx-auto">
      <div className="mb-8">
        <h1 className="text-3xl font-bold mb-1">Build your study plan</h1>
        <p className="text-gray-400 text-sm">Add your topics, pick your free slots, and let AI do the rest.</p>
      </div>

      {/* Mode toggle */}
      <div className="flex gap-2 mb-6 p-1 bg-gray-900 rounded-lg w-fit">
        <button
          onClick={() => setMode("manual")}
          className={`px-4 py-1.5 rounded-md text-sm font-medium transition ${mode === "manual" ? "bg-gray-700 text-white" : "text-gray-400 hover:text-white"}`}
        >
          Enter topics manually
        </button>
        <button
          onClick={() => setMode("upload")}
          className={`px-4 py-1.5 rounded-md text-sm font-medium transition ${mode === "upload" ? "bg-gray-700 text-white" : "text-gray-400 hover:text-white"}`}
        >
          Upload syllabus
        </button>
      </div>

      <div className="space-y-6">
        {/* Topics or file */}
        {mode === "manual" ? (
          <Section title="Topics" subtitle="What do you need to study?">
            <TagInput
              value={topicInput}
              onChange={setTopicInput}
              onAdd={() => addTag(topicInput, topics, setTopics, setTopicInput)}
              placeholder="e.g. Dynamic Programming"
              tags={topics}
              onRemove={(t) => setTopics(topics.filter((x) => x !== t))}
              color="blue"
            />
          </Section>
        ) : (
          <Section title="Syllabus file" subtitle="Upload a PDF or DOCX">
            <label className="flex flex-col items-center justify-center w-full h-32 border-2 border-dashed border-gray-700 rounded-xl cursor-pointer hover:border-blue-500 transition bg-gray-900/50">
              <input
                type="file"
                accept=".pdf,.docx"
                className="hidden"
                onChange={(e) => setFile(e.target.files?.[0] || null)}
              />
              {file ? (
                <div className="text-center">
                  <div className="text-blue-400 font-medium">{file.name}</div>
                  <div className="text-gray-500 text-xs mt-1">{(file.size / 1024).toFixed(1)} KB</div>
                </div>
              ) : (
                <div className="text-center text-gray-500">
                  <div className="text-2xl mb-1">📄</div>
                  <div className="text-sm">Click to upload PDF or DOCX</div>
                </div>
              )}
            </label>
          </Section>
        )}

        {/* Interests */}
        <Section title="Interests" subtitle="Optional — fills remaining slots">
          <TagInput
            value={interestInput}
            onChange={setInterestInput}
            onAdd={() => addTag(interestInput, interests, setInterests, setInterestInput)}
            placeholder="e.g. Machine Learning"
            tags={interests}
            onRemove={(t) => setInterests(interests.filter((x) => x !== t))}
            color="purple"
          />
        </Section>

        {/* Free slots */}
        <Section title="Free time slots" subtitle="When are you available to study?">
          <div className="flex gap-3 mb-3 flex-wrap">
            <input
              type="date"
              value={slotDate}
              onChange={(e) => setSlotDate(e.target.value)}
              className="bg-gray-900 border border-gray-700 rounded-lg px-3 py-2 text-sm focus:outline-none focus:border-blue-500"
            />
            <select
              value={slotTime}
              onChange={(e) => setSlotTime(e.target.value)}
              className="bg-gray-900 border border-gray-700 rounded-lg px-3 py-2 text-sm focus:outline-none focus:border-blue-500"
            >
              {timeOptions.map((t) => (
                <option key={t}>{t}</option>
              ))}
            </select>
            <button
              onClick={addSlot}
              disabled={!slotDate}
              className="bg-gray-700 hover:bg-gray-600 disabled:opacity-40 px-4 py-2 rounded-lg text-sm font-medium transition"
            >
              + Add slot
            </button>
          </div>
          {slots.length > 0 && (
            <div className="flex flex-wrap gap-2">
              {slots.map((s) => (
                <span key={s} className="flex items-center gap-1.5 bg-gray-800 border border-gray-700 px-3 py-1 rounded-full text-xs">
                  🕐 {s}
                  <button onClick={() => setSlots(slots.filter((x) => x !== s))} className="text-gray-500 hover:text-red-400 ml-1">×</button>
                </span>
              ))}
            </div>
          )}
        </Section>

        {/* Generate button */}
        <button
          onClick={handleSubmit}
          disabled={!canSubmit || loading}
          className="w-full py-3 rounded-xl font-semibold text-sm transition bg-blue-600 hover:bg-blue-500 disabled:opacity-40 disabled:cursor-not-allowed flex items-center justify-center gap-2"
        >
          {loading ? (
            <>
              <span className="animate-spin inline-block">⟳</span>
              Generating your plan...
            </>
          ) : (
            "Generate Study Plan →"
          )}
        </button>
      </div>
    </div>
  );
}

function Section({ title, subtitle, children }: { title: string; subtitle: string; children: React.ReactNode }) {
  return (
    <div className="bg-gray-900/60 border border-gray-800 rounded-xl p-5">
      <div className="mb-3">
        <div className="font-semibold text-sm">{title}</div>
        <div className="text-gray-500 text-xs mt-0.5">{subtitle}</div>
      </div>
      {children}
    </div>
  );
}

function TagInput({
  value, onChange, onAdd, placeholder, tags, onRemove, color,
}: {
  value: string;
  onChange: (v: string) => void;
  onAdd: () => void;
  placeholder: string;
  tags: string[];
  onRemove: (t: string) => void;
  color: "blue" | "purple";
}) {
  const colorClass = color === "blue"
    ? "bg-blue-900/40 border-blue-800 text-blue-300"
    : "bg-purple-900/40 border-purple-800 text-purple-300";

  return (
    <div>
      <div className="flex gap-2 mb-3">
        <input
          value={value}
          onChange={(e) => onChange(e.target.value)}
          onKeyDown={(e) => e.key === "Enter" && onAdd()}
          placeholder={placeholder}
          className="flex-1 bg-gray-800 border border-gray-700 rounded-lg px-3 py-2 text-sm focus:outline-none focus:border-blue-500"
        />
        <button
          onClick={onAdd}
          className="bg-gray-700 hover:bg-gray-600 px-4 py-2 rounded-lg text-sm font-medium transition"
        >
          Add
        </button>
      </div>
      {tags.length > 0 && (
        <div className="flex flex-wrap gap-2">
          {tags.map((t) => (
            <span key={t} className={`flex items-center gap-1.5 border px-3 py-1 rounded-full text-xs ${colorClass}`}>
              {t}
              <button onClick={() => onRemove(t)} className="opacity-60 hover:opacity-100 ml-1">×</button>
            </span>
          ))}
        </div>
      )}
    </div>
  );
}
