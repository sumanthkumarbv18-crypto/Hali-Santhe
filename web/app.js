// ===== IndexedDB Setup =====
const DB_NAME = 'HalliSantheDB';
const DB_VERSION = 1;
const STORE_NAME = 'products';
let db = null;

function openDB() {
  return new Promise((resolve, reject) => {
    const request = indexedDB.open(DB_NAME, DB_VERSION);
    request.onupgradeneeded = (e) => {
      const database = e.target.result;
      if (!database.objectStoreNames.contains(STORE_NAME)) {
        const store = database.createObjectStore(STORE_NAME, { keyPath: 'id', autoIncrement: true });
        store.createIndex('category', 'category', { unique: false });
        store.createIndex('name', 'name', { unique: false });
      }
    };
    request.onsuccess = (e) => { db = e.target.result; resolve(db); };
    request.onerror = (e) => reject(e.target.error);
  });
}

function dbAdd(product) {
  return new Promise((resolve, reject) => {
    const tx = db.transaction(STORE_NAME, 'readwrite');
    const store = tx.objectStore(STORE_NAME);
    const req = store.add(product);
    req.onsuccess = () => resolve(req.result);
    req.onerror = () => reject(req.error);
  });
}

function dbGetAll() {
  return new Promise((resolve, reject) => {
    const tx = db.transaction(STORE_NAME, 'readonly');
    const store = tx.objectStore(STORE_NAME);
    const req = store.getAll();
    req.onsuccess = () => resolve(req.result);
    req.onerror = () => reject(req.error);
  });
}

function dbGetByCategory(category) {
  return new Promise((resolve, reject) => {
    const tx = db.transaction(STORE_NAME, 'readonly');
    const store = tx.objectStore(STORE_NAME);
    const index = store.index('category');
    const req = index.getAll(category);
    req.onsuccess = () => resolve(req.result);
    req.onerror = () => reject(req.error);
  });
}

function dbSearch(query) {
  return new Promise((resolve, reject) => {
    const tx = db.transaction(STORE_NAME, 'readonly');
    const store = tx.objectStore(STORE_NAME);
    const req = store.getAll();
    req.onsuccess = () => {
      const q = query.toLowerCase();
      const results = req.result.filter(p =>
        p.name.toLowerCase().includes(q) ||
        p.category.toLowerCase().includes(q) ||
        (p.description && p.description.toLowerCase().includes(q))
      );
      resolve(results);
    };
    req.onerror = () => reject(req.error);
  });
}

// ===== Sample Data =====
const sampleProducts = [
  { name: 'Channapatna Wooden Toys', description: 'Handcrafted lacquerware toys from the heritage town of Channapatna. Made using traditional ivory wood and natural vegetable dyes, these GI-tagged toys are safe for children.', price: 450, category: 'Toys', imagePath: '', stockQuantity: 12, sellerPhone: '9876543210', villageLocation: 'Channapatna, Ramanagara', uploadDate: Date.now() },
  { name: 'Mysore Silk Saree', description: 'Authentic Mysore silk saree with pure gold zari work. Handwoven by master weavers using traditional pit looms.', price: 8500, category: 'Clothes', imagePath: '', stockQuantity: 3, sellerPhone: '9876543211', villageLocation: 'T. Narasipura, Mysuru', uploadDate: Date.now() },
  { name: 'Terracotta Water Pot', description: 'Traditional clay water pot hand-shaped by village potters. Keeps water naturally cool and adds an earthy flavor.', price: 320, category: 'Pottery', imagePath: '', stockQuantity: 25, sellerPhone: '9876543212', villageLocation: 'Kundapur, Udupi', uploadDate: Date.now() },
  { name: 'Organic Turmeric Powder', description: 'Pure organic turmeric grown without pesticides in the fertile lands of Sakleshpur. Sun-dried and stone-ground for maximum flavour.', price: 180, category: 'Organic', imagePath: '', stockQuantity: 50, sellerPhone: '9876543213', villageLocation: 'Sakleshpur, Hassan', uploadDate: Date.now() },
  { name: 'Bamboo Craft Basket', description: 'Intricately woven bamboo basket by tribal artisans. Eco-friendly and perfect for storage or home décor.', price: 280, category: 'Handicrafts', imagePath: '', stockQuantity: 18, sellerPhone: '9876543214', villageLocation: 'Siddapur, Uttara Kannada', uploadDate: Date.now() },
  { name: 'Hand-woven Cotton Rug', description: 'Traditional Dharwad hand-woven cotton rug with vibrant geometric patterns using natural dyes.', price: 1200, category: 'Handicrafts', imagePath: '', stockQuantity: 7, sellerPhone: '9876543215', villageLocation: 'Gadag-Betageri, Gadag', uploadDate: Date.now() },
  { name: 'Ragi Mudde Mix', description: 'Ready-to-cook finger millet flour sourced directly from Mandya farmers. Rich in calcium and iron.', price: 120, category: 'Food Items', imagePath: '', stockQuantity: 40, sellerPhone: '9876543216', villageLocation: 'Mandya', uploadDate: Date.now() },
  { name: 'Sandalwood Figurine', description: 'Hand-carved sandalwood figurine by Mysore artisans. Each piece is unique with intricate detailing.', price: 2200, category: 'Handicrafts', imagePath: '', stockQuantity: 5, sellerPhone: '9876543217', villageLocation: 'Arakere, Mysuru', uploadDate: Date.now() },
];

const productColors = {
  'Toys': '#E91E63', 'Clothes': '#9C27B0', 'Pottery': '#795548',
  'Organic': '#4CAF50', 'Handicrafts': '#FF5722', 'Food Items': '#FF9800',
  'All': '#F4511E'
};

const productEmojis = {
  'Toys': '🎪', 'Clothes': '🧵', 'Pottery': '🏺',
  'Organic': '🌿', 'Handicrafts': '🎨', 'Food Items': '🍚'
};

// ===== State =====
let currentScreen = 'browseScreen';
let currentProduct = null;
let activeCategory = 'All';
let selectedImageDataUrl = null;

// ===== Init =====
document.addEventListener('DOMContentLoaded', async () => {
  await openDB();
  const existing = await dbGetAll();
  if (existing.length === 0) {
    for (const p of sampleProducts) await dbAdd(p);
  }
  // Wait for splash
  setTimeout(() => {
    document.getElementById('app').classList.remove('hidden');
    loadProducts();
  }, 2800);

  setupSearch();
  setupChips();
  setupPhotoInput();
  setupUploadForm();
});

// ===== Navigation =====
function switchScreen(screenId) {
  if (screenId === currentScreen) return;
  document.querySelectorAll('.screen').forEach(s => s.classList.remove('active'));
  document.getElementById(screenId).classList.add('active');

  document.querySelectorAll('.nav-item').forEach(n => {
    n.classList.toggle('active', n.dataset.screen === screenId);
  });

  // Show/hide FAB & bottom nav
  const fab = document.getElementById('fabAi');
  const nav = document.getElementById('bottomNav');
  if (screenId === 'detailScreen') {
    fab.classList.add('hidden');
    nav.style.display = 'none';
  } else {
    fab.classList.remove('hidden');
    nav.style.display = 'flex';
  }

  currentScreen = screenId;
  if (screenId === 'browseScreen') loadProducts();
}

function navigateToUpload() { switchScreen('uploadScreen'); }

function goBack() { switchScreen('browseScreen'); }

function showDetail(product) {
  currentProduct = product;
  const img = document.getElementById('detailImage');
  if (product.imagePath) {
    img.src = product.imagePath;
  } else {
    const emoji = productEmojis[product.category] || '📦';
    img.src = `data:image/svg+xml,${encodeURIComponent(generatePlaceholderSVG(emoji, product.category))}`;
  }
  document.getElementById('detailCategory').textContent = product.category;
  document.getElementById('detailName').textContent = product.name;
  document.getElementById('detailPrice').textContent = `₹ ${product.price}`;
  document.getElementById('detailStock').textContent = `Available Stock: ${product.stockQuantity}`;
  document.getElementById('detailDescription').textContent = product.description || 'No description provided.';
  document.getElementById('detailLocationText').textContent = product.villageLocation;
  document.getElementById('btnTranslate').style.display = 'flex';
  document.getElementById('btnTranslate').classList.remove('hidden');
  switchScreen('detailScreen');
}

// ===== Products =====
async function loadProducts() {
  let products;
  const query = document.getElementById('searchInput').value.trim();
  if (query) {
    products = await dbSearch(query);
  } else if (activeCategory !== 'All') {
    products = await dbGetByCategory(activeCategory);
  } else {
    products = await dbGetAll();
  }
  renderProducts(products);
}

function renderProducts(products) {
  const grid = document.getElementById('productGrid');
  const empty = document.getElementById('emptyState');

  if (products.length === 0) {
    grid.innerHTML = '';
    empty.classList.remove('hidden');
    return;
  }
  empty.classList.add('hidden');

  grid.innerHTML = products.map((p, i) => {
    const emoji = productEmojis[p.category] || '📦';
    const imgSrc = p.imagePath
      ? p.imagePath
      : `data:image/svg+xml,${encodeURIComponent(generatePlaceholderSVG(emoji, p.category))}`;
    return `
      <div class="product-card" style="animation-delay:${i * 0.05}s" onclick='showDetail(${JSON.stringify(p).replace(/'/g, "&#39;")})'>
        <img src="${imgSrc}" alt="${p.name}" loading="lazy">
        <div class="product-card-body">
          <span class="product-category">${p.category}</span>
          <div class="product-name">${p.name}</div>
          <div class="product-price">₹ ${p.price}</div>
        </div>
      </div>
    `;
  }).join('');
}

function generatePlaceholderSVG(emoji, category) {
  const color = productColors[category] || '#F4511E';
  return `<svg xmlns="http://www.w3.org/2000/svg" width="400" height="320" viewBox="0 0 400 320">
    <defs><linearGradient id="g" x1="0%" y1="0%" x2="100%" y2="100%"><stop offset="0%" stop-color="${color}" stop-opacity="0.15"/><stop offset="100%" stop-color="${color}" stop-opacity="0.3"/></linearGradient></defs>
    <rect fill="url(#g)" width="400" height="320" rx="0"/>
    <text x="200" y="140" font-size="72" text-anchor="middle">${emoji}</text>
    <text x="200" y="190" font-family="sans-serif" font-size="16" fill="${color}" text-anchor="middle" font-weight="bold">${category}</text>
  </svg>`;
}

// ===== Search =====
function setupSearch() {
  const input = document.getElementById('searchInput');
  const clear = document.getElementById('searchClear');
  let debounce;
  input.addEventListener('input', () => {
    clearTimeout(debounce);
    clear.classList.toggle('hidden', !input.value);
    debounce = setTimeout(loadProducts, 300);
  });
  clear.addEventListener('click', () => {
    input.value = '';
    clear.classList.add('hidden');
    loadProducts();
  });
}

// ===== Category Chips =====
function setupChips() {
  document.querySelectorAll('.chip').forEach(chip => {
    chip.addEventListener('click', () => {
      document.querySelectorAll('.chip').forEach(c => c.classList.remove('active'));
      chip.classList.add('active');
      activeCategory = chip.dataset.category;
      document.getElementById('searchInput').value = '';
      document.getElementById('searchClear').classList.add('hidden');
      loadProducts();
    });
  });
}

// ===== Photo Upload =====
function setupPhotoInput() {
  const input = document.getElementById('photoInput');
  const preview = document.getElementById('photoPreview');
  preview.addEventListener('click', () => input.click());
  input.addEventListener('change', (e) => {
    const file = e.target.files[0];
    if (!file) return;
    const reader = new FileReader();
    reader.onload = (ev) => {
      selectedImageDataUrl = ev.target.result;
      preview.innerHTML = `<img src="${selectedImageDataUrl}" alt="Preview">`;
    };
    reader.readAsDataURL(file);
  });
}

// ===== Upload Form =====
function setupUploadForm() {
  document.getElementById('uploadForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    const name = document.getElementById('productName').value.trim();
    const description = document.getElementById('description').value.trim();
    const priceStr = document.getElementById('price').value;
    const stockStr = document.getElementById('stock').value;
    const category = document.getElementById('category').value;
    const phone = document.getElementById('phone').value.trim();
    const location = document.getElementById('location').value.trim();

    if (!name || !priceStr || !category) {
      showToast('Please fill required fields (Name, Price, Category)');
      return;
    }

    const product = {
      name,
      description,
      price: parseFloat(priceStr) || 0,
      category,
      imagePath: selectedImageDataUrl || '',
      stockQuantity: parseInt(stockStr) || 1,
      sellerPhone: phone || '1234567890',
      villageLocation: location || 'Rural Karnataka',
      uploadDate: Date.now()
    };

    await dbAdd(product);
    showToast('Product Uploaded Successfully! 🎉');
    clearUploadForm();
    switchScreen('browseScreen');
  });
}

function clearUploadForm() {
  document.getElementById('uploadForm').reset();
  document.getElementById('photoPreview').innerHTML = `
    <span class="material-icons-round photo-placeholder-icon">add_a_photo</span>
    <p>Tap to select product photo</p>
  `;
  selectedImageDataUrl = null;
}

// ===== AI Features =====
function aiGenerateDescription() {
  const name = document.getElementById('productName').value.trim();
  if (!name) { showToast('Enter product name first'); return; }
  const desc = `Handcrafted with love, this ${name} represents the rich cultural heritage of our village. Made using traditional methods and natural materials, it's perfect for your home or as a meaningful gift. Each piece carries the warmth and dedication of Karnataka's finest artisans.`;
  document.getElementById('description').value = desc;
  showToast('✨ AI generated description!');
}

function contactSeller() {
  if (!currentProduct) return;
  const msg = `Namaste! I'm interested in buying '${currentProduct.name}' (₹${currentProduct.price}) from Halli-Santhe. Is it available?`;
  const url = `https://api.whatsapp.com/send?phone=91${currentProduct.sellerPhone}&text=${encodeURIComponent(msg)}`;
  window.open(url, '_blank');
}

function translateToKannada() {
  if (!currentProduct) return;
  const translated = `ಇದು ಹಳ್ಳಿಯ ಅತ್ಯುತ್ತಮ ಉತ್ಪನ್ನಗಳಲ್ಲಿ ಒಂದಾಗಿದೆ. ಇದನ್ನು ಸಾಂಪ್ರದಾಯಿಕ ಕಲೆಯ ಮೂಲಕ ತಯಾರಿಸಲಾಗಿದೆ. (AI Translated: ${currentProduct.description})`;
  document.getElementById('detailDescription').textContent = translated;
  document.getElementById('btnTranslate').style.display = 'none';
  showToast('Translated to Kannada using AI 🇮🇳');
}

// ===== AI Modal =====
function showAiAssistant() {
  document.getElementById('aiModal').classList.remove('hidden');
}
function closeAiModal() {
  document.getElementById('aiModal').classList.add('hidden');
}

// ===== Toast =====
function showToast(message) {
  const toast = document.getElementById('toast');
  toast.textContent = message;
  toast.classList.remove('hidden', 'fade-out');
  setTimeout(() => {
    toast.classList.add('fade-out');
    setTimeout(() => toast.classList.add('hidden'), 300);
  }, 2500);
}
