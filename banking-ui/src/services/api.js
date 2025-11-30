import axios from 'axios';

// Create axios instance with base URL for System 1 (Gateway)
const API_GATEWAY_URL = 'http://localhost:8081/api/v1';

// Create axios instance with base URL for System 2 (Core Bank)
const API_COREBANK_URL = 'http://localhost:8082/api/v1';

// Create axios instances
export const gatewayAPI = axios.create({
  baseURL: API_GATEWAY_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

export const coreBankAPI = axios.create({
  baseURL: API_COREBANK_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Transaction API calls
export const transactionAPI = {
  // Process transaction through gateway
  processTransaction: (cardNumber, pin, amount, type) => {
    return gatewayAPI.post('/transaction', {
      cardNumber,
      pin,
      amount,
      type,
    });
  },

  // Get transaction history for a card
  getTransactionHistory: (cardNumber, pin) => {
    return coreBankAPI.get(`/transactions/${cardNumber}`, {
      params: { pin },
    });
  },

  // Get all transactions (admin)
  getAllTransactions: () => {
    return coreBankAPI.get('/admin/transactions');
  },
};

// Health check
export const healthAPI = {
  checkGateway: () => {
    return gatewayAPI.get('/health').catch(() => ({ data: 'Gateway offline' }));
  },
  
  checkCoreBank: () => {
    return coreBankAPI.get('/health').catch(() => ({ data: 'Core Bank offline' }));
  },
};
