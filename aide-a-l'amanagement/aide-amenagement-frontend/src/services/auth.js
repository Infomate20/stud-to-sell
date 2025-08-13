import axios from 'axios'

const API_URL = 'http://localhost:8081/api/auth' 

export const login = async (credentials) => {
  const response = await instance.post(`${API_URL}/login`, credentials)
  const { token, role } = response.data
  localStorage.setItem('token', token)
  localStorage.setItem('role', role)
  localStorage.setItem('userEmail', email)
  return role
}

export const register = (data) => {
  return instance.post(`${API_URL}/register`, data)
}

export const logout = () => {
  localStorage.removeItem('token')
  localStorage.removeItem('role')
}
