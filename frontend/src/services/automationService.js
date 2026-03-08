import axios from 'axios';

const API_BASE_URL = process.env.REACT_APP_API_URL || 'http://localhost:8080';

const api = axios.create({
  baseURL: API_BASE_URL,
  timeout: 300000, // 5 minutes timeout for long-running operations
  headers: {
    'Content-Type': 'application/json',
  },
});

// Request interceptor
api.interceptors.request.use(
  (config) => {
    console.log(`Making ${config.method?.toUpperCase()} request to ${config.url}`);
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// Response interceptor
api.interceptors.response.use(
  (response) => {
    return response;
  },
  (error) => {
    console.error('API Error:', error);
    if (error.response) {
      // Server responded with error status
      console.error('Error Response:', error.response.data);
    } else if (error.request) {
      // Request was made but no response received
      console.error('No Response:', error.request);
    } else {
      // Something else happened
      console.error('Error:', error.message);
    }
    return Promise.reject(error);
  }
);

export const automationService = {
  // Start automation process
  startAutomation: async (config) => {
    try {
      // Validate required fields
      if (!config.username || !config.password) {
        throw new Error('Username and password are required');
      }
      if (!config.targetMonth) {
        throw new Error('Target month is required');
      }
      if (!config.inputFile) {
        throw new Error('Excel file is required');
      }
      
      const formData = new FormData();
      
      // Add configuration data
      formData.append('username', config.username);
      formData.append('password', config.password);
      formData.append('targetMonth', config.targetMonth);
      formData.append('browserType', config.browserType);
      formData.append('headless', config.headless);
      
      // File is now required
      formData.append('file', config.inputFile);

      const response = await api.post('/automation/automate', formData, {
        headers: {
          'Content-Type': 'multipart/form-data',
        },
      });

      return {
        success: true,
        data: response.data
      };
    } catch (error) {
      return {
        success: false,
        error: error.response?.data?.message || error.message
      };
    }
  },

  // Stop automation process
  stopAutomation: async () => {
    try {
      await api.post('/automation/stop');
      return { success: true };
    } catch (error) {
      return {
        success: false,
        error: error.response?.data?.message || error.message
      };
    }
  },

  // Get automation status
  getStatus: async () => {
    try {
      const response = await api.get('/automation/status');
      return {
        success: true,
        data: response.data
      };
    } catch (error) {
      return {
        success: false,
        error: error.response?.data?.message || error.message
      };
    }
  },

  // Get system health
  getHealth: async () => {
    try {
      const response = await api.get('/actuator/health');
      return {
        success: true,
        data: response.data
      };
    } catch (error) {
      return {
        success: false,
        error: error.response?.data?.message || error.message
      };
    }
  },

  // Test browser connection
  testBrowser: async (browserType) => {
    try {
      const response = await api.post(`/automation/test-browser/${browserType}`);
      return {
        success: true,
        data: response.data
      };
    } catch (error) {
      return {
        success: false,
        error: error.response?.data?.message || error.message
      };
    }
  }
};
