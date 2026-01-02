// Format currency (TRY)
export const formatCurrency = (value, currency = 'TRY') => {
    if (value === null || value === undefined) return '-';

    const num = typeof value === 'string' ? parseFloat(value) : value;

    return new Intl.NumberFormat('tr-TR', {
        style: 'currency',
        currency: currency,
        minimumFractionDigits: 2,
        maximumFractionDigits: 2,
    }).format(num);
};

// Format number with thousands separator
export const formatNumber = (value, decimals = 2) => {
    if (value === null || value === undefined) return '-';

    const num = typeof value === 'string' ? parseFloat(value) : value;

    return new Intl.NumberFormat('tr-TR', {
        minimumFractionDigits: decimals,
        maximumFractionDigits: decimals,
    }).format(num);
};

// Format percentage
export const formatPercentage = (value) => {
    if (value === null || value === undefined) return '-';

    const num = typeof value === 'string' ? parseFloat(value) : value;
    const sign = num >= 0 ? '+' : '';

    return `${sign}${formatNumber(num)}%`;
};

// Format date
export const formatDate = (dateString) => {
    if (!dateString) return '-';

    const date = new Date(dateString);
    return new Intl.DateTimeFormat('tr-TR', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
    }).format(date);
};

// Format date for input
export const formatDateForInput = (dateString) => {
    if (!dateString) return '';

    const date = new Date(dateString);
    return date.toISOString().split('T')[0];
};

// Get CSS class for return value (positive/negative)
export const getReturnClass = (value) => {
    if (value === null || value === undefined) return '';
    const num = typeof value === 'string' ? parseFloat(value) : value;
    if (num > 0) return 'positive';
    if (num < 0) return 'negative';
    return 'neutral';
};

// Asset type labels
export const assetTypeLabels = {
    STOCK: 'Hisse Senedi',
    GOLD: 'Altın',
    SILVER: 'Gümüş',
    CURRENCY: 'Döviz',
    OTHER: 'Diğer',
};

// Flow type labels
export const flowTypeLabels = {
    DEPOSIT: 'Para Girişi',
    WITHDRAWAL: 'Para Çıkışı',
};

// Get asset type label
export const getAssetTypeLabel = (type) => assetTypeLabels[type] || type;

// Get flow type label
export const getFlowTypeLabel = (type) => flowTypeLabels[type] || type;

// Calculate holding period in human readable format
export const formatHoldingPeriod = (days) => {
    if (!days) return '-';

    if (days < 30) return `${days} gün`;
    if (days < 365) return `${Math.floor(days / 30)} ay`;

    const years = Math.floor(days / 365);
    const remainingMonths = Math.floor((days % 365) / 30);

    if (remainingMonths === 0) return `${years} yıl`;
    return `${years} yıl ${remainingMonths} ay`;
};
