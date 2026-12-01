const API_BASE = "http://localhost:8080/api";

let products = [];
let currentUserId = localStorage.getItem("qualityguard_user_id") || "";
let currentUserEmail = localStorage.getItem("qualityguard_user_email") || "";

const $ = (id) => document.getElementById(id);

// -------------------- LOGGING --------------------

function log(message, type = "info") {
    const container = $("testLog");
    if (!container) return;

    const emptyMessage = container.querySelector(".muted");
    if (emptyMessage) emptyMessage.remove();

    const entry = document.createElement("p");
    entry.className = `log-${type}`;
    entry.textContent = `[${new Date().toLocaleTimeString()}] ${message}`;
    container.prepend(entry);
}

function clearLogs() {
    if ($("testLog")) {
        $("testLog").replaceChildren();
        log("Activity logs cleared.");
    }
}

function showMessage(id, message, isError = false) {
    const element = $(id);
    if (!element) return;

    element.textContent = message;
    element.style.color = isError ? "#dc2626" : "#15803d";
}

// -------------------- API REQUEST --------------------

async function apiRequest(endpoint, options = {}) {
    const response = await fetch(`${API_BASE}${endpoint}`, {
        ...options,
        headers: {
            "Content-Type": "application/json",
            ...(options.headers || {})
        }
    });

    const responseText = await response.text();
    let data = null;

    try {
        data = responseText ? JSON.parse(responseText) : null;
    } catch {
        data = responseText;
    }

    if (!response.ok) {
        const message =
            data?.message ||
            data?.error ||
            (typeof data === "string" ? data : `HTTP ${response.status}`);

        throw new Error(message);
    }

    return data;
}

// -------------------- USER SESSION --------------------

function saveUser(userId, email) {
    currentUserId = String(userId);
    currentUserEmail = email || "";

    localStorage.setItem("qualityguard_user_id", currentUserId);
    localStorage.setItem("qualityguard_user_email", currentUserEmail);

    if ($("cartUserId")) $("cartUserId").value = currentUserId;
    if ($("orderUserId")) $("orderUserId").value = currentUserId;
    if ($("topUser")) $("topUser").textContent = currentUserEmail || "Registered User";
}

function getUserId() {
    const inputId = $("cartUserId")?.value?.trim();

    if (inputId) {
        currentUserId = inputId;
        localStorage.setItem("qualityguard_user_id", currentUserId);
    }

    if (!currentUserId) {
        throw new Error("Register first or enter a valid User ID.");
    }

    return currentUserId;
}

// -------------------- API HEALTH --------------------

async function checkApiHealth() {
    try {
        const data = await apiRequest("/health");

        if ($("statusValue")) $("statusValue").textContent = "Online";
        if ($("apiStatusDetail")) $("apiStatusDetail").textContent = "Online";

        log(`Backend health check passed: ${data.message}`, "success");
        return true;
    } catch (error) {
        if ($("statusValue")) $("statusValue").textContent = "Offline";
        if ($("apiStatusDetail")) $("apiStatusDetail").textContent = "Offline";

        log(`Backend health check failed: ${error.message}`, "error");
        return false;
    }
}

// -------------------- AUTHENTICATION --------------------

$("registerForm")?.addEventListener("submit", async (event) => {
    event.preventDefault();

    const payload = {
        name: $("regName").value.trim(),
        email: $("regEmail").value.trim(),
        password: $("regPassword").value
    };

    try {
        const data = await apiRequest("/auth/register", {
            method: "POST",
            body: JSON.stringify(payload)
        });

        if (data.userId == null) {
            throw new Error("Registration succeeded, but the API did not return a User ID.");
        }

        saveUser(data.userId, data.email || payload.email);

        showMessage(
            "authMessage",
            `Registration successful! Your User ID is ${data.userId}`
        );

        log(`Registration successful: ${payload.email}`, "success");
        $("registerForm").reset();
    } catch (error) {
        showMessage("authMessage", error.message, true);
        log(`Registration failed: ${error.message}`, "error");
    }
});

$("loginForm")?.addEventListener("submit", async (event) => {
    event.preventDefault();

    const payload = {
        email: $("loginEmail").value.trim(),
        password: $("loginPassword").value
    };

    try {
        const data = await apiRequest("/auth/login", {
            method: "POST",
            body: JSON.stringify(payload)
        });

        currentUserEmail = payload.email;
        localStorage.setItem("qualityguard_user_email", currentUserEmail);

        if ($("topUser")) $("topUser").textContent = currentUserEmail;

        showMessage("authMessage", data?.message || "Login successful.");
        log(`Login successful: ${payload.email}`, "success");

        $("loginForm").reset();

        if (currentUserId) {
            await loadCart();
        } else {
            log("Enter your registered User ID to access your cart and orders.", "info");
        }
    } catch (error) {
        showMessage("authMessage", error.message, true);
        log(`Login failed: ${error.message}`, "error");
    }
});

// -------------------- PRODUCTS --------------------

function renderProducts(items) {
    const container = $("productList");
    if (!container) return;

    container.replaceChildren();

    if (!Array.isArray(items) || items.length === 0) {
        const empty = document.createElement("p");
        empty.className = "muted";
        empty.textContent = "No products found.";
        container.appendChild(empty);
        return;
    }

    items.forEach((product) => {
        const card = document.createElement("article");
        card.className = "product-card";

        const name = document.createElement("h3");
        name.textContent = product.name || "Unnamed Product";

        const description = document.createElement("p");
        description.textContent = product.description || "No description available.";

        const category = document.createElement("p");
        category.textContent = `Category: ${product.category || "General"}`;

        const price = document.createElement("p");
        price.textContent = `Price: INR ${product.price ?? "N/A"}`;

        const stock = document.createElement("p");
        stock.textContent = `Available stock: ${product.stock ?? "N/A"}`;

        const button = document.createElement("button");
        button.className = "btn btn-primary";
        button.textContent = "Add to Cart";
        button.addEventListener("click", () => addToCart(product.id));

        card.append(name, description, category, price, stock, button);
        container.appendChild(card);
    });

    if ($("productCount")) {
        $("productCount").textContent = String(items.length);
    }
}

async function loadProducts() {
    try {
        const data = await apiRequest("/products");

        products = Array.isArray(data) ? data : [];
        renderProducts(products);

        log(`Product list loaded. Total: ${products.length}`, "success");
    } catch (error) {
        log(`Product loading failed: ${error.message}`, "error");
    }
}

let searchTimer;

$("searchInput")?.addEventListener("input", (event) => {
    clearTimeout(searchTimer);

    const keyword = event.target.value.trim();

    searchTimer = setTimeout(async () => {
        if (!keyword) {
            renderProducts(products);
            return;
        }

        try {
            const results = await apiRequest(
                `/products/search?keyword=${encodeURIComponent(keyword)}`
            );

            renderProducts(results);
            log(`Product search completed: ${keyword}`, "success");
        } catch (error) {
            log(`Product search failed: ${error.message}`, "error");
        }
    }, 300);
});

$("productForm")?.addEventListener("submit", async (event) => {
    event.preventDefault();

    const payload = {
        name: $("productName").value.trim(),
        description: $("productDescription").value.trim(),
        price: Number($("productPrice").value),
        stock: Number($("productStock").value),
        category: $("productCategory").value.trim()
    };

    if (!payload.name || !payload.category || payload.price <= 0 ||
        payload.stock < 0 || !Number.isFinite(payload.price) ||
        !Number.isInteger(payload.stock)) {
        log("Invalid product data. Check the name, category, price and stock.", "error");
        return;
    }

    try {
        await apiRequest("/products", {
            method: "POST",
            body: JSON.stringify(payload)
        });

        log(`Product added successfully: ${payload.name}`, "success");
        $("productForm").reset();
        await loadProducts();
    } catch (error) {
        log(`Product creation failed: ${error.message}`, "error");
    }
});

// -------------------- CART --------------------

async function addToCart(productId) {
    try {
        const userId = getUserId();

        await apiRequest("/cart/add", {
            method: "POST",
            body: JSON.stringify({
                userId: Number(userId),
                productId: Number(productId),
                quantity: 1
            })
        });

        log(`Product ${productId} added to cart.`, "success");
        await loadCart();
    } catch (error) {
        log(`Add to cart failed: ${error.message}`, "error");
        alert(error.message);
    }
}

async function loadCart() {
    try {
        const userId = getUserId();
        const items = await apiRequest(`/cart/${userId}`);

        const container = $("cartList");
        if (!container) return;

        container.replaceChildren();

        if (!Array.isArray(items) || items.length === 0) {
            container.textContent = "Your cart is empty.";
            if ($("cartCount")) $("cartCount").textContent = "0";
            log("Cart is empty.", "info");
            return;
        }

        let totalQuantity = 0;

        items.forEach((item) => {
            const product = item.product || {};
            totalQuantity += Number(item.quantity || 0);

            const row = document.createElement("div");
            row.className = "cart-item";

            const details = document.createElement("span");
            details.textContent =
                `${product.name || "Product"} — Quantity: ${item.quantity} — INR ${product.price ?? "N/A"}`;

            const removeButton = document.createElement("button");
            removeButton.textContent = "Remove";
            removeButton.addEventListener("click", () => removeCartItem(item.id));

            row.append(details, removeButton);
            container.appendChild(row);
        });

        if ($("cartCount")) {
            $("cartCount").textContent = String(totalQuantity);
        }

        log("Cart loaded successfully.", "success");
    } catch (error) {
        log(`Cart loading failed: ${error.message}`, "error");
    }
}

async function removeCartItem(itemId) {
    try {
        await apiRequest(`/cart/${itemId}`, {
            method: "DELETE"
        });

        log(`Cart item ${itemId} removed.`, "success");
        await loadCart();
    } catch (error) {
        log(`Cart item removal failed: ${error.message}`, "error");
    }
}

async function checkout() {
    try {
        const userId = getUserId();

        const result = await apiRequest(`/orders/checkout/${userId}`, {
            method: "POST"
        });

        log("Checkout completed successfully.", "success");
        alert("Order placed successfully!");

        await loadCart();
        await loadOrders();

        return result;
    } catch (error) {
        log(`Checkout failed: ${error.message}`, "error");
        alert(error.message);
    }
}

// -------------------- ORDERS --------------------

async function loadOrders() {
    try {
        const userId = $("orderUserId")?.value?.trim() || getUserId();

        if (!userId) {
            throw new Error("Enter a valid User ID.");
        }

        const orders = await apiRequest(`/orders/${userId}`);
        const container = $("orderList");

        if (!container) return;

        container.replaceChildren();

        if (!Array.isArray(orders) || orders.length === 0) {
            container.textContent = "No orders found.";
            log("No order records found.", "info");
            return;
        }

        orders.forEach((order) => {
            const row = document.createElement("div");
            row.className = "order-item";

            const info = document.createElement("p");
            info.textContent =
                `Order #${order.id} | Total: INR ${order.totalAmount} | Status: ${order.status}`;

            const date = document.createElement("p");
            date.textContent = `Date: ${order.orderDate || "Not available"}`;

            row.append(info, date);
            container.appendChild(row);
        });

        log(`Order history loaded. Total: ${orders.length}`, "success");
    } catch (error) {
        log(`Order history loading failed: ${error.message}`, "error");
    }
}

// -------------------- DASHBOARD --------------------

async function refreshDashboard() {
    await checkApiHealth();
    await loadProducts();

    if (currentUserId) {
        if ($("cartUserId")) $("cartUserId").value = currentUserId;
        await loadCart();
    }

    log("Dashboard refreshed.", "success");
}

// -------------------- NAVIGATION --------------------

document.querySelectorAll(".nav-link").forEach((link) => {
    link.addEventListener("click", () => {
        document.querySelectorAll(".nav-link").forEach((item) => {
            item.classList.remove("active");
        });

        link.classList.add("active");
    });
});

// Functions used by HTML buttons.
window.loadProducts = loadProducts;
window.loadCart = loadCart;
window.loadOrders = loadOrders;
window.checkout = checkout;
window.checkApiHealth = checkApiHealth;
window.refreshDashboard = refreshDashboard;
window.clearLogs = clearLogs;

// -------------------- INITIALIZATION --------------------

document.addEventListener("DOMContentLoaded", async () => {
    if (currentUserId) {
        if ($("cartUserId")) $("cartUserId").value = currentUserId;
        if ($("orderUserId")) $("orderUserId").value = currentUserId;
    }

    if (currentUserEmail && $("topUser")) {
        $("topUser").textContent = currentUserEmail;
    }

    log("QualityGuard frontend initialized.", "success");

    await checkApiHealth();
    await loadProducts();
});
