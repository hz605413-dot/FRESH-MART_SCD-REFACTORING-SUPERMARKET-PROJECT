const API_URL = "/api/products";

let products = [];
let cart = [];

const productList = document.getElementById("product-list");
const searchInput = document.getElementById("search-input");
const cartItems = document.getElementById("cart-items");

const productCount = document.getElementById("product-count");
const cartCount = document.getElementById("cart-count");

const subtotalElement = document.getElementById("subtotal");
const discountElement = document.getElementById("discount");
const totalElement = document.getElementById("total");

const checkoutButton = document.getElementById("checkout-button");
const clearCartButton = document.getElementById("clear-cart-button");

const notification = document.getElementById("notification");

const money = amount =>
    "Rs. " + Number(amount).toFixed(2);

function escapeHTML(value) {
    return String(value).replace(/[&<>"']/g, character => ({
        "&": "&amp;",
        "<": "&lt;",
        ">": "&gt;",
        '"': "&quot;",
        "'": "&#039;"
    })[character]);
}

function productIcon(name) {
    const icons = {
        milk: "🥛",
        bread: "🍞",
        apples: "🍎",
        apple: "🍎",
        rice: "🍚",
        eggs: "🥚",
        banana: "🍌",
        orange: "🍊",
        potato: "🥔",
        tomato: "🍅",
        chicken: "🍗",
        water: "💧",
        sugar: "🍬",
        coffee: "☕",
        tea: "🍵"
    };

    const key = String(name).toLowerCase();

    return icons[key] || "🛍️";
}

function showNotification(message) {
    notification.textContent = message;
    notification.classList.add("show");

    setTimeout(() => {
        notification.classList.remove("show");
    }, 2200);
}

// LOAD PRODUCTS FROM SPRING BOOT

async function loadProducts() {
    productList.innerHTML =
        '<p class="loading">Loading products...</p>';

    try {
        const response = await fetch(API_URL);

        if (!response.ok) {
            throw new Error("Server returned " + response.status);
        }

        const data = await response.json();

        if (!Array.isArray(data)) {
            throw new Error("Unexpected product data format.");
        }

        products = data;

        renderProducts(products);

    } catch (error) {
        console.error("Product loading error:", error);

        productCount.textContent = "Error";

        productList.innerHTML = `
            <div class="error-message">
                <h3>Unable to load products</h3>
                <p>${escapeHTML(error.message)}</p>
                <p>Check that Spring Boot is running on port 8080.</p>
                <button class="add-btn" onclick="loadProducts()">
                    Try Again
                </button>
            </div>
        `;
    }
}

// DISPLAY PRODUCTS

function renderProducts(list) {
    productCount.textContent = list.length + " Products";

    if (list.length === 0) {
        productList.innerHTML = `
            <div class="no-results">
                No matching products found.
            </div>
        `;
        return;
    }

    productList.innerHTML = list.map((product, index) => {
        const name = escapeHTML(product.name);
        const unit = escapeHTML(product.unit);

        return `
            <article class="product-card">

                <div class="product-icon">
                    ${productIcon(product.name)}
                </div>

                <h3>${name}</h3>

                <p class="product-unit">
                    Unit: ${unit}
                </p>

                <div class="product-bottom">

                    <span class="product-price">
                        ${money(product.price)}
                    </span>

                    <button
                        class="add-btn"
                        data-product-name="${name}"
                        data-product-unit="${unit}"
                        type="button">
                        + Add
                    </button>

                </div>

            </article>
        `;
    }).join("");
}

// SEARCH PRODUCTS

searchInput.addEventListener("input", () => {
    const query = searchInput.value.trim().toLowerCase();

    const filtered = products.filter(product =>
        product.name.toLowerCase().includes(query)
    );

    renderProducts(filtered);
});

// ADD PRODUCTS TO CART
productList.addEventListener("click", event => {
    const button = event.target.closest("[data-product-name]");

    if (!button) return;

    const product = products.find(item =>
        item.name === button.dataset.productName &&
        item.unit === button.dataset.productUnit
    );

    if (product) {
        addToCart(product);
    }
});

function addToCart(product) {
    const existing = cart.find(item =>
        item.name === product.name &&
        item.unit === product.unit
    );

    if (existing) {
        existing.quantity += 1;
    } else {
        cart.push({
            name: product.name,
            unit: product.unit,
            price: Number(product.price),
            quantity: 1
        });
    }

    renderCart();
    showNotification(product.name + " added to cart!");
}

// CHANGE QUANTITY

function changeQuantity(index, change) {
    const item = cart[index];

    if (!item) return;

    item.quantity += change;

    if (item.quantity <= 0) {
        cart.splice(index, 1);
    }

    renderCart();
}

// REMOVE ITEM

function removeItem(index) {
    if (!cart[index]) return;

    cart.splice(index, 1);

    renderCart();
}

// DISPLAY CART

function renderCart() {
    const totalItems = cart.reduce(
        (sum, item) => sum + item.quantity, 0
    );

    cartCount.textContent = totalItems;

    if (cart.length === 0) {
        cartItems.innerHTML = `
            <div class="empty-cart">
                <span>🛍️</span>
                <h3>Your cart is empty</h3>
                <p>Add products to get started.</p>
            </div>
        `;
    } else {
        cartItems.innerHTML = cart.map((item, index) => `
            <div class="cart-item">

                <div class="cart-item-info">
                    <h4>${escapeHTML(item.name)}</h4>
                    <p>${money(item.price)} / ${escapeHTML(item.unit)}</p>
                </div>

                <div class="cart-item-right">

                    <div class="cart-item-price">
                        ${money(item.price * item.quantity)}
                    </div>

                    <div class="quantity-controls">

                        <button
                            type="button"
                            data-action="decrease"
                            data-index="${index}"
                            aria-label="Decrease quantity">
                            −
                        </button>

                        <span class="quantity-value">
                            ${item.quantity}
                        </span>

                        <button
                            type="button"
                            data-action="increase"
                            data-index="${index}"
                            aria-label="Increase quantity">
                            +
                        </button>

                    </div>

                    <button
                        type="button"
                        data-action="remove"
                        data-index="${index}"
                        style="border:0;background:none;color:#df5363;font-size:12px;margin-top:7px;">
                        Remove
                    </button>

                </div>

            </div>
        `).join("");
    }

    const subtotal = cart.reduce(
        (sum, item) => sum + item.price * item.quantity, 0
    );

    // Discounts will be calculated by the backend
    // when the checkout API is implemented.
    const discount = 0;

    const total = subtotal - discount;

    subtotalElement.textContent = money(subtotal);
    discountElement.textContent = money(discount);
    totalElement.textContent = money(total);

    checkoutButton.disabled = cart.length === 0;
}

// CART BUTTON EVENTS

cartItems.addEventListener("click", event => {
    const button = event.target.closest("[data-action]");

    if (!button) return;

    const index = Number(button.dataset.index);
    const action = button.dataset.action;

    if (action === "increase") {
        changeQuantity(index, 1);
    }

    if (action === "decrease") {
        changeQuantity(index, -1);
    }

    if (action === "remove") {
        removeItem(index);
    }
});

// CLEAR CART

clearCartButton.addEventListener("click", () => {
    if (cart.length === 0) {
        showNotification("Your cart is already empty.");
        return;
    }

    cart = [];
    renderCart();

    showNotification("Cart cleared successfully.");
});

// RECEIPT PREVIEW

function showReceipt() {
    if (cart.length === 0) return;

    const subtotal = cart.reduce(
        (sum, item) => sum + item.price * item.quantity, 0
    );

    const modal = document.createElement("div");

    modal.className = "receipt-modal";
    modal.id = "receipt-modal";

    modal.innerHTML = `
        <div class="receipt-content">

            <h2>🛒 FreshMart</h2>

            <p class="receipt-subtitle">
                Supermarket Receipt Preview
                <br>
                ${new Date().toLocaleString()}
            </p>

            <hr>

            ${cart.map(item => `
                <div class="receipt-line">
                    <span>
                        ${escapeHTML(item.name)}
                        × ${item.quantity}
                    </span>

                    <strong>
                        ${money(item.price * item.quantity)}
                    </strong>
                </div>
            `).join("")}

            <div class="receipt-total">
                <span>Total</span>
                <span>${money(subtotal)}</span>
            </div>

            <p class="receipt-subtitle" style="margin-top:20px;">
                Thank you for shopping with FreshMart!
                <br>
                Preview only — not a finalized server receipt.
            </p>

            <div class="receipt-actions">
                <button id="print-receipt">Print</button>
                <button id="close-receipt">Close</button>
            </div>

        </div>
    `;

    document.body.appendChild(modal);

    document.getElementById("close-receipt")
        .addEventListener("click", () => modal.remove());

    document.getElementById("print-receipt")
        .addEventListener("click", () => window.print());
}

checkoutButton.addEventListener("click", showReceipt);

// INITIALIZE APPLICATION

loadProducts();
renderCart();
