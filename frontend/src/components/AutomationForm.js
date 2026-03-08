import React, { useState } from 'react';
import { Chrome, Monitor, Upload, Eye, EyeOff, Play } from 'lucide-react';
import { useAutomation } from '../contexts/AutomationContext';
import { automationService } from '../services/automationService';

const AutomationFormWorking = () => {
    const { config, updateConfig, startAutomation, isRunning } = useAutomation();
    const [showPassword, setShowPassword] = useState(false);
    const [testingBrowser, setTestingBrowser] = useState(null);

    const handleInputChange = (field, value) => {
        updateConfig({ [field]: value });
    };

    const handleStartAutomation = async () => {
        // Validation
        if (!config.username || !config.password) {
            alert('Please enter both username and password');
            return;
        }

        if (!config.inputFile) {
            alert('Please upload an Excel file');
            return;
        }

        if (!config.targetMonth) {
            alert('Please select a target month');
            return;
        }

        await startAutomation();
    };

    const testBrowserConnection = async (browserType) => {
        setTestingBrowser(browserType);
        try {
            const result = await automationService.testBrowser(browserType);
            if (result.success) {
                alert(`${browserType.charAt(0).toUpperCase() + browserType.slice(1)} browser connection successful!`);
            } else {
                alert(`Failed to connect to ${browserType}: ${result.error}`);
            }
        } catch (error) {
            alert(`Failed to test ${browserType}: ${error.message}`);
        } finally {
            setTestingBrowser(null);
        }
    };

    const handleFileChange = (e) => {
        const file = e.target.files[0];
        if (file) {
            updateConfig({ inputFile: file });
        }
    };

    const currentMonth = new Date().toISOString().slice(0, 7);
    const monthOptions = [
        { value: currentMonth, label: new Date().toLocaleDateString('en-US', { month: 'long', year: 'numeric' }) },
        { value: new Date(new Date().setMonth(new Date().getMonth() - 1)).toISOString().slice(0, 7),
            label: new Date(new Date().setMonth(new Date().getMonth() - 1)).toLocaleDateString('en-US', { month: 'long', year: 'numeric' }) },
        { value: new Date(new Date().setMonth(new Date().getMonth() - 2)).toISOString().slice(0, 7),
            label: new Date(new Date().setMonth(new Date().getMonth() - 2)).toLocaleDateString('en-US', { month: 'long', year: 'numeric' }) },
    ];

    return (
        <div className="max-w-4xl mx-auto space-y-6">
            <div>
                <h1 className="text-3xl font-bold text-gray-900">E-Filing Automation</h1>
                <p className="text-gray-600 mt-2">Configure and start your automated e-filing process</p>
            </div>

            {/* Browser Configuration */}
            <div className="card">
                <h2 className="text-xl font-semibold text-gray-900 mb-6">Browser Configuration</h2>

                <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                    {/* Browser Selection */}
                    <div>
                        <label className="block text-sm font-medium text-gray-700 mb-3">Select Browser</label>
                        <div className="space-y-3">
                            <label className="flex items-center p-4 border rounded-lg cursor-pointer hover:bg-gray-50 transition-colors">
                                <input
                                    type="radio"
                                    name="browserType"
                                    value="chrome"
                                    checked={config.browserType === 'chrome'}
                                    onChange={(e) => handleInputChange('browserType', e.target.value)}
                                    className="mr-3"
                                />
                                <Chrome className="w-6 h-6 text-blue-500 mr-3" />
                                <div>
                                    <p className="font-medium">Google Chrome</p>
                                    <p className="text-sm text-gray-500">Recommended for best compatibility</p>
                                </div>
                                <button
                                    type="button"
                                    onClick={() => testBrowserConnection('chrome')}
                                    disabled={testingBrowser === 'chrome'}
                                    className="ml-auto btn-secondary text-sm py-1 px-2"
                                >
                                    {testingBrowser === 'chrome' ? 'Testing...' : 'Test'}
                                </button>
                            </label>

                            <label className="flex items-center p-4 border rounded-lg cursor-pointer hover:bg-gray-50 transition-colors">
                                <input
                                    type="radio"
                                    name="browserType"
                                    value="edge"
                                    checked={config.browserType === 'edge'}
                                    onChange={(e) => handleInputChange('browserType', e.target.value)}
                                    className="mr-3"
                                />
                                <Monitor className="w-6 h-6 text-blue-600 mr-3" />
                                <div>
                                    <p className="font-medium">Microsoft Edge</p>
                                    <p className="text-sm text-gray-500">Built-in Windows browser</p>
                                </div>
                                <button
                                    type="button"
                                    onClick={() => testBrowserConnection('edge')}
                                    disabled={testingBrowser === 'edge'}
                                    className="ml-auto btn-secondary text-sm py-1 px-2"
                                >
                                    {testingBrowser === 'edge' ? 'Testing...' : 'Test'}
                                </button>
                            </label>
                        </div>
                    </div>

                    {/* Browser Options */}
                    <div>
                        <label className="block text-sm font-medium text-gray-700 mb-3">Browser Options</label>
                        <div className="space-y-3">
                            <label className="flex items-center">
                                <input
                                    type="checkbox"
                                    checked={config.headless}
                                    onChange={(e) => handleInputChange('headless', e.target.checked)}
                                    className="mr-2"
                                />
                                <span className="text-sm">Run in headless mode (no visible browser)</span>
                            </label>
                            <div className="p-3 bg-blue-50 rounded-lg">
                                <p className="text-sm text-blue-800">
                                    <strong>Note:</strong> For debugging, it's recommended to run with visible browser first, then enable headless mode for production.
                                </p>
                            </div>
                        </div>
                    </div>
                </div>
            </div>

            {/* Authentication */}
            <div className="card">
                <h2 className="text-xl font-semibold text-gray-900 mb-6">Authentication</h2>

                <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                    <div>
                        <label className="block text-sm font-medium text-gray-700 mb-2">Username</label>
                        <input
                            type="text"
                            value={config.username}
                            onChange={(e) => handleInputChange('username', e.target.value)}
                            className="input-field"
                            placeholder="Enter your e-filing username"
                        />
                    </div>

                    <div>
                        <label className="block text-sm font-medium text-gray-700 mb-2">Password</label>
                        <div className="relative">
                            <input
                                type={showPassword ? 'text' : 'password'}
                                value={config.password}
                                onChange={(e) => handleInputChange('password', e.target.value)}
                                className="input-field pr-10"
                                placeholder="Enter your password"
                            />
                            <button
                                type="button"
                                onClick={() => setShowPassword(!showPassword)}
                                className="absolute right-3 top-1/2 transform -translate-y-1/2 text-gray-500 hover:text-gray-700"
                            >
                                {showPassword ? <EyeOff className="w-5 h-5" /> : <Eye className="w-5 h-5" />}
                            </button>
                        </div>
                    </div>
                </div>
            </div>

            {/* File Upload */}
            <div className="card">
                <h2 className="text-xl font-semibold text-gray-900 mb-6">Employee Data File</h2>

                <div className="relative">
                    <input
                        type="file"
                        id="file-upload"
                        accept=".xlsx,.xls"
                        onChange={handleFileChange}
                        className="hidden"
                    />
                    <label
                        htmlFor="file-upload"
                        className="flex flex-col items-center justify-center w-full h-64 border-2 border-gray-300 border-dashed rounded-lg cursor-pointer bg-gray-50 hover:bg-gray-100 transition-all duration-200 hover:border-blue-400 group"
                    >
                        <div className="flex flex-col items-center justify-center pt-5 pb-6">
                            {config.inputFile ? (
                                <>
                                    <div className="w-24 h-24 bg-green-100 rounded-lg flex items-center justify-center mb-4 group-hover:bg-green-200 transition-colors">
                                        <svg className="w-12 h-12 text-green-600" fill="currentColor" viewBox="0 0 24 24">
                                            <path d="M14.5 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V7.5L14.5 2z"/>
                                            <path d="M14 2v6h6M16 13H8M16 17H8M10 9H8"/>
                                        </svg>
                                    </div>
                                    <p className="text-lg font-semibold text-gray-900 mb-2">{config.inputFile.name}</p>
                                    <p className="text-sm text-gray-500 mb-2">
                                        {(config.inputFile.size / 1024 / 1024).toFixed(2)} MB
                                    </p>
                                    <div className="flex items-center space-x-2">
                    <span className="px-3 py-1 bg-green-100 text-green-800 text-xs font-medium rounded-full">
                      Excel File Ready
                    </span>
                                        <button
                                            type="button"
                                            onClick={(e) => {
                                                e.preventDefault();
                                                updateConfig({ inputFile: null });
                                            }}
                                            className="px-3 py-1 bg-red-100 text-red-800 text-xs font-medium rounded-full hover:bg-red-200 transition-colors"
                                        >
                                            Remove
                                        </button>
                                    </div>
                                </>
                            ) : (
                                <>
                                    <Upload className="w-12 h-12 text-gray-400 mb-4 group-hover:text-blue-500 transition-colors" />
                                    <p className="text-lg font-medium text-gray-900 mb-2">Upload Excel file</p>
                                    <p className="text-sm text-gray-500 mb-2">
                                        Click to browse or drag and drop
                                    </p>
                                    <p className="text-xs text-gray-400">
                                        Supported formats: .xlsx, .xls (Maximum size: 10MB)
                                    </p>
                                    <div className="flex space-x-2 mt-4">
                                        <span className="px-2 py-1 bg-green-50 text-green-700 text-xs font-medium rounded">Excel Files</span>
                                    </div>
                                </>
                            )}
                        </div>
                    </label>
                </div>
            </div>

            {/* Target Month */}
            <div className="card">
                <h2 className="text-xl font-semibold text-gray-900 mb-6">Target Period</h2>

                <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                    <div>
                        <label className="block text-sm font-medium text-gray-700 mb-2">Target Month</label>
                        <select
                            value={config.targetMonth}
                            onChange={(e) => handleInputChange('targetMonth', e.target.value)}
                            className="input-field"
                        >
                            <option value="">Select a month</option>
                            {monthOptions.map((option) => (
                                <option key={option.value} value={option.value}>
                                    {option.label}
                                </option>
                            ))}
                        </select>
                    </div>
                </div>
            </div>

            {/* Action Buttons */}
            <div className="flex justify-end space-x-4">
                <button
                    type="button"
                    className="btn-secondary"
                    onClick={() => window.history.back()}
                >
                    Cancel
                </button>
                <button
                    type="button"
                    onClick={handleStartAutomation}
                    disabled={isRunning}
                    className="btn-primary flex items-center space-x-2"
                >
                    <Play className="w-5 h-5" />
                    <span>{isRunning ? 'Starting...' : 'Start Automation'}</span>
                </button>
            </div>
        </div>
    );
};

export default AutomationFormWorking;
