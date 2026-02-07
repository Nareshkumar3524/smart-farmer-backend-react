import { useState, useEffect } from 'react';
import { getAllIssues, addResponse, updateStatus } from '../api/admin';
import { getImageUrl } from '../api/axios';

const STATUS_COLORS = { OPEN: '#f59e0b', IN_PROGRESS: '#3b82f6', RESOLVED: '#22c55e' };
const CATEGORY_LABELS = {
  CROP_DISEASE: 'Crop Disease',
  PEST: 'Pest',
  SOIL: 'Soil',
  IRRIGATION: 'Irrigation',
  OTHER: 'Other',
};

export default function AdminPanel() {
  const [issues, setIssues] = useState([]);
  const [loading, setLoading] = useState(true);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [category, setCategory] = useState('');
  const [status, setStatus] = useState('');
  const [selectedIssue, setSelectedIssue] = useState(null);
  const [solutionText, setSolutionText] = useState('');
  const [submitLoading, setSubmitLoading] = useState(false);

  const fetchIssues = () => {
    setLoading(true);
    getAllIssues({
      page,
      size: 10,
      category: category || undefined,
      status: status || undefined,
    })
      .then((res) => {
        setIssues(res.data.content);
        setTotalPages(res.data.totalPages);
      })
      .catch(() => setIssues([]))
      .finally(() => setLoading(false));
  };

  useEffect(() => {
    fetchIssues();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [page, category, status]);

  const handleAddResponse = async (e) => {
    e.preventDefault();
    if (!selectedIssue || !solutionText.trim()) return;
    setSubmitLoading(true);
    try {
      await addResponse(selectedIssue.id, solutionText.trim());
      setSelectedIssue(null);
      setSolutionText('');
      fetchIssues();
    } catch (err) {
      alert(err.response?.data?.message || 'Failed to add response');
    } finally {
      setSubmitLoading(false);
    }
  };

  const handleStatusChange = async (issueId, newStatus) => {
    try {
      await updateStatus(issueId, newStatus);
      fetchIssues();
      if (selectedIssue?.id === issueId) {
        setSelectedIssue((s) => (s ? { ...s, status: newStatus } : null));
      }
    } catch (err) {
      alert(err.response?.data?.message || 'Failed to update status');
    }
  };

  return (
    <div className="admin-panel">
      <h1>Admin / Expert Panel</h1>

      <div className="filters">
        <select value={category} onChange={(e) => { setCategory(e.target.value); setPage(0); }}>
          <option value="">All Categories</option>
          {Object.entries(CATEGORY_LABELS).map(([v, l]) => (
            <option key={v} value={v}>{l}</option>
          ))}
        </select>
        <select value={status} onChange={(e) => { setStatus(e.target.value); setPage(0); }}>
          <option value="">All Statuses</option>
          <option value="OPEN">OPEN</option>
          <option value="IN_PROGRESS">IN_PROGRESS</option>
          <option value="RESOLVED">RESOLVED</option>
        </select>
      </div>

      {loading ? (
        <div className="loading">Loading...</div>
      ) : (
        <>
          <div className="admin-grid">
            <div className="issue-table">
              <table>
                <thead>
                  <tr>
                    <th>Title</th>
                    <th>Category</th>
                    <th>Status</th>
                    <th>Farmer</th>
                    <th>Date</th>
                    <th>Action</th>
                  </tr>
                </thead>
                <tbody>
                  {issues.map((issue) => (
                    <tr
                      key={issue.id}
                      className={selectedIssue?.id === issue.id ? 'selected' : ''}
                    >
                      <td>{issue.title}</td>
                      <td>{CATEGORY_LABELS[issue.category]}</td>
                      <td>
                        <span className="badge" style={{ background: STATUS_COLORS[issue.status] }}>
                          {issue.status}
                        </span>
                      </td>
                      <td>{issue.farmerName}</td>
                      <td>{new Date(issue.createdAt).toLocaleDateString()}</td>
                      <td>
                        <button onClick={() => setSelectedIssue(issue)}>View</button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>

            {selectedIssue && (
              <div className="issue-detail-panel">
                <h3>{selectedIssue.title}</h3>
                <div className="detail-meta">
                  <span className="badge" style={{ background: STATUS_COLORS[selectedIssue.status] }}>
                    {selectedIssue.status}
                  </span>
                  <span>{CATEGORY_LABELS[selectedIssue.category]}</span>
                  <span>By {selectedIssue.farmerName}</span>
                </div>
                <p>{selectedIssue.description}</p>

                {selectedIssue.imagePaths?.length > 0 && (
                  <div className="image-gallery">
                    {selectedIssue.imagePaths.map((path, i) => (
                      <a key={i} href={getImageUrl(path)} target="_blank" rel="noopener noreferrer">
                        <img src={getImageUrl(path)} alt={`Issue ${i + 1}`} />
                      </a>
                    ))}
                  </div>
                )}

                <div className="status-update">
                  <label>Update Status:</label>
                  <select
                    value={selectedIssue.status}
                    onChange={(e) => handleStatusChange(selectedIssue.id, e.target.value)}
                  >
                    <option value="OPEN">OPEN</option>
                    <option value="IN_PROGRESS">IN_PROGRESS</option>
                    <option value="RESOLVED">RESOLVED</option>
                  </select>
                </div>

                <form onSubmit={handleAddResponse} className="response-form">
                  <label>
                    Add Solution / Advice
                    <textarea
                      value={solutionText}
                      onChange={(e) => setSolutionText(e.target.value)}
                      placeholder="Provide solution, fertilizer suggestions, advice..."
                      rows={4}
                      required
                    />
                  </label>
                  <button type="submit" disabled={submitLoading}>
                    {submitLoading ? 'Submitting...' : 'Submit Response'}
                  </button>
                </form>

                {selectedIssue.responses?.length > 0 && (
                  <div className="responses-list">
                    <h4>Previous Responses</h4>
                    {selectedIssue.responses.map((r) => (
                      <div key={r.id} className="response-card">
                        <strong>{r.expertName}</strong> - {new Date(r.respondedAt).toLocaleString()}
                        <p>{r.solutionText}</p>
                      </div>
                    ))}
                  </div>
                )}
              </div>
            )}
          </div>

          {totalPages > 1 && (
            <div className="pagination">
              <button disabled={page === 0} onClick={() => setPage((p) => p - 1)}>Previous</button>
              <span>Page {page + 1} of {totalPages}</span>
              <button disabled={page >= totalPages - 1} onClick={() => setPage((p) => p + 1)}>Next</button>
            </div>
          )}
        </>
      )}
    </div>
  );
}
