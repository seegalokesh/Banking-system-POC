import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import './Login.css';

/**
 * Login Component
 * Simple hardcoded login for POC
 * 
 * Credentials:
 * Customer: cust1 / pass
 * Super Admin: admin / admin
 */
function Login() {
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const navigate = useNavigate();

  const handleLogin = (e) => {
    e.preventDefault();
    setError('');

    // Hardcoded credentials for POC
    if (username === 'cust1' && password === 'pass') {
      localStorage.setItem('user', JSON.stringify({
        role: 'CUSTOMER',
        username: 'cust1',
        cardNumber: '4123456789012345',
        pin: '1234',
      }));
      navigate('/customer/dashboard');
    } else if (username === 'admin' && password === 'admin') {
      localStorage.setItem('user', JSON.stringify({
        role: 'ADMIN',
        username: 'admin',
      }));
      navigate('/admin/dashboard');
    } else {
      setError('Invalid username or password');
    }
  };

  const handleDemoCustomer = () => {
    localStorage.setItem('user', JSON.stringify({
      role: 'CUSTOMER',
      username: 'cust1',
      cardNumber: '4123456789012345',
      pin: '1234',
    }));
    navigate('/customer/dashboard');
  };

  const handleDemoAdmin = () => {
    localStorage.setItem('user', JSON.stringify({
      role: 'ADMIN',
      username: 'admin',
    }));
    navigate('/admin/dashboard');
  };

  return (
    <div className="login-container">
      <div className="login-box">
        <h1>🏦 Banking System POC</h1>
        <p className="subtitle">Secure Transaction Processing</p>

        {error && <div className="error-message">{error}</div>}

        <form onSubmit={handleLogin}>
          <div className="form-group">
            <label htmlFor="username">Username</label>
            <input
              id="username"
              type="text"
              placeholder="Enter username"
              value={username}
              onChange={(e) => setUsername(e.target.value)}
              required
            />
          </div>

          <div className="form-group">
            <label htmlFor="password">Password</label>
            <input
              id="password"
              type="password"
              placeholder="Enter password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              required
            />
          </div>

          <button type="submit" className="login-button">
            Login
          </button>
        </form>

        <div className="divider">OR</div>

        <div className="demo-section">
          <p className="demo-title">Demo Credentials</p>
          
          <div className="credentials-display">
            <div className="credential-box customer">
              <h3>👤 Customer</h3>
              <p>
                <strong>Username:</strong> cust1<br />
                <strong>Password:</strong> pass<br />
                <strong>Card:</strong> 4123456789012345<br />
                <strong>PIN:</strong> 1234<br />
                <strong>Balance:</strong> $1000.00
              </p>
              <button type="button" onClick={handleDemoCustomer} className="demo-button">
                Demo as Customer
              </button>
            </div>

            <div className="credential-box admin">
              <h3>🔑 Super Admin</h3>
              <p>
                <strong>Username:</strong> admin<br />
                <strong>Password:</strong> admin<br />
                <strong>Access:</strong> All Transactions
              </p>
              <button type="button" onClick={handleDemoAdmin} className="demo-button">
                Demo as Admin
              </button>
            </div>
          </div>
        </div>

        <div className="info-section">
          <h4>🔒 Security Features</h4>
          <ul>
            <li>SHA-256 PIN Hashing</li>
            <li>Card Range Validation (Visa only)</li>
            <li>Two-tier Transaction Processing</li>
            <li>Role-based Access Control</li>
          </ul>
        </div>
      </div>
    </div>
  );
}

export default Login;
