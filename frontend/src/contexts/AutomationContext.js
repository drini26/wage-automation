import React, { createContext, useContext, useReducer, useEffect } from 'react';
import { automationService } from '../services/automationService';

const AutomationContext = createContext();

const initialState = {
  isRunning: false,
  status: 'idle', // idle, running, completed, error
  progress: 0,
  currentStep: '',
  logs: [],
  error: null,
  runtime: null,
  formattedRuntime: null,
  config: {
    browserType: 'chrome',
    headless: false,
    username: '',
    password: '',
    inputFile: null,
    targetMonth: ''
  }
};

const automationReducer = (state, action) => {
  switch (action.type) {
    case 'SET_CONFIG':
      return {
        ...state,
        config: { ...state.config, ...action.payload }
      };
    
    case 'START_AUTOMATION':
      return {
        ...state,
        isRunning: true,
        status: 'running',
        progress: 0,
        currentStep: 'Initializing...',
        logs: [{ timestamp: new Date(), message: 'Starting automation...', type: 'info' }],
        error: null
      };
    
    case 'UPDATE_PROGRESS':
      return {
        ...state,
        progress: action.payload.progress,
        currentStep: action.payload.step,
        runtime: action.payload.runtime || state.runtime,
        formattedRuntime: action.payload.formattedRuntime || state.formattedRuntime,
        logs: action.payload.logs || [...state.logs, { 
          timestamp: new Date(), 
          message: action.payload.step, 
          type: 'info' 
        }]
      };
    
    case 'ADD_LOG':
      return {
        ...state,
        logs: [...state.logs, { 
          timestamp: new Date(), 
          message: action.payload.message, 
          type: action.payload.type || 'info' 
        }]
      };
    
    case 'AUTOMATION_SUCCESS':
      return {
        ...state,
        isRunning: false,
        status: 'completed',
        progress: 100,
        currentStep: 'Completed successfully',
        runtime: action.payload?.runtime || state.runtime,
        formattedRuntime: action.payload?.formattedRuntime || state.formattedRuntime,
        logs: action.payload?.logs || [...state.logs, { 
          timestamp: new Date(), 
          message: 'Automation completed successfully!', 
          type: 'success' 
        }]
      };
    
    case 'AUTOMATION_ERROR':
      return {
        ...state,
        isRunning: false,
        status: 'error',
        error: action.payload,
        logs: [...state.logs, { 
          timestamp: new Date(), 
          message: `Error: ${action.payload}`, 
          type: 'error' 
        }]
      };
    
    case 'RESET_AUTOMATION':
      return {
        ...initialState,
        config: state.config
      };
    
    default:
      return state;
  }
};

export const AutomationProvider = ({ children }) => {
  const [state, dispatch] = useReducer(automationReducer, initialState);

  const startAutomation = async () => {
    dispatch({ type: 'START_AUTOMATION' });
    
    try {
      const response = await automationService.startAutomation(state.config);
      
      if (response.success) {
        dispatch({
          type: 'UPDATE_PROGRESS',
          payload: { 
            progress: 10, 
            step: 'Automation started, waiting for backend updates...' 
          }
        });
        
        startStatusPolling();
      } else {
        dispatch({ 
          type: 'AUTOMATION_ERROR',
          payload: response.error || 'Unknown error occurred'
        });
      }
    } catch (error) {
      dispatch({ 
        type: 'AUTOMATION_ERROR',
        payload: error.message || 'Failed to start automation'
      });
    }
  };

  const startStatusPolling = () => {
    const pollInterval = setInterval(async () => {
      try {
        const statusResponse = await automationService.getStatus();
        if (statusResponse.success && statusResponse.data) {
          const { status, progress, currentStep, runtime, formattedRuntime, logs } = statusResponse.data;
          
          if (status === 'completed') {
            dispatch({ 
              type: 'AUTOMATION_SUCCESS',
              payload: {
                runtime: runtime,
                formattedRuntime: formattedRuntime,
                logs: logs
              }
            });
            clearInterval(pollInterval);
          } else if (status === 'error') {
            dispatch({ 
              type: 'AUTOMATION_ERROR',
              payload: statusResponse.data.error || 'Automation failed'
            });
            clearInterval(pollInterval);
          } else if (status === 'running') {
            dispatch({ 
              type: 'UPDATE_PROGRESS',
              payload: { 
                progress: progress || 50, 
                step: currentStep || 'Processing...',
                runtime: runtime,
                formattedRuntime: formattedRuntime,
                logs: logs || []
              }
            });
          }
        }
      } catch (error) {
        console.error('Status polling error:', error);
        // Don't stop polling on network errors, just log them
      }
    }, 2000); // Poll every 2 seconds
    
    // Auto-stop polling after 5 minutes to prevent infinite polling
    setTimeout(() => {
      clearInterval(pollInterval);
      if (state.isRunning) {
        dispatch({ 
          type: 'AUTOMATION_ERROR',
          payload: 'Automation timeout - no response received within 5 minutes'
        });
      }
    }, 5 * 60 * 1000);
  };

  const stopAutomation = async () => {
    try {
      await automationService.stopAutomation();
      dispatch({ type: 'RESET_AUTOMATION' });
    } catch (error) {
      dispatch({ 
        type: 'ADD_LOG',
        payload: { message: `Failed to stop automation: ${error.message}`, type: 'error' }
      });
    }
  };

  const updateConfig = (config) => {
    dispatch({ type: 'SET_CONFIG', payload: config });
  };

  const value = {
    ...state,
    startAutomation,
    stopAutomation,
    updateConfig,
    dispatch
  };

  return (
    <AutomationContext.Provider value={value}>
      {children}
    </AutomationContext.Provider>
  );
};

export const useAutomation = () => {
  const context = useContext(AutomationContext);
  if (!context) {
    throw new Error('useAutomation must be used within an AutomationProvider');
  }
  return context;
};
