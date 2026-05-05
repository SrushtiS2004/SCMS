import axios from 'axios';
import toast from 'react-hot-toast';

const client = axios.create({
  baseURL: 'http://localhost:8081/api',
});

// Request interceptor to attach JWT token
client.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token');
    if (token) {
      config.headers['Authorization'] = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// Response interceptor to handle errors globally
client.interceptors.response.use(
  (response) => {
    return response;
  },
  (error) => {
    if (error.response && error.response.status === 401) {
      // Unauthorized, token expired or missing
      localStorage.removeItem('token');
      localStorage.removeItem('user');
      window.dispatchEvent(new Event('auth-error'));
    } else if (error.response && error.response.data) {
      // Javalin returns errors as {title, status, type, details} objects
      const data = error.response.data;
      let message = 'Request failed';
      if (typeof data === 'string') {
        message = data;
      } else if (data && typeof data === 'object') {
        message = data.title || data.message || 'Error occurred';
      }
      toast.error(message);
    } else {
      toast.error('Network Error');
    }
    return Promise.reject(error);
  }
);

export default client;
