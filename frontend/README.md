# E-Filing Automation Frontend

A modern React frontend for the E-Filing Automation System with real-time monitoring and browser management.

## Features

- **Browser Selection**: Choose between Chrome and Edge browsers
- **Real-time Monitoring**: Live status updates and progress tracking
- **File Upload**: Drag-and-drop Excel file upload
- **Configuration Management**: Easy setup of credentials and automation parameters
- **Responsive Design**: Works on desktop and mobile devices
- **Modern UI**: Built with Tailwind CSS and Lucide icons

## Prerequisites

- Node.js 16+ and npm
- Spring Boot backend running on port 8080
- Chrome and/or Edge browsers installed

## Installation

1. Navigate to the frontend directory:
```bash
cd frontend
```

2. Install dependencies:
```bash
npm install
```

3. Start the development server:
```bash
npm start
```

The application will be available at `http://localhost:3000`

## Configuration

The frontend connects to the Spring Boot backend at `http://localhost:8080` by default. You can override this by setting the `REACT_APP_API_URL` environment variable:

```bash
REACT_APP_API_URL=http://your-backend-url:8080 npm start
```

## Usage

1. **Dashboard**: View system status and recent activity
2. **Automation**: Configure and start new automation processes
3. **Status Monitor**: Real-time monitoring of running automations

### Browser Setup

- **Chrome**: Automatically detected and configured
- **Edge**: Built-in Windows browser support
- Use the "Test" buttons to verify browser connectivity before starting automation

### File Upload

- Supported formats: `.xlsx`, `.xls`
- Maximum file size: 10MB
- Drag and drop or click to browse

## Development

### Build for Production

```bash
npm run build
```

### Run Tests

```bash
npm test
```

### Linting

```bash
npm run lint
```

## Troubleshooting

### CORS Issues
If you encounter CORS errors, ensure the backend CORS configuration includes your frontend URL.

### Browser Connection Issues
- Verify Chrome/Edge is installed and accessible
- Check browser versions are compatible with Selenium WebDriver
- Use the browser test functionality in the Automation page

### File Upload Issues
- Ensure file format is correct (.xlsx or .xls)
- Check file size is under 10MB
- Verify file contains the required data structure

## Technology Stack

- **React 18**: Modern React with hooks
- **React Router**: Client-side routing
- **Tailwind CSS**: Utility-first CSS framework
- **Lucide React**: Modern icon library
- **Axios**: HTTP client for API calls
- **React Dropzone**: File upload component
- **React Toastify**: Notification system

## API Integration

The frontend integrates with the following backend endpoints:

- `POST /api/efiling/test-browser/{browserType}` - Test browser connection
- `POST /api/efiling/automate` - Start automation process
- `POST /api/efiling/stop` - Stop automation
- `GET /api/efiling/status` - Get automation status
- `GET /api/efiling/config` - Get system configuration

## Security Notes

- Credentials are handled securely and not stored in localStorage
- File uploads are validated for type and size
- All API communications use HTTPS in production
- CORS is properly configured for cross-origin requests
