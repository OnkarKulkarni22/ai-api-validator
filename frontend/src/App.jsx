import { useState, useEffect } from 'react'
import './App.css'

function App() {
  const [formData, setFormData] = useState({ username: '', email: '', password: '' });
  const [result, setResult] = useState(null);
  const [users, setUsers] = useState([]);
  const [loading, setLoading] = useState(false);

  // Default credentials for the prototype
  const authHeader = 'Basic ' + btoa('admin:admin123');

  const fetchUsers = async () => {
    try {
      const response = await fetch('/api/users', {
        headers: { 'Authorization': authHeader }
      });
      if (response.ok) {
        const data = await response.json();
        setUsers(data);
      }
    } catch (err) {
      console.error('Failed to fetch users', err);
    }
  };

  useEffect(() => {
    fetchUsers();
  }, []);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    setResult(null);

    try {
      const response = await fetch('/api/users/validate', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          'Authorization': authHeader
        },
        body: JSON.stringify(formData)
      });

      const data = await response.text();
      setResult({
        success: response.ok,
        message: data
      });

      if (response.ok) {
        setFormData({ username: '', email: '', password: '' });
        fetchUsers();
      }
    } catch (err) {
      setResult({ success: false, message: 'Connection Error: Is the backend running?' });
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="app-container">
      {/* Left Column: Form & AI Feedback */}
      <div className="side-panel">
        <div className="glass-card">
          <h1>API Validator</h1>
          <p style={{ color: 'var(--text-dim)', marginBottom: '2rem' }}>
            Powered by AI to provide real-time security and validation suggestions.
          </p>
          
          <form onSubmit={handleSubmit}>
            <div className="form-group">
              <label>Username</label>
              <input 
                type="text" 
                value={formData.username}
                onChange={(e) => setFormData({...formData, username: e.target.value})}
                placeholder="e.g. JohnDoe"
                required
              />
            </div>
            <div className="form-group">
              <label>Email Address</label>
              <input 
                type="email" 
                value={formData.email}
                onChange={(e) => setFormData({...formData, email: e.target.value})}
                placeholder="e.g. john@example.com"
                required
              />
            </div>
            <div className="form-group">
              <label>Password</label>
              <input 
                type="password" 
                value={formData.password}
                onChange={(e) => setFormData({...formData, password: e.target.value})}
                placeholder="••••••••"
                required
              />
            </div>
            <button type="submit" disabled={loading}>
              {loading ? 'Analyzing...' : 'Validate & Register'}
            </button>
          </form>
        </div>

        {result && (
          <div className={`glass-card ai-card ${result.success ? 'success' : 'error'}`} style={{ marginTop: '2rem' }}>
            <h3>Analysis Result</h3>
            <div className={`badge ${result.success ? 'badge-success' : 'badge-error'}`} style={{ marginBottom: '1rem' }}>
              {result.success ? 'PROCESSED' : 'FAILED'}
            </div>
            <pre style={{ 
              whiteSpace: 'pre-wrap', 
              fontFamily: 'Inter', 
              fontSize: '0.9rem',
              color: result.success ? 'var(--text-main)' : '#fda4af'
            }}>
              {result.message}
            </pre>
          </div>
        )}
      </div>

      {/* Right Column: Registered Users */}
      <div className="main-panel">
        <div className="glass-card">
          <h2>Validation History</h2>
          <div className="user-list">
            {users.length === 0 ? (
              <p style={{ color: 'var(--text-dim)', textAlign: 'center', padding: '2rem' }}>
                No users registered yet.
              </p>
            ) : (
              users.map((user) => (
                <div key={user.id} className="user-item">
                  <div>
                    <div style={{ fontWeight: '600' }}>{user.username}</div>
                    <div style={{ fontSize: '0.8rem', color: 'var(--text-dim)' }}>{user.email}</div>
                  </div>
                  <div className="badge badge-success">VALIDATED</div>
                </div>
              ))
            )}
          </div>
        </div>
      </div>
    </div>
  )
}

export default App
