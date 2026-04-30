const API_BASE_URL = 'http://localhost:10030/api';

// 通用的API请求函数
async function apiRequest(endpoint, options = {}) {
    const url = `${API_BASE_URL}${endpoint}`;
    const defaultOptions = {
        headers: {
            'Content-Type': 'application/json',
        },
        mode: 'cors',
    };

    const requestOptions = { ...defaultOptions, ...options };
    if (options.body) {
        requestOptions.body = JSON.stringify(options.body);
    }

    try {
        const response = await fetch(url, requestOptions);
        if (!response.ok) {
            throw new Error(`HTTP error! status: ${response.status}`);
        }
        const data = await response.json();
        return data;
    } catch (error) {
        console.error('API请求错误:', error);
        throw error;
    }
}

// 车辆档案API
const VehicleAPI = {
    // 获取车辆列表
    async getList(params = {}) {
        const queryString = new URLSearchParams(params).toString();
        const endpoint = queryString ? `/vehicles?${queryString}` : '/vehicles';
        return apiRequest(endpoint);
    },

    // 获取车辆详情
    async getById(id) {
        return apiRequest(`/vehicles/${id}`);
    },

    // 搜索车辆
    async search(keyword) {
        return apiRequest(`/vehicles/search?keyword=${encodeURIComponent(keyword)}`);
    },

    // 创建车辆
    async create(data) {
        return apiRequest('/vehicles', {
            method: 'POST',
            body: data,
        });
    },

    // 更新车辆
    async update(id, data) {
        return apiRequest(`/vehicles/${id}`, {
            method: 'PUT',
            body: data,
        });
    },

    // 删除车辆
    async delete(id) {
        return apiRequest(`/vehicles/${id}`, {
            method: 'DELETE',
        });
    },

    // 获取车辆维修历史
    async getRepairHistory(vin) {
        return apiRequest(`/vehicles/${vin}/history`);
    },
};

// 维修接待API
const ReceptionAPI = {
    // 获取工单列表
    async getList(params = {}) {
        const queryString = new URLSearchParams(params).toString();
        const endpoint = queryString ? `/receptions?${queryString}` : '/receptions';
        return apiRequest(endpoint);
    },

    // 获取工单详情
    async getById(id) {
        return apiRequest(`/receptions/${id}`);
    },

    // 创建工单
    async create(data) {
        return apiRequest('/receptions', {
            method: 'POST',
            body: data,
        });
    },

    // 更新工单
    async update(id, data) {
        return apiRequest(`/receptions/${id}`, {
            method: 'PUT',
            body: data,
        });
    },

    // 派工
    async assignTechnician(id, technicianId) {
        return apiRequest(`/receptions/${id}/assign`, {
            method: 'POST',
            body: { technicianId },
        });
    },

    // 获取待派工列表
    async getPendingAssign() {
        return apiRequest('/receptions/pending');
    },
};

// 配件管理API
const PartsAPI = {
    // 获取配件列表
    async getList(params = {}) {
        const queryString = new URLSearchParams(params).toString();
        const endpoint = queryString ? `/parts?${queryString}` : '/parts';
        return apiRequest(endpoint);
    },

    // 获取配件详情
    async getById(id) {
        return apiRequest(`/parts/${id}`);
    },

    // 搜索配件
    async search(keyword) {
        return apiRequest(`/parts/search?keyword=${encodeURIComponent(keyword)}`);
    },

    // 创建配件
    async create(data) {
        return apiRequest('/parts', {
            method: 'POST',
            body: data,
        });
    },

    // 更新配件
    async update(id, data) {
        return apiRequest(`/parts/${id}`, {
            method: 'PUT',
            body: data,
        });
    },

    // 领用出库
    async outStock(id, quantity, workOrderId) {
        return apiRequest(`/parts/${id}/out-stock`, {
            method: 'POST',
            body: { quantity, workOrderId },
        });
    },

    // 获取配件报价
    async getQuote(id, quantity) {
        return apiRequest(`/parts/${id}/quote?quantity=${quantity}`);
    },

    // 获取库存预警
    async getLowStock() {
        return apiRequest('/parts/low-stock');
    },
};

// 维修施工API
const ConstructionAPI = {
    // 获取施工列表
    async getList(params = {}) {
        const queryString = new URLSearchParams(params).toString();
        const endpoint = queryString ? `/constructions?${queryString}` : '/constructions';
        return apiRequest(endpoint);
    },

    // 获取施工详情
    async getById(id) {
        return apiRequest(`/constructions/${id}`);
    },

    // 技师接单
    async accept(id) {
        return apiRequest(`/constructions/${id}/accept`, {
            method: 'POST',
        });
    },

    // 记录工时
    async recordHours(id, hours, description) {
        return apiRequest(`/constructions/${id}/record-hours`, {
            method: 'POST',
            body: { hours, description },
        });
    },

    // 完工确认
    async complete(id, remarks) {
        return apiRequest(`/constructions/${id}/complete`, {
            method: 'POST',
            body: { remarks },
        });
    },

    // 获取技师待接列表
    async getPendingAccept(technicianId) {
        return apiRequest(`/constructions/pending?technicianId=${technicianId}`);
    },
};

// 质检交车API
const QualityAPI = {
    // 获取质检列表
    async getList(params = {}) {
        const queryString = new URLSearchParams(params).toString();
        const endpoint = queryString ? `/qualities?${queryString}` : '/qualities';
        return apiRequest(endpoint);
    },

    // 获取质检详情
    async getById(id) {
        return apiRequest(`/qualities/${id}`);
    },

    // 获取质检项目清单
    async getChecklist(id) {
        return apiRequest(`/qualities/${id}/checklist`);
    },

    // 提交质检
    async submit(id, checklist, result, remarks) {
        return apiRequest(`/qualities/${id}/submit`, {
            method: 'POST',
            body: { checklist, result, remarks },
        });
    },

    // 交车确认
    async deliver(id, signatureData) {
        return apiRequest(`/qualities/${id}/deliver`, {
            method: 'POST',
            body: { signatureData },
        });
    },

    // 获取待质检列表
    async getPending() {
        return apiRequest('/qualities/pending');
    },
};

// 结算收费API
const SettlementAPI = {
    // 获取结算列表
    async getList(params = {}) {
        const queryString = new URLSearchParams(params).toString();
        const endpoint = queryString ? `/settlements?${queryString}` : '/settlements';
        return apiRequest(endpoint);
    },

    // 获取结算详情
    async getById(id) {
        return apiRequest(`/settlements/${id}`);
    },

    // 计算费用汇总
    async calculate(workOrderId) {
        return apiRequest(`/settlements/calculate?workOrderId=${workOrderId}`);
    },

    // 创建结算
    async create(data) {
        return apiRequest('/settlements', {
            method: 'POST',
            body: data,
        });
    },

    // 确认收费
    async confirm(id, paymentMethod) {
        return apiRequest(`/settlements/${id}/confirm`, {
            method: 'POST',
            body: { paymentMethod },
        });
    },

    // 开票
    async invoice(id, invoiceInfo) {
        return apiRequest(`/settlements/${id}/invoice`, {
            method: 'POST',
            body: invoiceInfo,
        });
    },

    // 获取待结算列表
    async getPending() {
        return apiRequest('/settlements/pending');
    },
};

// 客户回访API
const SurveyAPI = {
    // 获取回访列表
    async getList(params = {}) {
        const queryString = new URLSearchParams(params).toString();
        const endpoint = queryString ? `/surveys?${queryString}` : '/surveys';
        return apiRequest(endpoint);
    },

    // 获取回访详情
    async getById(id) {
        return apiRequest(`/surveys/${id}`);
    },

    // 获取满意度问卷
    async getQuestionnaire() {
        return apiRequest('/surveys/questionnaire');
    },

    // 提交回访
    async submit(data) {
        return apiRequest('/surveys', {
            method: 'POST',
            body: data,
        });
    },

    // 获取差评记录
    async getNegativeReviews() {
        return apiRequest('/surveys/negative');
    },

    // 获取待回访列表
    async getPending() {
        return apiRequest('/surveys/pending');
    },

    // 获取服务评分统计
    async getStatistics() {
        return apiRequest('/surveys/statistics');
    },
};