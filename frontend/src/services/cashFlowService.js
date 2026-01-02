import api from './api';

export const cashFlowService = {
    getByInvestor: (investorId) => api.get(`/cash-flows/investor/${investorId}`),

    create: (data) => api.post('/cash-flows', data),

    delete: (id) => api.delete(`/cash-flows/${id}`),

    getSummary: (investorId) => api.get(`/cash-flows/investor/${investorId}/summary`),
};

export default cashFlowService;
