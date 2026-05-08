export interface Flashcard {
  question: string;
  answer: string;
}

export interface StudyEvent {
  id?: number;
  title: string;
  displayTitle: string;
  date: string;
  time: string;
  priority: number;
  difficulty: number;
  videoUrl: string;
  articleUrl: string;
  summary: string;
  flashcards: Flashcard[];
}
