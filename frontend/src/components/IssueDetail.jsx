import { useState, useEffect } from 'react';
import { Link, useParams } from 'react-router-dom';
import { getIssue } from '../api/issues';
import { getImageUrl } from '../api/axios';

const STATUS_COLORS = { OPEN: '#f59e0b', IN_PROGRESS: '#3b82f6', RESOLVED: '#22c55e' };
const CATEGORY_LABELS = {
  CROP_DISEASE: 'Crop Disease',
  PEST: 'Pest',
  SOIL: 'Soil',
  IRRIGATION: 'Irrigation',
  OTHER: 'Other',
};

export default function IssueDetail() {
  const { id } = useParams();
  const [issue, setIssue] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    getIssue(id)
      .then((res) => setIssue(res.data))
      .catch(() => setIssue(null))
      .finally(() => setLoading(false));
  }, [id]);

  if (loading) return <div className="loading">Loading...</div>;
  if (!issue) return <div className="error">Issue not found</div>;

  return (
    <div className="issue-detail">
      <Link to="/dashboard">← Back</Link>
      <div className="detail-header">
        <span className="badge" style={{ background: STATUS_COLORS[issue.status] }}>
          {issue.status}
        </span>
        <span className="category">{CATEGORY_LABELS[issue.category]}</span>
      </div>
      <h1>{issue.title}</h1>
      <p className="meta">By {issue.farmerName} • {new Date(issue.createdAt).toLocaleString()}</p>
      <p className="description">{issue.description}</p>

      {issue.imagePaths?.length > 0 && (
        <div className="images-section">
          <h3>Images</h3>
          <div className="image-gallery">
            {issue.imagePaths.map((path, i) => (
              <a key={i} href={getImageUrl(path)} target="_blank" rel="noopener noreferrer">
                <img src={getImageUrl(path)} alt={`Issue ${i + 1}`} />
              </a>
            ))}
          </div>
        </div>
      )}

      {issue.responses?.length > 0 && (
        <div className="responses-section">
          <h3>Expert Responses</h3>
          {issue.responses.map((r) => (
            <div key={r.id} className="response-card">
              <div className="response-header">
                <strong>{r.expertName}</strong>
                <small>{new Date(r.respondedAt).toLocaleString()}</small>
              </div>
              <p className="response-text">{r.solutionText}</p>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
