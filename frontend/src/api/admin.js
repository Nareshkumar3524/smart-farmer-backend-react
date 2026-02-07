import api from './axios';

export const getAllIssues = (params = {}) =>
  api.get('/admin/issues', { params });

export const addResponse = (issueId, solutionText) =>
  api.post(`/admin/issues/${issueId}/response`, { solutionText });

export const updateStatus = (issueId, status) =>
  api.patch(`/admin/issues/${issueId}/status`, { status });
