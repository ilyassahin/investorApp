import React from 'react';
import { BrowserRouter as Router, Routes, Route } from 'react-router-dom';
import Sidebar from './components/common/Sidebar';
import Dashboard from './components/dashboard/Dashboard';
import InvestorList from './components/investors/InvestorList';
import InvestorDetail from './components/investments/InvestorDetail';
import InvestmentList from './components/investments/InvestmentList';
import CashFlowList from './components/cashflow/CashFlowList';
import MarketPage from './pages/MarketPage';
import './App.css';

function App() {
  return (
    <Router>
      <div className="app-container">
        <Sidebar />
        <main className="main-content">
          <Routes>
            <Route path="/" element={<Dashboard />} />
            <Route path="/investors" element={<InvestorList />} />
            <Route path="/investors/:id" element={<InvestorDetail />} />
            <Route path="/investments" element={<InvestmentList />} />
            <Route path="/cash-flows" element={<CashFlowList />} />
            <Route path="/market" element={<MarketPage />} />
          </Routes>
        </main>
      </div>
    </Router>
  );
}

export default App;
