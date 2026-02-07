import { Link } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import IssueList from './IssueList';

export default function Dashboard() {
  const { user } = useAuth();

  return (
    <div className="dashboard">
      <header className="dashboard-header">
        <h1>Welcome, {user?.name}</h1>
        <nav>
          <Link to="/dashboard">My Issues</Link>
          <Link to="/issues/new">Report Issue</Link>
        </nav>
      </header>
      <IssueList />
    </div>
  );
}
