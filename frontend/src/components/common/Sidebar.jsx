import React, { useState, useEffect } from 'react';
import { NavLink, useLocation } from 'react-router-dom';
import axios from 'axios';
import './Sidebar.css';

const Sidebar = () => {
    const location = useLocation();
    const [marketData, setMarketData] = useState({
        usd: '...',
        eur: '...',
        gold: '...'
    });

    const menuItems = [
        { path: '/', icon: '📊', label: 'Dashboard' },
        { path: '/investors', icon: '👥', label: 'Yatırımcılar' },
        { path: '/investments', icon: '💰', label: 'Yatırımlar' },
        { path: '/cash-flows', icon: '💸', label: 'Para Hareketleri' },
        { path: '/market', icon: '📈', label: 'Piyasa' },
    ];

    useEffect(() => {
        const fetchMarketData = async () => {
            try {
                const response = await axios.get('http://localhost:8080/api/market');
                const data = response.data;

                setMarketData({
                    usd: data.currencies?.USD?.toFixed(2) || '...',
                    eur: data.currencies?.EUR?.toFixed(2) || '...',
                    gold: data.gold?.GRAM?.toLocaleString('tr-TR', { minimumFractionDigits: 2 }) || '...'
                });
            } catch (error) {
                console.error('Piyasa verileri yüklenemedi:', error);
            }
        };

        fetchMarketData();
        // Refresh every 30 seconds
        const interval = setInterval(fetchMarketData, 30000);

        return () => clearInterval(interval);
    }, []);

    return (
        <aside className="sidebar">
            <div className="sidebar-header">
                <div className="logo">
                    <span className="logo-icon">💎</span>
                    <span className="logo-text">PortföyTakip</span>
                </div>
            </div>

            <nav className="sidebar-nav">
                <ul className="nav-list">
                    {menuItems.map((item) => (
                        <li key={item.path} className="nav-item">
                            <NavLink
                                to={item.path}
                                className={({ isActive }) =>
                                    `nav-link ${isActive ? 'active' : ''}`
                                }
                            >
                                <span className="nav-icon">{item.icon}</span>
                                <span className="nav-label">{item.label}</span>
                            </NavLink>
                        </li>
                    ))}
                </ul>
            </nav>

            <div className="sidebar-footer">
                <div className="market-widget">
                    <div className="widget-title">Anlık Piyasa</div>
                    <div className="widget-rates">
                        <div className="rate-item">
                            <span>USD/TRY</span>
                            <span className="rate-value">{marketData.usd}</span>
                        </div>
                        <div className="rate-item">
                            <span>EUR/TRY</span>
                            <span className="rate-value">{marketData.eur}</span>
                        </div>
                        <div className="rate-item">
                            <span>Altın (gr)</span>
                            <span className="rate-value">{marketData.gold}</span>
                        </div>
                    </div>
                </div>
            </div>
        </aside>
    );
};

export default Sidebar;
