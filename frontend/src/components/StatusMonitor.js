import React, { useState, useEffect } from 'react';
import { Activity, CheckCircle, AlertCircle, XCircle, RefreshCw, Square } from 'lucide-react';
import { useAutomation } from '../contexts/AutomationContext';

const StatusMonitor = () => {
  const { 
    isRunning, 
    status, 
    progress, 
    currentStep, 
    logs, 
    error, 
    stopAutomation,
    runtime,
    formattedRuntime 
  } = useAutomation();

  const [autoRefresh, setAutoRefresh] = useState(true);

  useEffect(() => {
    if (isRunning && autoRefresh) {
      // Status polling is handled by AutomationContext
      // This effect is kept for potential future enhancements
    }
  }, [isRunning, autoRefresh]);

  const getStatusIcon = () => {
    switch (status) {
      case 'running':
        return <Activity className="w-6 h-6 text-blue-500 animate-pulse" />;
      case 'completed':
        return <CheckCircle className="w-6 h-6 text-green-500" />;
      case 'error':
        return <XCircle className="w-6 h-6 text-red-500" />;
      default:
        return <AlertCircle className="w-6 h-6 text-gray-400" />;
    }
  };

  const getStatusColor = () => {
    switch (status) {
      case 'running':
        return 'bg-blue-100 text-blue-800 border-blue-200';
      case 'completed':
        return 'bg-green-100 text-green-800 border-green-200';
      case 'error':
        return 'bg-red-100 text-red-800 border-red-200';
      default:
        return 'bg-gray-100 text-gray-800 border-gray-200';
    }
  };

  const getLogIcon = (type) => {
    switch (type) {
      case 'error':
        return <XCircle className="w-4 h-4 text-red-500" />;
      case 'success':
        return <CheckCircle className="w-4 h-4 text-green-500" />;
      case 'warning':
        return <AlertCircle className="w-4 h-4 text-yellow-500" />;
      default:
        return <Activity className="w-4 h-4 text-blue-500" />;
    }
  };

  return (
    <div className="max-w-6xl mx-auto space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-3xl font-bold text-gray-900">Status Monitor</h1>
          <p className="text-gray-600 mt-2">Real-time monitoring of automation progress</p>
        </div>
        <div className="flex items-center space-x-4">
          <label className="flex items-center space-x-2">
            <input
              type="checkbox"
              checked={autoRefresh}
              onChange={(e) => setAutoRefresh(e.target.checked)}
              className="rounded"
            />
            <span className="text-sm text-gray-600">Auto Refresh</span>
          </label>
          <button
            onClick={() => window.location.reload()}
            className="btn-secondary flex items-center space-x-2"
          >
            <RefreshCw className="w-4 h-4" />
            <span>Refresh</span>
          </button>
        </div>
      </div>

      {/* Current Status Card */}
      <div className="card">
        <div className="flex items-center justify-between mb-6">
          <h2 className="text-xl font-semibold text-gray-900">Current Status</h2>
          <div className={`flex items-center space-x-2 px-3 py-1 rounded-full border ${getStatusColor()}`}>
            {getStatusIcon()}
            <span className="text-sm font-medium capitalize">{status}</span>
          </div>
        </div>

        {/* Progress Bar */}
        <div className="mb-6">
          <div className="flex items-center justify-between mb-2">
            <span className="text-sm font-medium text-gray-700">Progress</span>
            <span className="text-sm text-gray-500">{progress}%</span>
          </div>
          <div className="w-full bg-gray-200 rounded-full h-3">
            <div
              className="bg-primary-600 h-3 rounded-full transition-all duration-300 ease-out"
              style={{ width: `${progress}%` }}
            ></div>
          </div>
        </div>

        {/* Current Step */}
        <div className="bg-gray-50 rounded-lg p-4">
          <p className="text-sm text-gray-600 mb-1">Current Step:</p>
          <p className="text-lg font-medium text-gray-900">{currentStep || 'Waiting to start...'}</p>
        </div>

        {/* Error Display */}
        {error && (
          <div className="mt-4 bg-red-50 border border-red-200 rounded-lg p-4">
            <div className="flex items-start space-x-3">
              <XCircle className="w-5 h-5 text-red-500 mt-0.5" />
              <div>
                <p className="text-sm font-medium text-red-800">Error Details</p>
                <p className="text-sm text-red-600 mt-1">{error}</p>
              </div>
            </div>
          </div>
        )}

        {/* Control Buttons */}
        <div className="flex justify-end space-x-4 mt-6">
          {isRunning && (
            <button
              onClick={stopAutomation}
              className="btn-secondary flex items-center space-x-2 bg-red-100 hover:bg-red-200 text-red-700"
            >
              <Square className="w-4 h-4" />
              <span>Stop Automation</span>
            </button>
          )}
        </div>
      </div>

      {/* Activity Logs */}
      <div className="card">
        <div className="flex items-center justify-between mb-6">
          <h2 className="text-xl font-semibold text-gray-900">Activity Logs</h2>
          <span className="text-sm text-gray-500">{logs.length} entries</span>
        </div>

        <div className="bg-gray-900 rounded-lg p-4 max-h-96 overflow-y-auto">
          {logs.length > 0 ? (
            <div className="space-y-2">
              {logs.map((log, index) => (
                <div key={index} className="flex items-start space-x-3 text-sm">
                  <div className="flex-shrink-0 mt-0.5">
                    {getLogIcon(log.type)}
                  </div>
                  <div className="flex-1 min-w-0">
                    <div className="flex items-center justify-between">
                      <p className={`font-mono ${
                        log.type === 'error' ? 'text-red-400' :
                        log.type === 'success' ? 'text-green-400' :
                        log.type === 'warning' ? 'text-yellow-400' :
                        'text-gray-300'
                      }`}>
                        {log.message}
                      </p>
                      <span className="text-gray-500 text-xs ml-4 flex-shrink-0">
                        {new Date(log.timestamp).toLocaleTimeString()}
                      </span>
                    </div>
                  </div>
                </div>
              ))}
            </div>
          ) : (
            <div className="text-center py-8">
              <Activity className="w-12 h-12 text-gray-600 mx-auto mb-4" />
              <p className="text-gray-400">No activity logs yet</p>
              <p className="text-gray-500 text-sm mt-2">Start an automation to see logs here</p>
            </div>
          )}
        </div>
      </div>

      {/* System Information */}
      <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
        <div className="card">
          <h3 className="text-lg font-semibold text-gray-900 mb-2">Browser</h3>
          <p className="text-sm text-gray-600 capitalize">
            {!status || status === 'idle' ? 'Not started' : 
             status === 'running' ? 'Active' : 
             status === 'completed' ? 'Completed' : 
             status === 'error' ? 'Error' : 'Not started'}
          </p>
        </div>

        <div className="card">
          <h3 className="text-lg font-semibold text-gray-900 mb-2">Duration</h3>
          <p className="text-sm text-gray-600">
            {status === 'idle' ? 'Not started' :
             status === 'running' ? 
             (runtime ? `Running: ${formattedRuntime || 'Calculating...'}` : 'Initializing...') :
             status === 'completed' ? 
             (runtime ? `Completed: ${formattedRuntime}` : 'Completed') :
             status === 'error' ? 'Failed' :
             'Not started'}
          </p>
        </div>

        <div className="card">
          <h3 className="text-lg font-semibold text-gray-900 mb-2">Performance</h3>
          <p className="text-sm text-gray-600">
            {status === 'idle' ? 'Waiting to start' :
             status === 'running' ? `${progress}% Complete` :
             status === 'completed' ? '100% Complete' :
             status === 'error' ? 'Failed' :
             'Waiting to start'}
          </p>
        </div>
      </div>
    </div>
  );
};

export default StatusMonitor;
