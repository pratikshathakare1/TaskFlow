export interface Subtask {
  id: number;
  title: string;
  isComplete: boolean;
  completedAt?: string | null;
}
