import React, { useState, useEffect } from 'react';
import investmentService from '../../services/investmentService';
import {
    formatCurrency,
    formatPercentage,
    formatDate,
    formatHoldingPeriod,
    getReturnClass,
    getAssetTypeLabel,
} from '../../utils/formatters';
import './InvestmentList.css';

const InvestmentList = () => {
    const [investments, setInvestments] = useState([]);
    const [loading, setLoading] = useState(true);
    const [filter, setFilter] = useState('all');

    useEffect(() => {
        loadInvestments();
    }, []);

    const loadInvestments = async () => {
        try {
            setLoading(true);
            const response = await investmentService.getAll();
            setInvestments(response.data);
        } catch (error) {
            console.error('Error loading investments:', error);
        } finally {
            setLoading(false);
        }
    };

    const filteredInvestments = investments.filter((inv) => {
        if (filter === 'all') return true;
        return inv.assetType === filter;
    });

    const totalValue = filteredInvestments.reduce(
        (sum, inv) => sum + (inv.currentValue || 0),
        0
    );
    const totalCost = filteredInvestments.reduce(
        (sum, inv) => sum + (inv.totalCost || 0),
        0
    );
    const totalReturn = totalValue - totalCost;

    if (loading) {
        return (
            <div className="loading">
                <div className="loading-spinner"></div>
                <span>Yükleniyor...</span>
            </div>
        );
    }

    return (
        <div className="investment-list-page">
            <div className="page-header">
                <div>
                    <h1 className="page-title">Tüm Yatırımlar</h1>
                    <p className="page-subtitle">Toplam {investments.length} aktif yatırım</p>
                </div>
            </div>

            {/* Summary Bar */}
            <div className="summary-bar">
                <div className="summary-item">
                    <span className="summary-label">Toplam Maliyet</span>
                    <span className="summary-value">{formatCurrency(totalCost)}</span>
                </div>
                <div className="summary-item">
                    <span className="summary-label">Güncel Değer</span>
                    <span className="summary-value">{formatCurrency(totalValue)}</span>
                </div>
                <div className="summary-item">
                    <span className="summary-label">Toplam Getiri</span>
                    <span className={`summary-value ${getReturnClass(totalReturn)}`}>
                        {formatCurrency(totalReturn)}
                    </span>
                </div>
            </div>

            {/* Filters */}
            <div className="filter-bar">
                <button
                    className={`filter-btn ${filter === 'all' ? 'active' : ''}`}
                    onClick={() => setFilter('all')}
                >
                    Tümü
                </button>
                <button
                    className={`filter-btn ${filter === 'STOCK' ? 'active' : ''}`}
                    onClick={() => setFilter('STOCK')}
                >
                    📈 Hisse
                </button>
                <button
                    className={`filter-btn ${filter === 'GOLD' ? 'active' : ''}`}
                    onClick={() => setFilter('GOLD')}
                >
                    🥇 Altın
                </button>
                <button
                    className={`filter-btn ${filter === 'SILVER' ? 'active' : ''}`}
                    onClick={() => setFilter('SILVER')}
                >
                    🥈 Gümüş
                </button>
                <button
                    className={`filter-btn ${filter === 'CURRENCY' ? 'active' : ''}`}
                    onClick={() => setFilter('CURRENCY')}
                >
                    💱 Döviz
                </button>
            </div>

            {/* Investment Table */}
            <div className="card">
                {filteredInvestments.length === 0 ? (
                    <div className="empty-state">
                        <div className="empty-state-icon">💰</div>
                        <p className="empty-state-text">Bu kategoride yatırım bulunamadı</p>
                    </div>
                ) : (
                    <div className="table-container">
                        <table className="table">
                            <thead>
                                <tr>
                                    <th>Yatırımcı</th>
                                    <th>Varlık</th>
                                    <th>Tür</th>
                                    <th>Miktar</th>
                                    <th>Alış Fiyatı</th>
                                    <th>Güncel Fiyat</th>
                                    <th>Maliyet</th>
                                    <th>Güncel Değer</th>
                                    <th>Getiri</th>
                                    <th>%</th>
                                    <th>Süre</th>
                                </tr>
                            </thead>
                            <tbody>
                                {filteredInvestments.map((inv) => (
                                    <tr key={inv.id}>
                                        <td>{inv.investorName}</td>
                                        <td>
                                            <strong>{inv.assetCode}</strong>
                                            {inv.assetName && (
                                                <span className="text-small">{inv.assetName}</span>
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
                                        <td className={getReturnClass(inv.nominalReturn)}>
                                            {formatCurrency(inv.nominalReturn)}
                                        </td>
                                        <td className={getReturnClass(inv.nominalReturnPercentage)}>
                                            {formatPercentage(inv.nominalReturnPercentage)}
                                        </td>
                                        <td>{formatHoldingPeriod(inv.holdingDays)}</td>
                                    </tr>
                                ))}
                            </tbody>
                        </table>
                    </div>
                )}
            </div>
        </div>
    );
};

export default InvestmentList;
