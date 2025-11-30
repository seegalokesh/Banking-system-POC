import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { transactionAPI } from '../services/api';
import './AdminDashboard.css';

/**
 * AdminDashboard Component
 * Allows super admin to:
 * - View ALL transactions in the system
 * - Monitor all cards and their activities
 * - Track transaction status and reasons
 */
function AdminDashboard() {
  const navigate = useNavigate();
  const [user, setUser] = useState(null);
  const [transactions, setTransactions] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [filter, setFilter] = useState('ALL');
  const [stats, setStats] = useState({
    totalTransactions: 0,
    successfulTransactions: 0,
    failedTransactions: 0,
    totalAmount: 0,
  });

  useEffect(() => {
    // Get user from localStorage
    const userData = localStorage.getItem('user');
    if (!userData) {
      navigate('/login');
      return;
    }

    const parsedUser = JSON.parse(userData);
    if (parsedUser.role !== 'ADMIN') {
      navigate('/login');
      return;
    }

    setUser(parsedUser);
    fetchAllTransactions();
  }, [navigate]);

  const fetchAllTransactions = async () => {
    setLoading(true);
    setError('');
    try {
      const response = await transactionAPI.getAllTransactions();
      setTransactions(response.data);

      // Calculate statistics
      const stats = {
        totalTransactions: response.data.length,
        successfulTransactions: response.data.filter((tx) => tx.status === 'SUCCESS').length,
        failedTransactions: response.data.filter((tx) => tx.status === 'FAILED').length,
        totalAmount: response.data
          .filter((tx) => tx.status === 'SUCCESS')
          .reduce((sum, tx) => sum + tx.amount, 0),
      };
      setStats(stats);
    } catch (err) {
      setError('Failed to load transactions. Make sure System 2 is running.');
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  const handleLogout = () => {
    localStorage.removeItem('user');
    navigate('/login');
  };

  const getFilteredTransactions = () => {
    if (filter === 'ALL') {
      return transactions;
    } else if (filter === 'SUCCESS') {
      return transactions.filter((tx) => tx.status === 'SUCCESS');
    } else if (filter === 'FAILED') {
      return transactions.filter((tx) => tx.status === 'FAILED');
    } else if (filter === 'TOPUP') {
      return transactions.filter((tx) => tx.transactionType === 'topup');
    } else if (filter === 'WITHDRAW') {
      return transactions.filter((tx) => tx.transactionType === 'withdraw');
    }
    return transactions;
  };

  const filteredTransactions = getFilteredTransactions();

  if (!user) {
    return <div className="loading">Loading...</div>;
  }

  return (
    <div className="admin-dashboard">
      <header className="dashboard-header">
        <div className="header-content">
          <h1>🔐 Admin Dashboard</h1>
          <button onClick={handleLogout} className="logout-button">
            Logout
          </button>
        </div>
      </header>

      <main className="dashboard-main">
        {/* Welcome Section */}
        <div className="welcome-section">
          <h2>Welcome, Super Admin! 🔑</h2>
          <p>System-wide transaction monitoring and reporting</p>
        </div>

        {/* Statistics Cards */}
        <div className="stats-grid">
          <div className="stat-card">
            <div className="stat-icon">📊</div>
            <div className="stat-content">
              <div className="stat-label">Total Transactions</div>
              <div className="stat-value">{stats.totalTransactions}</div>
            </div>
          </div>

          <div className="stat-card success">
            <div className="stat-icon">✓</div>
            <div className="stat-content">
              <div className="stat-label">Successful</div>
              <div className="stat-value">{stats.successfulTransactions}</div>
            </div>
          </div>

          <div className="stat-card failed">
            <div className="stat-icon">✗</div>
            <div className="stat-content">
              <div className="stat-label">Failed</div>
              <div className="stat-value">{stats.failedTransactions}</div>
            </div>
          </div>

          <div className="stat-card amount">
            <div className="stat-icon">💰</div>
            <div className="stat-content">
              <div className="stat-label">Total Amount</div>
              <div className="stat-value">${stats.totalAmount.toFixed(2)}</div>
            </div>
          </div>
        </div>

        {/* Error Message */}
        {error && (
          <div className="message error-message">
            {error}
          </div>
        )}

        {/* Filter and Refresh Section */}
        <div className="control-section">
          <div className="filter-group">
            <label htmlFor="filter">Filter Transactions:</label>
            <select
              id="filter"
              value={filter}
              onChange={(e) => setFilter(e.target.value)}
              className="filter-select"
            >
              <option value="ALL">All Transactions</option>
              <option value="SUCCESS">Successful Only</option>
              <option value="FAILED">Failed Only</option>
              <option value="TOPUP">Top-ups Only</option>
              <option value="WITHDRAW">Withdrawals Only</option>
            </select>
          </div>

          <button onClick={fetchAllTransactions} disabled={loading} className="refresh-button">
            {loading ? '⟳ Refreshing...' : '⟳ Refresh'}
          </button>
        </div>

        {/* Transactions Table */}
        <div className="transactions-container">
          <h3>🔍 Transaction Log ({filteredTransactions.length})</h3>

          {loading && transactions.length === 0 ? (
            <p className="loading-text">Loading transactions...</p>
          ) : filteredTransactions.length === 0 ? (
            <p className="no-transactions">No transactions found</p>
          ) : (
            <div className="table-responsive">
              <table className="transactions-table">
                <thead>
                  <tr>
                    <th>ID</th>
                    <th>Card</th>
                    <th>Type</th>
                    <th>Amount</th>
                    <th>Date & Time</th>
                    <th>Status</th>
                    <th>Reason</th>
                    <th>Balance After</th>
                  </tr>
                </thead>
                <tbody>
                  {filteredTransactions.map((tx) => (
                    <tr key={tx.id} className={`status-${tx.status.toLowerCase()}`}>
                      <td className="id-column">{tx.id}</td>
                      <td className="card-column">{maskCard(tx.cardNumber)}</td>
                      <td>
                        <span className={`type-badge ${tx.transactionType}`}>
                          {tx.transactionType === 'topup' ? '⬆️ Top-up' : '⬇️ Withdrawal'}
                        </span>
                      </td>
                      <td>${tx.amount.toFixed(2)}</td>
                      <td className="timestamp-column">{tx.timestamp}</td>
                      <td>
                        <span className={`status-badge ${tx.status}`}>
                          {tx.status === 'SUCCESS' ? '✓ Success' : '✗ Failed'}
                        </span>
                      </td>
                      <td className="reason-column">{tx.reason}</td>
                      <td>${tx.balanceAfter.toFixed(2)}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>

        {/* Info Section */}
        <div className="info-box">
          <h4>📋 Admin Features</h4>
          <ul>
            <li>Real-time transaction monitoring</li>
            <li>Complete audit trail with reasons</li>
            <li>Filter by status, type, and other criteria</li>
            <li>View masked card numbers for privacy</li>
            <li>Track balance changes per transaction</li>
          </ul>
        </div>
      </main>
    </div>
  );
}

/**
 * Helper function to mask card numbers for privacy
 * Shows only first 4 and last 4 digits
 */
function maskCard(cardNumber) {
  if (!cardNumber || cardNumber.length < 8) {
    return cardNumber;
  }
  const first4 = cardNumber.substring(0, 4);
  const last4 = cardNumber.substring(cardNumber.length - 4);
  return `${first4}****${last4}`;
}

export default AdminDashboard;
