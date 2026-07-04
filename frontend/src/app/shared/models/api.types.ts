export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
  errors?: string[];
  timestamp: string;
}

export interface PagedResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  first: boolean;
  last: boolean;
  empty: boolean;
}

export interface DashboardData {
  totalBooks: number;
  availableBooks: number;
  issuedBooks: number;
  reservedBooks: number;
  overdueBooks: number;
  totalStudents: number;
  totalLibrarians: number;
  fineCollected: number;
  monthlyIssues: MonthlyIssueData[];
  categoryDistribution: CategoryDistribution[];
  topBorrowedBooks: TopBorrowedBook[];
}

export interface MonthlyIssueData {
  year: number;
  month: number;
  count: number;
}

export interface CategoryDistribution {
  categoryName: string;
  count: number;
  percentage: number;
}

export interface TopBorrowedBook {
  bookId: number;
  bookTitle: string;
  isbn: string;
  authorName: string;
  borrowCount: number;
}

export interface Book {
  id: number;
  isbn: string;
  title: string;
  authorName: string;
  authorId: number;
  publisherName: string;
  publisherId: number;
  categoryName: string;
  categoryId: number;
  language: string;
  edition: string;
  price: number;
  shelfNumber: string;
  quantity: number;
  availableCopies: number;
  reservedCopies: number;
  description: string;
  coverImage: string;
  publicationYear: number;
  pageCount: number;
  active: boolean;
  createdAt: string;
  updatedAt: string;
}

export interface BookIssue {
  id: number;
  bookId: number;
  bookTitle: string;
  bookIsbn: string;
  issuedByName: string;
  issuedById: number;
  studentName: string;
  studentId: number;
  studentEmail: string;
  issueDate: string;
  dueDate: string;
  returnDate: string;
  renewCount: number;
  status: 'ISSUED' | 'RENEWED' | 'RETURNED' | 'OVERDUE' | 'LOST';
  fineAmount: number;
  finePaid: boolean;
  notes: string;
  isOverdue: boolean;
  overdueDays: number;
  createdAt: string;
}

export interface User {
  id: number;
  username: string;
  email: string;
  firstName: string;
  lastName: string;
  fullName: string;
  phone: string;
  profileImage: string;
  enabled: boolean;
  roles: string[];
  lastLogin: string;
  createdAt: string;
}

export interface Author {
  id: number;
  name: string;
  biography: string;
  birthDate: string;
  nationality: string;
  imageUrl: string;
  email: string;
  phone: string;
  website: string;
  active: boolean;
  createdAt: string;
}

export interface Category {
  id: number;
  name: string;
  description: string;
  active: boolean;
  createdAt: string;
}

export interface Publisher {
  id: number;
  name: string;
  address: string;
  city: string;
  state: string;
  country: string;
  zipCode: string;
  phone: string;
  email: string;
  website: string;
  active: boolean;
  createdAt: string;
}
