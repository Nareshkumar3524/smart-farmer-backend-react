import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider, useAuth } from './context/AuthContext';
import Login from './components/Login';
import Register from './components/Register';
import Dashboard from './components/Dashboard';
import IssueForm from './components/IssueForm';
import IssueDetail from './components/IssueDetail';
import AdminPanel from './components/AdminPanel';
import PrivateRoute from './components/PrivateRoute';
import Layout from './components/Layout';
import './App.css';

function AppRoutes() {
  const { user, loading } = useAuth();

  if (loading) {
    return <div className="loading-screen">Loading...</div>;
  }

  return (
    <Routes>
      <Route path="/login" element={user ? <Navigate to={user.role === 'FARMER' ? '/dashboard' : '/admin'} replace /> : <Login />} />
      <Route path="/register" element={user ? <Navigate to="/dashboard" replace /> : <Register />} />

      <Route path="/" element={<Layout />}>
        <Route index element={<Navigate to={user ? (user.role === 'FARMER' ? '/dashboard' : '/admin') : '/login'} replace />} />
        <Route path="dashboard" element={<PrivateRoute><Dashboard /></PrivateRoute>} />
        <Route path="issues/new" element={<PrivateRoute><IssueForm /></PrivateRoute>} />
        <Route path="issues/:id" element={<PrivateRoute><IssueDetail /></PrivateRoute>} />
        <Route path="admin" element={<PrivateRoute requireAdmin><AdminPanel /></PrivateRoute>} />
      </Route>

      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}

export default function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <AppRoutes />
      </AuthProvider>
    </BrowserRouter>
  );
}
