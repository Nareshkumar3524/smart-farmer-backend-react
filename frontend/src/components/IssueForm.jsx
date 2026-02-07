import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { createIssue } from '../api/issues';

const CATEGORIES = [
  { value: 'CROP_DISEASE', label: 'Crop Disease' },
  { value: 'PEST', label: 'Pest' },
  { value: 'SOIL', label: 'Soil' },
  { value: 'IRRIGATION', label: 'Irrigation' },
  { value: 'OTHER', label: 'Other' },
];

const MAX_IMAGES = 5;

export default function IssueForm() {
  const [title, setTitle] = useState('');
  const [description, setDescription] = useState('');
  const [category, setCategory] = useState('CROP_DISEASE');
  const [images, setImages] = useState([]);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const navigate = useNavigate();

  const handleImageChange = (e) => {
    const files = Array.from(e.target.files || []);
    if (images.length + files.length > MAX_IMAGES) {
      setError(`Maximum ${MAX_IMAGES} images allowed`);
      return;
    }
    setError('');
    setImages((prev) => [...prev, ...files].slice(0, MAX_IMAGES));
  };

  const removeImage = (index) => {
    setImages((prev) => prev.filter((_, i) => i !== index));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      const formData = new FormData();
      formData.append('title', title);
      formData.append('description', description);
      formData.append('category', category);
      images.forEach((img) => formData.append('images', img));
      const { data } = await createIssue(formData);
      navigate(`/issues/${data.id}`, { replace: true });
    } catch (err) {
      setError(err.response?.data?.message || err.response?.data?.fieldErrors?.join(', ') || 'Failed to create issue');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="form-container">
      <h2>Report New Issue</h2>
      {error && <div className="alert alert-error">{error}</div>}
      <form onSubmit={handleSubmit} className="issue-form">
        <label>
          Title
          <input
            type="text"
            value={title}
            onChange={(e) => setTitle(e.target.value)}
            placeholder="Brief title (e.g., Yellow spots on paddy leaves)"
            required
            maxLength={200}
          />
        </label>
        <label>
          Category
          <select value={category} onChange={(e) => setCategory(e.target.value)}>
            {CATEGORIES.map((c) => (
              <option key={c.value} value={c.value}>
                {c.label}
              </option>
            ))}
          </select>
        </label>
        <label>
          Description
          <textarea
            value={description}
            onChange={(e) => setDescription(e.target.value)}
            placeholder="Describe the problem: crop name, location, symptoms..."
            rows={5}
            required
          />
        </label>
        <label>
          Images (optional, max {MAX_IMAGES})
          <div className="image-upload">
            <input
              type="file"
              accept="image/jpeg,image/png,image/gif,image/webp"
              multiple
              onChange={handleImageChange}
            />
            {images.length > 0 && (
              <div className="image-preview">
                {images.map((img, i) => (
                  <div key={i} className="preview-item">
                    <img src={URL.createObjectURL(img)} alt={`Preview ${i + 1}`} />
                    <button type="button" onClick={() => removeImage(i)}>
                      Remove
                    </button>
                  </div>
                ))}
              </div>
            )}
          </div>
        </label>
        <div className="form-actions">
          <button type="button" onClick={() => navigate(-1)}>
            Cancel
          </button>
          <button type="submit" disabled={loading}>
            {loading ? 'Submitting...' : 'Submit Issue'}
          </button>
        </div>
      </form>
    </div>
  );
}
