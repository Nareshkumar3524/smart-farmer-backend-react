import { Outlet } from 'react-router-dom';
import { Link } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function Layout() {
  const { user, logout, isFarmer, isAdminOrExpert } = useAuth();

  if (!user) return <Outlet />;

  return (
    <div className="app-layout">
      <header className="app-header">
        <Link to="/" className="logo">Smart Farmer</Link>
        <nav>
          {isFarmer && (
            <>
              <Link to="/dashboard">Dashboard</Link>
              <Link to="/issues/new">Report Issue</Link>
            </>
          )}
          {isAdminOrExpert && <Link to="/admin">Admin Panel</Link>}
          <span className="user">{user.name}</span>
          <button onClick={logout} className="btn-logout">Logout</button>
        </nav>
      </header>
      <main className="app-main">
        <Outlet />
      </main>
    </div>
  );
}
