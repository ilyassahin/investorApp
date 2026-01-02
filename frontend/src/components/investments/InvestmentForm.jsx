import React, { useState, useEffect } from 'react';
import { formatDateForInput } from '../../utils/formatters';

const InvestmentForm = ({ investment, investorId, onSubmit, onCancel }) => {
    const [formData, setFormData] = useState({
        investorId: investorId,
        assetType: 'STOCK',
        assetCode: '',
        assetName: '',
        quantity: '',
        purchasePrice: '',
        purchasePriceCurrency: 'TRY',
        purchaseDate: formatDateForInput(new Date()),
        notes: '',
    });

    const assetTypes = [
        { value: 'STOCK', label: 'Hisse Senedi' },
        { value: 'GOLD', label: 'Altın' },
        { value: 'SILVER', label: 'Gümüş' },
        { value: 'CURRENCY', label: 'Döviz' },
        { value: 'OTHER', label: 'Diğer' },
    ];

    const commonAssets = {
        STOCK: [
            { code: 'THYAO', name: 'Türk Hava Yolları' },
            { code: 'GARAN', name: 'Garanti Bankası' },
            { code: 'AKBNK', name: 'Akbank' },
            { code: 'EREGL', name: 'Ereğli Demir Çelik' },
            { code: 'KCHOL', name: 'Koç Holding' },
            { code: 'SAHOL', name: 'Sabancı Holding' },
            { code: 'SISE', name: 'Şişecam' },
            { code: 'TUPRS', name: 'Tüpraş' },
            { code: 'BIMAS', name: 'BİM Mağazalar' },
            { code: 'ASELS', name: 'Aselsan' },
        ],
        GOLD: [
            { code: 'XAU', name: 'Gram Altın' },
            { code: 'GOLD_ONS', name: 'Ons Altın' },
            { code: 'GOLD_CEYREK', name: 'Çeyrek Altın' },
            { code: 'GOLD_YARIM', name: 'Yarım Altın' },
            { code: 'GOLD_TAM', name: 'Tam Altın' },
        ],
        SILVER: [
            { code: 'XAG', name: 'Gram Gümüş' },
        ],
        CURRENCY: [
            { code: 'USD', name: 'Amerikan Doları' },
            { code: 'EUR', name: 'Euro' },
            { code: 'GBP', name: 'İngiliz Sterlini' },
        ],
    };

    useEffect(() => {
        if (investment) {
            setFormData({
                investorId: investment.investorId,
                assetType: investment.assetType,
                assetCode: investment.assetCode,
                assetName: investment.assetName || '',
                quantity: investment.quantity,
                purchasePrice: investment.purchasePrice,
                purchasePriceCurrency: investment.purchasePriceCurrency || 'TRY',
                purchaseDate: formatDateForInput(investment.purchaseDate),
                notes: investment.notes || '',
            });
        }
    }, [investment]);

    const handleChange = (e) => {
        const { name, value } = e.target;
        setFormData((prev) => ({
            ...prev,
            [name]: value,
        }));
    };

    const handleAssetSelect = (asset) => {
        setFormData((prev) => ({
            ...prev,
            assetCode: asset.code,
            assetName: asset.name,
        }));
    };

    const handleSubmit = (e) => {
        e.preventDefault();
        onSubmit({
            ...formData,
            quantity: parseFloat(formData.quantity),
            purchasePrice: parseFloat(formData.purchasePrice),
        });
    };

    return (
        <div className="modal-overlay" onClick={onCancel}>
            <div className="modal" onClick={(e) => e.stopPropagation()}>
                <div className="modal-header">
                    <h2 className="modal-title">
                        {investment ? 'Yatırım Düzenle' : 'Yeni Yatırım'}
                    </h2>
                    <button className="modal-close" onClick={onCancel}>
                        ✕
                    </button>
                </div>

                <form onSubmit={handleSubmit}>
                    <div className="form-group">
                        <label className="form-label">Varlık Türü *</label>
                        <select
                            name="assetType"
                            className="form-select"
                            value={formData.assetType}
                            onChange={handleChange}
                            required
                        >
                            {assetTypes.map((type) => (
                                <option key={type.value} value={type.value}>
                                    {type.label}
                                </option>
                            ))}
                        </select>
                    </div>

                    {/* Quick select for common assets */}
                    {commonAssets[formData.assetType] && (
                        <div className="form-group">
                            <label className="form-label">Hızlı Seçim</label>
                            <div className="quick-select">
                                {commonAssets[formData.assetType].map((asset) => (
                                    <button
                                        key={asset.code}
                                        type="button"
                                        className={`quick-btn ${formData.assetCode === asset.code ? 'active' : ''}`}
                                        onClick={() => handleAssetSelect(asset)}
                                    >
                                        {asset.code}
                                    </button>
                                ))}
                            </div>
                        </div>
                    )}

                    <div className="form-row">
                        <div className="form-group">
                            <label className="form-label">Varlık Kodu *</label>
                            <input
                                type="text"
                                name="assetCode"
                                className="form-input"
                                value={formData.assetCode}
                                onChange={handleChange}
                                required
                                placeholder="Örn: THYAO"
                            />
                        </div>

                        <div className="form-group">
                            <label className="form-label">Varlık Adı</label>
                            <input
                                type="text"
                                name="assetName"
                                className="form-input"
                                value={formData.assetName}
                                onChange={handleChange}
                                placeholder="Örn: Türk Hava Yolları"
                            />
                        </div>
                    </div>

                    <div className="form-row">
                        <div className="form-group">
                            <label className="form-label">Miktar *</label>
                            <input
                                type="number"
                                name="quantity"
                                className="form-input"
                                value={formData.quantity}
                                onChange={handleChange}
                                required
                                min="0.000001"
                                step="any"
                                placeholder="100"
                            />
                        </div>

                        <div className="form-group">
                            <label className="form-label">Alış Fiyatı (TL) *</label>
                            <input
                                type="number"
                                name="purchasePrice"
                                className="form-input"
                                value={formData.purchasePrice}
                                onChange={handleChange}
                                required
                                min="0.0001"
                                step="any"
                                placeholder="250.00"
                            />
                        </div>
                    </div>

                    <div className="form-group">
                        <label className="form-label">Alış Tarihi *</label>
                        <input
                            type="date"
                            name="purchaseDate"
                            className="form-input"
                            value={formData.purchaseDate}
                            onChange={handleChange}
                            required
                        />
                    </div>

                    <div className="form-group">
                        <label className="form-label">Notlar</label>
                        <textarea
                            name="notes"
                            className="form-textarea"
                            value={formData.notes}
                            onChange={handleChange}
                            placeholder="Ek notlar..."
                        />
                    </div>

                    <div className="modal-footer">
                        <button type="button" className="btn btn-secondary" onClick={onCancel}>
                            İptal
                        </button>
                        <button type="submit" className="btn btn-primary">
                            {investment ? 'Güncelle' : 'Ekle'}
                        </button>
                    </div>
                </form>
            </div>

            <style>{`
        .form-row {
          display: grid;
          grid-template-columns: 1fr 1fr;
          gap: var(--spacing-md);
        }
        
        .quick-select {
          display: flex;
          flex-wrap: wrap;
          gap: var(--spacing-xs);
        }
        
        .quick-btn {
          padding: var(--spacing-xs) var(--spacing-sm);
          background: var(--bg-tertiary);
          border: 1px solid var(--border-color);
          border-radius: var(--radius-sm);
          color: var(--text-secondary);
          font-size: 0.75rem;
          cursor: pointer;
          transition: all var(--transition-fast);
        }
        
        .quick-btn:hover {
          border-color: var(--accent-primary);
          color: var(--text-primary);
        }
        
        .quick-btn.active {
          background: var(--accent-primary);
          border-color: var(--accent-primary);
          color: white;
        }
        
        @media (max-width: 480px) {
          .form-row {
            grid-template-columns: 1fr;
          }
        }
      `}</style>
        </div>
    );
};

export default InvestmentForm;
