import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { transactionAPI } from '../services/api';
import './CustomerDashboard.css';

/**
 * CustomerDashboard Component
 * Allows customers to:
 * - View balance
 * - View transaction history
 * - Perform top-up transactions
 */
function CustomerDashboard() {
  const navigate = useNavigate();
  const [user, setUser] = useState(null);
  const [balance, setBalance] = useState(0);
  const [transactions, setTransactions] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [topupAmount, setTopupAmount] = useState('');
  const [showTopupForm, setShowTopupForm] = useState(false);

  useEffect(() => {
    // Get user from localStorage
    const userData = localStorage.getItem('user');
    if (!userData) {
      navigate('/login');
      return;
    }

    const parsedUser = JSON.parse(userData);
    if (parsedUser.role !== 'CUSTOMER') {
      navigate('/login');
      return;
    }

    setUser(parsedUser);
    fetchTransactionHistory(parsedUser);
  }, [navigate]);

  const fetchTransactionHistory = async (userData) => {
    setLoading(true);
    setError('');
    try {
      const response = await transactionAPI.getTransactionHistory(
        userData.cardNumber,
        userData.pin
      );
      setTransactions(response.data);

      // Calculate current balance from last transaction or initial balance
      if (response.data.length > 0) {
        const lastTransaction = response.data[response.data.length - 1];
        setBalance(lastTransaction.balanceAfter);
      } else {
        // If no transactions, assume initial balance of 1000
        setBalance(1000);
      }
    } catch (err) {
      setError('Failed to load transaction history. Make sure System 2 is running.');
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  const handleTopup = async (e) => {
    e.preventDefault();
    setError('');
    setSuccess('');

    const amount = parseFloat(topupAmount);
    if (isNaN(amount) || amount <= 0) {
      setError('Please enter a valid amount');
      return;
    }

    if (!user) return;

    setLoading(true);
    try {
      const response = await transactionAPI.processTransaction(
        user.cardNumber,
        user.pin,
        amount,
        'topup'
      );

      if (response.data.success) {
        setSuccess(`✓ Top-up of $${amount.toFixed(2)} successful! New balance: $${response.data.newBalance.toFixed(2)}`);
        setTopupAmount('');
        setShowTopupForm(false);
        setBalance(response.data.newBalance);

        // Refresh transaction history
        setTimeout(() => {
          fetchTransactionHistory(user);
        }, 500);
      } else {
        setError(`✗ Top-up failed: ${response.data.reason || response.data.message}`);
      }
    } catch (err) {
      setError('Failed to process top-up. Make sure System 1 is running.');
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  const handleLogout = () => {
    localStorage.removeItem('user');
    navigate('/login');
  };

  if (!user) {
    return <div className="loading">Loading...</div>;
  }

  return (
    <div className="customer-dashboard">
      <header className="dashboard-header">
        <div className="header-content">
          <h1>💳 Customer Dashboard</h1>
          <button onClick={handleLogout} className="logout-button">
            Logout
          </button>
        </div>
      </header>

      <main className="dashboard-main">
        {/* Welcome Section */}
        <div className="welcome-section">
          <h2>Welcome, {user.username}! 👋</h2>
          <p>Card: {user.cardNumber}</p>
        </div>

        {/* Balance Card */}
        <div className="balance-card">
          <div className="balance-label">Current Balance</div>
          <div className="balance-amount">${balance.toFixed(2)}</div>
          <div className="balance-status">
            <span className="status-indicator">●</span> Active Account
          </div>
        </div>

        {/* Top-up Section */}
        <div className="topup-section">
          {!showTopupForm ? (
            <button
              onClick={() => setShowTopupForm(true)}
              className="topup-button primary"
            >
              💰 Add Top-Up
            </button>
          ) : (
            <form onSubmit={handleTopup} className="topup-form">
              <div className="form-group">
                <label htmlFor="topup-amount">Top-up Amount ($)</label>
                <input
                  id="topup-amount"
                  type="number"
                  step="0.01"
                  min="0.01"
                  placeholder="Enter amount"
                  value={topupAmount}
                  onChange={(e) => setTopupAmount(e.target.value)}
                  required
                />
              </div>

              <div className="form-actions">
                <button type="submit" disabled={loading} className="submit-button">
                  {loading ? 'Processing...' : 'Confirm Top-up'}
                </button>
                <button
                  type="button"
                  onClick={() => setShowTopupForm(false)}
                  className="cancel-button"
                >
                  Cancel
                </button>
              </div>
            </form>
          )}
        </div>

        {/* Messages */}
        {error && (
          <div className="message error-message">
            {error}
          </div>
        )}
        {success && (
          <div className="message success-message">
            {success}
          </div>
        )}

        {/* Transaction History */}
        <div className="transaction-history">
          <h3>📊 Transaction History</h3>
          {loading && transactions.length === 0 ? (
            <p className="loading-text">Loading transactions...</p>
          ) : transactions.length === 0 ? (
            <p className="no-transactions">No transactions yet</p>
          ) : (
            <div className="table-responsive">
              <table className="transactions-table">
                <thead>
                  <tr>
                    <th>Date & Time</th>
                    <th>Type</th>
                    <th>Amount</th>
                    <th>Status</th>
                    <th>Balance After</th>
                  </tr>
                </thead>
                <tbody>
                  {transactions.map((tx) => (
                    <tr key={tx.id}>
                      <td>{tx.timestamp}</td>
                      <td>
                        <span className={`type-badge ${tx.transactionType}`}>
                          {tx.transactionType === 'topup' ? '⬆️ Top-up' : '⬇️ Withdrawal'}
                        </span>
                      </td>
                      <td>${tx.amount.toFixed(2)}</td>
                      <td>
                        <span className={`status-badge ${tx.status}`}>
                          {tx.status === 'SUCCESS' ? '✓ Success' : '✗ Failed'}
                        </span>
                      </td>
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
          <h4>🔒 Security Notice</h4>
          <p>Your PIN is never transmitted in plain text. All transactions use SHA-256 hashing for authentication.</p>
        </div>
      </main>
    </div>
  );
}

export default CustomerDashboard;
