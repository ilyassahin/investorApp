import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import investorService from '../../services/investorService';
import investmentService from '../../services/investmentService';
import cashFlowService from '../../services/cashFlowService';
import {
    formatCurrency,
    formatPercentage,
    formatDate,
    formatHoldingPeriod,
    getReturnClass,
    getAssetTypeLabel,
} from '../../utils/formatters';
import InvestmentForm from './InvestmentForm';
import './InvestorDetail.css';

const InvestorDetail = () => {
    const { id } = useParams();
    const navigate = useNavigate();
    const [dashboard, setDashboard] = useState(null);
    const [investments, setInvestments] = useState([]);
    const [cashFlows, setCashFlows] = useState([]);
    const [loading, setLoading] = useState(true);
    const [showInvestmentForm, setShowInvestmentForm] = useState(false);
    const [editingInvestment, setEditingInvestment] = useState(null);
    const [activeTab, setActiveTab] = useState('investments');

    useEffect(() => {
        loadData();
    }, [id]);

    const loadData = async () => {
        try {
            setLoading(true);
            const [dashboardRes, investmentsRes, cashFlowsRes] = await Promise.all([
                investorService.getDashboard(id),
                investmentService.getByInvestor(id),
                cashFlowService.getByInvestor(id),
            ]);
            setDashboard(dashboardRes.data);
            setInvestments(investmentsRes.data);
            setCashFlows(cashFlowsRes.data);
        } catch (error) {
            console.error('Error loading data:', error);
        } finally {
            setLoading(false);
        }
    };

    const handleCreateInvestment = () => {
        setEditingInvestment(null);
        setShowInvestmentForm(true);
    };

    const handleEditInvestment = (investment) => {
        setEditingInvestment(investment);
        setShowInvestmentForm(true);
    };

    const handleDeleteInvestment = async (investmentId) => {
        if (window.confirm('Bu yatırımı silmek istediğinize emin misiniz?')) {
            try {
                await investmentService.delete(investmentId);
                loadData();
            } catch (error) {
                console.error('Error deleting investment:', error);
            }
        }
    };

    const handleInvestmentSubmit = async (data) => {
        try {
            if (editingInvestment) {
                await investmentService.update(editingInvestment.id, data);
            } else {
                await investmentService.create({ ...data, investorId: parseInt(id) });
            }
            setShowInvestmentForm(false);
            loadData();
        } catch (error) {
            console.error('Error saving investment:', error);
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

    if (!dashboard) {
        return (
            <div className="empty-state">
                <div className="empty-state-icon">❌</div>
                <p className="empty-state-text">Yatırımcı bulunamadı</p>
                <button className="btn btn-primary" onClick={() => navigate('/investors')}>
                    Yatırımcılara Dön
                </button>
            </div>
        );
    }

    return (
        <div className="investor-detail">
            <div className="page-header">
                <div className="header-left">
                    <button className="btn btn-secondary btn-sm" onClick={() => navigate('/investors')}>
                        ← Geri
                    </button>
                    <div>
                        <h1 className="page-title">{dashboard.investorName}</h1>
                        <p className="page-subtitle">Yatırımcı Detayı</p>
                    </div>
                </div>
                <button className="btn btn-primary" onClick={handleCreateInvestment}>
                    ➕ Yeni Yatırım
                </button>
            </div>

            {/* Stats Grid */}
            <div className="grid grid-4">
                <div className="stat-card">
                    <div className="stat-label">Net Sermaye</div>
                    <div className="stat-value">{formatCurrency(dashboard.netCashFlow)}</div>
                </div>
                <div className="stat-card">
                    <div className="stat-label">Yatırılan Tutar</div>
                    <div className="stat-value">{formatCurrency(dashboard.totalInvestedAmount)}</div>
                </div>
                <div className={`stat-card ${getReturnClass(dashboard.totalNominalReturn)}`}>
                    <div className="stat-label">Portföy Değeri</div>
                    <div className="stat-value">{formatCurrency(dashboard.currentPortfolioValue)}</div>
                    <div className={`stat-change ${getReturnClass(dashboard.totalNominalReturnPercentage)}`}>
                        {formatPercentage(dashboard.totalNominalReturnPercentage)} getiri
                    </div>
                </div>
                <div className={`stat-card ${getReturnClass(dashboard.totalNominalReturn)}`}>
                    <div className="stat-label">Kar/Zarar</div>
                    <div className={`stat-value ${getReturnClass(dashboard.totalNominalReturn)}`}>
                        {formatCurrency(dashboard.totalNominalReturn)}
                    </div>
                </div>
            </div>

            {/* Tabs */}
            <div className="tabs mt-lg">
                <button
                    className={`tab ${activeTab === 'investments' ? 'active' : ''}`}
                    onClick={() => setActiveTab('investments')}
                >
                    💰 Yatırımlar ({investments.filter(i => i.isActive).length})
                </button>
                <button
                    className={`tab ${activeTab === 'cashflows' ? 'active' : ''}`}
                    onClick={() => setActiveTab('cashflows')}
                >
                    💸 Para Hareketleri ({cashFlows.length})
                </button>
                <button
                    className={`tab ${activeTab === 'performance' ? 'active' : ''}`}
                    onClick={() => setActiveTab('performance')}
                >
                    📊 Performans
                </button>
            </div>

            {/* Tab Content */}
            <div className="tab-content">
                {activeTab === 'investments' && (
                    <div className="card">
                        {investments.filter(i => i.isActive).length === 0 ? (
                            <div className="empty-state">
                                <div className="empty-state-icon">💰</div>
                                <p className="empty-state-text">Henüz aktif yatırım yok</p>
                                <button className="btn btn-primary" onClick={handleCreateInvestment}>
                                    İlk Yatırımı Ekle
                                </button>
                            </div>
                        ) : (
                            <div className="table-container">
                                <table className="table">
                                    <thead>
                                        <tr>
                                            <th>Varlık</th>
                                            <th>Tür</th>
                                            <th>Miktar</th>
                                            <th>Alış Fiyatı</th>
                                            <th>Güncel Fiyat</th>
                                            <th>Maliyet</th>
                                            <th>Güncel Değer</th>
                                            <th>Getiri</th>
                                            <th>Süre</th>
                                            <th>İşlemler</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        {investments.filter(i => i.isActive).map((inv) => (
                                            <tr key={inv.id}>
                                                <td>
                                                    <strong>{inv.assetCode}</strong>
                                                    {inv.assetName && (
                                                        <span className="text-small"> {inv.assetName}</span>
                                                    )}
                                                </td>
                                                <td>
                                                    <span className="badge badge-primary">
                                                        {getAssetTypeLabel(inv.assetType)}
                                                    </span>
                                                </td>
                                                <td>{inv.quantity}</td>
                                                <td>{formatCurrency(inv.purchasePrice)}</td>
                                                <td>{formatCurrency(inv.currentPrice)}</td>
                                                <td>{formatCurrency(inv.totalCost)}</td>
                                                <td>{formatCurrency(inv.currentValue)}</td>
                                                <td>
                                                    <div className={getReturnClass(inv.nominalReturnPercentage)}>
                                                        {formatCurrency(inv.nominalReturn)}
                                                        <br />
                                                        <small>{formatPercentage(inv.nominalReturnPercentage)}</small>
                                                    </div>
                                                </td>
                                                <td>{formatHoldingPeriod(inv.holdingDays)}</td>
                                                <td>
                                                    <div className="flex gap-sm">
                                                        <button
                                                            className="btn btn-icon btn-secondary"
                                                            onClick={() => handleEditInvestment(inv)}
                                                            title="Düzenle"
                                                        >
                                                            ✏️
                                                        </button>
                                                        <button
                                                            className="btn btn-icon btn-danger"
                                                            onClick={() => handleDeleteInvestment(inv.id)}
                                                            title="Sil"
                                                        >
                                                            🗑️
                                                        </button>
                                                    </div>
                                                </td>
                                            </tr>
                                        ))}
                                    </tbody>
                                </table>
                            </div>
                        )}
                    </div>
                )}

                {activeTab === 'cashflows' && (
                    <div className="card">
                        {cashFlows.length === 0 ? (
                            <div className="empty-state">
                                <div className="empty-state-icon">💸</div>
                                <p className="empty-state-text">Henüz para hareketi yok</p>
                            </div>
                        ) : (
                            <div className="table-container">
                                <table className="table">
                                    <thead>
                                        <tr>
                                            <th>Tarih</th>
                                            <th>Tür</th>
                                            <th>Tutar</th>
                                            <th>Açıklama</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        {cashFlows.map((cf) => (
                                            <tr key={cf.id}>
                                                <td>{formatDate(cf.transactionDate)}</td>
                                                <td>
                                                    <span className={`badge ${cf.flowType === 'DEPOSIT' ? 'badge-success' : 'badge-danger'}`}>
                                                        {cf.flowType === 'DEPOSIT' ? '📥 Giriş' : '📤 Çıkış'}
                                                    </span>
                                                </td>
                                                <td className={cf.flowType === 'DEPOSIT' ? 'positive' : 'negative'}>
                                                    {cf.flowType === 'DEPOSIT' ? '+' : '-'}{formatCurrency(cf.amount)}
                                                </td>
                                                <td>{cf.description || '-'}</td>
                                            </tr>
                                        ))}
                                    </tbody>
                                </table>
                            </div>
                        )}
                    </div>
                )}

                {activeTab === 'performance' && (
                    <div className="grid grid-2">
                        <div className="card">
                            <div className="card-header">
                                <h3 className="card-title">🏆 En İyi Performans</h3>
                            </div>
                            {dashboard.topPerformers && dashboard.topPerformers.length > 0 ? (
                                <div className="mini-list">
                                    {dashboard.topPerformers.map((inv, idx) => (
                                        <div key={inv.id} className="mini-list-item">
                                            <span className="rank">{idx + 1}</span>
                                            <span className="name">{inv.assetCode}</span>
                                            <span className={`value ${getReturnClass(inv.nominalReturnPercentage)}`}>
                                                {formatPercentage(inv.nominalReturnPercentage)}
                                            </span>
                                        </div>
                                    ))}
                                </div>
                            ) : (
                                <p className="text-muted">Henüz yatırım yok</p>
                            )}
                        </div>

                        <div className="card">
                            <div className="card-header">
                                <h3 className="card-title">📉 En Kötü Performans</h3>
                            </div>
                            {dashboard.worstPerformers && dashboard.worstPerformers.length > 0 ? (
                                <div className="mini-list">
                                    {dashboard.worstPerformers.map((inv, idx) => (
                                        <div key={inv.id} className="mini-list-item">
                                            <span className="rank">{idx + 1}</span>
                                            <span className="name">{inv.assetCode}</span>
                                            <span className={`value ${getReturnClass(inv.nominalReturnPercentage)}`}>
                                                {formatPercentage(inv.nominalReturnPercentage)}
                                            </span>
                                        </div>
                                    ))}
                                </div>
                            ) : (
                                <p className="text-muted">Henüz yatırım yok</p>
                            )}
                        </div>
                    </div>
                )}
            </div>

            {showInvestmentForm && (
                <InvestmentForm
                    investment={editingInvestment}
                    investorId={parseInt(id)}
                    onSubmit={handleInvestmentSubmit}
                    onCancel={() => setShowInvestmentForm(false)}
                />
            )}
        </div>
    );
};

export default InvestorDetail;
