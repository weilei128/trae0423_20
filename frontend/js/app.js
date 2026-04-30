// 全局应用对象
const App = {
    currentPage: 'dashboard',
    modalContainer: null,
    currentTechnicianId: null,

    // 初始化应用
    init() {
        this.modalContainer = document.getElementById('modal-container');
        this.loadTechnicianId();
        this.bindEvents();
        this.renderPage('dashboard');
    },

    // 加载技师ID
    loadTechnicianId() {
        const saved = localStorage.getItem('technicianId');
        if (saved) {
            this.currentTechnicianId = parseInt(saved);
        }
    },

    // 保存技师ID
    saveTechnicianId(technicianId) {
        this.currentTechnicianId = technicianId;
        if (technicianId) {
            localStorage.setItem('technicianId', technicianId.toString());
        } else {
            localStorage.removeItem('technicianId');
        }
    },

    // 选择技师
    selectTechnician() {
        const technicianIdStr = prompt('请输入您的技师ID:', this.currentTechnicianId || '');
        if (technicianIdStr === null) return;
        
        const technicianId = technicianIdStr ? parseInt(technicianIdStr) : null;
        this.saveTechnicianId(technicianId);
        this.updateTechInfo();
        
        if (this.currentPage === 'construction') {
            this.loadConstructionList();
        }
        
        alert(technicianId ? `已选择技师ID: ${technicianId}` : '已清除技师选择');
    },

    // 绑定事件
    bindEvents() {
        // 导航栏点击事件
        document.querySelectorAll('.nav-item').forEach(item => {
            item.addEventListener('click', () => {
                const page = item.dataset.page;
                this.navigateTo(page);
            });
        });

        // 首页卡片点击事件
        document.querySelectorAll('.dashboard-card').forEach(card => {
            card.addEventListener('click', () => {
                const page = card.dataset.page;
                this.navigateTo(page);
            });
        });

        // 返回按钮点击事件
        document.querySelectorAll('.back-btn').forEach(btn => {
            btn.addEventListener('click', () => {
                this.navigateTo('dashboard');
            });
        });

        // 添加按钮点击事件
        document.getElementById('add-vehicle-btn')?.addEventListener('click', () => {
            this.showVehicleModal();
        });

        document.getElementById('add-reception-btn')?.addEventListener('click', () => {
            this.showReceptionModal();
        });

        document.getElementById('add-part-btn')?.addEventListener('click', () => {
            this.showPartModal();
        });

        // 搜索按钮点击事件
        document.querySelectorAll('.search-btn').forEach(btn => {
            btn.addEventListener('click', () => {
                this.handleSearch();
            });
        });

        // 搜索输入框回车事件
        document.querySelectorAll('.search-bar input').forEach(input => {
            input.addEventListener('keypress', (e) => {
                if (e.key === 'Enter') {
                    this.handleSearch();
                }
            });
        });

        // 模态框关闭事件
        this.modalContainer.addEventListener('click', (e) => {
            if (e.target === this.modalContainer) {
                this.closeModal();
            }
        });
    },

    // 导航到指定页面
    navigateTo(page) {
        this.currentPage = page;
        this.renderPage(page);
        this.updateNavigation();
    },

    // 渲染页面
    renderPage(page) {
        // 隐藏所有页面
        document.querySelectorAll('.page').forEach(p => {
            p.classList.remove('active');
        });

        // 显示目标页面
        const targetPage = document.getElementById(`page-${page}`);
        if (targetPage) {
            targetPage.classList.add('active');
        }

        // 加载页面数据
        this.loadPageData(page);
    },

    // 更新导航栏状态
    updateNavigation() {
        document.querySelectorAll('.nav-item').forEach(item => {
            if (item.dataset.page === this.currentPage) {
                item.classList.add('active');
            } else {
                item.classList.remove('active');
            }
        });
    },

    // 加载页面数据
    loadPageData(page) {
        switch (page) {
            case 'vehicle':
                this.loadVehicleList();
                break;
            case 'reception':
                this.loadReceptionList();
                break;
            case 'parts':
                this.loadPartsList();
                break;
            case 'construction':
                this.loadConstructionList();
                break;
            case 'quality':
                this.loadQualityList();
                break;
            case 'settlement':
                this.loadSettlementList();
                break;
            case 'survey':
                this.loadSurveyList();
                break;
        }
    },

    // 处理搜索
    handleSearch() {
        const input = document.querySelector(`#page-${this.currentPage} .search-bar input`);
        const keyword = input?.value || '';
        
        switch (this.currentPage) {
            case 'vehicle':
                this.searchVehicles(keyword);
                break;
            case 'reception':
                this.searchReceptions(keyword);
                break;
            case 'parts':
                this.searchParts(keyword);
                break;
            case 'construction':
                this.searchConstructions(keyword);
                break;
            case 'quality':
                this.searchQualities(keyword);
                break;
            case 'settlement':
                this.searchSettlements(keyword);
                break;
            case 'survey':
                this.searchSurveys(keyword);
                break;
        }
    },

    // 加载车辆列表
    async loadVehicleList() {
        try {
            const response = await VehicleAPI.getList();
            if (response.code === 200) {
                this.renderVehicleList(response.data);
            } else {
                this.showEmptyList('vehicle-list');
            }
        } catch (error) {
            console.error('加载车辆列表失败:', error);
            this.showEmptyList('vehicle-list');
        }
    },

    // 渲染车辆列表
    renderVehicleList(vehicles) {
        const container = document.getElementById('vehicle-list');
        if (!container) return;

        if (!vehicles || vehicles.length === 0) {
            this.showEmptyList('vehicle-list');
            return;
        }

        container.innerHTML = vehicles.map(vehicle => `
            <div class="list-item" data-id="${vehicle.id}">
                <div class="list-item-title">${vehicle.plateNumber} - ${vehicle.brand} ${vehicle.model}</div>
                <div class="list-item-info">
                    <span class="list-item-tag">VIN: ${vehicle.vin}</span>
                    <span class="list-item-tag">车主: ${vehicle.ownerName}</span>
                    <span class="list-item-tag">电话: ${vehicle.ownerPhone}</span>
                </div>
                <div class="list-item-desc">车型: ${vehicle.model} | 颜色: ${vehicle.color || '未知'}</div>
                <div class="list-item-actions">
                    <button class="btn btn-primary" onclick="App.viewVehicleDetail(${vehicle.id})">详情</button>
                    <button class="btn btn-default" onclick="App.editVehicle(${vehicle.id})">编辑</button>
                    <button class="btn btn-danger" onclick="App.deleteVehicle(${vehicle.id})">删除</button>
                </div>
            </div>
        `).join('');
    },

    // 搜索车辆
    async searchVehicles(keyword) {
        try {
            const response = await VehicleAPI.search(keyword);
            if (response.code === 200) {
                this.renderVehicleList(response.data);
            } else {
                this.showEmptyList('vehicle-list');
            }
        } catch (error) {
            console.error('搜索车辆失败:', error);
            this.showEmptyList('vehicle-list');
        }
    },

    // 显示车辆模态框
    showVehicleModal(vehicle = null) {
        const isEdit = !!vehicle;
        const title = isEdit ? '编辑车辆信息' : '新增车辆档案';
        
        const modalContent = `
            <div class="modal">
                <div class="modal-header">
                    <h2>${title}</h2>
                    <button class="modal-close" onclick="App.closeModal()">×</button>
                </div>
                <div class="modal-body">
                    <form id="vehicle-form">
                        <div class="form-group">
                            <label class="form-label">车牌号 *</label>
                            <input type="text" class="form-input" name="plateNumber" value="${vehicle?.plateNumber || ''}" required>
                        </div>
                        <div class="form-group">
                            <label class="form-label">VIN码 *</label>
                            <input type="text" class="form-input" name="vin" value="${vehicle?.vin || ''}" required>
                        </div>
                        <div class="form-group">
                            <label class="form-label">品牌 *</label>
                            <input type="text" class="form-input" name="brand" value="${vehicle?.brand || ''}" required>
                        </div>
                        <div class="form-group">
                            <label class="form-label">车型 *</label>
                            <input type="text" class="form-input" name="model" value="${vehicle?.model || ''}" required>
                        </div>
                        <div class="form-group">
                            <label class="form-label">颜色</label>
                            <input type="text" class="form-input" name="color" value="${vehicle?.color || ''}">
                        </div>
                        <div class="form-group">
                            <label class="form-label">车主姓名 *</label>
                            <input type="text" class="form-input" name="ownerName" value="${vehicle?.ownerName || ''}" required>
                        </div>
                        <div class="form-group">
                            <label class="form-label">车主电话 *</label>
                            <input type="tel" class="form-input" name="ownerPhone" value="${vehicle?.ownerPhone || ''}" required>
                        </div>
                        <div class="form-group">
                            <label class="form-label">备注</label>
                            <textarea class="form-input form-textarea" name="remarks">${vehicle?.remarks || ''}</textarea>
                        </div>
                    </form>
                </div>
                <div class="modal-footer">
                    <button class="btn btn-default" onclick="App.closeModal()">取消</button>
                    <button class="btn btn-primary" onclick="App.saveVehicle(${vehicle?.id || 'null'})">保存</button>
                </div>
            </div>
        `;
        
        this.showModal(modalContent);
    },

    // 保存车辆
    async saveVehicle(id) {
        const form = document.getElementById('vehicle-form');
        const formData = new FormData(form);
        const vehicleData = Object.fromEntries(formData.entries());
        
        try {
            let response;
            if (id) {
                response = await VehicleAPI.update(id, vehicleData);
            } else {
                response = await VehicleAPI.create(vehicleData);
            }
            
            if (response.code === 200) {
                alert(id ? '更新成功！' : '创建成功！');
                this.closeModal();
                this.loadVehicleList();
            } else {
                alert(response.message || '操作失败！');
            }
        } catch (error) {
            console.error('保存车辆失败:', error);
            alert('操作失败，请稍后重试！');
        }
    },

    // 编辑车辆
    async editVehicle(id) {
        try {
            const response = await VehicleAPI.getById(id);
            if (response.code === 200) {
                this.showVehicleModal(response.data);
            }
        } catch (error) {
            console.error('获取车辆信息失败:', error);
            alert('获取车辆信息失败！');
        }
    },

    // 删除车辆
    async deleteVehicle(id) {
        if (!confirm('确定要删除该车辆信息吗？')) return;
        
        try {
            const response = await VehicleAPI.delete(id);
            if (response.code === 200) {
                alert('删除成功！');
                this.loadVehicleList();
            } else {
                alert(response.message || '删除失败！');
            }
        } catch (error) {
            console.error('删除车辆失败:', error);
            alert('删除失败，请稍后重试！');
        }
    },

    // 查看车辆详情
    async viewVehicleDetail(id) {
        try {
            const response = await VehicleAPI.getById(id);
            if (response.code === 200) {
                const vehicle = response.data;
                const modalContent = `
                    <div class="modal">
                        <div class="modal-header">
                            <h2>车辆详情</h2>
                            <button class="modal-close" onclick="App.closeModal()">×</button>
                        </div>
                        <div class="modal-body">
                            <div class="form-group">
                                <label class="form-label">车牌号</label>
                                <div class="form-input" style="background-color: #f5f5f5;">${vehicle.plateNumber}</div>
                            </div>
                            <div class="form-group">
                                <label class="form-label">VIN码</label>
                                <div class="form-input" style="background-color: #f5f5f5;">${vehicle.vin}</div>
                            </div>
                            <div class="form-group">
                                <label class="form-label">品牌车型</label>
                                <div class="form-input" style="background-color: #f5f5f5;">${vehicle.brand} ${vehicle.model}</div>
                            </div>
                            <div class="form-group">
                                <label class="form-label">车主信息</label>
                                <div class="form-input" style="background-color: #f5f5f5;">${vehicle.ownerName} - ${vehicle.ownerPhone}</div>
                            </div>
                            <div class="form-group">
                                <label class="form-label">颜色</label>
                                <div class="form-input" style="background-color: #f5f5f5;">${vehicle.color || '未知'}</div>
                            </div>
                            <div class="form-group">
                                <label class="form-label">备注</label>
                                <div class="form-input form-textarea" style="background-color: #f5f5f5;">${vehicle.remarks || '无'}</div>
                            </div>
                        </div>
                        <div class="modal-footer">
                            <button class="btn btn-default" onclick="App.closeModal()">关闭</button>
                            <button class="btn btn-primary" onclick="App.viewVehicleHistory('${vehicle.vin}')">查看维修历史</button>
                        </div>
                    </div>
                `;
                this.showModal(modalContent);
            }
        } catch (error) {
            console.error('获取车辆详情失败:', error);
            alert('获取车辆详情失败！');
        }
    },

    // 查看车辆维修历史
    async viewVehicleHistory(vin) {
        try {
            const response = await VehicleAPI.getRepairHistory(vin);
            if (response.code === 200) {
                const history = response.data;
                const modalContent = `
                    <div class="modal">
                        <div class="modal-header">
                            <h2>维修历史</h2>
                            <button class="modal-close" onclick="App.closeModal()">×</button>
                        </div>
                        <div class="modal-body">
                            ${history && history.length > 0 ? history.map(item => `
                                <div class="list-item">
                                    <div class="list-item-title">工单编号: ${item.workOrderNo}</div>
                                    <div class="list-item-info">
                                        <span class="list-item-tag">状态: ${item.status}</span>
                                        <span class="list-item-tag">日期: ${item.createTime}</span>
                                    </div>
                                    <div class="list-item-desc">故障描述: ${item.faultDescription || '无'}</div>
                                </div>
                            `).join('') : '<div class="empty-state"><div class="empty-state-icon">📋</div><div class="empty-state-text">暂无维修历史</div></div>'}
                        </div>
                        <div class="modal-footer">
                            <button class="btn btn-default" onclick="App.closeModal()">关闭</button>
                        </div>
                    </div>
                `;
                this.showModal(modalContent);
            }
        } catch (error) {
            console.error('获取维修历史失败:', error);
            alert('获取维修历史失败！');
        }
    },

    // 加载工单列表
    async loadReceptionList() {
        try {
            const response = await ReceptionAPI.getList();
            if (response.code === 200) {
                this.renderReceptionList(response.data);
            } else {
                this.showEmptyList('reception-list');
            }
        } catch (error) {
            console.error('加载工单列表失败:', error);
            this.showEmptyList('reception-list');
        }
    },

    // 渲染工单列表
    renderReceptionList(receptions) {
        const container = document.getElementById('reception-list');
        if (!container) return;

        if (!receptions || receptions.length === 0) {
            this.showEmptyList('reception-list');
            return;
        }

        container.innerHTML = receptions.map(reception => `
            <div class="list-item" data-id="${reception.id}">
                <div class="list-item-title">工单: ${reception.workOrderNo}</div>
                <div class="list-item-info">
                    <span class="list-item-tag status-${reception.status}">${this.getStatusText(reception.status)}</span>
                    <span class="list-item-tag">车辆: ${reception.plateNumber}</span>
                </div>
                <div class="list-item-desc">故障: ${reception.faultDescription || '无描述'} | 预估费用: ¥${reception.estimatedCost || 0}</div>
                <div class="list-item-actions">
                    <button class="btn btn-primary" onclick="App.viewReceptionDetail(${reception.id})">详情</button>
                    ${reception.status === 'pending' ? `<button class="btn btn-success" onclick="App.assignTechnician(${reception.id})">派工</button>` : ''}
                </div>
            </div>
        `).join('');
    },

    // 获取状态文本
    getStatusText(status) {
        const statusMap = {
            'pending': '待派工',
            'assigned': '已派工',
            'in_progress': '施工中',
            'completed': '已完工',
            'quality_check': '质检中',
            'delivered': '已交车',
            'settled': '已结算'
        };
        return statusMap[status] || status;
    },

    // 显示工单模态框
    showReceptionModal(reception = null) {
        const isEdit = !!reception;
        const title = isEdit ? '编辑工单' : '新建工单';
        
        const modalContent = `
            <div class="modal">
                <div class="modal-header">
                    <h2>${title}</h2>
                    <button class="modal-close" onclick="App.closeModal()">×</button>
                </div>
                <div class="modal-body">
                    <form id="reception-form">
                        <div class="form-group">
                            <label class="form-label">车牌号 *</label>
                            <input type="text" class="form-input" name="plateNumber" value="${reception?.plateNumber || ''}" required>
                        </div>
                        <div class="form-group">
                            <label class="form-label">VIN码</label>
                            <input type="text" class="form-input" name="vin" value="${reception?.vin || ''}">
                        </div>
                        <div class="form-group">
                            <label class="form-label">车主姓名</label>
                            <input type="text" class="form-input" name="ownerName" value="${reception?.ownerName || ''}">
                        </div>
                        <div class="form-group">
                            <label class="form-label">车主电话</label>
                            <input type="tel" class="form-input" name="ownerPhone" value="${reception?.ownerPhone || ''}">
                        </div>
                        <div class="form-group">
                            <label class="form-label">故障描述 *</label>
                            <textarea class="form-input form-textarea" name="faultDescription" required>${reception?.faultDescription || ''}</textarea>
                        </div>
                        <div class="form-group">
                            <label class="form-label">预估费用</label>
                            <input type="number" class="form-input" name="estimatedCost" value="${reception?.estimatedCost || ''}" step="0.01">
                        </div>
                        <div class="form-group">
                            <label class="form-label">客户需求</label>
                            <textarea class="form-input form-textarea" name="customerRequirements">${reception?.customerRequirements || ''}</textarea>
                        </div>
                        <div class="form-group">
                            <label class="form-label">备注</label>
                            <textarea class="form-input form-textarea" name="remarks">${reception?.remarks || ''}</textarea>
                        </div>
                    </form>
                </div>
                <div class="modal-footer">
                    <button class="btn btn-default" onclick="App.closeModal()">取消</button>
                    <button class="btn btn-primary" onclick="App.saveReception(${reception?.id || 'null'})">保存</button>
                </div>
            </div>
        `;
        
        this.showModal(modalContent);
    },

    // 保存工单
    async saveReception(id) {
        const form = document.getElementById('reception-form');
        const formData = new FormData(form);
        const receptionData = Object.fromEntries(formData.entries());
        
        try {
            let response;
            if (id) {
                response = await ReceptionAPI.update(id, receptionData);
            } else {
                response = await ReceptionAPI.create(receptionData);
            }
            
            if (response.code === 200) {
                alert(id ? '更新成功！' : '创建成功！');
                this.closeModal();
                this.loadReceptionList();
            } else {
                alert(response.message || '操作失败！');
            }
        } catch (error) {
            console.error('保存工单失败:', error);
            alert('操作失败，请稍后重试！');
        }
    },

    // 派工
    async assignTechnician(id) {
        const technicianId = prompt('请输入技师ID:');
        if (!technicianId) return;
        
        try {
            const response = await ReceptionAPI.assignTechnician(id, technicianId);
            if (response.code === 200) {
                alert('派工成功！');
                this.loadReceptionList();
            } else {
                alert(response.message || '派工失败！');
            }
        } catch (error) {
            console.error('派工失败:', error);
            alert('派工失败，请稍后重试！');
        }
    },

    // 查看工单详情
    async viewReceptionDetail(id) {
        try {
            const response = await ReceptionAPI.getById(id);
            if (response.code === 200) {
                const reception = response.data;
                const modalContent = `
                    <div class="modal">
                        <div class="modal-header">
                            <h2>工单详情</h2>
                            <button class="modal-close" onclick="App.closeModal()">×</button>
                        </div>
                        <div class="modal-body">
                            <div class="form-group">
                                <label class="form-label">工单编号</label>
                                <div class="form-input" style="background-color: #f5f5f5;">${reception.workOrderNo}</div>
                            </div>
                            <div class="form-group">
                                <label class="form-label">车辆信息</label>
                                <div class="form-input" style="background-color: #f5f5f5;">${reception.plateNumber} (VIN: ${reception.vin || '未知'})</div>
                            </div>
                            <div class="form-group">
                                <label class="form-label">当前状态</label>
                                <div class="form-input" style="background-color: #f5f5f5;">${this.getStatusText(reception.status)}</div>
                            </div>
                            <div class="form-group">
                                <label class="form-label">故障描述</label>
                                <div class="form-input form-textarea" style="background-color: #f5f5f5;">${reception.faultDescription || '无'}</div>
                            </div>
                            <div class="form-group">
                                <label class="form-label">预估费用</label>
                                <div class="form-input" style="background-color: #f5f5f5;">¥${reception.estimatedCost || 0}</div>
                            </div>
                            <div class="form-group">
                                <label class="form-label">创建时间</label>
                                <div class="form-input" style="background-color: #f5f5f5;">${reception.createTime || '未知'}</div>
                            </div>
                        </div>
                        <div class="modal-footer">
                            <button class="btn btn-default" onclick="App.closeModal()">关闭</button>
                        </div>
                    </div>
                `;
                this.showModal(modalContent);
            }
        } catch (error) {
            console.error('获取工单详情失败:', error);
            alert('获取工单详情失败！');
        }
    },

    // 搜索工单
    async searchReceptions(keyword) {
        // 简单实现，实际应该调用搜索API
        await this.loadReceptionList();
    },

    // 加载配件列表
    async loadPartsList() {
        try {
            const response = await PartsAPI.getList();
            if (response.code === 200) {
                this.renderPartsList(response.data);
            } else {
                this.showEmptyList('parts-list');
            }
        } catch (error) {
            console.error('加载配件列表失败:', error);
            this.showEmptyList('parts-list');
        }
    },

    // 渲染配件列表
    renderPartsList(parts) {
        const container = document.getElementById('parts-list');
        if (!container) return;

        if (!parts || parts.length === 0) {
            this.showEmptyList('parts-list');
            return;
        }

        container.innerHTML = parts.map(part => `
            <div class="list-item" data-id="${part.id}">
                <div class="list-item-title">${part.partName} (${part.partCode})</div>
                <div class="list-item-info">
                    <span class="list-item-tag">库存: ${part.stockQuantity}</span>
                    <span class="list-item-tag">单价: ¥${part.unitPrice}</span>
                    ${part.stockQuantity < 10 ? '<span class="list-item-tag status-pending">库存不足</span>' : ''}
                </div>
                <div class="list-item-desc">规格: ${part.specification || '无'} | 品牌: ${part.brand || '未知'}</div>
                <div class="list-item-actions">
                    <button class="btn btn-primary" onclick="App.viewPartDetail(${part.id})">详情</button>
                    <button class="btn btn-success" onclick="App.outStockPart(${part.id})">出库</button>
                    <button class="btn btn-default" onclick="App.editPart(${part.id})">编辑</button>
                </div>
            </div>
        `).join('');
    },

    // 显示配件模态框
    showPartModal(part = null) {
        const isEdit = !!part;
        const title = isEdit ? '编辑配件' : '新增配件';
        
        const modalContent = `
            <div class="modal">
                <div class="modal-header">
                    <h2>${title}</h2>
                    <button class="modal-close" onclick="App.closeModal()">×</button>
                </div>
                <div class="modal-body">
                    <form id="part-form">
                        <div class="form-group">
                            <label class="form-label">配件编码 *</label>
                            <input type="text" class="form-input" name="partCode" value="${part?.partCode || ''}" required>
                        </div>
                        <div class="form-group">
                            <label class="form-label">配件名称 *</label>
                            <input type="text" class="form-input" name="partName" value="${part?.partName || ''}" required>
                        </div>
                        <div class="form-group">
                            <label class="form-label">规格型号</label>
                            <input type="text" class="form-input" name="specification" value="${part?.specification || ''}">
                        </div>
                        <div class="form-group">
                            <label class="form-label">品牌</label>
                            <input type="text" class="form-input" name="brand" value="${part?.brand || ''}">
                        </div>
                        <div class="form-group">
                            <label class="form-label">单位 *</label>
                            <input type="text" class="form-input" name="unit" value="${part?.unit || '个'}" required>
                        </div>
                        <div class="form-group">
                            <label class="form-label">单价 *</label>
                            <input type="number" class="form-input" name="unitPrice" value="${part?.unitPrice || ''}" step="0.01" required>
                        </div>
                        <div class="form-group">
                            <label class="form-label">库存数量 *</label>
                            <input type="number" class="form-input" name="stockQuantity" value="${part?.stockQuantity || 0}" required>
                        </div>
                        <div class="form-group">
                            <label class="form-label">安全库存</label>
                            <input type="number" class="form-input" name="safetyStock" value="${part?.safetyStock || 10}">
                        </div>
                        <div class="form-group">
                            <label class="form-label">备注</label>
                            <textarea class="form-input form-textarea" name="remarks">${part?.remarks || ''}</textarea>
                        </div>
                    </form>
                </div>
                <div class="modal-footer">
                    <button class="btn btn-default" onclick="App.closeModal()">取消</button>
                    <button class="btn btn-primary" onclick="App.savePart(${part?.id || 'null'})">保存</button>
                </div>
            </div>
        `;
        
        this.showModal(modalContent);
    },

    // 保存配件
    async savePart(id) {
        const form = document.getElementById('part-form');
        const formData = new FormData(form);
        const partData = Object.fromEntries(formData.entries());
        
        try {
            let response;
            if (id) {
                response = await PartsAPI.update(id, partData);
            } else {
                response = await PartsAPI.create(partData);
            }
            
            if (response.code === 200) {
                alert(id ? '更新成功！' : '创建成功！');
                this.closeModal();
                this.loadPartsList();
            } else {
                alert(response.message || '操作失败！');
            }
        } catch (error) {
            console.error('保存配件失败:', error);
            alert('操作失败，请稍后重试！');
        }
    },

    // 编辑配件
    async editPart(id) {
        try {
            const response = await PartsAPI.getById(id);
            if (response.code === 200) {
                this.showPartModal(response.data);
            }
        } catch (error) {
            console.error('获取配件信息失败:', error);
            alert('获取配件信息失败！');
        }
    },

    // 出库
    async outStockPart(id) {
        const quantity = prompt('请输入出库数量:');
        if (!quantity || isNaN(quantity)) return;
        
        const workOrderId = prompt('请输入工单编号:');
        
        try {
            const response = await PartsAPI.outStock(id, parseInt(quantity), workOrderId);
            if (response.code === 200) {
                alert('出库成功！');
                this.loadPartsList();
            } else {
                alert(response.message || '出库失败！');
            }
        } catch (error) {
            console.error('出库失败:', error);
            alert('出库失败，请稍后重试！');
        }
    },

    // 查看配件详情
    async viewPartDetail(id) {
        try {
            const response = await PartsAPI.getById(id);
            if (response.code === 200) {
                const part = response.data;
                const modalContent = `
                    <div class="modal">
                        <div class="modal-header">
                            <h2>配件详情</h2>
                            <button class="modal-close" onclick="App.closeModal()">×</button>
                        </div>
                        <div class="modal-body">
                            <div class="form-group">
                                <label class="form-label">配件编码</label>
                                <div class="form-input" style="background-color: #f5f5f5;">${part.partCode}</div>
                            </div>
                            <div class="form-group">
                                <label class="form-label">配件名称</label>
                                <div class="form-input" style="background-color: #f5f5f5;">${part.partName}</div>
                            </div>
                            <div class="form-group">
                                <label class="form-label">规格型号</label>
                                <div class="form-input" style="background-color: #f5f5f5;">${part.specification || '无'}</div>
                            </div>
                            <div class="form-group">
                                <label class="form-label">品牌</label>
                                <div class="form-input" style="background-color: #f5f5f5;">${part.brand || '未知'}</div>
                            </div>
                            <div class="form-group">
                                <label class="form-label">单位</label>
                                <div class="form-input" style="background-color: #f5f5f5;">${part.unit}</div>
                            </div>
                            <div class="form-group">
                                <label class="form-label">单价</label>
                                <div class="form-input" style="background-color: #f5f5f5;">¥${part.unitPrice}</div>
                            </div>
                            <div class="form-group">
                                <label class="form-label">库存数量</label>
                                <div class="form-input" style="background-color: #f5f5f5;">${part.stockQuantity} ${part.unit}</div>
                            </div>
                            <div class="form-group">
                                <label class="form-label">安全库存</label>
                                <div class="form-input" style="background-color: #f5f5f5;">${part.safetyStock || 10} ${part.unit}</div>
                            </div>
                        </div>
                        <div class="modal-footer">
                            <button class="btn btn-default" onclick="App.closeModal()">关闭</button>
                        </div>
                    </div>
                `;
                this.showModal(modalContent);
            }
        } catch (error) {
            console.error('获取配件详情失败:', error);
            alert('获取配件详情失败！');
        }
    },

    // 搜索配件
    async searchParts(keyword) {
        await this.loadPartsList();
    },

    // 加载施工列表
    async loadConstructionList() {
        try {
            const params = {};
            if (this.currentTechnicianId) {
                params.technicianId = this.currentTechnicianId;
            }
            const response = await ConstructionAPI.getList(params);
            if (response.code === 200) {
                this.renderConstructionList(response.data);
            } else {
                this.showEmptyList('construction-list');
            }
        } catch (error) {
            console.error('加载施工列表失败:', error);
            this.showEmptyList('construction-list');
        }
    },

    // 更新技师信息显示
    updateTechInfo() {
        const techInfo = document.getElementById('tech-info');
        if (techInfo) {
            if (this.currentTechnicianId) {
                techInfo.innerHTML = `<strong>当前技师ID:</strong> ${this.currentTechnicianId} <span style="color:#10b981;">(已选择)</span>`;
                techInfo.classList.add('active');
            } else {
                techInfo.innerHTML = '<span style="color:#ef4444;">⚠ 未选择技师 - 请点击右上角"选择技师"按钮</span>';
                techInfo.classList.remove('active');
            }
        }
    },

    // 渲染施工列表
    renderConstructionList(constructions) {
        this.updateTechInfo();
        
        const container = document.getElementById('construction-list');
        if (!container) return;

        if (!constructions || constructions.length === 0) {
            this.showEmptyList('construction-list');
            return;
        }

        container.innerHTML = constructions.map(construction => `
            <div class="list-item" data-id="${construction.id}">
                <div class="list-item-title">工单: ${construction.workOrderNo}</div>
                <div class="list-item-info">
                    <span class="list-item-tag status-${construction.status}">${this.getStatusText(construction.status)}</span>
                    <span class="list-item-tag">技师: ${construction.technicianName || '未分配'}</span>
                </div>
                <div class="list-item-desc">项目: ${construction.projectName || '未知'} | 已用工时: ${construction.usedHours || 0}小时</div>
                <div class="list-item-actions">
                    <button class="btn btn-primary" onclick="App.viewConstructionDetail(${construction.id})">详情</button>
                    ${construction.status === 'assigned' ? `<button class="btn btn-success" onclick="App.acceptConstruction(${construction.id})">接单</button>` : ''}
                    ${construction.status === 'in_progress' ? `<button class="btn btn-success" onclick="App.recordHours(${construction.id})">记录工时</button>` : ''}
                    ${construction.status === 'in_progress' ? `<button class="btn btn-primary" onclick="App.completeConstruction(${construction.id})">完工</button>` : ''}
                </div>
            </div>
        `).join('');
    },

    // 接单
    async acceptConstruction(id) {
        try {
            const response = await ConstructionAPI.accept(id);
            if (response.code === 200) {
                alert('接单成功！');
                this.loadConstructionList();
            } else {
                alert(response.message || '接单失败！');
            }
        } catch (error) {
            console.error('接单失败:', error);
            alert('接单失败，请稍后重试！');
        }
    },

    // 记录工时
    async recordHours(id) {
        const hours = prompt('请输入工时（小时）:');
        if (!hours || isNaN(hours)) return;
        
        const description = prompt('请输入工作描述:');
        
        try {
            const response = await ConstructionAPI.recordHours(id, parseFloat(hours), description);
            if (response.code === 200) {
                alert('工时记录成功！');
                this.loadConstructionList();
            } else {
                alert(response.message || '记录失败！');
            }
        } catch (error) {
            console.error('记录工时失败:', error);
            alert('记录失败，请稍后重试！');
        }
    },

    // 完工确认
    async completeConstruction(id) {
        const remarks = prompt('请输入完工备注:');
        
        try {
            const response = await ConstructionAPI.complete(id, remarks);
            if (response.code === 200) {
                alert('完工确认成功！');
                this.loadConstructionList();
            } else {
                alert(response.message || '确认失败！');
            }
        } catch (error) {
            console.error('完工确认失败:', error);
            alert('确认失败，请稍后重试！');
        }
    },

    // 查看施工详情
    async viewConstructionDetail(id) {
        try {
            const response = await ConstructionAPI.getById(id);
            if (response.code === 200) {
                const construction = response.data;
                const modalContent = `
                    <div class="modal">
                        <div class="modal-header">
                            <h2>施工详情</h2>
                            <button class="modal-close" onclick="App.closeModal()">×</button>
                        </div>
                        <div class="modal-body">
                            <div class="form-group">
                                <label class="form-label">工单编号</label>
                                <div class="form-input" style="background-color: #f5f5f5;">${construction.workOrderNo}</div>
                            </div>
                            <div class="form-group">
                                <label class="form-label">当前状态</label>
                                <div class="form-input" style="background-color: #f5f5f5;">${this.getStatusText(construction.status)}</div>
                            </div>
                            <div class="form-group">
                                <label class="form-label">技师</label>
                                <div class="form-input" style="background-color: #f5f5f5;">${construction.technicianName || '未分配'}</div>
                            </div>
                            <div class="form-group">
                                <label class="form-label">施工项目</label>
                                <div class="form-input" style="background-color: #f5f5f5;">${construction.projectName || '未知'}</div>
                            </div>
                            <div class="form-group">
                                <label class="form-label">已用工时</label>
                                <div class="form-input" style="background-color: #f5f5f5;">${construction.usedHours || 0} 小时</div>
                            </div>
                            <div class="form-group">
                                <label class="form-label">开始时间</label>
                                <div class="form-input" style="background-color: #f5f5f5;">${construction.startTime || '未开始'}</div>
                            </div>
                            <div class="form-group">
                                <label class="form-label">结束时间</label>
                                <div class="form-input" style="background-color: #f5f5f5;">${construction.endTime || '未结束'}</div>
                            </div>
                        </div>
                        <div class="modal-footer">
                            <button class="btn btn-default" onclick="App.closeModal()">关闭</button>
                        </div>
                    </div>
                `;
                this.showModal(modalContent);
            }
        } catch (error) {
            console.error('获取施工详情失败:', error);
            alert('获取施工详情失败！');
        }
    },

    // 搜索施工
    async searchConstructions(keyword) {
        await this.loadConstructionList();
    },

    // 加载质检列表
    async loadQualityList() {
        try {
            const response = await QualityAPI.getList();
            if (response.code === 200) {
                this.renderQualityList(response.data);
            } else {
                this.showEmptyList('quality-list');
            }
        } catch (error) {
            console.error('加载质检列表失败:', error);
            this.showEmptyList('quality-list');
        }
    },

    // 渲染质检列表
    renderQualityList(qualities) {
        const container = document.getElementById('quality-list');
        if (!container) return;

        if (!qualities || qualities.length === 0) {
            this.showEmptyList('quality-list');
            return;
        }

        container.innerHTML = qualities.map(quality => `
            <div class="list-item" data-id="${quality.id}">
                <div class="list-item-title">工单: ${quality.workOrderNo}</div>
                <div class="list-item-info">
                    <span class="list-item-tag status-${quality.status}">${this.getStatusText(quality.status)}</span>
                    <span class="list-item-tag">质检结果: ${quality.qualityResult || '未质检'}</span>
                </div>
                <div class="list-item-desc">质检时间: ${quality.qualityTime || '未开始'}</div>
                <div class="list-item-actions">
                    <button class="btn btn-primary" onclick="App.viewQualityDetail(${quality.id})">详情</button>
                    ${quality.status === 'completed' ? `<button class="btn btn-success" onclick="App.submitQuality(${quality.id})">提交质检</button>` : ''}
                    ${quality.qualityResult === '合格' ? `<button class="btn btn-primary" onclick="App.deliverVehicle(${quality.id})">交车</button>` : ''}
                </div>
            </div>
        `).join('');
    },

    // 提交质检
    async submitQuality(id) {
        const result = confirm('质检结果是否合格？确定为合格，取消为不合格');
        const remarks = prompt('请输入质检备注:');
        
        try {
            const response = await QualityAPI.submit(id, [], result ? '合格' : '不合格', remarks);
            if (response.code === 200) {
                alert('质检提交成功！');
                this.loadQualityList();
            } else {
                alert(response.message || '提交失败！');
            }
        } catch (error) {
            console.error('提交质检失败:', error);
            alert('提交失败，请稍后重试！');
        }
    },

    // 交车
    async deliverVehicle(id) {
        const confirmed = confirm('确认交车？');
        if (!confirmed) return;
        
        try {
            const response = await QualityAPI.deliver(id, '已签字');
            if (response.code === 200) {
                alert('交车成功！');
                this.loadQualityList();
            } else {
                alert(response.message || '交车失败！');
            }
        } catch (error) {
            console.error('交车失败:', error);
            alert('交车失败，请稍后重试！');
        }
    },

    // 查看质检详情
    async viewQualityDetail(id) {
        try {
            const response = await QualityAPI.getById(id);
            if (response.code === 200) {
                const quality = response.data;
                const modalContent = `
                    <div class="modal">
                        <div class="modal-header">
                            <h2>质检详情</h2>
                            <button class="modal-close" onclick="App.closeModal()">×</button>
                        </div>
                        <div class="modal-body">
                            <div class="form-group">
                                <label class="form-label">工单编号</label>
                                <div class="form-input" style="background-color: #f5f5f5;">${quality.workOrderNo}</div>
                            </div>
                            <div class="form-group">
                                <label class="form-label">当前状态</label>
                                <div class="form-input" style="background-color: #f5f5f5;">${this.getStatusText(quality.status)}</div>
                            </div>
                            <div class="form-group">
                                <label class="form-label">质检结果</label>
                                <div class="form-input" style="background-color: #f5f5f5;">${quality.qualityResult || '未质检'}</div>
                            </div>
                            <div class="form-group">
                                <label class="form-label">质检时间</label>
                                <div class="form-input" style="background-color: #f5f5f5;">${quality.qualityTime || '未开始'}</div>
                            </div>
                            <div class="form-group">
                                <label class="form-label">质检备注</label>
                                <div class="form-input form-textarea" style="background-color: #f5f5f5;">${quality.remarks || '无'}</div>
                            </div>
                            <div class="form-group">
                                <label class="form-label">交车时间</label>
                                <div class="form-input" style="background-color: #f5f5f5;">${quality.deliverTime || '未交车'}</div>
                            </div>
                        </div>
                        <div class="modal-footer">
                            <button class="btn btn-default" onclick="App.closeModal()">关闭</button>
                        </div>
                    </div>
                `;
                this.showModal(modalContent);
            }
        } catch (error) {
            console.error('获取质检详情失败:', error);
            alert('获取质检详情失败！');
        }
    },

    // 搜索质检
    async searchQualities(keyword) {
        await this.loadQualityList();
    },

    // 加载结算列表
    async loadSettlementList() {
        try {
            const response = await SettlementAPI.getList();
            if (response.code === 200) {
                this.renderSettlementList(response.data);
            } else {
                this.showEmptyList('settlement-list');
            }
        } catch (error) {
            console.error('加载结算列表失败:', error);
            this.showEmptyList('settlement-list');
        }
    },

    // 渲染结算列表
    renderSettlementList(settlements) {
        const container = document.getElementById('settlement-list');
        if (!container) return;

        if (!settlements || settlements.length === 0) {
            this.showEmptyList('settlement-list');
            return;
        }

        container.innerHTML = settlements.map(settlement => `
            <div class="list-item" data-id="${settlement.id}">
                <div class="list-item-title">工单: ${settlement.workOrderNo}</div>
                <div class="list-item-info">
                    <span class="list-item-tag status-${settlement.status}">${this.getStatusText(settlement.status)}</span>
                    <span class="list-item-tag">总金额: ¥${settlement.totalAmount || 0}</span>
                </div>
                <div class="list-item-desc">工时费: ¥${settlement.laborCost || 0} | 配件费: ¥${settlement.partsCost || 0}</div>
                <div class="list-item-actions">
                    <button class="btn btn-primary" onclick="App.viewSettlementDetail(${settlement.id})">详情</button>
                    ${settlement.status === 'delivered' ? `<button class="btn btn-success" onclick="App.confirmPayment(${settlement.id})">确认收费</button>` : ''}
                    ${settlement.status === 'settled' && !settlement.invoiceNo ? `<button class="btn btn-primary" onclick="App.createInvoice(${settlement.id})">开票</button>` : ''}
                </div>
            </div>
        `).join('');
    },

    // 确认收费
    async confirmPayment(id) {
        const paymentMethod = prompt('请输入支付方式（现金/微信/支付宝/银行卡）:');
        if (!paymentMethod) return;
        
        try {
            const response = await SettlementAPI.confirm(id, paymentMethod);
            if (response.code === 200) {
                alert('收费确认成功！');
                this.loadSettlementList();
            } else {
                alert(response.message || '确认失败！');
            }
        } catch (error) {
            console.error('确认收费失败:', error);
            alert('确认失败，请稍后重试！');
        }
    },

    // 开票
    async createInvoice(id) {
        const invoiceType = prompt('请输入发票类型（增值税专用发票/增值税普通发票）:');
        const invoiceTitle = prompt('请输入发票抬头:');
        
        try {
            const response = await SettlementAPI.invoice(id, {
                invoiceType,
                invoiceTitle
            });
            if (response.code === 200) {
                alert('开票成功！');
                this.loadSettlementList();
            } else {
                alert(response.message || '开票失败！');
            }
        } catch (error) {
            console.error('开票失败:', error);
            alert('开票失败，请稍后重试！');
        }
    },

    // 查看结算详情
    async viewSettlementDetail(id) {
        try {
            const response = await SettlementAPI.getById(id);
            if (response.code === 200) {
                const settlement = response.data;
                const modalContent = `
                    <div class="modal">
                        <div class="modal-header">
                            <h2>结算详情</h2>
                            <button class="modal-close" onclick="App.closeModal()">×</button>
                        </div>
                        <div class="modal-body">
                            <div class="form-group">
                                <label class="form-label">工单编号</label>
                                <div class="form-input" style="background-color: #f5f5f5;">${settlement.workOrderNo}</div>
                            </div>
                            <div class="form-group">
                                <label class="form-label">当前状态</label>
                                <div class="form-input" style="background-color: #f5f5f5;">${this.getStatusText(settlement.status)}</div>
                            </div>
                            <div class="form-group">
                                <label class="form-label">工时费</label>
                                <div class="form-input" style="background-color: #f5f5f5;">¥${settlement.laborCost || 0}</div>
                            </div>
                            <div class="form-group">
                                <label class="form-label">配件费</label>
                                <div class="form-input" style="background-color: #f5f5f5;">¥${settlement.partsCost || 0}</div>
                            </div>
                            <div class="form-group">
                                <label class="form-label">其他费用</label>
                                <div class="form-input" style="background-color: #f5f5f5;">¥${settlement.otherCost || 0}</div>
                            </div>
                            <div class="form-group">
                                <label class="form-label">优惠金额</label>
                                <div class="form-input" style="background-color: #f5f5f5;">¥${settlement.discountAmount || 0}</div>
                            </div>
                            <div class="form-group">
                                <label class="form-label">总金额</label>
                                <div class="form-input" style="background-color: #f5f5f5; font-weight: bold; font-size: 18px;">¥${settlement.totalAmount || 0}</div>
                            </div>
                            <div class="form-group">
                                <label class="form-label">支付方式</label>
                                <div class="form-input" style="background-color: #f5f5f5;">${settlement.paymentMethod || '未支付'}</div>
                            </div>
                            <div class="form-group">
                                <label class="form-label">发票编号</label>
                                <div class="form-input" style="background-color: #f5f5f5;">${settlement.invoiceNo || '未开票'}</div>
                            </div>
                            <div class="form-group">
                                <label class="form-label">结算时间</label>
                                <div class="form-input" style="background-color: #f5f5f5;">${settlement.settlementTime || '未结算'}</div>
                            </div>
                        </div>
                        <div class="modal-footer">
                            <button class="btn btn-default" onclick="App.closeModal()">关闭</button>
                        </div>
                    </div>
                `;
                this.showModal(modalContent);
            }
        } catch (error) {
            console.error('获取结算详情失败:', error);
            alert('获取结算详情失败！');
        }
    },

    // 搜索结算
    async searchSettlements(keyword) {
        await this.loadSettlementList();
    },

    // 加载回访列表
    async loadSurveyList() {
        try {
            const response = await SurveyAPI.getList();
            if (response.code === 200) {
                this.renderSurveyList(response.data);
            } else {
                this.showEmptyList('survey-list');
            }
        } catch (error) {
            console.error('加载回访列表失败:', error);
            this.showEmptyList('survey-list');
        }
    },

    // 渲染回访列表
    renderSurveyList(surveys) {
        const container = document.getElementById('survey-list');
        if (!container) return;

        if (!surveys || surveys.length === 0) {
            this.showEmptyList('survey-list');
            return;
        }

        container.innerHTML = surveys.map(survey => `
            <div class="list-item" data-id="${survey.id}">
                <div class="list-item-title">工单: ${survey.workOrderNo}</div>
                <div class="list-item-info">
                    <span class="list-item-tag">满意度: ${survey.satisfaction || '未回访'}</span>
                    <span class="list-item-tag">评分: ${survey.score || '未评分'}/5</span>
                </div>
                <div class="list-item-desc">客户: ${survey.customerName || '未知'} | 回访时间: ${survey.surveyTime || '未回访'}</div>
                <div class="list-item-actions">
                    <button class="btn btn-primary" onclick="App.viewSurveyDetail(${survey.id})">详情</button>
                    ${!survey.surveyTime ? `<button class="btn btn-success" onclick="App.submitSurvey(${survey.id})">提交回访</button>` : ''}
                </div>
            </div>
        `).join('');
    },

    // 提交回访
    async submitSurvey(id) {
        const score = prompt('请输入服务评分（1-5分）:');
        if (!score || isNaN(score) || score < 1 || score > 5) {
            alert('请输入有效的评分（1-5分）');
            return;
        }
        
        const satisfaction = score >= 4 ? '满意' : (score >= 3 ? '一般' : '不满意');
        const comments = prompt('请输入客户评价:');
        
        try {
            const response = await SurveyAPI.submit({
                workOrderId: id,
                score: parseInt(score),
                satisfaction,
                comments
            });
            if (response.code === 200) {
                alert('回访提交成功！');
                this.loadSurveyList();
            } else {
                alert(response.message || '提交失败！');
            }
        } catch (error) {
            console.error('提交回访失败:', error);
            alert('提交失败，请稍后重试！');
        }
    },

    // 查看回访详情
    async viewSurveyDetail(id) {
        try {
            const response = await SurveyAPI.getById(id);
            if (response.code === 200) {
                const survey = response.data;
                const modalContent = `
                    <div class="modal">
                        <div class="modal-header">
                            <h2>回访详情</h2>
                            <button class="modal-close" onclick="App.closeModal()">×</button>
                        </div>
                        <div class="modal-body">
                            <div class="form-group">
                                <label class="form-label">工单编号</label>
                                <div class="form-input" style="background-color: #f5f5f5;">${survey.workOrderNo}</div>
                            </div>
                            <div class="form-group">
                                <label class="form-label">客户姓名</label>
                                <div class="form-input" style="background-color: #f5f5f5;">${survey.customerName || '未知'}</div>
                            </div>
                            <div class="form-group">
                                <label class="form-label">满意度</label>
                                <div class="form-input" style="background-color: #f5f5f5;">${survey.satisfaction || '未回访'}</div>
                            </div>
                            <div class="form-group">
                                <label class="form-label">服务评分</label>
                                <div class="form-input" style="background-color: #f5f5f5;">${survey.score || '未评分'}/5</div>
                            </div>
                            <div class="form-group">
                                <label class="form-label">客户评价</label>
                                <div class="form-input form-textarea" style="background-color: #f5f5f5;">${survey.comments || '无'}</div>
                            </div>
                            <div class="form-group">
                                <label class="form-label">回访时间</label>
                                <div class="form-input" style="background-color: #f5f5f5;">${survey.surveyTime || '未回访'}</div>
                            </div>
                            <div class="form-group">
                                <label class="form-label">回访人</label>
                                <div class="form-input" style="background-color: #f5f5f5;">${survey.surveyor || '未知'}</div>
                            </div>
                        </div>
                        <div class="modal-footer">
                            <button class="btn btn-default" onclick="App.closeModal()">关闭</button>
                        </div>
                    </div>
                `;
                this.showModal(modalContent);
            }
        } catch (error) {
            console.error('获取回访详情失败:', error);
            alert('获取回访详情失败！');
        }
    },

    // 搜索回访
    async searchSurveys(keyword) {
        await this.loadSurveyList();
    },

    // 显示空列表
    showEmptyList(containerId) {
        const container = document.getElementById(containerId);
        if (!container) return;
        
        container.innerHTML = `
            <div class="empty-state">
                <div class="empty-state-icon">📭</div>
                <div class="empty-state-text">暂无数据</div>
            </div>
        `;
    },

    // 显示模态框
    showModal(content) {
        this.modalContainer.innerHTML = content;
        this.modalContainer.classList.add('active');
    },

    // 关闭模态框
    closeModal() {
        this.modalContainer.classList.remove('active');
        this.modalContainer.innerHTML = '';
    }
};

// 页面加载完成后初始化应用
document.addEventListener('DOMContentLoaded', () => {
    App.init();
});