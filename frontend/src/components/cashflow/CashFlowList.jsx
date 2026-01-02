import React, { useState, useEffect } from 'react';
import investorService from '../../services/investorService';
import cashFlowService from '../../services/cashFlowService';
import {
    formatCurrency,
    formatDate,
    getFlowTypeLabel,
} from '../../utils/formatters';
import './CashFlowList.css';

const CashFlowList = () => {
    const [investors, setInvestors] = useState([]);
    const [selectedInvestor, setSelectedInvestor] = useState('all');
    const [cashFlows, setCashFlows] = useState([]);
    const [loading, setLoading] = useState(true);
    const [showForm, setShowForm] = useState(false);
    const [formData, setFormData] = useState({
        investorId: '',
        amount: '',
        flowType: 'DEPOSIT',
        transactionDate: new Date().toISOString().split('T')[0],
        description: '',
    });

    useEffect(() => {
        loadInvestors();
    }, []);

    useEffect(() => {
        if (selectedInvestor && selectedInvestor !== 'all') {
            loadCashFlows(selectedInvestor);
        } else {
            loadAllCashFlows();
        }
    }, [selectedInvestor]);

    const loadInvestors = async () => {
        try {
            const response = await investorService.getAll();
            setInvestors(response.data);
            if (response.data.length > 0) {
                setFormData((prev) => ({ ...prev, investorId: response.data[0].id }));
            }
        } catch (error) {
            console.error('Error loading investors:', error);
        }
    };

    const loadCashFlows = async (investorId) => {
        try {
            setLoading(true);
            const response = await cashFlowService.getByInvestor(investorId);
            setCashFlows(response.data);
        } catch (error) {
            console.error('Error loading cash flows:', error);
        } finally {
            setLoading(false);
        }
    };

    const loadAllCashFlows = async () => {
        try {
            setLoading(true);
            const allFlows = [];
            for (const investor of investors) {
                const response = await cashFlowService.getByInvestor(investor.id);
                allFlows.push(...response.data);
            }
            allFlows.sort((a, b) => new Date(b.transactionDate) - new Date(a.transactionDate));
            setCashFlows(allFlows);
        } catch (error) {
            console.error('Error loading all cash flows:', error);
        } finally {
            setLoading(false);
        }
    };

    const handleCreate = () => {
        setShowForm(true);
    };

    const handleFormChange = (e) => {
        const { name, value } = e.target;
        setFormData((prev) => ({ ...prev, [name]: value }));
    };

    const handleFormSubmit = async (e) => {
        e.preventDefault();
        try {
            await cashFlowService.create({
                ...formData,
                investorId: parseInt(formData.investorId),
                amount: parseFloat(formData.amount),
            });
            setShowForm(false);
            setFormData({
                investorId: investors[0]?.id || '',
                amount: '',
                flowType: 'DEPOSIT',
                transactionDate: new Date().toISOString().split('T')[0],
                description: '',
            });
            if (selectedInvestor !== 'all') {
                loadCashFlows(selectedInvestor);
            } else {
                loadAllCashFlows();
            }
        } catch (error) {
            console.error('Error creating cash flow:', error);
        }
    };

    const handleDelete = async (id) => {
        if (window.confirm('Bu para hareketini silmek istediğinize emin misiniz?')) {
            try {
                await cashFlowService.delete(id);
                if (selectedInvestor !== 'all') {
                    loadCashFlows(selectedInvestor);
                } else {
                    loadAllCashFlows();
                }
            } catch (error) {
                console.error('Error deleting cash flow:', error);
            }
        }
    };

    const totalDeposits = cashFlows
        .filter((cf) => cf.flowType === 'DEPOSIT')
        .reduce((sum, cf) => sum + cf.amount, 0);

    const totalWithdrawals = cashFlows
        .filter((cf) => cf.flowType === 'WITHDRAWAL')
        .reduce((sum, cf) => sum + cf.amount, 0);

    return (
        <div className="cashflow-page">
            <div className="page-header">
                <div>
                    <h1 className="page-title">Para Hareketleri</h1>
                    <p className="page-subtitle">Tüm para giriş ve çıkışları</p>
                </div>
                <button className="btn btn-primary" onClick={handleCreate}>
                    ➕ Yeni Hareket
                </button>
            </div>

            {/* Summary */}
            <div className="summary-bar">
                <div className="summary-item">
                    <span className="summary-label">Toplam Giriş</span>
                    <span className="summary-value positive">+{formatCurrency(totalDeposits)}</span>
                </div>
                <div className="summary-item">
                    <span className="summary-label">Toplam Çıkış</span>
                    <span className="summary-value negative">-{formatCurrency(totalWithdrawals)}</span>
                </div>
                <div className="summary-item">
                    <span className="summary-label">Net Bakiye</span>
                    <span className={`summary-value ${totalDeposits - totalWithdrawals >= 0 ? 'positive' : 'negative'}`}>
                        {formatCurrency(totalDeposits - totalWithdrawals)}
                    </span>
                </div>
            </div>

            {/* Investor Filter */}
            <div className="filter-section">
                <select
                    className="form-select investor-filter"
                    value={selectedInvestor}
                    onChange={(e) => setSelectedInvestor(e.target.value)}
                >
                    <option value="all">Tüm Yatırımcılar</option>
                    {investors.map((inv) => (
                        <option key={inv.id} value={inv.id}>
                            {inv.name}
                        </option>
                    ))}
                </select>
            </div>

            {/* Cash Flow Table */}
            <div className="card">
                {loading ? (
                    <div className="loading">
                        <div className="loading-spinner"></div>
                        <span>Yükleniyor...</span>
                    </div>
                ) : cashFlows.length === 0 ? (
                    <div className="empty-state">
                        <div className="empty-state-icon">💸</div>
                        <p className="empty-state-text">Henüz para hareketi yok</p>
                        <button className="btn btn-primary" onClick={handleCreate}>
                            İlk Hareketi Ekle
                        </button>
                    </div>
                ) : (
                    <div className="table-container">
                        <table className="table">
                            <thead>
                                <tr>
                                    <th>Tarih</th>
                                    <th>Yatırımcı</th>
                                    <th>Tür</th>
                                    <th>Tutar</th>
                                    <th>Açıklama</th>
                                    <th>İşlem</th>
                                </tr>
                            </thead>
                            <tbody>
                                {cashFlows.map((cf) => (
                                    <tr key={cf.id}>
                                        <td>{formatDate(cf.transactionDate)}</td>
                                        <td>{cf.investorName}</td>
                                        <td>
                                            <span
                                                className={`badge ${cf.flowType === 'DEPOSIT' ? 'badge-success' : 'badge-danger'
                                                    }`}
                                            >
                                                {cf.flowType === 'DEPOSIT' ? '📥 Giriş' : '📤 Çıkış'}
                                            </span>
                                        </td>
                                        <td className={cf.flowType === 'DEPOSIT' ? 'positive' : 'negative'}>
                                            {cf.flowType === 'DEPOSIT' ? '+' : '-'}
                                            {formatCurrency(cf.amount)}
                                        </td>
                                        <td>{cf.description || '-'}</td>
                                        <td>
                                            <button
                                                className="btn btn-icon btn-danger"
                                                onClick={() => handleDelete(cf.id)}
                                                title="Sil"
                                            >
                                                🗑️
                                            </button>
                                        </td>
                                    </tr>
                                ))}
                            </tbody>
                        </table>
                    </div>
                )}
            </div>

            {/* Add Form Modal */}
            {showForm && (
                <div className="modal-overlay" onClick={() => setShowForm(false)}>
                    <div className="modal" onClick={(e) => e.stopPropagation()}>
                        <div className="modal-header">
                            <h2 className="modal-title">Yeni Para Hareketi</h2>
                            <button className="modal-close" onClick={() => setShowForm(false)}>
                                ✕
                            </button>
                        </div>

                        <form onSubmit={handleFormSubmit}>
                            <div className="form-group">
                                <label className="form-label">Yatırımcı *</label>
                                <select
                                    name="investorId"
                                    className="form-select"
                                    value={formData.investorId}
                                    onChange={handleFormChange}
                                    required
                                >
                                    {investors.map((inv) => (
                                        <option key={inv.id} value={inv.id}>
                                            {inv.name}
                                        </option>
                                    ))}
                                </select>
                            </div>

                            <div className="form-group">
                                <label className="form-label">Hareket Türü *</label>
                                <div className="flow-type-buttons">
                                    <button
                                        type="button"
                                        className={`flow-btn deposit ${formData.flowType === 'DEPOSIT' ? 'active' : ''}`}
                                        onClick={() => setFormData((prev) => ({ ...prev, flowType: 'DEPOSIT' }))}
                                    >
                                        📥 Para Girişi
                                    </button>
                                    <button
                                        type="button"
                                        className={`flow-btn withdrawal ${formData.flowType === 'WITHDRAWAL' ? 'active' : ''}`}
                                        onClick={() => setFormData((prev) => ({ ...prev, flowType: 'WITHDRAWAL' }))}
                                    >
                                        📤 Para Çıkışı
                                    </button>
                                </div>
                            </div>

                            <div className="form-group">
                                <label className="form-label">Tutar (TL) *</label>
                                <input
                                    type="number"
                                    name="amount"
                                    className="form-input"
                                    value={formData.amount}
                                    onChange={handleFormChange}
                                    required
                                    min="0.01"
                                    step="0.01"
                                    placeholder="10000"
                                />
                            </div>

                            <div className="form-group">
                                <label className="form-label">Tarih *</label>
                                <input
                                    type="date"
                                    name="transactionDate"
                                    className="form-input"
                                    value={formData.transactionDate}
                                    onChange={handleFormChange}
                                    required
                                />
                            </div>

                            <div className="form-group">
                                <label className="form-label">Açıklama</label>
                                <textarea
                                    name="description"
                                    className="form-textarea"
                                    value={formData.description}
                                    onChange={handleFormChange}
                                    placeholder="İşlem açıklaması..."
                                />
                            </div>

                            <div className="modal-footer">
                                <button type="button" className="btn btn-secondary" onClick={() => setShowForm(false)}>
                                    İptal
                                </button>
                                <button type="submit" className="btn btn-primary">
                                    Ekle
                                </button>
                            </div>
                        </form>
                    </div>
                </div>
            )}
        </div>
    );
};

export default CashFlowList;
