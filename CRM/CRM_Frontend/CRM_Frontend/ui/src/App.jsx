import './App.css';
import { BrowserRouter as Router, Routes, Route } from 'react-router-dom';

import Home from './Home';
import Login from './Login';
import Signup from './Signup';
import Navbar from './Navbar';
import Customer from './Customer';
import Interaction from './Interaction';
import Analytics from './Analytics';
import { AuthContextProvider } from './authContext';

function App() {
  return (
    <Router>
      <AuthContextProvider>
      <div className="min-h-screen flex flex-col">
        <Navbar />
        <div className="flex-1">
          <Routes>
            <Route path="/home" element={<Home />} />
            <Route path="/customers" element={<Customer />} />
            <Route path="/interactions" element={<Interaction />} />
            <Route path="/analytics" element={<Analytics />} />
            <Route path="/" element={<Login />} />
            <Route path="/signup" element={<Signup />} />
          </Routes>
        </div>
      </div>
      </AuthContextProvider>
    </Router>
  );
}

export default App;
