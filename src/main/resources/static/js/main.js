// Shopping Cart Management (using localStorage)
let cart = JSON.parse(localStorage.getItem('cart')) || [];

// Add to cart function
function addToCart(button) {
    const productId = button.getAttribute('data-product-id');
    
    // Find product in cart
    const existingProduct = cart.find(item => item.id === productId);
    
    if (existingProduct) {
        existingProduct.quantity += 1;
    } else {
        cart.push({
            id: productId,
            quantity: 1
        });
    }
    
    // Save to localStorage
    localStorage.setItem('cart', JSON.stringify(cart));
    
    // Show feedback
    button.textContent = 'Added to Cart!';
    button.style.background = '#27ae60';
    
    setTimeout(() => {
        button.textContent = 'Add to Cart';
        button.style.background = '';
    }, 1500);
    
    updateCartCount();
}

// Update cart count in navbar
function updateCartCount() {
    const totalItems = cart.reduce((sum, item) => sum + item.quantity, 0);
    const cartCountElement = document.getElementById('cartCount');
    if (cartCountElement) {
        cartCountElement.textContent = totalItems;
    }
}

// Load cart items on cart page
function loadCartItems() {
    const cartItemsContainer = document.getElementById('cartItems');
    if (!cartItemsContainer) return;
    
    if (cart.length === 0) {
        cartItemsContainer.innerHTML = '<p class="empty-cart">Your cart is empty</p>';
        return;
    }
    
    // In a real app, fetch product details from server
    cartItemsContainer.innerHTML = '<p>Cart items would be displayed here</p>';
    
    updateCartSummary();
}

// Update cart summary
function updateCartSummary() {
    // Mock calculation
    const subtotal = cart.length * 999.99;
    const tax = subtotal * 0.08;
    const shipping = 9.99;
    const total = subtotal + tax + shipping;
    
    document.getElementById('subtotal').textContent = '$' + subtotal.toFixed(2);
    document.getElementById('tax').textContent = '$' + tax.toFixed(2);
    document.getElementById('total').textContent = '$' + total.toFixed(2);
}

// Checkout function
function checkout() {
    if (cart.length === 0) {
        alert('Your cart is empty');
        return;
    }
    
    // Check if user is logged in
    const userId = sessionStorage.getItem('userId');
    if (!userId) {
        window.location.href = '/login';
        return;
    }
    
    // Redirect to checkout page
    window.location.href = '/checkout';
}

// Initialize on page load
document.addEventListener('DOMContentLoaded', function() {
    updateCartCount();
    
    // Load cart items if on cart page
    if (document.getElementById('cartItems')) {
        loadCartItems();
    }
    
    // Simulate user session (in real app, this would be from server)
    const urlParams = new URLSearchParams(window.location.search);
    if (urlParams.get('loggedIn') === 'true') {
        sessionStorage.setItem('userId', '1');
        sessionStorage.setItem('userName', 'John Doe');
    }
});

// Search functionality
function searchProducts(event) {
    event.preventDefault();
    const searchTerm = document.querySelector('input[name="q"]').value;
    window.location.href = `/search?q=${encodeURIComponent(searchTerm)}`;
}

// Filter products by category
function filterByCategory(category) {
    window.location.href = `/products?category=${encodeURIComponent(category)}`;
}

// Quantity controls
function updateQuantity(button, change) {
    const input = button.parentElement.querySelector('input[type="number"]');
    let value = parseInt(input.value) + change;
    if (value < 1) value = 1;
    input.value = value;
}

// Remove from cart
function removeFromCart(productId) {
    cart = cart.filter(item => item.id !== productId);
    localStorage.setItem('cart', JSON.stringify(cart));
    loadCartItems();
    updateCartCount();
}

// Clear cart
function clearCart() {
    if (confirm('Are you sure you want to clear your cart?')) {
        cart = [];
        localStorage.setItem('cart', JSON.stringify(cart));
        loadCartItems();
        updateCartCount();
    }
}

console.log('TechStore loaded successfully');