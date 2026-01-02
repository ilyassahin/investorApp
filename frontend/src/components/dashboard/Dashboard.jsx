import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { Doughnut, Line } from 'react-chartjs-2';
import {
    Chart as ChartJS,
    ArcElement,
    CategoryScale,
    LinearScale,
    PointElement,
    LineElement,
    Title,
    Tooltip,
    Legend,
    Filler,
} from 'chart.js';
import marketService from '../../services/marketService';
import investorService from '../../services/investorService';
import { formatCurrency, formatPercentage, getReturnClass, getAssetTypeLabel } from '../../utils/formatters';
import './Dashboard.css';

ChartJS.register(
    ArcElement,
    CategoryScale,
    LinearScale,
    PointElement,
    LineElement,
    Title,
    Tooltip,
    Legend,
    Filler
);

const Dashboard = () => {
    const [dashboard, setDashboard] = useState(null);
    const [investors, setInvestors] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);

    useEffect(() => {
        loadData();
    }, []);

    const loadData = async () => {
        try {
            setLoading(true);
            const [dashboardRes, investorsRes] = await Promise.all([
                marketService.getOverallDashboard(),
                investorService.getAll(),
            ]);
            setDashboard(dashboardRes.data);
            setInvestors(investorsRes.data);
        } catch (err) {
            setError('Veriler yüklenirken hata oluştu');
            console.error(err);
        } finally {
            setLoading(false);
        }
    };

    if (loading) {
        return (
            <div className="loading">
                <div className="loading-spinner"></div>
                <span>Yükleniyor...</span>
            </div>
        );
    }

    if (error) {
        return (
            <div className="empty-state">
                <div className="empty-state-icon">⚠️</div>
                <p className="empty-state-text">{error}</p>
                <button className="btn btn-primary" onClick={loadData}>
                    Tekrar Dene
                </button>
            </div>
        );
    }

    // Asset distribution chart data
    const assetChartData = {
        labels: dashboard?.assetDistribution
            ? Object.keys(dashboard.assetDistribution).map(key => getAssetTypeLabel(key))
            : [],
        datasets: [
            {
                data: dashboard?.assetDistribution
                    ? Object.values(dashboard.assetDistribution)
                    : [],
                backgroundColor: [
                    'rgba(99, 102, 241, 0.8)',
                    'rgba(245, 158, 11, 0.8)',
                    'rgba(156, 163, 175, 0.8)',
                    'rgba(16, 185, 129, 0.8)',
                    'rgba(139, 92, 246, 0.8)',
                ],
                borderWidth: 0,
            },
        ],
    };

    const chartOptions = {
        responsive: true,
        maintainAspectRatio: false,
        plugins: {
            legend: {
                position: 'bottom',
                labels: {
                    color: '#94a3b8',
                    padding: 16,
                    font: {
                        size: 12,
                    },
                },
            },
        },
    };

    return (
        <div className="dashboard">
            <div className="page-header">
                <div>
                    <h1 className="page-title">Dashboard</h1>
                    <p className="page-subtitle">Toplam portföy özeti</p>
                </div>
                <button className="btn btn-primary" onClick={loadData}>
                    🔄 Yenile
                </button>
            </div>

            {/* Market Rates Bar */}
            <div className="market-bar">
                <div className="market-rate">
                    <span className="rate-label">USD/TRY</span>
                    <span className="rate-amount">{dashboard?.usdTryRate?.toFixed(2) || '-'}</span>
                </div>
                <div className="market-rate">
                    <span className="rate-label">EUR/TRY</span>
                    <span className="rate-amount">{dashboard?.eurTryRate?.toFixed(2) || '-'}</span>
                </div>
                <div className="market-rate gold">
                    <span className="rate-label">Altın (gr)</span>
                    <span className="rate-amount">{formatCurrency(dashboard?.goldPrice || 0)}</span>
                </div>
                <div className="market-rate silver">
                    <span className="rate-label">Gümüş (gr)</span>
                    <span className="rate-amount">{formatCurrency(dashboard?.silverPrice || 0)}</span>
                </div>
            </div>

            {/* Summary Stats */}
            <div className="grid grid-4">
                <div className="stat-card">
                    <div className="stat-label">Toplam Sermaye</div>
                    <div className="stat-value">{formatCurrency(dashboard?.netCashFlow || 0)}</div>
                    <div className="stat-change neutral">
                        Toplam para girişi - çıkışı
                    </div>
                </div>

                <div className="stat-card">
                    <div className="stat-label">Yatırılan Tutar</div>
                    <div className="stat-value">{formatCurrency(dashboard?.totalInvestedAmount || 0)}</div>
                    <div className="stat-change neutral">
                        Aktif yatırımlar
                    </div>
                </div>

                <div className={`stat-card ${getReturnClass(dashboard?.totalNominalReturn)}`}>
                    <div className="stat-label">Portföy Değeri</div>
                    <div className="stat-value">{formatCurrency(dashboard?.currentPortfolioValue || 0)}</div>
                    <div className={`stat-change ${getReturnClass(dashboard?.totalNominalReturnPercentage)}`}>
                        {formatPercentage(dashboard?.totalNominalReturnPercentage)} getiri
                    </div>
                </div>

                <div className={`stat-card ${getReturnClass(dashboard?.totalNominalReturn)}`}>
                    <div className="stat-label">Toplam Kar/Zarar</div>
                    <div className={`stat-value ${getReturnClass(dashboard?.totalNominalReturn)}`}>
                        {formatCurrency(dashboard?.totalNominalReturn || 0)}
                    </div>
                    <div className={`stat-change ${getReturnClass(dashboard?.totalNominalReturnPercentage)}`}>
                        {dashboard?.totalNominalReturn >= 0 ? '📈' : '📉'} Nominal getiri
                    </div>
                </div>
            </div>

            {/* Charts Row */}
            <div className="grid grid-2 mt-lg">
                <div className="card">
                    <div className="card-header">
                        <h3 className="card-title">Varlık Dağılımı</h3>
                    </div>
                    <div className="chart-container">
                        {dashboard?.assetDistribution && Object.keys(dashboard.assetDistribution).length > 0 ? (
                            <Doughnut data={assetChartData} options={chartOptions} />
                        ) : (
                            <div className="empty-state">
                                <p>Henüz yatırım bulunmuyor</p>
                            </div>
                        )}
                    </div>
                </div>

                <div className="card">
                    <div className="card-header">
                        <h3 className="card-title">Yatırımcılar</h3>
                        <Link to="/investors" className="btn btn-sm btn-secondary">
                            Tümünü Gör
                        </Link>
                    </div>
                    <div className="investor-list">
                        {investors.map((investor) => (
                            <Link
                                key={investor.id}
                                to={`/investors/${investor.id}`}
                                className="investor-item"
                            >
                                <div className="investor-avatar">
                                    {investor.name.charAt(0)}
                                </div>
                                <div className="investor-info">
                                    <div className="investor-name">{investor.name}</div>
                                    <div className="investor-stats">
                                        {investor.activeInvestmentCount || 0} aktif yatırım
                                    </div>
                                </div>
                                <div className="investor-value">
                                    {formatCurrency(investor.totalInvestedAmount || 0)}
                                </div>
                            </Link>
                        ))}
                        {investors.length === 0 && (
                            <div className="empty-state">
                                <p>Henüz yatırımcı eklenmemiş</p>
                                <Link to="/investors" className="btn btn-primary btn-sm mt-md">
                                    Yatırımcı Ekle
                                </Link>
                            </div>
                        )}
                    </div>
                </div>
            </div>

            {/* Top Performers */}
            {dashboard?.topPerformers && dashboard.topPerformers.length > 0 && (
                <div className="card mt-lg">
                    <div className="card-header">
                        <h3 className="card-title">🏆 En İyi Performans</h3>
                        <Link to="/investments" className="btn btn-sm btn-secondary">
                            Tümünü Gör
                        </Link>
                    </div>
                    <div className="table-container">
                        <table className="table">
                            <thead>
                                <tr>
                                    <th>Yatırımcı</th>
                                    <th>Varlık</th>
                                    <th>Tür</th>
                                    <th>Maliyet</th>
                                    <th>Güncel Değer</th>
                                    <th>Getiri</th>
                                </tr>
                            </thead>
                            <tbody>
                                {dashboard.topPerformers.map((inv) => (
                                    <tr key={inv.id}>
                                        <td>{inv.investorName}</td>
                                        <td>
                                            <strong>{inv.assetCode}</strong>
                                            {inv.assetName && <span className="text-muted"> - {inv.assetName}</span>}
                                        </td>
                                        <td>
                                            <span className="badge badge-primary">{getAssetTypeLabel(inv.assetType)}</span>
                                        </td>
                                        <td>{formatCurrency(inv.totalCost)}</td>
                                        <td>{formatCurrency(inv.currentValue)}</td>
                                        <td>
                                            <span className={getReturnClass(inv.nominalReturnPercentage)}>
                                                {formatPercentage(inv.nominalReturnPercentage)}
                                            </span>
                                        </td>
                                    </tr>
                                ))}
                            </tbody>
                        </table>
                    </div>
                </div>
            )}
        </div>
    );
};

export default Dashboard;
