// API 基础路径
const API_BASE = '/api';

// 工具函数
const $ = (selector) => document.querySelector(selector);
const $$ = (selector) => document.querySelectorAll(selector);

// 显示提示信息
function showToast(message, type = 'info') {
    const colors = {
        success: '#28a745',
        error: '#dc3545',
        warning: '#ffc107',
        info: '#17a2b8'
    };

    const toast = document.createElement('div');
    toast.style.cssText = `
        position: fixed;
        top: 20px;
        right: 20px;
        background: ${colors[type]};
        color: white;
        padding: 15px 25px;
        border-radius: 8px;
        z-index: 9999;
        animation: slideIn 0.3s ease;
    `;
    toast.textContent = message;
    document.body.appendChild(toast);

    setTimeout(() => {
        toast.style.animation = 'slideOut 0.3s ease';
        setTimeout(() => toast.remove(), 300);
    }, 3000);
}

// 添加 CSS 动画
const style = document.createElement('style');
style.textContent = `
    @keyframes slideIn {
        from { transform: translateX(400px); opacity: 0; }
        to { transform: translateX(0); opacity: 1; }
    }
    @keyframes slideOut {
        from { transform: translateX(0); opacity: 1; }
        to { transform: translateX(400px); opacity: 0; }
    }
`;
document.head.appendChild(style);

// Tab 切换
function switchTab(tabName) {
    $$('.tab').forEach(tab => tab.classList.remove('active'));
    $$('.tab-content').forEach(content => content.classList.remove('active'));

    event.target.classList.add('active');
    $(`#${tabName}-tab`).classList.add('active');

    // 加载对应数据
    if (tabName === 'task') loadTasks();
    if (tabName === 'buyer') loadBuyers();
    if (tabName === 'payment') loadPayments();
}

// ==================== 抢购任务相关 ====================

// 加载购买人列表（用于复选框）
async function loadBuyerCheckboxes() {
    try {
        const res = await fetch(`${API_BASE}/buyers`);
        const data = await res.json();

        const container = $('#buyerCheckboxes');
        if (data.code === 200 && data.data && data.data.length > 0) {
            container.innerHTML = data.data.map(buyer => `
                <label class="checkbox-item">
                    <input type="checkbox" name="buyerIds" value="${buyer.id}">
                    ${buyer.name} (${buyer.idNumber ? buyer.idNumber.substring(0, 6) + '****' : '无证件'})
                </label>
            `).join('');
        } else {
            container.innerHTML = '<p style="color: #999; font-size: 13px;">暂无购买人，请先在"购买人管理"中添加</p>';
        }
    } catch (error) {
        console.error('加载购买人失败:', error);
    }
}

// 创建任务表单提交
$('#taskForm').addEventListener('submit', async (e) => {
    e.preventDefault();

    const formData = new FormData(e.target);
    const buyerCheckboxes = $$('input[name="buyerIds"]:checked');

    const taskData = {
        taskName: formData.get('taskName'),
        taskType: formData.get('taskType'),
        targetUrl: formData.get('targetUrl'),
        grabTime: formData.get('grabTime'),
        itemId: formData.get('itemId') || null,
        quantity: parseInt(formData.get('quantity')) || 1,
        maxPrice: parseFloat(formData.get('maxPrice')) || null,
        buyerIds: Array.from(buyerCheckboxes).map(cb => parseInt(cb.value)),
        retryCount: parseInt(formData.get('retryCount')) || 3,
        requestInterval: parseInt(formData.get('requestInterval')) || 500,
        configParams: null
    };

    try {
        const res = await fetch(`${API_BASE}/grab-tasks`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(taskData)
        });

        const result = await res.json();
        if (result.code === 200) {
            showToast('任务创建成功！', 'success');
            e.target.reset();
            loadTasks();
            loadBuyerCheckboxes();
        } else {
            showToast(`创建失败：${result.message}`, 'error');
        }
    } catch (error) {
        showToast(`网络错误：${error.message}`, 'error');
    }
});

// 立即执行抢购
async function executeImmediate() {
    const formData = new FormData($('#taskForm'));
    const buyerCheckboxes = $$('input[name="buyerIds"]:checked');

    const taskData = {
        taskName: formData.get('taskName') || '立即抢购',
        taskType: formData.get('taskType'),
        targetUrl: formData.get('targetUrl'),
        grabTime: new Date().toISOString().replace('Z', '').slice(0, 16),
        itemId: formData.get('itemId') || null,
        quantity: parseInt(formData.get('quantity')) || 1,
        maxPrice: parseFloat(formData.get('maxPrice')) || null,
        buyerIds: Array.from(buyerCheckboxes).map(cb => parseInt(cb.value)),
        retryCount: parseInt(formData.get('retryCount')) || 3,
        requestInterval: parseInt(formData.get('requestInterval')) || 500
    };

    const logArea = $('#resultLog');
    logArea.style.display = 'block';
    logArea.innerHTML = '正在执行抢购...\n';

    try {
        const res = await fetch(`${API_BASE}/grab-tasks/execute`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(taskData)
        });

        const result = await res.json();
        if (result.code === 200) {
            logArea.innerHTML += result.data || '执行完成\n';
            showToast('执行完成！', 'success');
        } else {
            logArea.innerHTML += `执行失败：${result.message}\n`;
            showToast('执行失败', 'error');
        }
    } catch (error) {
        logArea.innerHTML += `网络错误：${error.message}\n`;
        showToast('网络错误', 'error');
    }
}

// 加载任务列表
async function loadTasks() {
    try {
        const res = await fetch(`${API_BASE}/grab-tasks`);
        const data = await res.json();

        const container = $('#taskList');
        if (data.code === 200 && data.data && data.data.length > 0) {
            container.innerHTML = data.data.map(task => `
                <div class="task-item">
                    <div class="task-item-header">
                        <span class="task-item-title">${escapeHtml(task.taskName)}</span>
                        <span class="task-item-status status-${task.statusDesc.toLowerCase()}">${task.statusDesc}</span>
                    </div>
                    <div class="task-item-info">类型：${getTaskTypeDesc(task.taskType)}</div>
                    <div class="task-item-info">URL：${escapeHtml(task.targetUrl)}</div>
                    <div class="task-item-info">抢购时间：${task.grabTime ? formatDateTime(task.grabTime) : '立即'}</div>
                    <div class="task-item-info">数量：${task.quantity || 1}${task.resultMessage ? ' | 结果：' + escapeHtml(task.resultMessage) : ''}</div>
                    <div class="task-item-actions">
                        ${task.status === 0 || task.status === 2 ? `<button class="btn btn-success btn-sm" onclick="startTask(${task.id})">启动</button>` : ''}
                        ${task.status === 1 ? `<button class="btn btn-warning btn-sm" onclick="pauseTask(${task.id})">暂停</button>` : ''}
                        ${task.status === 2 ? `<button class="btn btn-success btn-sm" onclick="resumeTask(${task.id})">恢复</button>` : ''}
                        ${task.status === 0 || task.status === 2 ? `<button class="btn btn-danger btn-sm" onclick="cancelTask(${task.id})">取消</button>` : ''}
                        <button class="btn btn-primary btn-sm" onclick="viewTask(${task.id})">详情</button>
                        <button class="btn btn-danger btn-sm" onclick="deleteTask(${task.id})">删除</button>
                    </div>
                </div>
            `).join('');
        } else {
            container.innerHTML = '<p style="text-align: center; color: #999;">暂无任务，请创建一个新任务</p>';
        }
    } catch (error) {
        console.error('加载任务列表失败:', error);
        $('#taskList').innerHTML = '<p style="text-align: center; color: #dc3545;">加载失败</p>';
    }
}

// 启动任务
async function startTask(id) {
    if (!confirm('确定要启动这个任务吗？')) return;

    try {
        const res = await fetch(`${API_BASE}/grab-tasks/${id}/start`, { method: 'POST' });
        const data = await res.json();
        if (data.code === 200) {
            showToast('任务已启动', 'success');
            loadTasks();
        } else {
            showToast(`启动失败：${data.message}`, 'error');
        }
    } catch (error) {
        showToast(`网络错误：${error.message}`, 'error');
    }
}

// 暂停任务
async function pauseTask(id) {
    try {
        const res = await fetch(`${API_BASE}/grab-tasks/${id}/pause`, { method: 'POST' });
        const data = await res.json();
        if (data.code === 200) {
            showToast('任务已暂停', 'success');
            loadTasks();
        } else {
            showToast(`暂停失败：${data.message}`, 'error');
        }
    } catch (error) {
        showToast(`网络错误：${error.message}`, 'error');
    }
}

// 恢复任务
async function resumeTask(id) {
    try {
        const res = await fetch(`${API_BASE}/grab-tasks/${id}/resume`, { method: 'POST' });
        const data = await res.json();
        if (data.code === 200) {
            showToast('任务已恢复', 'success');
            loadTasks();
        } else {
            showToast(`恢复失败：${data.message}`, 'error');
        }
    } catch (error) {
        showToast(`网络错误：${error.message}`, 'error');
    }
}

// 取消任务
async function cancelTask(id) {
    if (!confirm('确定要取消这个任务吗？')) return;

    try {
        const res = await fetch(`${API_BASE}/grab-tasks/${id}/cancel`, { method: 'POST' });
        const data = await res.json();
        if (data.code === 200) {
            showToast('任务已取消', 'success');
            loadTasks();
        } else {
            showToast(`取消失败：${data.message}`, 'error');
        }
    } catch (error) {
        showToast(`网络错误：${error.message}`, 'error');
    }
}

// 删除任务
async function deleteTask(id) {
    if (!confirm('确定要删除这个任务吗？此操作不可恢复！')) return;

    try {
        const res = await fetch(`${API_BASE}/grab-tasks/${id}`, { method: 'DELETE' });
        const data = await res.json();
        if (data.code === 200) {
            showToast('任务已删除', 'success');
            loadTasks();
        } else {
            showToast(`删除失败：${data.message}`, 'error');
        }
    } catch (error) {
        showToast(`网络错误：${error.message}`, 'error');
    }
}

// 查看任务详情
async function viewTask(id) {
    try {
        const res = await fetch(`${API_BASE}/grab-tasks/${id}`);
        const data = await res.json();

        if (data.code === 200) {
            const task = data.data;
            const content = $('#taskModalContent');
            content.innerHTML = `
                <p><strong>任务名称：</strong>${escapeHtml(task.taskName)}</p>
                <p><strong>任务类型：</strong>${getTaskTypeDesc(task.taskType)}</p>
                <p><strong>目标 URL：</strong><a href="${escapeHtml(task.targetUrl)}" target="_blank">${escapeHtml(task.targetUrl)}</a></p>
                <p><strong>抢购时间：</strong>${task.grabTime ? formatDateTime(task.grabTime) : '立即'}</p>
                <p><strong>状态：</strong><span class="task-item-status status-${task.statusDesc.toLowerCase()}">${task.statusDesc}</span></p>
                <p><strong>购买数量：</strong>${task.quantity || 1}</p>
                ${task.maxPrice ? `<p><strong>最高限价：</strong>¥${task.maxPrice}</p>` : ''}
                ${task.buyers && task.buyers.length > 0 ? `
                    <p><strong>购买人：</strong></p>
                    <ul>
                        ${task.buyers.map(b => `<li>${escapeHtml(b.name)} - ${escapeHtml(b.idNumber || '无')}</li>`).join('')}
                    </ul>
                ` : ''}
                <p><strong>结果信息：</strong>${task.resultMessage || '无'}</p>
                <p><strong>创建时间：</strong>${formatDateTime(task.createTime)}</p>
                <p><strong>更新时间：</strong>${formatDateTime(task.updateTime)}</p>
            `;
            $('#taskModal').classList.add('show');
        }
    } catch (error) {
        showToast(`加载详情失败：${error.message}`, 'error');
    }
}

// ==================== 购买人管理相关 ====================

// 购买人表单提交
$('#buyerForm').addEventListener('submit', async (e) => {
    e.preventDefault();

    const formData = new FormData(e.target);
    const buyerData = {
        name: formData.get('name'),
        idType: formData.get('idType'),
        idNumber: formData.get('idNumber'),
        phone: formData.get('phone')
    };

    try {
        const res = await fetch(`${API_BASE}/buyers`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(buyerData)
        });

        const result = await res.json();
        if (result.code === 200) {
            showToast('购买人添加成功！', 'success');
            e.target.reset();
            loadBuyers();
        } else {
            showToast(`添加失败：${result.message}`, 'error');
        }
    } catch (error) {
        showToast(`网络错误：${error.message}`, 'error');
    }
});

// 加载购买人列表
async function loadBuyers() {
    try {
        const res = await fetch(`${API_BASE}/buyers`);
        const data = await res.json();

        const container = $('#buyerList');
        if (data.code === 200 && data.data && data.data.length > 0) {
            container.innerHTML = data.data.map(buyer => `
                <div class="task-item">
                    <div class="task-item-header">
                        <span class="task-item-title">${escapeHtml(buyer.name)}</span>
                        <span class="task-item-status" style="background: #17a2b8;">${getIdTypeDesc(buyer.idType)}</span>
                    </div>
                    <div class="task-item-info">证件号：${buyer.idNumber ? buyer.idNumber.replace(/(\d{6})\d{8}(\w+)/, '$1********$2') : '未设置'}</div>
                    <div class="task-item-info">手机号：${buyer.phone ? buyer.phone.replace(/(\d{3})\d{4}(\d{4})/, '$1****$2') : '未设置'}</div>
                    <div class="task-item-actions">
                        <button class="btn btn-danger btn-sm" onclick="deleteBuyer(${buyer.id})">删除</button>
                    </div>
                </div>
            `).join('');
        } else {
            container.innerHTML = '<p style="text-align: center; color: #999;">暂无购买人</p>';
        }
    } catch (error) {
        console.error('加载购买人列表失败:', error);
        $('#buyerList').innerHTML = '<p style="text-align: center; color: #dc3545;">加载失败</p>';
    }
}

// 删除购买人
async function deleteBuyer(id) {
    if (!confirm('确定要删除这个购买人吗？')) return;

    try {
        const res = await fetch(`${API_BASE}/buyers/${id}`, { method: 'DELETE' });
        const data = await res.json();
        if (data.code === 200) {
            showToast('购买人已删除', 'success');
            loadBuyers();
        } else {
            showToast(`删除失败：${data.message}`, 'error');
        }
    } catch (error) {
        showToast(`网络错误：${error.message}`, 'error');
    }
}

// ==================== 支付账户管理相关 ====================

// 支付账户表单提交
$('#paymentForm').addEventListener('submit', async (e) => {
    e.preventDefault();

    const formData = new FormData(e.target);
    const paymentData = {
        paymentType: formData.get('paymentType'),
        account: formData.get('account'),
        password: formData.get('password'),
        isDefault: formData.get('isDefault') ? 1 : 0
    };

    try {
        const res = await fetch(`${API_BASE}/payments`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(paymentData)
        });

        const result = await res.json();
        if (result.code === 200) {
            showToast('支付账户添加成功！', 'success');
            e.target.reset();
            loadPayments();
        } else {
            showToast(`添加失败：${result.message}`, 'error');
        }
    } catch (error) {
        showToast(`网络错误：${error.message}`, 'error');
    }
});

// 加载支付账户列表
async function loadPayments() {
    try {
        const res = await fetch(`${API_BASE}/payments`);
        const data = await res.json();

        const container = $('#paymentList');
        if (data.code === 200 && data.data && data.data.length > 0) {
            container.innerHTML = data.data.map(payment => `
                <div class="task-item">
                    <div class="task-item-header">
                        <span class="task-item-title">${escapeHtml(payment.account)}</span>
                        <span class="task-item-status" style="background: #28a745;">${getPaymentTypeDesc(payment.paymentType)}</span>
                    </div>
                    <div class="task-item-info">密码：${payment.password}</div>
                    ${payment.isDefault ? '<div class="task-item-info"><span style="color: #ffc107;">★ 默认支付方式</span></div>' : ''}
                    <div class="task-item-actions">
                        <button class="btn btn-danger btn-sm" onclick="deletePayment(${payment.id})">删除</button>
                    </div>
                </div>
            `).join('');
        } else {
            container.innerHTML = '<p style="text-align: center; color: #999;">暂无支付账户</p>';
        }
    } catch (error) {
        console.error('加载支付账户列表失败:', error);
        $('#paymentList').innerHTML = '<p style="text-align: center; color: #dc3545;">加载失败</p>';
    }
}

// 删除支付账户
async function deletePayment(id) {
    if (!confirm('确定要删除这个支付账户吗？')) return;

    try {
        const res = await fetch(`${API_BASE}/payments/${id}`, { method: 'DELETE' });
        const data = await res.json();
        if (data.code === 200) {
            showToast('支付账户已删除', 'success');
            loadPayments();
        } else {
            showToast(`删除失败：${data.message}`, 'error');
        }
    } catch (error) {
        showToast(`网络错误：${error.message}`, 'error');
    }
}

// ==================== 工具函数 ====================

// HTML 转义
function escapeHtml(str) {
    if (!str) return '';
    const div = document.createElement('div');
    div.textContent = str;
    return div.innerHTML;
}

// 格式化日期时间
function formatDateTime(dateStr) {
    if (!dateStr) return '-';
    const date = new Date(dateStr);
    return date.toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
    });
}

// 获取任务类型描述
function getTaskTypeDesc(type) {
    const types = {
        concert: '演唱会门票',
        train: '火车票',
        product: '商品抢购',
        movie: '电影票',
        general: '通用类型'
    };
    return types[type] || type;
}

// 获取证件类型描述
function getIdTypeDesc(type) {
    const types = {
        ID_CARD: '身份证',
        PASSPORT: '护照',
        OTHER: '其他'
    };
    return types[type] || type;
}

// 获取支付类型描述
function getPaymentTypeDesc(type) {
    const types = {
        ALIPAY: '支付宝',
        WECHAT: '微信',
        BANK: '银行卡'
    };
    return types[type] || type;
}

// 关闭模态框
function closeModal(modalId) {
    $(`#${modalId}`).classList.remove('show');
}

// 点击模态框外部关闭
$$('.modal').forEach(modal => {
    modal.addEventListener('click', (e) => {
        if (e.target === modal) {
            modal.classList.remove('show');
        }
    });
});

// 页面加载时初始化
document.addEventListener('DOMContentLoaded', () => {
    loadBuyerCheckboxes();
    loadTasks();

    // 设置最小抢购时间为当前时间
    const now = new Date();
    now.setMinutes(now.getMinutes() - now.getTimezoneOffset());
    $('#grabTime').min = now.toISOString().slice(0, 16);
});
