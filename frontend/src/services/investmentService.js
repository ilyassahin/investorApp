import api from './api';

export const investmentService = {
    getAll: () => api.get('/investments'),

    getByInvestor: (investorId) => api.get(`/investments/investor/${investorId}`),

    getActiveByInvestor: (investorId) => api.get(`/investments/investor/${investorId}/active`),

    getById: (id) => api.get(`/investments/${id}`),

    create: (data) => api.post('/investments', data),

    update: (id, data) => api.put(`/investments/${id}`, data),

    sell: (id, sellData) => api.post(`/investments/${id}/sell`, sellData),

    delete: (id) => api.delete(`/investments/${id}`),
};

export default investmentService;
