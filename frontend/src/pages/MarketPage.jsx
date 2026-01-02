import React, { useState, useEffect } from 'react';
import marketService from '../services/marketService';
import { formatCurrency } from '../utils/formatters';
import './MarketPage.css';

const MarketPage = () => {
    const [marketData, setMarketData] = useState(null);
    const [loading, setLoading] = useState(true);
    const [refreshing, setRefreshing] = useState(false);
    const [showPriceForm, setShowPriceForm] = useState(false);
    const [priceForm, setPriceForm] = useState({
        assetCode: '',
        price: '',
        assetType: 'STOCK',
    });

    useEffect(() => {
        loadMarketData();
    }, []);

    const loadMarketData = async () => {
        try {
            setLoading(true);
            const response = await marketService.getAll();
            setMarketData(response.data);
        } catch (error) {
            console.error('Error loading market data:', error);
        } finally {
            setLoading(false);
        }
    };

    const handleRefresh = async () => {
        try {
            setRefreshing(true);
            await marketService.refresh();
            await loadMarketData();
        } catch (error) {
            console.error('Error refreshing market data:', error);
        } finally {
            setRefreshing(false);
        }
    };

    const handlePriceUpdate = async (e) => {
        e.preventDefault();
        try {
            await marketService.updatePrice(
                priceForm.assetCode,
                parseFloat(priceForm.price),
                priceForm.assetType
            );
            setShowPriceForm(false);
            setPriceForm({ assetCode: '', price: '', assetType: 'STOCK' });
            loadMarketData();
        } catch (error) {
            console.error('Error updating price:', error);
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
        <div className="market-page">
            <div className="page-header">
                <div>
                    <h1 className="page-title">Piyasa Verileri</h1>
                    <p className="page-subtitle">
                        Son güncelleme: {marketData?.lastUpdated ? new Date(marketData.lastUpdated).toLocaleString('tr-TR') : '-'}
                    </p>
                </div>
                <div className="flex gap-md">
                    <button className="btn btn-secondary" onClick={() => setShowPriceForm(true)}>
                        ✏️ Manuel Güncelle
                    </button>
                    <button
                        className="btn btn-primary"
                        onClick={handleRefresh}
                        disabled={refreshing}
                    >
                        {refreshing ? '🔄 Yenileniyor...' : '🔄 Yenile'}
                    </button>
                </div>
            </div>

            {/* Currency Rates */}
            <div className="market-section">
                <h2 className="section-title">💱 Döviz Kurları</h2>
                <div className="rate-grid">
                    {marketData?.currencies && Object.entries(marketData.currencies).map(([code, rate]) => (
                        <div key={code} className="rate-card currency">
                            <div className="rate-code">{code}/TRY</div>
                            <div className="rate-value">{Number(rate).toFixed(4)}</div>
                            <div className="rate-label">Türk Lirası</div>
                        </div>
                    ))}
                </div>
            </div>

            {/* Gold Prices */}
            <div className="market-section">
                <h2 className="section-title">🥇 Altın Fiyatları</h2>
                <div className="rate-grid">
                    {marketData?.gold && Object.entries(marketData.gold).map(([type, price]) => (
                        <div key={type} className="rate-card gold">
                            <div className="rate-code">{type}</div>
                            <div className="rate-value">{formatCurrency(price)}</div>
                            <div className="rate-label">Altın</div>
                        </div>
                    ))}
                </div>
            </div>

            {/* Silver Price */}
            <div className="market-section">
                <h2 className="section-title">🥈 Gümüş Fiyatı</h2>
                <div className="rate-grid">
                    <div className="rate-card silver">
                        <div className="rate-code">GRAM</div>
                        <div className="rate-value">{formatCurrency(marketData?.silverPrice)}</div>
                        <div className="rate-label">Gümüş</div>
                    </div>
                </div>
            </div>

            {/* Popular Stocks Info */}
            <div className="market-section">
                <h2 className="section-title">📈 Popüler BIST Hisseleri</h2>
                <p className="section-note">
                    Not: Hisse fiyatları için gerçek zamanlı API entegrasyonu yapılabilir.
                    Şu an varsayılan değerler kullanılmaktadır.
                </p>
                <div className="stock-list">
                    {['THYAO', 'GARAN', 'AKBNK', 'EREGL', 'KCHOL', 'SAHOL', 'SISE', 'TUPRS', 'BIMAS', 'ASELS'].map((symbol) => (
                        <div key={symbol} className="stock-chip">
                            {symbol}
                        </div>
                    ))}
                </div>
            </div>

            {/* Manual Price Update Modal */}
            {showPriceForm && (
                <div className="modal-overlay" onClick={() => setShowPriceForm(false)}>
                    <div className="modal" onClick={(e) => e.stopPropagation()}>
                        <div className="modal-header">
                            <h2 className="modal-title">Manuel Fiyat Güncelle</h2>
                            <button className="modal-close" onClick={() => setShowPriceForm(false)}>
                                ✕
                            </button>
                        </div>

                        <form onSubmit={handlePriceUpdate}>
                            <div className="form-group">
                                <label className="form-label">Varlık Türü</label>
                                <select
                                    className="form-select"
                                    value={priceForm.assetType}
                                    onChange={(e) => setPriceForm({ ...priceForm, assetType: e.target.value })}
                                >
                                    <option value="STOCK">Hisse Senedi</option>
                                    <option value="GOLD">Altın</option>
                                    <option value="SILVER">Gümüş</option>
                                    <option value="CURRENCY">Döviz</option>
                                </select>
                            </div>

                            <div className="form-group">
                                <label className="form-label">Varlık Kodu</label>
                                <input
                                    type="text"
                                    className="form-input"
                                    value={priceForm.assetCode}
                                    onChange={(e) => setPriceForm({ ...priceForm, assetCode: e.target.value.toUpperCase() })}
                                    placeholder="Örn: THYAO, USD, XAU"
                                    required
                                />
                            </div>

                            <div className="form-group">
                                <label className="form-label">Fiyat (TL)</label>
                                <input
                                    type="number"
                                    className="form-input"
                                    value={priceForm.price}
                                    onChange={(e) => setPriceForm({ ...priceForm, price: e.target.value })}
                                    step="0.0001"
                                    min="0"
                                    placeholder="290.50"
                                    required
                                />
                            </div>

                            <div className="modal-footer">
                                <button type="button" className="btn btn-secondary" onClick={() => setShowPriceForm(false)}>
                                    İptal
                                </button>
                                <button type="submit" className="btn btn-primary">
                                    Güncelle
                                </button>
                            </div>
                        </form>
                    </div>
                </div>
            )}
        </div>
    );
};

export default MarketPage;
