export interface AuthSession {
  userId: string;
  email: string;
  fullName: string;
  token: string;
  role?: 'ADMIN' | 'CLIENTE';
  remember: boolean;
}
