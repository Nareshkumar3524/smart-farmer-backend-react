import api from './axios';

export const createIssue = (formData) =>
  api.post('/issues', formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
  });

export const addImages = (issueId, formData) =>
  api.post(`/issues/${issueId}/images`, formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
  });

export const getMyIssues = (page = 0, size = 10) =>
  api.get('/issues', { params: { page, size } });

export const getIssue = (id) =>
  api.get(`/issues/${id}`);
