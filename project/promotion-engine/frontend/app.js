const API_BASE = 'http://localhost:8080';
let cart = JSON.parse(localStorage.getItem('pe_cart') || '[]');
let categories = [];
let products = [];
let currentCategory = null;
let currentView = 'shop';
let adminToken = localStorage.getItem('pe_admin_token') || null;
let lastCheckoutResult = null;

const app = document.getElementById('app');
const toast = document.getElementById('toast');

const USD_TO_INR = 82.5; // change this rate to update conversion
function formatINR(amount) {
    const inr = (Number(amount) * USD_TO_INR);
    return '₹' + inr.toFixed(2);
}

function usdWithInr(amount) {
    // Display only in INR
    return formatINR(amount);
}

function showToast(msg) {
    toast.textContent = msg;
    toast.classList.add('show');
    setTimeout(() => toast.classList.remove('show'), 2600);
}

function saveCart() {
    localStorage.setItem('pe_cart', JSON.stringify(cart));
    document.getElementById('cartBadge').textContent = cart.reduce((s, i) => s + i.quantity, 0);
}

async function api(path, options = {}) {
    const res = await fetch(API_BASE + path, {
        headers: { 'Content-Type': 'application/json' },
        ...options,
    });
    if (!res.ok) throw new Error('Request failed: ' + res.status);
    return res.json();
}

document.querySelectorAll('.nav-btn').forEach(btn => {
    btn.addEventListener('click', () => {
        document.querySelectorAll('.nav-btn').forEach(b => b.classList.remove('active'));
        btn.classList.add('active');
        currentView = btn.dataset.view;
        render();
    });
});

async function loadProducts() {
    const url = currentCategory ? `/api/products?categoryId=${currentCategory}` : '/api/products';
    products = await api(url);
    categories = await api('/api/categories');
    renderShop();
}

function render() {
    if (currentView === 'shop') renderShop();
    else if (currentView === 'cart') renderCart();
    else if (currentView === 'orders') renderOrders();
    else if (currentView === 'admin') renderAdmin();
}

function renderShop() {
    app.innerHTML = `
        <h2 class="section-title">Browse Products</h2>
        <p class="section-sub">Static catalog seeded in Product Service. Add items to your cart, then checkout to see the promotion engine evaluate offers.</p>
        <div class="categories">
            <button class="chip ${currentCategory === null ? 'active' : ''}" data-cat="">All</button>
            ${categories.map(c => `<button class="chip ${currentCategory === c.id ? 'active' : ''}" data-cat="${c.id}">${c.name}</button>`).join('')}
        </div>
        <div class="product-grid">
            ${products.map(p => `
                <div class="product-card">
                    <img src="${p.imageUrl}" alt="${p.name}" onerror="this.src='https://images.pexels.com/photos/90946/pexels-photo-90946.jpeg?auto=compress&cs=tinysrgb&w=400'">
                    <div class="product-body">
                        <div class="product-name">${p.name}</div>
                        <div class="product-cat">${p.categoryName}</div>
                        <div class="product-price">${usdWithInr(p.price)}</div>
                        <button class="btn" onclick="addToCart(${p.id})">Add to Cart</button>
                    </div>
                </div>
            `).join('')}
        </div>
    `;
    app.querySelectorAll('.chip').forEach(c => {
        c.addEventListener('click', () => {
            currentCategory = c.dataset.cat ? Number(c.dataset.cat) : null;
            loadProducts();
        });
    });
}

async function addToCart(productId) {
    const product = products.find(p => p.id === productId);
    if (!product) return;
    const existing = cart.find(i => i.productId === productId);
    if (existing) existing.quantity++;
    else cart.push({ productId, quantity: 1 });
    saveCart();
    showToast(`${product.name} added to cart`);
}

function renderCart() {
    if (cart.length === 0) {
        app.innerHTML = `<div class="empty-state"><h3>Your cart is empty</h3><p>Add products from the shop to get started.</p></div>`;
        return;
    }
    app.innerHTML = `
        <h2 class="section-title">Shopping Cart</h2>
        <p class="section-sub">Review your items and proceed to checkout. The promotion engine will automatically evaluate all applicable offers.</p>
        <div class="checkout-layout">
            <div>
                <div class="cart-list" id="cartList"></div>
                <button class="btn secondary" style="margin-top:16px;width:auto" onclick="clearCart()">Clear Cart</button>
            </div>
            <div class="summary-card">
                <h3 style="margin-bottom:14px">Checkout</h3>
                <div class="promo-section">
                    <label class="label">Coupon Codes (optional, comma separated)</label>
                    <input class="input" id="couponInput" placeholder="e.g. SAVE20" value="">
                </div>
                <div class="form-row">
                    <label class="label">Delivery Charges ($)</label>
                    <input class="input" id="deliveryInput" type="number" min="0" step="0.01" value="5.00">
                </div>
                <button class="btn success" onclick="checkout()">Proceed to Checkout</button>
            </div>
        </div>
    `;
    renderCartItems();
}

function renderCartItems() {
    const list = document.getElementById('cartList');
    if (!list) return;
    list.innerHTML = cart.map(item => {
        const p = products.find(pr => pr.id === item.productId);
        if (!p) return '';
        return `
            <div class="cart-item">
                <img src="${p.imageUrl}" alt="${p.name}" onerror="this.src='https://images.pexels.com/photos/90946/pexels-photo-90946.jpeg?auto=compress&cs=tinysrgb&w=400'">
                <div class="cart-item-info">
                    <div class="cart-item-name">${p.name}</div>
                    <div class="cart-item-price">${usdWithInr(p.price)} &middot; ${p.categoryName}</div>
                </div>
                <div class="qty-control">
                    <button class="qty-btn" onclick="changeQty(${p.id}, -1)">-</button>
                    <span>${item.quantity}</span>
                    <button class="qty-btn" onclick="changeQty(${p.id}, 1)">+</button>
                </div>
                <strong>${usdWithInr(p.price * item.quantity)}</strong>
            </div>
        `;
    }).join('');
}

function changeQty(productId, delta) {
    const item = cart.find(i => i.productId === productId);
    if (!item) return;
    item.quantity += delta;
    if (item.quantity <= 0) cart = cart.filter(i => i.productId !== productId);
    saveCart();
    renderCart();
}

function clearCart() {
    cart = [];
    saveCart();
    renderCart();
}

async function checkout() {
    if (cart.length === 0) { showToast('Cart is empty'); return; }
    const couponInput = document.getElementById('couponInput').value.trim();
    const delivery = parseFloat(document.getElementById('deliveryInput').value) || 0;
    const couponCodes = couponInput ? couponInput.split(',').map(c => c.trim().toUpperCase()).filter(Boolean) : [];

    const body = {
        items: cart.map(i => ({ productId: i.productId, quantity: i.quantity })),
        couponCodes,
        deliveryCharges: delivery,
    };

    try {
        const result = await api('/api/orders/checkout', {
            method: 'POST',
            body: JSON.stringify(body),
        });
        lastCheckoutResult = result;
        renderCheckoutResult(result);
    } catch (e) {
        showToast('Checkout failed. Is the backend running?');
    }
}

function renderCheckoutResult(result) {
    const evaluated = result.evaluatedPromotions || [];
    app.innerHTML = `
        <h2 class="section-title">Order Summary</h2>
        <p class="section-sub">The promotion engine evaluated ${evaluated.length} promotions and selected the best offer automatically.</p>
        <div class="checkout-layout">
            <div>
                <h3 style="margin-bottom:12px;font-size:17px">Promotion Evaluation</h3>
                <div>
                    ${evaluated.map(p => `
                        <div class="eval-item ${p.matched ? 'matched' : ''} ${p.selected ? 'selected' : ''}">
                            <div class="eval-head">
                                <span class="eval-name">${p.promotionName}</span>
                                <span class="eval-tag ${p.selected ? 'selected' : p.matched ? 'matched' : 'rejected'}">
                                    ${p.selected ? 'SELECTED' : p.matched ? 'MATCHED' : 'REJECTED'}
                                </span>
                            </div>
                            <div class="eval-reason">${p.matchReason || ''}</div>
                            ${p.matched ? `
                                <div class="eval-amount">
                                    Discount: ${usdWithInr(p.discountAmount)}
                                    ${p.cashbackAmount > 0 ? ` &middot; Cashback: ${usdWithInr(p.cashbackAmount)}` : ''}
                                    ${p.stackable ? ' &middot; Stackable' : ''}
                                </div>` : ''}
                        </div>
                    `).join('')}
                </div>
                <div style="margin-top:16px;padding:14px;background:white;border-radius:10px;box-shadow:var(--shadow-sm)">
                    <strong>Selection Reason</strong>
                    <p style="margin-top:6px;font-size:13px;color:var(--neutral-700)">${result.selectionReason || ''}</p>
                </div>
                <button class="btn secondary" style="margin-top:16px;width:auto" onclick="renderCart()">Back to Cart</button>
                <button class="btn" style="margin-top:16px;width:auto;margin-left:8px" onclick="placeOrder()">Confirm Order</button>
            </div>
            <div class="summary-card">
                <h3 style="margin-bottom:14px">Pricing Summary</h3>
                <div class="summary-row"><span>Cart Total</span><span>${usdWithInr(result.cartTotal)}</span></div>
                <div class="summary-row savings"><span>Discount</span><span>-${usdWithInr(result.totalDiscount)}</span></div>
                <div class="summary-row cashback"><span>Cashback Earned</span><span>${usdWithInr(result.cashbackEarned)}</span></div>
                <div class="summary-row"><span>Delivery Charges</span><span>${usdWithInr(result.deliveryCharges)}</span></div>
                <div class="summary-row total"><span>Final Payable</span><span>${usdWithInr(result.finalPayable)}</span></div>
                <div class="summary-row savings"><span>Total Savings</span><span>${usdWithInr(result.totalSavings)}</span></div>
            </div>
        </div>
    `;
}

function placeOrder() {
    cart = [];
    saveCart();
    showToast('Order placed successfully!');
    currentView = 'orders';
    document.querySelectorAll('.nav-btn').forEach(b => b.classList.remove('active'));
    document.querySelector('[data-view="orders"]').classList.add('active');
    renderOrders();
}

async function renderOrders() {
    try {
        const orders = await api('/api/orders');
        if (!orders.length) {
            app.innerHTML = `<div class="empty-state"><h3>No orders yet</h3><p>Place an order from checkout to see it here.</p></div>`;
            return;
        }
        app.innerHTML = `
            <h2 class="section-title">Order History</h2>
            <p class="section-sub">All orders are stored in the Order Service database with applied promotions.</p>
            ${orders.map(o => `
                <div class="order-card">
                    <div class="order-head">
                        <span class="order-id">Order #${o.id}</span>
                        <span class="order-date">${new Date(o.createdAt).toLocaleString()}</span>
                    </div>
                    <div class="order-amounts">
                        <span>Cart: ${usdWithInr(o.cartTotal)}</span>
                        <span>Discount: -${usdWithInr(o.totalDiscount)}</span>
                        <span>Cashback: ${usdWithInr(o.cashbackEarned)}</span>
                        <span>Delivery: ${usdWithInr(o.deliveryCharges)}</span>
                        <span><strong>Final: ${usdWithInr(o.finalPayable)}</strong></span>
                    </div>
                    ${o.selectedPromotionName ? `<p style="margin-top:8px;font-size:13px;color:var(--primary-600)"><strong>Applied:</strong> ${o.selectedPromotionName}</p>` : ''}
                </div>
            `).join('')}
        `;
    } catch (e) {
        app.innerHTML = `<div class="empty-state"><h3>Could not load orders</h3><p>Make sure the backend is running.</p></div>`;
    }
}

async function renderAdmin() {
    // Admin area: login removed. Try to fetch admin data from multiple possible backends.
    // Try API gateway first, then promotion-service default port (8085), then older ports/gateway
    const basesToTry = [API_BASE, 'http://localhost:8085', 'http://localhost:8082', 'http://localhost:8080'];
    let lastError = null;

    for (const base of basesToTry) {
        try {
            const { stats, promos } = await fetchAdminFromBase(base);
            // success: render dashboard
            renderAdminDashboard(stats, promos);
            return;
        } catch (err) {
            console.warn('Admin fetch failed for', base, err);
            lastError = { base, message: err.message || String(err) };
            // try next base
        }
    }

    // All attempts failed — show detailed error to help debugging
    app.innerHTML = `
        <div class="empty-state">
            <h3>Admin area unavailable</h3>
            <p>Could not load admin data from any known backend.</p>
            <div style="margin-top:12px;padding:12px;background:#fff;border-radius:8px;color:#444">
                <strong>Attempted endpoints</strong>
                <pre style="white-space:pre-wrap;word-break:break-word">${basesToTry.join('\n')}</pre>
                <strong>Last error</strong>
                <pre style="white-space:pre-wrap;word-break:break-word">${lastError ? lastError.base + ' -> ' + lastError.message : 'no attempts'}</pre>
                <p style="margin-top:8px">Open browser devtools Network/Console to see full failure details.</p>
            </div>
        </div>`;
    console.error('Admin fetch failed for all bases', lastError);
}

async function fetchAdminFromBase(base) {
    // Helper to call admin login and get token (if available)
    async function tryLogin() {
        try {
            const res = await fetch(base + '/api/admin/login', { method: 'POST', headers: { 'Content-Type': 'application/json' } });
            if (!res.ok) return null;
            const data = await res.json();
            return data.token || null;
        } catch (e) {
            return null;
        }
    }

    // First attempt without a token
    let statsRes = await fetch(base + '/api/admin/stats', { headers: { 'Content-Type': 'application/json' } });
    if (statsRes.status === 401 || statsRes.status === 403) {
        // try login and retry
        const token = await tryLogin();
        if (token) {
            statsRes = await fetch(base + '/api/admin/stats', { headers: { 'Content-Type': 'application/json', 'Authorization': 'Bearer ' + token } });
        }
    }
    if (!statsRes.ok) throw new Error(`stats ${statsRes.status} ${statsRes.statusText}: ${await statsRes.text()}`);
    const stats = await statsRes.json();

    let promosRes = await fetch(base + '/api/admin/promotions', { headers: { 'Content-Type': 'application/json' } });
    if (promosRes.status === 401 || promosRes.status === 403) {
        const token = await tryLogin();
        if (token) {
            promosRes = await fetch(base + '/api/admin/promotions', { headers: { 'Content-Type': 'application/json', 'Authorization': 'Bearer ' + token } });
        }
    }
    if (!promosRes.ok) throw new Error(`promos ${promosRes.status} ${promosRes.statusText}: ${await promosRes.text()}`);
    const promos = await promosRes.json();

    return { stats, promos };
}

function renderAdminDashboard(stats, promos) {
    app.innerHTML = `
        <h2 class="section-title">Admin Dashboard</h2>
        <p class="section-sub">Manage promotions and review engine statistics.</p>
        <div class="stats-grid">
            <div class="stat-card"><div class="stat-value">${stats.totalPromotions}</div><div class="stat-label">Total Promotions</div></div>
            <div class="stat-card active"><div class="stat-value">${stats.activePromotions}</div><div class="stat-label">Active</div></div>
            <div class="stat-card disabled"><div class="stat-value">${stats.disabledPromotions}</div><div class="stat-label">Disabled</div></div>
            <div class="stat-card seasonal"><div class="stat-value">${stats.seasonalPromotions}</div><div class="stat-label">Seasonal</div></div>
            <div class="stat-card coupon"><div class="stat-value">${stats.couponPromotions}</div><div class="stat-label">Coupon</div></div>
            <div class="stat-card"><div class="stat-value">${stats.autoApplyPromotions}</div><div class="stat-label">Auto Apply</div></div>
        </div>
        <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:14px">
            <h3 style="font-size:17px">All Promotions</h3>
            <button class="btn" style="width:auto" onclick="openPromoModal()">+ New Promotion</button>
        </div>
        <div class="promo-list">
            ${promos.map(p => `
                <div class="promo-card">
                    <div class="promo-card-head">
                        <div>
                            <div class="promo-card-title">${p.name}</div>
                            <div class="promo-card-desc">${p.description || ''}</div>
                        </div>
                        <span class="promo-card-type">${p.type}</span>
                    </div>
                    <div class="promo-meta">
                        <span><span class="status-dot ${p.enabled ? 'on' : 'off'}"></span>${p.enabled ? 'Enabled' : 'Disabled'}</span>
                        <span>Priority: ${p.priority}</span>
                        <span>${p.validFrom || ''} to ${p.validUntil || ''}</span>
                        <span>${p.stackable ? 'Stackable' : 'Non-stackable'}</span>
                        ${p.couponCode ? `<span>Coupon: ${p.couponCode}</span>` : ''}
                        <span>Conditions: ${p.conditions.length}</span>
                        <span>Rewards: ${p.rewards.length}</span>
                    </div>
                    <div class="promo-actions">
                        <button class="btn secondary" onclick="togglePromo(${p.id}, ${!p.enabled})">${p.enabled ? 'Disable' : 'Enable'}</button>
                        <button class="btn secondary" onclick="editPromo(${p.id})">Edit</button>
                        <button class="btn danger" onclick="deletePromo(${p.id})">Delete</button>
                    </div>
                </div>
            `).join('')}
        </div>
        <button class="btn secondary" style="margin-top:20px;width:auto" onclick="adminLogout()">Logout</button>
    `;
}

async function adminLogin() {
    const username = document.getElementById('loginUser').value;
    const password = document.getElementById('loginPass').value;

    try {
        const res = await fetch(API_BASE + '/api/admin/login', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({ username, password })
        });

        console.log("Status:", res.status);
        console.log("Headers:", [...res.headers]);

        const text = await res.text();
        console.log("Response:", text);

        const data = JSON.parse(text);

        if (data.success) {
            adminToken = data.token;
            localStorage.setItem("pe_admin_token", adminToken);
            renderAdmin();
        } else {
            alert("Invalid Login");
        }

    } catch (e) {
        console.error(e);
    }
}


function adminLogout() {
    adminToken = null;
    localStorage.removeItem('pe_admin_token');
    renderAdmin();
}

async function togglePromo(id, enable) {
    try {
        const adminBase = 'http://localhost:8085';
        const res = await fetch(`${adminBase}/api/admin/promotions/${id}/toggle?enabled=${enable}`, {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json' }
        });
        if (!res.ok) {
            const errorText = await res.text();
            console.error('Toggle failed:', res.status, errorText);
            showToast(`Toggle failed: ${res.status}`);
            return;
        }
        showToast('Promotion updated');
        renderAdmin();
    } catch (e) {
        console.error('Exception toggling promotion:', e);
        showToast(`Toggle failed: ${e.message}`);
    }
}

async function deletePromo(id) {
    if (!confirm('Delete this promotion?')) return;
    try {
        const adminBase = 'http://localhost:8085';
        const res = await fetch(`${adminBase}/api/admin/promotions/${id}`, {
            method: 'DELETE',
            headers: { 'Content-Type': 'application/json' }
        });
        if (!res.ok) {
            const errorText = await res.text();
            console.error('Delete failed:', res.status, errorText);
            showToast(`Delete failed: ${res.status}`);
            return;
        }
        showToast('Promotion deleted');
        renderAdmin();
    } catch (e) {
        console.error('Exception deleting promotion:', e);
        showToast(`Delete failed: ${e.message}`);
    }
}

async function editPromo(id) {
    try {
        const adminBase = 'http://localhost:8085';
        const res = await fetch(`${adminBase}/api/admin/promotions/${id}`, {
            headers: { 'Content-Type': 'application/json' }
        });
        if (!res.ok) {
            console.error('Fetch promotion failed:', res.status);
            showToast(`Failed to load promotion: ${res.status}`);
            return;
        }
        const p = await res.json();
        openPromoModal(p);
    } catch (e) {
        console.error('Exception editing promotion:', e);
        showToast(`Edit failed: ${e.message}`);
    }
}

function openPromoModal(p = null) {
    const overlay = document.createElement('div');
    overlay.className = 'modal-overlay show';
    overlay.innerHTML = `
        <div class="modal">
            <h2>${p ? 'Edit' : 'New'} Promotion</h2>
            <div class="form-row"><label class="label">Name</label><input class="input" id="pName" value="${p ? p.name : ''}"></div>
            <div class="form-row"><label class="label">Description</label><input class="input" id="pDesc" value="${p ? (p.description || '') : ''}"></div>
            <div class="form-grid">
                <div class="form-row"><label class="label">Type</label>
                    <select class="input" id="pType">
                        ${['AUTO','COUPON','SEASONAL'].map(t => `<option ${p && p.type === t ? 'selected' : ''}>${t}</option>`).join('')}
                    </select>
                </div>
                <div class="form-row"><label class="label">Priority</label><input class="input" id="pPriority" type="number" value="${p ? p.priority : 1}"></div>
                <div class="form-row"><label class="label">Valid From</label><input class="input" id="pFrom" type="date" value="${p && p.validFrom ? p.validFrom : ''}"></div>
                <div class="form-row"><label class="label">Valid Until</label><input class="input" id="pUntil" type="date" value="${p && p.validUntil ? p.validUntil : ''}"></div>
                <div class="form-row"><label class="label">Coupon Code</label><input class="input" id="pCoupon" value="${p ? (p.couponCode || '') : ''}"></div>
                <div class="form-row"><label class="label">Usage Limit (0 = unlimited)</label><input class="input" id="pUsage" type="number" value="${p ? p.usageLimit : 0}"></div>
            </div>
            <div class="form-grid">
                <div class="form-row"><label><input type="checkbox" id="pEnabled" ${p ? (p.enabled ? 'checked' : '') : 'checked'}> Enabled</label></div>
                <div class="form-row"><label><input type="checkbox" id="pStackable" ${p && p.stackable ? 'checked' : ''}> Stackable</label></div>
            </div>
            <div class="form-row">
                <label class="label">Conditions</label>
                <div id="condList"></div>
                <button class="add-link" onclick="addCondition()">+ Add Condition</button>
            </div>
            <div class="form-row">
                <label class="label">Rewards</label>
                <div id="rewList"></div>
                <button class="add-link" onclick="addReward()">+ Add Reward</button>
            </div>
            <div style="display:flex;gap:10px;margin-top:18px">
                <button class="btn" onclick="savePromo(${p ? p.id : 'null'})">${p ? 'Update' : 'Create'}</button>
                <button class="btn secondary" onclick="closeModal()">Cancel</button>
            </div>
        </div>
    `;
    document.body.appendChild(overlay);
    if (p) {
        (p.conditions || []).forEach(c => addCondition(c));
        (p.rewards || []).forEach(r => addReward(r));
    }
}

function closeModal() {
    document.querySelector('.modal-overlay')?.remove();
}

function addCondition(c = null) {
    const list = document.getElementById('condList');
    const row = document.createElement('div');
    row.className = 'condition-row';
    row.innerHTML = `
        <select class="input c-field">
            ${['cartTotal','itemCount','category','productName','couponCode','minQuantity'].map(f => `<option ${c && c.field === f ? 'selected' : ''}>${f}</option>`).join('')}
        </select>
        <select class="input c-op">
            ${['>','>=','<','<=','==','!=','contains','not_contains','in'].map(o => `<option ${c && c.operator === o ? 'selected' : ''}>${o}</option>`).join('')}
        </select>
        <input class="input c-val" placeholder="value" value="${c ? c.value : ''}">
    `;
    list.appendChild(row);
}

function addReward(r = null) {
    const list = document.getElementById('rewList');
    const row = document.createElement('div');
    row.className = 'reward-row';
    row.innerHTML = `
        <select class="input r-type">
            ${['PERCENTAGE_DISCOUNT','FLAT_DISCOUNT','CASHBACK','FREE_DELIVERY'].map(t => `<option ${r && r.rewardType === t ? 'selected' : ''}>${t}</option>`).join('')}
        </select>
        <input class="input r-val" type="number" placeholder="value" value="${r ? r.value : ''}">
        <input class="input r-max" type="number" placeholder="max" value="${r && r.maxDiscount ? r.maxDiscount : ''}">
    `;
    list.appendChild(row);
}

async function savePromo(id) {
    const conditions = [...document.querySelectorAll('#condList .condition-row')].map(row => ({
        field: row.querySelector('.c-field').value,
        operator: row.querySelector('.c-op').value,
        value: row.querySelector('.c-val').value,
    }));
    const rewards = [...document.querySelectorAll('#rewList .reward-row')].map(row => ({
        rewardType: row.querySelector('.r-type').value,
        value: parseFloat(row.querySelector('.r-val').value) || 0,
        maxDiscount: parseFloat(row.querySelector('.r-max').value) || null,
    }));
    const body = {
        name: document.getElementById('pName').value,
        description: document.getElementById('pDesc').value,
        type: document.getElementById('pType').value,
        priority: parseInt(document.getElementById('pPriority').value),
        validFrom: document.getElementById('pFrom').value || null,
        validUntil: document.getElementById('pUntil').value || null,
        couponCode: document.getElementById('pCoupon').value || null,
        usageLimit: parseInt(document.getElementById('pUsage').value) || 0,
        enabled: document.getElementById('pEnabled').checked,
        stackable: document.getElementById('pStackable').checked,
        autoApply: true,
        conditions,
        rewards,
    };

    try {
        // For admin operations, try promotion-service directly (port 8085) first
        const adminBase = 'http://localhost:8085';
        let res;

        if (id) {
            res = await fetch(`${adminBase}/api/admin/promotions/${id}`, {
                method: 'PUT',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(body)
            });
        } else {
            res = await fetch(`${adminBase}/api/admin/promotions`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(body)
            });
        }

        if (!res.ok) {
            const errorText = await res.text();
            console.error(`Promotion ${id ? 'update' : 'create'} failed: ${res.status} ${res.statusText}`, errorText);
            showToast(`Save failed: ${res.status} ${res.statusText}`);
            return;
        }

        await res.json();
        showToast(id ? 'Promotion updated' : 'Promotion created');
        closeModal();
        renderAdmin();
    } catch (e) {
        console.error('Exception while saving promotion:', e);
        showToast(`Save failed: ${e.message}`);
    }
}

saveCart();
loadProducts();
