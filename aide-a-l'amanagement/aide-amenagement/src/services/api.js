import axios from 'axios';

// Configuration de base d'Axios pour Vue
const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8081',
  timeout: parseInt(import.meta.env.VITE_API_TIMEOUT) || 10000,
  headers: {
    'Content-Type': 'application/json',
    'Accept': 'application/json',
  },
});

// Intercepteur pour les requêtes
api.interceptors.request.use(
  (config) => {
    // Ici vous pouvez ajouter des headers d'authentification si nécessaire
    // const token = localStorage.getItem('token');
    // if (token) {
    //   config.headers.Authorization = `Bearer ${token}`;
    // }
    
    console.log('Requête envoyée:', config.method?.toUpperCase(), config.url);
    return config;
  },
  (error) => {
    console.error('Erreur dans la requête:', error);
    return Promise.reject(error);
  }
);

// Intercepteur pour les réponses
api.interceptors.response.use(
  (response) => {
    console.log('Réponse reçue:', response.status, response.config.url);
    return response;
  },
  (error) => {
    console.error('Erreur dans la réponse:', error.response?.status, error.message);
    
    // Gestion des erreurs courantes
    if (error.response?.status === 401) {
      console.log('Non authentifié - redirection nécessaire');
      // Ici vous pourriez utiliser le router Vue pour rediriger
    } else if (error.response?.status === 500) {
      console.error('Erreur serveur:', error.response.data);
    }
    
    return Promise.reject(error);
  }
);

import axios from 'axios'

const apI = axios.create({
  baseURL: '/api',
  headers: {
    'Content-Type': 'application/json'
  }
})

export default {
  signIn(credentials) {
    return apiI.post('/auth/signin', credentials)
  },
  signUp(userData) {
    return apiI.post('/auth/signup', userData)
  }
}

