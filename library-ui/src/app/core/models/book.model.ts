export type BookCategory =
  | 'FICTION' | 'NON_FICTION' | 'SCIENCE'
  | 'TECHNOLOGY' | 'HISTORY' | 'BIOGRAPHY' | 'CHILDREN';

export interface Book {
  id: number;
  title: string;
  author: string;
  isbn: string;
  category: BookCategory | null;
  totalCopies: number;
  availableCopies: number;
  shelfLocation: string | null;
  deleted: boolean;
  createdAt: string;
  updatedAt: string;
}

export interface BookRequest {
  title: string;
  author: string;
  isbn: string;
  category: BookCategory | null;
  totalCopies: number;
  availableCopies: number;
  shelfLocation: string | null;
}

export interface BookSearch {
  title?: string;
  author?: string;
  isbn?: string;
  category?: BookCategory | null;
}

export const BOOK_CATEGORIES: BookCategory[] = [
  'FICTION', 'NON_FICTION', 'SCIENCE', 'TECHNOLOGY', 'HISTORY', 'BIOGRAPHY', 'CHILDREN'
];
