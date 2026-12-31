import { createContext, useCallback, useContext, useEffect, useState, type ReactNode } from 'react';
import { alpsApi } from '../services/alpsApi';
import { getStoredToken, setStoredToken } from '../services/apiClient';
import type { RoleName, UserProfileResponse } from '../types/api';

interface AuthContextValue {
  user: UserProfileResponse | null;
  loading: boolean;
  login: (identifier: string, password: string) => Promise<UserProfileResponse>;
  logout: () => Promise<void>;
  refreshUser: () => Promise<void>;
}

const AuthContext = createContext<AuthContextValue | null>(null);

export function getHomePathForRole(role: RoleName): string {
  switch (role) {
    case 'ADMIN':
      return '/admin';
    case 'ADVISOR':
      return '/advisor';
    case 'STUDENT':
    default:
      return '/student';
  }
}

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<UserProfileResponse | null>(null);
  const [loading, setLoading] = useState<boolean>(() => Boolean(getStoredToken()));

  const refreshUser = useCallback(async () => {
    const token = getStoredToken();
    if (!token) {
      setUser(null);
      setLoading(false);
      return;
    }
    try {
      const me = await alpsApi.getMe();
      setUser(me);
    } catch {
      setStoredToken(null);
      setUser(null);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    void refreshUser();
  }, [refreshUser]);

  const login = useCallback(async (identifier: string, password: string) => {
    const res = await alpsApi.login(identifier, password);
    setStoredToken(res.accessToken);
    setUser(res.user);
    return res.user;
  }, []);

  const logout = useCallback(async () => {
    try {
      await alpsApi.logout();
    } catch {
      // Clear local session even if backend token already expired
    } finally {
      setStoredToken(null);
      setUser(null);
    }
  }, []);

  return (
    <AuthContext.Provider value={{ user, loading, login, logout, refreshUser }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth(): AuthContextValue {
  const ctx = useContext(AuthContext);
  if (!ctx) {
    throw new Error('useAuth phải được dùng bên trong AuthProvider');
  }
  return ctx;
}
