import React, { useState } from 'react';
import { EyeIcon, EyeSlashIcon, UserIcon, LockClosedIcon } from '@heroicons/react/24/outline';
import axios from "axios";
import { useNavigate, Link } from 'react-router-dom';
import { useAuthContext } from './authContext';

const Login = () => {
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [showPassword, setShowPassword] = useState(false);
  const [isLoading, setIsLoading] = useState(false);
  const navigate = useNavigate();
  const {handleLogin} = useAuthContext();
    
  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setIsLoading(true);

    // Basic validation
    if (!username || !password) {
      setError('Please enter both username and password.');
      setIsLoading(false);
      return;
    }

    try {
      // Simulate API call delay
      
      
      axios.post(
        "/api/auth/login",
        { username, password },
        { headers: { "Content-Type": "application/json" } }
      )
      .then((res) => {
        const data = res.data;
        handleLogin(data?.token, data?.username);
        navigate("/home");
      })
      .catch((err) => {
        setError('Login failed. Please check your credentials.');
        console.log(err);
      });

    } catch (err) {
      setError('Login failed. Please try again.');
      console.log(err);
      
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <div className="flex items-center justify-center min-h-screen bg-gradient-to-br from-indigo-50 via-white to-cyan-50 px-4">
      <div className="w-full max-w-md">
        {/* Header */}
        <div className="text-center mb-8">
          <div className="mx-auto w-12 h-12 bg-gradient-to-r from-blue-600 to-purple-600 rounded-full flex items-center justify-center mb-4">
            <UserIcon className="w-6 h-6 text-white" />
          </div>
          <h1 className="text-3xl font-bold text-gray-900 mb-2">Welcome back</h1>
          <p className="text-gray-600">Please sign in to your account</p>
        </div>

        {/* Login Form */}
        <div className="bg-white rounded-2xl shadow-xl border border-gray-100 p-8">
          <form onSubmit={handleSubmit} className="space-y-6" aria-labelledby="login-heading">
            {/* username Field */}
            <div>
              <label htmlFor="username" className="block text-sm font-medium text-gray-700 mb-2">
                Username 
              </label>
              <div className="relative">
                <div className="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
                  <UserIcon className="h-5 w-5 text-gray-400" />
                </div>
                <input
                  id="username"
                  type="text"
                  placeholder="Enter your username"
                  value={username}
                  onChange={(e) => setUsername(e.target.value)}
                  className="block w-full pl-10 pr-3 py-3 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500 transition-colors duration-200 text-gray-900 placeholder-gray-500"
                  disabled={isLoading}
                />
              </div>
            </div>

            {/* Password Field */}
            <div>
              <label htmlFor="password" className="block text-sm font-medium text-gray-700 mb-2">
                Password
              </label>
              <div className="relative">
                <div className="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
                  <LockClosedIcon className="h-5 w-5 text-gray-400" />
                </div>
                <input
                  id="password"
                  type={showPassword ? 'text' : 'password'}
                  placeholder="Enter your password"
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                  className="block w-full pl-10 pr-12 py-3 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500 transition-colors duration-200 text-gray-900 placeholder-gray-500"
                  disabled={isLoading}
                />
                <button
                  type="button"
                  onClick={() => setShowPassword(!showPassword)}
                  className="absolute inset-y-0 right-0 pr-3 flex items-center text-gray-400 hover:text-gray-600 transition-colors duration-200"
                  disabled={isLoading}
                >
                  {showPassword ? (
                    <EyeSlashIcon className="h-5 w-5" />
                  ) : (
                    <EyeIcon className="h-5 w-5" />
                  )}
                </button>
              </div>
            </div>

            {/* Remember Me & Forgot Password */}
            <div className="flex items-center justify-between">
              <div className="flex items-center">
                <input
                  id="remember-me"
                  type="checkbox"
                  className="h-4 w-4 text-blue-600 focus:ring-blue-500 border-gray-300 rounded"
                />
                <label htmlFor="remember-me" className="ml-2 block text-sm text-gray-700">
                  Remember me
                </label>
              </div>
              <button
                type="button"
                className="text-sm text-blue-600 hover:text-blue-800 font-medium transition-colors duration-200"
              >
                Forgot password?
              </button>
            </div>

            {/* Error Message */}
            <div aria-live="polite" className="min-h-[1.25rem]">
              {error && (
                <div className="bg-red-50 border border-red-200 rounded-lg p-3">
                  <p className="text-red-600 text-sm text-center">{error}</p>
                </div>
              )}
            </div>

            {/* Submit Button */}
            <button
              type="submit"
              disabled={isLoading}
              className="w-full bg-gradient-to-r from-blue-600 to-purple-600 hover:from-blue-700 hover:to-purple-700 disabled:from-gray-400 disabled:to-gray-500 text-white font-semibold py-3 rounded-lg transition-all duration-200 shadow-lg hover:shadow-xl disabled:cursor-not-allowed transform hover:scale-[1.02] disabled:transform-none"
            >
              {isLoading ? (
                <div className="flex items-center justify-center">
                  <div className="animate-spin rounded-full h-5 w-5 border-b-2 border-white mr-2"></div>
                  Signing in...
                </div>
              ) : (
                'Sign In'
              )}
            </button>
          </form>

          {/* Divider */}
          <div className="mt-6 flex items-center">
            <div className="flex-1 h-px bg-gray-200" />
            <div className="px-3 text-sm text-gray-400">or</div>
            <div className="flex-1 h-px bg-gray-200" />
          </div>

          {/* Google Sign In */}
          <div className="mt-4">
            <a
              href="http://localhost:8080/oauth2/authorization/google"
              onClick={(e) => { e.preventDefault(); window.location.href = 'http://localhost:8080/oauth2/authorization/google'; }}
              target="_self"
              className="w-full inline-flex items-center justify-center space-x-3 border border-gray-200 rounded-lg py-2 bg-white hover:bg-gray-50 mt-4"
              rel="noopener noreferrer"
              aria-label="Sign in with Google"
            >
              {/* Inline Google SVG to avoid external asset failures */}
              <svg className="w-5 h-5" viewBox="0 0 533.5 544.3" xmlns="http://www.w3.org/2000/svg" role="img" aria-hidden="true">
                <path fill="#4285F4" d="M533.5 278.4c0-18.6-1.5-37.3-4.7-55.2H272v104.4h146.9c-6.3 34.1-25 62.9-53.4 82.1v68.2h86.2c50.5-46.6 81.8-115.2 81.8-199.5z"/>
                <path fill="#34A853" d="M272 544.3c72.7 0 133.8-24.1 178.4-65.6l-86.2-68.2c-24.1 16.2-55 25.7-92.2 25.7-70.8 0-130.9-47.8-152.3-112.1H31.2v70.6C75.6 491.7 167.6 544.3 272 544.3z"/>
                <path fill="#FBBC05" d="M119.7 323.9c-10.8-32.5-10.8-67.6 0-100.1V153.2H31.2c-39.5 77-39.5 168.1 0 245.1l88.5-74.4z"/>
                <path fill="#EA4335" d="M272 109.5c39.6 0 75.2 13.6 103.3 40.2l77.4-77.4C405.8 24.1 344.7 0 272 0 167.6 0 75.6 52.6 31.2 153.2l88.5 70.6C141.1 157.3 201.2 109.5 272 109.5z"/>
              </svg>
              <span className="text-sm font-medium text-gray-700">Sign in with Google</span>
            </a>
          </div>

          {/* Sign Up Link */}
          <div className="mt-6 text-center">
            <p className="text-sm text-gray-600">
              Don't have an account?{' '}
              <Link to='/signup'>
                <button className="font-medium text-blue-600 hover:text-blue-800 transition-colors duration-200 cursor-pointer">
                  Sign up hereii
                </button>
              </Link>
            </p>
          </div>
        </div>
      </div>
    </div>
  );
};

export default Login;
