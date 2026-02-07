import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { getMyIssues } from '../api/issues';

const STATUS_COLORS = {
  OPEN: '#f59e0b',
  IN_PROGRESS: '#3b82f6',
  RESOLVED: '#22c55e',
};

const CATEGORY_LABELS = {
  CROP_DISEASE: 'Crop Disease',
  PEST: 'Pest',
  SOIL: 'Soil',
  IRRIGATION: 'Irrigation',
  OTHER: 'Other',
};

export default function IssueList() {
  const [issues, setIssues] = useState([]);
  const [loading, setLoading] = useState(true);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);

  useEffect(() => {
    getMyIssues(page, 10)
      .then((res) => {
        setIssues(res.data.content);
        setTotalPages(res.data.totalPages);
      })
      .catch(() => setIssues([]))
      .finally(() => setLoading(false));
  }, [page]);

  if (loading) return <div className="loading">Loading...</div>;

  return (
    <div className="issue-list">
      <h2>My Issues</h2>
      {issues.length === 0 ? (
        <p className="empty">No issues yet. <Link to="/issues/new">Create one</Link></p>
      ) : (
        <>
          <div className="cards">
            {issues.map((issue) => (
              <Link key={issue.id} to={`/issues/${issue.id}`} className="card">
                <div className="card-header">
                  <span className="badge" style={{ background: STATUS_COLORS[issue.status] }}>
                    {issue.status}
                  </span>
                  <span className="category">{CATEGORY_LABELS[issue.category]}</span>
                </div>
                <h3>{issue.title}</h3>
                <p className="truncate">{issue.description}</p>
                <div className="card-footer">
                  <small>{new Date(issue.createdAt).toLocaleDateString()}</small>
                  {issue.responses?.length > 0 && (
                    <span className="response-count">{issue.responses.length} response(s)</span>
                  )}
                </div>
              </Link>
            ))}
          </div>
          {totalPages > 1 && (
            <div className="pagination">
              <button disabled={page === 0} onClick={() => setPage((p) => p - 1)}>
                Previous
              </button>
              <span>Page {page + 1} of {totalPages}</span>
              <button disabled={page >= totalPages - 1} onClick={() => setPage((p) => p + 1)}>
                Next
              </button>
            </div>
          )}
        </>
      )}
    </div>
  );
}
