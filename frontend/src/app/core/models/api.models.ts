export type TaskStatus = 'TODO' | 'IN_PROGRESS' | 'DONE';
export type TaskPriority = 'LOW' | 'MEDIUM' | 'HIGH';
export type TeamRole = 'OWNER' | 'MEMBER';

export interface User {
  id: string;
  email: string;
  fullName: string;
}

export interface AuthResponse {
  token: string;
  expiresInMs: number;
  user: User;
}

export interface TeamMember {
  user: User;
  role: TeamRole;
}

export interface Team {
  id: string;
  name: string;
  description?: string;
  owner: User;
  members: TeamMember[];
}

export interface Task {
  id: string;
  teamId: string;
  title: string;
  description?: string;
  status: TaskStatus;
  priority: TaskPriority;
  dueDate?: string | null;
  createdBy: User;
  assignee?: User | null;
  createdAt: string;
  updatedAt: string;
}

export interface Comment {
  id: string;
  taskId: string;
  content: string;
  author: User;
  createdAt: string;
}
