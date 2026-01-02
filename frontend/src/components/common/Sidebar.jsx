import React from 'react';
import { NavLink, useLocation } from 'react-router-dom';
import './Sidebar.css';

const Sidebar = () => {
    const location = useLocation();

    const menuItems = [
        { path: '/', icon: '📊', label: 'Dashboard' },
        { path: '/investors', icon: '👥', label: 'Yatırımcılar' },
        { path: '/investments', icon: '💰', label: 'Yatırımlar' },
        { path: '/cash-flows', icon: '💸', label: 'Para Hareketleri' },
        { path: '/market', icon: '📈', label: 'Piyasa' },
    ];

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
                            <span className="rate-value">34.50</span>
                        </div>
                        <div className="rate-item">
                            <span>EUR/TRY</span>
                            <span className="rate-value">36.00</span>
                        </div>
                        <div className="rate-item">
                            <span>Altın (gr)</span>
                            <span className="rate-value">2,850</span>
                        </div>
                    </div>
                </div>
            </div>
        </aside>
    );
};

export default Sidebar;
