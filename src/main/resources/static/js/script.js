
const API_URL = "/api/products";

let products = [];
let cart = [];
let selectedCategory = "All";
let orderNumber = 1;
let notificationTimer;
let deleteMode = false;

const productList = document.getElementById("product-list");
const searchInput = document.getElementById("search-input");
const cartItems = document.getElementById("cart-items");
const categoryList = document.getElementById("category-list");

const productCount = document.getElementById("product-count");
const cartCount = document.getElementById("cart-count");

const subtotalElement = document.getElementById("subtotal");
const discountElement = document.getElementById("discount");
const totalElement = document.getElementById("total");

const checkoutButton = document.getElementById("checkout-button");
const clearCartButton = document.getElementById("clear-cart-button");

const notification = document.getElementById("notification");

const selectedCategoryTitle =
    document.getElementById("selected-category-title");

const orderNumberElement = document.getElementById("order-number");
const orderDateElement = document.getElementById("order-date");

const receiptModal = document.getElementById("receipt-modal");
const receiptDetails = document.getElementById("receipt-details");

const printReceiptButton =
    document.getElementById("print-receipt-button");

const closeReceiptButton =
    document.getElementById("close-receipt-button");

// MONEY FORMAT

function money(amount) {
    return "Rs. " + Number(amount).toLocaleString("en-PK", {
        minimumFractionDigits: 2,
        maximumFractionDigits: 2
    });
}

// HTML SAFETY

function escapeHTML(value) {
    return String(value).replace(/[&<>"']/g, character => ({
        "&": "&amp;",
        "<": "&lt;",
        ">": "&gt;",
        '"': "&quot;",
        "'": "&#039;"
    })[character]);
}

// CATEGORY ICONS

function categoryIcon(category) {
    const icons = {
        "Fruits": "🍎",
        "Vegetables": "🥦",
        "Cooking Items": "🍚",
        "Clothes": "👕",
        "Shoes": "👟",
        "Cosmetics": "💄",
        "Snacks": "🍫",
        "Other Items": "🛍️",
        "Accessories": "🕶️"
    };

    return icons[category] || "🛍️";
}

// PRODUCT IMAGES

function productImage(name) {
    const images = {
        "Milk": "/Milk.jpg",
        "Bread": "/Bread.jpg",
        "Eggs": "/Eggs.jpg",
        "Apples": "/apples.jpg",
        "Bananas": "/bananas.jpg",
        "Oranges": "/oranges.jpg",
        "Mangoes": "/mangoes.jpg",
        "Potatoes": "/potatoes.jpg",
        "Tomatoes": "/tomatoes.jpg",
        "Onions": "/onions.jpg",
        "Carrots": "/carrots.jpg",
        "Rice": "/rice.jpg",
        "Cooking Oil": "/cooking oil.jpg",
        "Sugar": "/sugar.jpg",
        "Flour": "/flour.png",
        "Salt": "/salt.jpg",
        "T-Shirt": "/T-shirts.jpg",
        "Jeans": "/jeans.jpg",
        "Shirt": "/Shirts.jpg",
        "Sneakers": "/sneakers.jpg",
        "Formal Shoes": "/formal shoes.jpg",
        "Sandals": "/sandals.jpg",
        "Face Wash": "/facewash.jpg",
        "Shampoo": "/shampoo.jpg",
        "Body Lotion": "/baby lotion.jpg",
        "Lipstick": "/lipstick.jpg",
        "Chips": "/chips.webp",
        "Biscuits": "/biscuits.jpg",
        "Chocolate": "/chocolates.jpg",
        "Juice": "/juice.jpg"
    };

    return images[name] || "";
}

// NOTIFICATIONS

function showNotification(message) {
    if (!notification) return;

    notification.textContent = message;
    notification.classList.add("show");

    clearTimeout(notificationTimer);

    notificationTimer = setTimeout(() => {
        notification.classList.remove("show");
    }, 2300);
}

// INITIAL ORDER INFORMATION

function updateOrderInformation() {
    if (orderNumberElement) {
        orderNumberElement.textContent =
            "FM-" + String(orderNumber).padStart(3, "0");
    }

    if (orderDateElement) {
        orderDateElement.textContent =
            new Date().toLocaleDateString("en-PK", {
                day: "2-digit",
                month: "short",
                year: "numeric"
            });
    }
}

// LOAD PRODUCTS FROM SPRING BOOT

async function loadProducts() {
    productList.innerHTML =
        '<p class="loading">Loading products from FreshMart...</p>';

    try {
        const response = await fetch(API_URL);

        if (!response.ok) {
            throw new Error("Server returned " + response.status);
        }

        const data = await response.json();

        if (!Array.isArray(data)) {
            throw new Error("Unexpected product data format.");
        }

        products = data.map(product => ({
            ...product,
            price: Number(product.price),
            category: product.category || "Other Items"
        }));

        renderProducts();

    } catch (error) {
        console.error("Product loading error:", error);

        productCount.textContent = "Error";

        productList.innerHTML = `
            <div class="error-message">
                <h3>Unable to load products</h3>
                <p>${escapeHTML(error.message)}</p>
                <p>Check that Spring Boot is running on port 8080.</p>
                <button class="add-btn" id="retry-products">
                    Try Again
                </button>
            </div>
        `;
    }
}

// DISPLAY PRODUCTS WITH CATEGORY FILTER AND SEARCH

function renderProducts() {
    const query = searchInput.value.trim().toLowerCase();

    const filteredProducts = products.filter(product => {
        const matchesCategory =
            selectedCategory === "All" ||
            product.category === selectedCategory;

        const matchesSearch =
            product.name.toLowerCase().includes(query) ||
            product.category.toLowerCase().includes(query);

        return matchesCategory && matchesSearch;
    });

    productCount.textContent =
        filteredProducts.length + " Products";

    selectedCategoryTitle.textContent =
        selectedCategory === "All"
            ? "All Products"
            : selectedCategory;

    if (filteredProducts.length === 0) {
        productList.innerHTML = `
            <div class="no-results">
                <h3>No products found</h3>
                <p>Try another product name or category.</p>
            </div>
        `;
        return;
    }

    productList.innerHTML = filteredProducts.map(product => {
        const originalIndex = products.indexOf(product);

        return `
            <article class="product-card">

                <div class="product-image">
                    <img
                        src="${escapeHTML(product.imageUrl || productImage(product.name))}"
                        alt="${escapeHTML(product.name)}"
                        loading="lazy"
                        onerror="this.style.display='none'">
                </div>

                <span class="product-category">
                    ${escapeHTML(product.category)}
                </span>

                <h3>${escapeHTML(product.name)}</h3>

                <p class="product-unit">
                    Sold by: ${escapeHTML(product.unit)}
                </p>

                <div class="product-bottom">

                    <span class="product-price">
                        ${money(product.price)}
                    </span>

                    <button
                        class="add-btn"
                        data-product-index="${originalIndex}"
                        type="button">
                        + Add
                    </button>

                </div>

            </article>
        `;
    }).join("");
}

// CATEGORY NAVIGATION

categoryList.addEventListener("click", event => {
    const button = event.target.closest("[data-category]");

    if (!button) return;

    selectedCategory = button.dataset.category;

    categoryList.querySelectorAll(".category-btn")
        .forEach(categoryButton => {
            categoryButton.classList.toggle(
                "active",
                categoryButton === button
            );
        });

    renderProducts();
});

// PRODUCT SEARCH

searchInput.addEventListener("input", renderProducts);

// RETRY AND PRODUCT BUTTON EVENTS

productList.addEventListener("click", event => {
    if (event.target.closest("#retry-products")) {
        loadProducts();
        return;
    }

    const button = event.target.closest("[data-product-index]");

    if (!button) return;

    const index = Number(button.dataset.productIndex);
    const product = products[index];

    if (product) {
        addToCart(product);
    }
});

// ADD TO CART

function addToCart(product) {
    const existing = cart.find(item =>
        item.name === product.name &&
        item.unit === product.unit
    );

    if (existing) {
        existing.quantity += 1;
    } else {
        cart.push({
            id: product.id,
            name: product.name,
            unit: product.unit,
            category: product.category,
            price: product.price,
            quantity: 1
        });
    }

    renderCart();
    showNotification(product.name + " added to your order!");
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

    const name = cart[index].name;

    cart.splice(index, 1);

    renderCart();
    showNotification(name + " removed from order.");
}

// DISPLAY CART

function renderCart() {
    const totalItems = cart.reduce(
        (sum, item) => sum + item.quantity,
        0
    );

    cartCount.textContent = totalItems;

    if (cart.length === 0) {
        cartItems.innerHTML = `
            <div class="empty-cart">
                <span>🛍️</span>
                <h3>Your cart is empty</h3>
                <p>Browse products and add items to your order.</p>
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
                        class="remove-item-btn"
                        data-action="remove"
                        data-index="${index}">
                        Remove
                    </button>

                </div>

            </div>
        `).join("");
    }

    const subtotal = cart.reduce(
        (sum, item) => sum + item.price * item.quantity,
        0
    );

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
    } else if (action === "decrease") {
        changeQuantity(index, -1);
    } else if (action === "remove") {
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
    showNotification("Order cleared successfully.");
});

// GENERATE RECEIPT

function showReceipt() {
    if (cart.length === 0) return;

    const receiptItems = [...cart];

    const subtotal = receiptItems.reduce(
        (sum, item) => sum + item.price * item.quantity,
        0
    );

    const discount = 0;
    const total = subtotal - discount;

    const date = new Date().toLocaleString("en-PK");

    receiptDetails.innerHTML = `
        <div class="receipt-subtitle">
            Receipt No: FM-${String(orderNumber).padStart(3, "0")}
            <br>
            Date: ${escapeHTML(date)}
        </div>

        <hr>

        ${receiptItems.map(item => `
            <div class="receipt-line">
                <span>
                    ${escapeHTML(item.name)}
                    × ${item.quantity} ${escapeHTML(item.unit)}
                </span>

                <strong>
                    ${money(item.price * item.quantity)}
                </strong>
            </div>
        `).join("")}

        <hr>

        <div class="summary-row">
            <span>Subtotal</span>
            <strong>${money(subtotal)}</strong>
        </div>

        <div class="summary-row">
            <span>Discount</span>
            <strong>${money(discount)}</strong>
        </div>

        <div class="receipt-total">
            <span>Total Paid</span>
            <span>${money(total)}</span>
        </div>

        <p class="receipt-subtitle" style="margin-top: 20px;">
            Thank you for shopping with FreshMart!
        </p>
    `;

    receiptModal.hidden = false;
}

// CHECKOUT BUTTON

checkoutButton.addEventListener("click", showReceipt);

// PRINT RECEIPT

printReceiptButton.addEventListener("click", () => {
    window.print();
});

// CLOSE RECEIPT

closeReceiptButton.addEventListener("click", () => {
    receiptModal.hidden = true;

    if (cart.length > 0) {
        cart = [];
        orderNumber++;
        renderCart();
        updateOrderInformation();
        showNotification("New order is ready.");
    }
});

// CLOSE MODAL BY CLICKING OUTSIDE

receiptModal.addEventListener("click", event => {
    if (event.target === receiptModal) {
        receiptModal.hidden = true;
    }
});

// ADD PRODUCT FORM

const addProductToggle = document.getElementById("add-product-toggle");
const addProductForm = document.getElementById("add-product-form");
const addProductMessage = document.getElementById("add-product-message");
const productImageInput = document.getElementById("new-product-image");

if (addProductToggle && addProductForm) {
    addProductToggle.addEventListener("click", () => {
        const isHidden = addProductForm.hidden;
        addProductForm.hidden = !isHidden;

        addProductToggle.textContent =
            isHidden ? "− Close Form" : "+ Add Product";

        if (isHidden) {
            addProductForm.scrollIntoView({
                behavior: "smooth",
                block: "start"
            });
        }
    });

    addProductForm.addEventListener("submit", async event => {
        event.preventDefault();

        const submitButton =
            addProductForm.querySelector('button[type="submit"]');

        const formData = new FormData(addProductForm);

        if (!productImageInput.files ||
            productImageInput.files.length === 0) {
            addProductMessage.textContent =
                "Please select a product image.";
            return;
        }

        submitButton.disabled = true;
        submitButton.textContent = "Saving...";
        addProductMessage.textContent = "";

        try {
            const response = await fetch(API_URL, {
                method: "POST",
                body: formData
            });

            if (!response.ok) {
                let message = "Unable to save product.";

                try {
                    const errorData = await response.json();

                    if (errorData.message) message = errorData.message;
                    else if (errorData.detail) message = errorData.detail;
                    else if (errorData.error) message = errorData.error;

                } catch (_) {
                    message = "Server returned " + response.status;
                }

                throw new Error(message);
            }

            const savedProduct = await response.json();

            products.push({
                ...savedProduct,
                price: Number(savedProduct.price),
                category: savedProduct.category || "Other Items"
            });

            selectedCategory = savedProduct.category;

            categoryList.querySelectorAll(".category-btn")
                .forEach(button => {
                    button.classList.toggle(
                        "active",
                        button.dataset.category === selectedCategory
                    );
                });

            searchInput.value = "";
            renderProducts();

            addProductForm.reset();
            addProductForm.hidden = true;
            addProductToggle.textContent = "+ Add Product";
            addProductMessage.textContent = "";

            showNotification(savedProduct.name + " saved successfully!");

            productList.scrollIntoView({
                behavior: "smooth",
                block: "start"
            });

        } catch (error) {
            console.error("Add product error:", error);
            addProductMessage.textContent = error.message;
            showNotification("Could not save the product.");

        } finally {
            submitButton.disabled = false;
            submitButton.textContent = "Save Product";
        }
    });
}

// PREVIEW PRODUCT IMAGE

if (productImageInput) {
    productImageInput.addEventListener("change", () => {
        const file = productImageInput.files[0];
        const preview =
            document.getElementById("new-product-image-preview");

        if (!file) {
            preview.hidden = true;
            preview.removeAttribute("src");
            return;
        }

        if (!["image/jpeg", "image/png", "image/webp"].includes(file.type)) {
            productImageInput.value = "";
            preview.hidden = true;
            addProductMessage.textContent =
                "Choose a JPG, PNG, or WEBP image.";
            return;
        }

        preview.src = URL.createObjectURL(file);
        preview.hidden = false;
        addProductMessage.textContent = "";
    });
}

// INITIALIZE APPLICATION

updateOrderInformation();
renderCart();
loadProducts();
