import api from './api';

export const marketService = {
    getAll: () => api.get('/market'),

    getCurrencies: () => api.get('/market/currencies'),

    getGoldPrice: () => api.get('/market/gold'),

    getSilverPrice: () => api.get('/market/silver'),

    getAssetPrice: (assetCode, assetType = 'STOCK') =>
        api.get(`/market/price/${assetCode}?assetType=${assetType}`),

    refresh: () => api.post('/market/refresh'),

    updatePrice: (assetCode, price, assetType) =>
        api.post('/market/price', { assetCode, price, assetType }),

    getOverallDashboard: () => api.get('/market/dashboard/overall'),
};

export default marketService;
