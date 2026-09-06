import { StrictMode } from 'react';
import { createRoot } from 'react-dom/client';
import App from './App.jsx';
import './explore.css';

createRoot(document.getElementById('explore-root')).render(
  <StrictMode>
    <App />
  </StrictMode>
);
