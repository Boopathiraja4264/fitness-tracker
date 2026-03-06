import React, { createContext, useContext, useState, useEffect } from 'react';
import { User } from '../types';
import { authApi } from '../services/api';

interface Ctx { user: User | null; login: (e: string, p: string) => Promise<void>; register: (n: string, e: string, p: string) => Promise<void>; logout: () => void; loading: boolean; }
const AuthContext = createContext<Ctx>(null!);

export const AuthProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [user, setUser] = useState<User | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const token = localStorage.getItem('token'), email = localStorage.getItem('email'), fullName = localStorage.getItem('fullName');
    if (token && email && fullName) setUser({ token, email, fullName });
    setLoading(false);
  }, []);

  const login = async (email: string, password: string) => {
    const { data } = await authApi.login(email, password);
    localStorage.setItem('token', data.token); localStorage.setItem('email', data.email); localStorage.setItem('fullName', data.fullName);
    setUser(data);
  };
  const register = async (fullName: string, email: string, password: string) => {
    const { data } = await authApi.register(fullName, email, password);
    localStorage.setItem('token', data.token); localStorage.setItem('email', data.email); localStorage.setItem('fullName', data.fullName);
    setUser(data);
  };
  const logout = () => { localStorage.clear(); setUser(null); };

  return <AuthContext.Provider value={{ user, login, register, logout, loading }}>{children}</AuthContext.Provider>;
};

export const useAuth = () => useContext(AuthContext);
