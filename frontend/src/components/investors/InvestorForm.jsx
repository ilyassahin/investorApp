import React, { useState, useEffect } from 'react';

const InvestorForm = ({ investor, onSubmit, onCancel }) => {
    const [formData, setFormData] = useState({
        name: '',
        email: '',
        phone: '',
        initialCapital: 0,
        notes: '',
    });

    useEffect(() => {
        if (investor) {
            setFormData({
                name: investor.name || '',
                email: investor.email || '',
                phone: investor.phone || '',
                initialCapital: investor.initialCapital || 0,
                notes: investor.notes || '',
            });
        }
    }, [investor]);

    const handleChange = (e) => {
        const { name, value } = e.target;
        setFormData((prev) => ({
            ...prev,
            [name]: value,
        }));
    };

    const handleSubmit = (e) => {
        e.preventDefault();
        onSubmit(formData);
    };

    return (
        <div className="modal-overlay" onClick={onCancel}>
            <div className="modal" onClick={(e) => e.stopPropagation()}>
                <div className="modal-header">
                    <h2 className="modal-title">
                        {investor ? 'Yatırımcı Düzenle' : 'Yeni Yatırımcı'}
                    </h2>
                    <button className="modal-close" onClick={onCancel}>
                        ✕
                    </button>
                </div>

                <form onSubmit={handleSubmit}>
                    <div className="form-group">
                        <label className="form-label">Ad Soyad *</label>
                        <input
                            type="text"
                            name="name"
                            className="form-input"
                            value={formData.name}
                            onChange={handleChange}
                            required
                            placeholder="Örn: Ahmet Yılmaz"
                        />
                    </div>

                    <div className="form-group">
                        <label className="form-label">E-posta</label>
                        <input
                            type="email"
                            name="email"
                            className="form-input"
                            value={formData.email}
                            onChange={handleChange}
                            placeholder="ornek@email.com"
                        />
                    </div>

                    <div className="form-group">
                        <label className="form-label">Telefon</label>
                        <input
                            type="tel"
                            name="phone"
                            className="form-input"
                            value={formData.phone}
                            onChange={handleChange}
                            placeholder="0532 123 4567"
                        />
                    </div>

                    <div className="form-group">
                        <label className="form-label">Başlangıç Sermayesi (TL)</label>
                        <input
                            type="number"
                            name="initialCapital"
                            className="form-input"
                            value={formData.initialCapital}
                            onChange={handleChange}
                            min="0"
                            step="0.01"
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
                            {investor ? 'Güncelle' : 'Ekle'}
                        </button>
                    </div>
                </form>
            </div>
        </div>
    );
};

export default InvestorForm;
