import api from './axios';

export const login = (mobile, password) =>
  api.post('/auth/login', { mobile, password });

export const register = (data) =>
  api.post('/auth/register', data);

export const getMe = () =>
  api.get('/auth/me');
