import React, { useEffect } from 'react'
import { useContext, createContext, useState } from 'react'
import axios from 'axios'

const AuthContext = createContext();


export const AuthContextProvider = ({ children }) => {
  const [token, setToken] = useState(localStorage.getItem("token") || null);
  const [userId, setUserId] = useState(localStorage.getItem("userId"));
  const [userName, setUserName] = useState(localStorage.getItem("userName"));

  



  const handleLogout = () => {
    console.log("in handleLogout");
    localStorage.removeItem('token');
    localStorage.removeItem('userName');
    localStorage.removeItem('userId');
    setToken(null)
  }
  const handleLogin = (token, name) => {
    localStorage.setItem("token", token);
    localStorage.setItem("userName", name);

    setToken(token);
    // setUserId(id);
    setUserName(name);
    
  };

  return (
    <AuthContext.Provider value={{ handleLogout, handleLogin, token, userId, userName }}>
      {children}
    </AuthContext.Provider>
  )
}

export const useAuthContext = () => useContext(AuthContext);
