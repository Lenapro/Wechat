import axios from 'axios';

axios.interceptors.request.use((config) => {
  const token = localStorage.getItem('token');
  const userId = localStorage.getItem('userId'); // Retrieve the user ID from the local storage

  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  
  if (userId) {
    config.headers['X-User-Id'] = userId; // Set the user ID as a custom header
  }
  
  return config;
}, (error) => {
  return Promise.reject(error);
});
