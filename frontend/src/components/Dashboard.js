import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { Play, FileText, Activity, Settings, CheckCircle, AlertCircle, Clock } from 'lucide-react';
import { useAutomation } from '../contexts/AutomationContext';
import { automationService } from '../services/automationService';

const Dashboard = () => {
  const { status, logs } = useAutomation();
  const [systemHealth, setSystemHealth] = useState(null);
  const [recentLogs, setRecentLogs] = useState([]);

  useEffect(() => {
    checkSystemHealth();
    const interval = setInterval(checkSystemHealth, 30000); // Check every 30 seconds
    return () => clearInterval(interval);
  }, []);

  useEffect(() => {
    setRecentLogs(logs.slice(-5).reverse());
  }, [logs]);

  const checkSystemHealth = async () => {
    try {
      const result = await automationService.getHealth();
      if (result.success) {
        setSystemHealth(result.data);
      }
    } catch (error) {
      console.error('Failed to check system health:', error);
    }
  };

  const getStatusIcon = () => {
    switch (status) {
      case 'running':
        return <Activity className="w-8 h-8 text-blue-500 animate-pulse" />;
      case 'completed':
        return <CheckCircle className="w-8 h-8 text-green-500" />;
      case 'error':
        return <AlertCircle className="w-8 h-8 text-red-500" />;
      default:
        return <Clock className="w-8 h-8 text-gray-400" />;
    }
  };

  const getStatusText = () => {
    switch (status) {
      case 'running':
        return 'Automation Running';
      case 'completed':
        return 'Completed Successfully';
      case 'error':
        return 'Error Occurred';
      default:
        return 'Ready to Start';
    }
  };

  const getStatusColor = () => {
    switch (status) {
      case 'running':
        return 'bg-blue-100 text-blue-800';
      case 'completed':
        return 'bg-green-100 text-green-800';
      case 'error':
        return 'bg-red-100 text-red-800';
      default:
        return 'bg-gray-100 text-gray-800';
    }
  };

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-3xl font-bold text-gray-900">E-Filing Automation Dashboard</h1>
          <p className="text-gray-600 mt-2">Monitor and manage your automated e-filing processes</p>
        </div>
        <Link to="/automation" className="btn-primary flex items-center space-x-2">
          <Play className="w-5 h-5" />
          <span>Start New Automation</span>
        </Link>
      </div>

      {/* Status Cards */}
      <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
        {/* Current Status */}
        <div className="card">
          <div className="flex items-center space-x-4">
            {getStatusIcon()}
            <div>
              <h3 className="text-lg font-semibold text-gray-900">Current Status</h3>
              <p className={`inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium mt-1 ${getStatusColor()}`}>
                {getStatusText()}
              </p>
            </div>
          </div>
        </div>

        {/* System Health */}
        <div className="card">
          <div className="flex items-center space-x-4">
            <div className={`w-8 h-8 rounded-full flex items-center justify-center ${
              systemHealth?.status === 'UP' ? 'bg-green-100' : 'bg-red-100'
            }`}>
              <div className={`w-3 h-3 rounded-full ${
                systemHealth?.status === 'UP' ? 'bg-green-500' : 'bg-red-500'
              }`}></div>
            </div>
            <div>
              <h3 className="text-lg font-semibold text-gray-900">System Health</h3>
              <p className="text-sm text-gray-600 mt-1">
                {systemHealth?.status === 'UP' ? 'All Systems Operational' : 'System Issues Detected'}
              </p>
            </div>
          </div>
        </div>

        {/* Quick Actions */}
        <div className="card">
          <div className="space-y-3">
            <Link to="/automation" className="btn-primary w-full flex items-center justify-center space-x-2">
              <Settings className="w-4 h-4" />
              <span>Configure Automation</span>
            </Link>
            <Link to="/status" className="btn-secondary w-full flex items-center justify-center space-x-2">
              <Activity className="w-4 h-4" />
              <span>View Status</span>
            </Link>
          </div>
        </div>
      </div>

      {/* Recent Activity */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        {/* Recent Logs */}
        <div className="card">
          <h3 className="text-lg font-semibold text-gray-900 mb-4">Recent Activity</h3>
          <div className="space-y-3">
            {recentLogs.length > 0 ? (
              recentLogs.map((log, index) => (
                <div key={index} className="flex items-start space-x-3 text-sm">
                  <div className={`w-2 h-2 rounded-full mt-1.5 flex-shrink-0 ${
                    log.type === 'error' ? 'bg-red-500' : 
                    log.type === 'success' ? 'bg-green-500' : 
                    'bg-blue-500'
                  }`}></div>
                  <div className="flex-1">
                    <p className="text-gray-900">{log.message}</p>
                    <p className="text-gray-500 text-xs">
                      {new Date(log.timestamp).toLocaleTimeString()}
                    </p>
                  </div>
                </div>
              ))
            ) : (
              <p className="text-gray-500 text-sm">No recent activity</p>
            )}
          </div>
        </div>

        {/* Quick Guide */}
        <div className="card">
          <h3 className="text-lg font-semibold text-gray-900 mb-4">Quick Guide</h3>
          <div className="space-y-4">
            <div className="flex items-start space-x-3">
              <div className="w-6 h-6 bg-primary-100 text-primary-600 rounded-full flex items-center justify-center text-xs font-semibold">1</div>
              <div>
                <p className="text-sm font-medium text-gray-900">Configure Settings</p>
                <p className="text-xs text-gray-600">Set up browser preferences and credentials</p>
              </div>
            </div>
            <div className="flex items-start space-x-3">
              <div className="w-6 h-6 bg-primary-100 text-primary-600 rounded-full flex items-center justify-center text-xs font-semibold">2</div>
              <div>
                <p className="text-sm font-medium text-gray-900">Upload Excel File</p>
                <p className="text-xs text-gray-600">Prepare your employee data file</p>
              </div>
            </div>
            <div className="flex items-start space-x-3">
              <div className="w-6 h-6 bg-primary-100 text-primary-600 rounded-full flex items-center justify-center text-xs font-semibold">3</div>
              <div>
                <p className="text-sm font-medium text-gray-900">Start Automation</p>
                <p className="text-xs text-gray-600">Launch the automated filing process</p>
              </div>
            </div>
            <div className="flex items-start space-x-3">
              <div className="w-6 h-6 bg-primary-100 text-primary-600 rounded-full flex items-center justify-center text-xs font-semibold">4</div>
              <div>
                <p className="text-sm font-medium text-gray-900">Monitor Progress</p>
                <p className="text-xs text-gray-600">Track real-time status and results</p>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default Dashboard;
