import React, { useEffect, useState } from 'react';
import { useAuthContext } from './authContext';
import { useNavigate } from 'react-router-dom';

const Home = () => {
  const [stats, setStats] = useState({ customers: 0, interactions: 0 });
  const [recentActivities, setRecentActivities] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const navigate = useNavigate();
  const { token } = useAuthContext() || '';

  useEffect(() => {
    if (!token) {
      navigate('/');
      return;
    }
    
    // Fetch stats and recent activities
    const fetchStats = async () => {
      try {
        setLoading(true);
        const [custRes, intRes] = await Promise.all([
          fetch('http://localhost:8080/api/customers', { 
            headers: { Authorization: `Bearer ${token}` } 
          }),
          fetch('http://localhost:8080/api/interactions', { 
            headers: { Authorization: `Bearer ${token}` } 
          })
        ]);
        
        const customers = await custRes.json();
        const interactions = await intRes.json();
        
        setStats({ customers: customers.length, interactions: interactions.length });
        
        const recent = [];
        customers.slice(-3).reverse().forEach(c => recent.push({
          id: `customer-${c.id}`,
          description: `New customer ${c.firstName} ${c.lastName} added`,
          date: c.createdAt || c.updatedAt || new Date().toISOString(),
          type: 'customer',
          icon: '👤'
        }));
        
        interactions.slice(-3).reverse().forEach(i => recent.push({
          id: `interaction-${i.id}`,
          description: `${i.interactionType} interaction with customer ID ${i.customerId}`,
          date: i.interactionDate || new Date().toISOString(),
          type: 'interaction',
          icon: '💬'
        }));
        
        // Sort by date descending
        setRecentActivities(recent.sort((a, b) => new Date(b.date) - new Date(a.date)).slice(0, 5));
        
      } catch (err) {
        setError('Failed to load dashboard data');
        setStats({ customers: 0, interactions: 0 });
        setRecentActivities([]);
      } finally {
        setLoading(false);
      }
    };
    
    fetchStats();
  }, [token, navigate]);

  const formatRelativeTime = (dateString) => {
    const date = new Date(dateString);
    const now = new Date();
    const diffInHours = Math.floor((now - date) / (1000 * 60 * 60));
    
    if (diffInHours < 1) return 'Just now';
    if (diffInHours < 24) return `${diffInHours}h ago`;
    if (diffInHours < 48) return 'Yesterday';
    return date.toLocaleDateString();
  };

  if (loading) {
    return (
      <div className="min-h-screen bg-gradient-to-br from-slate-50 to-blue-50 p-8 flex items-center justify-center">
        <div className="flex flex-col items-center space-y-4">
          <div className="animate-spin rounded-full h-12 w-12 border-4 border-blue-500 border-t-transparent"></div>
          <p className="text-gray-600">Loading dashboard...</p>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-gradient-to-br from-slate-50 to-blue-50">
      {/* Header Section */}
      <div className="bg-white shadow-sm border-b border-gray-100">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
          <div className="flex flex-col md:flex-row md:items-center md:justify-between">
            <div>
              <h1 className="text-4xl font-bold bg-gradient-to-r from-gray-900 to-gray-600 bg-clip-text text-transparent">
                Dashboard Overview
              </h1>
              <p className="text-gray-600 mt-2">
                Welcome back! Here's what's happening with your CRM today.
              </p>
            </div>
            <div className="mt-4 md:mt-0">
              <div className="flex items-center space-x-2 text-sm text-gray-500">
                <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z" />
                </svg>
                <span>Last updated: {new Date().toLocaleString()}</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        {/* Error Alert */}
        {error && (
          <div className="mb-6 bg-red-50 border-l-4 border-red-500 p-4 rounded-lg">
            <div className="flex items-center">
              <svg className="w-5 h-5 text-red-500 mr-2" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 8v4m0 4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z" />
              </svg>
              <p className="text-red-700">{error}</p>
            </div>
          </div>
        )}

        {/* Stats Grid */}
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6 mb-10">
          {/* Customers Card */}
          <div className="group bg-white p-6 rounded-2xl shadow-sm hover:shadow-xl transition-all duration-300 border border-gray-100 hover:border-blue-200 transform hover:-translate-y-1">
            <div className="flex items-center justify-between">
              <div>
                <div className="flex items-center space-x-2 mb-2">
                  <div className="p-2 bg-blue-100 rounded-xl group-hover:bg-blue-200 transition-colors">
                    <svg className="w-6 h-6 text-blue-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 4.354a4 4 0 110 5.292M15 21H3v-1a6 6 0 0112 0v1zm0 0h6v-1a6 6 0 00-9-5.197m13.5-9a2.5 2.5 0 11-5 0 2.5 2.5 0 015 0z" />
                    </svg>
                  </div>
                  <h2 className="text-lg font-semibold text-gray-700">Total Customers</h2>
                </div>
                <p className="text-3xl font-bold text-blue-600 mb-1">{stats.customers.toLocaleString()}</p>
                <p className="text-sm text-green-600 flex items-center">
                  <svg className="w-4 h-4 mr-1" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M13 7h8m0 0v8m0-8l-8 8-4-4-6 6" />
                  </svg>
                  Active accounts
                </p>
              </div>
            </div>
          </div>

          {/* Interactions Card */}
          <div className="group bg-white p-6 rounded-2xl shadow-sm hover:shadow-xl transition-all duration-300 border border-gray-100 hover:border-green-200 transform hover:-translate-y-1">
            <div className="flex items-center justify-between">
              <div>
                <div className="flex items-center space-x-2 mb-2">
                  <div className="p-2 bg-green-100 rounded-xl group-hover:bg-green-200 transition-colors">
                    <svg className="w-6 h-6 text-green-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M8 12h.01M12 12h.01M16 12h.01M21 12c0 4.418-4.03 8-9 8a9.863 9.863 0 01-4.255-.949L3 20l1.395-3.72C3.512 15.042 3 13.574 3 12c0-4.418 4.03-8 9-8s9 3.582 9 8z" />
                    </svg>
                  </div>
                  <h2 className="text-lg font-semibold text-gray-700">Interactions</h2>
                </div>
                <p className="text-3xl font-bold text-green-600 mb-1">{stats.interactions.toLocaleString()}</p>
                <p className="text-sm text-green-600 flex items-center">
                  <svg className="w-4 h-4 mr-1" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M13 7h8m0 0v8m0-8l-8 8-4-4-6 6" />
                  </svg>
                  This month
                </p>
              </div>
            </div>
          </div>

          {/* Quick Actions Card */}
          <div className="group bg-gradient-to-br from-purple-50 to-pink-50 p-6 rounded-2xl shadow-sm hover:shadow-xl transition-all duration-300 border border-purple-100 hover:border-purple-200 transform hover:-translate-y-1">
            <div className="flex items-center justify-between">
              <div className="w-full">
                <div className="flex items-center space-x-2 mb-4">
                  <div className="p-2 bg-purple-100 rounded-xl">
                    <svg className="w-6 h-6 text-purple-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 6V4m0 2a2 2 0 100 4m0-4a2 2 0 110 4m-6 8a2 2 0 100-4m0 4a2 2 0 100 4m0-4v2m0-6V4m6 6v10m6-2a2 2 0 100-4m0 4a2 2 0 100 4m0-4v2m0-6V4" />
                    </svg>
                  </div>
                  <h2 className="text-lg font-semibold text-gray-700">Quick Actions</h2>
                </div>
                <div className="space-y-2">
                  <button 
                    onClick={() => navigate('/customers')} 
                    className="w-full text-left px-3 py-2 text-sm cursor-pointer bg-white bg-opacity-70 hover:bg-opacity-100 rounded-lg transition-all text-purple-700 hover:text-purple-800"
                  >
                    + Add Customer
                  </button>
                  <button 
                    onClick={() => navigate('/interactions')} 
                    className="w-full text-left px-3 py-2 cursor-pointer text-sm bg-white bg-opacity-70 hover:bg-opacity-100 rounded-lg transition-all text-purple-700 hover:text-purple-800"
                  >
                    + Log Interaction
                  </button>
                </div>
              </div>
            </div>
          </div>
        </div>

        {/* Recent Activity Section */}
        <div className="bg-white rounded-2xl shadow-sm border border-gray-100">
          <div className="px-6 py-5 border-b border-gray-100">
            <div className="flex items-center justify-between">
              <div className="flex items-center space-x-3">
                <div className="p-2 bg-indigo-100 rounded-xl">
                  <svg className="w-6 h-6 text-indigo-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M13 10V3L4 14h7v7l9-11h-7z" />
                  </svg>
                </div>
                <h2 className="text-2xl font-semibold text-gray-900">Recent Activity</h2>
              </div>
              <button className="text-sm text-indigo-600 hover:text-indigo-800 font-medium transition-colors">
                View All →
              </button>
            </div>
          </div>

          <div className="p-1">
            {recentActivities.length > 0 ? (
              <div className="divide-y divide-gray-50">
                {recentActivities.map(({ id, description, date, type, icon }) => (
                  <div 
                    key={id} 
                    className="group p-5 hover:bg-gray-50 transition-colors duration-200 cursor-pointer"
                  >
                    <div className="flex items-start space-x-4">
                      <div className={`flex-shrink-0 p-2 rounded-xl ${
                        type === 'customer' ? 'bg-blue-100' : 'bg-green-100'
                      }`}>
                        <span className="text-lg">{icon}</span>
                      </div>
                      <div className="flex-1 min-w-0">
                        <p className="text-gray-800 group-hover:text-gray-900 font-medium">
                          {description}
                        </p>
                        <div className="flex items-center mt-1 space-x-2">
                          <span className={`inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium ${
                            type === 'customer' 
                              ? 'bg-blue-100 text-blue-800' 
                              : 'bg-green-100 text-green-800'
                          }`}>
                            {type === 'customer' ? 'Customer' : 'Interaction'}
                          </span>
                          <time className="text-sm text-gray-500" dateTime={date}>
                            {formatRelativeTime(date)}
                          </time>
                        </div>
                      </div>
                    </div>
                  </div>
                ))}
              </div>
            ) : (
              <div className="text-center py-12">
                <svg className="mx-auto h-12 w-12 text-gray-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 5H7a2 2 0 00-2 2v10a2 2 0 002 2h8a2 2 0 002-2V7a2 2 0 00-2-2h-2M9 5a2 2 0 002 2h2a2 2 0 002-2M9 5a2 2 0 012-2h2a2 2 0 012 2" />
                </svg>
                <h3 className="mt-2 text-sm font-medium text-gray-900">No recent activity</h3>
                <p className="mt-1 text-sm text-gray-500">Get started by adding a customer or logging an interaction.</p>
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
};

export default Home;
