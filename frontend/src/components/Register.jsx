import { useState } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { register } from '../api/auth';
import { useAuth } from '../context/AuthContext';

export default function Register() {
  const [form, setForm] = useState({
    name: '',
    mobile: '',
    password: '',
    role: 'FARMER',
  });
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const { login: authLogin } = useAuth();
  const navigate = useNavigate();

  const handleChange = (e) => {
    const { name, value } = e.target;
    if (name === 'mobile') {
      setForm((f) => ({ ...f, [name]: value.replace(/\D/g, '').slice(0, 15) }));
    } else {
      setForm((f) => ({ ...f, [name]: value }));
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      const { data } = await register(form);
      authLogin(data);
      navigate(data.role === 'FARMER' ? '/dashboard' : '/admin', { replace: true });
    } catch (err) {
      const msg = err.response?.data?.message || err.response?.data?.fieldErrors?.join(', ') || 'Registration failed';
      setError(msg);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="auth-page">
      <div className="auth-card">
        <h1>Smart Farmer Assistance</h1>
        <h2>Register</h2>
        {error && <div className="alert alert-error">{error}</div>}
        <form onSubmit={handleSubmit}>
          <input
            type="text"
            name="name"
            placeholder="Full Name"
            value={form.name}
            onChange={handleChange}
            required
            minLength={2}
          />
          <input
            type="tel"
            name="mobile"
            placeholder="Mobile (10 digits)"
            value={form.mobile}
            onChange={handleChange}
            required
            minLength={10}
          />
          <input
            type="password"
            name="password"
            placeholder="Password (min 6 chars)"
            value={form.password}
            onChange={handleChange}
            required
            minLength={6}
          />
          <select name="role" value={form.role} onChange={handleChange} required>
            <option value="FARMER">Farmer</option>
            <option value="ADMIN">Admin / Expert</option>
          </select>
          <button type="submit" disabled={loading}>
            {loading ? 'Registering...' : 'Register'}
          </button>
        </form>
        <p>
          Already have an account? <Link to="/login">Login</Link>
        </p>
      </div>
    </div>
  );
}
