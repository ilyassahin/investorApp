import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import investorService from '../../services/investorService';
import { formatCurrency, formatPercentage, getReturnClass } from '../../utils/formatters';
import InvestorForm from './InvestorForm';
import ConfirmDialog from '../common/ConfirmDialog';
import './InvestorList.css';

const InvestorList = () => {
    const [investors, setInvestors] = useState([]);
    const [loading, setLoading] = useState(true);
    const [showForm, setShowForm] = useState(false);
    const [editingInvestor, setEditingInvestor] = useState(null);
    const [deleteConfirm, setDeleteConfirm] = useState({ show: false, investor: null });

    useEffect(() => {
        loadInvestors();
    }, []);

    const loadInvestors = async () => {
        try {
            setLoading(true);
            const response = await investorService.getAll();
            setInvestors(response.data);
        } catch (error) {
            console.error('Error loading investors:', error);
        } finally {
            setLoading(false);
        }
    };

    const handleCreate = () => {
        setEditingInvestor(null);
        setShowForm(true);
    };

    const handleEdit = (investor) => {
        setEditingInvestor(investor);
        setShowForm(true);
    };

    const handleDelete = async (id) => {
        if (window.confirm('Bu yatırımcıyı silmek istediğinize emin misiniz?')) {
            try {
                await investorService.delete(id);
                loadInvestors();
            } catch (error) {
                console.error('Error deleting investor:', error);
            }
        }
    };

    const handleFormSubmit = async (data) => {
        try {
            if (editingInvestor) {
                await investorService.update(editingInvestor.id, data);
            } else {
                await investorService.create(data);
            }
            setShowForm(false);
            loadInvestors();
        } catch (error) {
            console.error('Error saving investor:', error);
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

    return (
        <div className="investor-list-page">
            <div className="page-header">
                <div>
                    <h1 className="page-title">Yatırımcılar</h1>
                    <p className="page-subtitle">Toplam {investors.length} yatırımcı</p>
                </div>
                <button className="btn btn-primary" onClick={handleCreate}>
                    ➕ Yeni Yatırımcı
                </button>
            </div>

            {investors.length === 0 ? (
                <div className="empty-state">
                    <div className="empty-state-icon">👥</div>
                    <p className="empty-state-text">Henüz yatırımcı eklenmemiş</p>
                    <button className="btn btn-primary" onClick={handleCreate}>
                        İlk Yatırımcıyı Ekle
                    </button>
                </div>
            ) : (
                <div className="investor-grid">
                    {investors.map((investor) => (
                        <div key={investor.id} className="investor-card">
                            <div className="investor-card-header">
                                <div className="investor-avatar-large">
                                    {investor.name.charAt(0)}
                                </div>
                                <div className="investor-actions">
                                    <button
                                        className="btn btn-icon btn-secondary"
                                        onClick={() => handleEdit(investor)}
                                        title="Düzenle"
                                    >
                                        ✏️
                                    </button>
                                    <button
                                        className="btn btn-icon btn-danger"
                                        onClick={() => handleDelete(investor.id)}
                                        title="Sil"
                                    >
                                        🗑️
                                    </button>
                                </div>
                            </div>

                            <Link to={`/investors/${investor.id}`} className="investor-card-body">
                                <h3 className="investor-title">{investor.name}</h3>
                                {investor.email && (
                                    <p className="investor-email">{investor.email}</p>
                                )}

                                <div className="investor-metrics">
                                    <div className="metric">
                                        <span className="metric-label">Net Sermaye</span>
                                        <span className="metric-value">{formatCurrency(investor.netCashFlow || 0)}</span>
                                    </div>
                                    <div className="metric">
                                        <span className="metric-label">Yatırılan</span>
                                        <span className="metric-value">{formatCurrency(investor.totalInvestedAmount || 0)}</span>
                                    </div>
                                    <div className="metric">
                                        <span className="metric-label">Aktif Yatırım</span>
                                        <span className="metric-value">{investor.activeInvestmentCount || 0}</span>
                                    </div>
                                </div>

                                {investor.totalReturnPercentage && (
                                    <div className={`investor-return ${getReturnClass(investor.totalReturnPercentage)}`}>
                                        {formatPercentage(investor.totalReturnPercentage)} Getiri
                                    </div>
                                )}
                            </Link>
                        </div>
                    ))}
                </div>
            )}

            {showForm && (
                <InvestorForm
                    investor={editingInvestor}
                    onSubmit={handleFormSubmit}
                    onCancel={() => setShowForm(false)}
                />
            )}
        </div>
    );
};

export default InvestorList;
