
(() => {
    "use strict";

    const root = document.getElementById("departmentStore");
    if (!root) return;

    const category = root.dataset.category;
    const title = root.dataset.title || "Marketplace";
    const pageSize = 20;

    const state = {
        products: [],
        filtered: [],
        page: 1
    };

    const $ = id => document.getElementById(id);

    const token = () =>
        localStorage.getItem("token") ||
        localStorage.getItem("hemanth_token") ||
        localStorage.getItem("jwt") ||
        localStorage.getItem("accessToken") ||
        sessionStorage.getItem("token") ||
        sessionStorage.getItem("jwt");

    const money = value =>
        "₹" + Number(value || 0).toLocaleString("en-IN", {
            maximumFractionDigits: 2
        });

    const productId = product => product.id || product._id;

    function escapeHtml(value) {
        return String(value ?? "").replace(/[&<>"']/g, char => ({
            "&": "&amp;",
            "<": "&lt;",
            ">": "&gt;",
            '"': "&quot;",
            "'": "&#39;"
        })[char]);
    }

    function photoUrl(product) {
        const images = Array.isArray(product.images)
            ? product.images
            : [];

        for (const image of images) {
            if (typeof image === "string" && image.trim()) {
                return image.trim();
            }

            if (image && typeof image === "object") {
                const url = image.url || image.imageUrl || image.src;
                if (typeof url === "string" && url.trim()) {
                    return url.trim();
                }
            }
        }

        return typeof product.imageUrl === "string"
            ? product.imageUrl
            : "";
    }

    function showMessage(message, error = false) {
        const box = $("message");
        if (!box) return;

        box.textContent = message;
        box.className = error ? "message error" : "message";
        box.hidden = false;
    }

    function hideMessage() {
        const box = $("message");
        if (box) box.hidden = true;
    }

    function getPrice(product) {
        return Number(product.price ?? 0);
    }

    function getStock(product) {
        return Number(product.stock ?? 0);
    }

    function isAvailable(product) {
        return product.active !== false && getStock(product) > 0;
    }

    function render() {
        const grid = $("products");
        if (!grid) return;

        const totalPages = Math.max(
            1,
            Math.ceil(state.filtered.length / pageSize)
        );

        state.page = Math.min(state.page, totalPages);

        const start = (state.page - 1) * pageSize;
        const items = state.filtered.slice(start, start + pageSize);

        if ($("resultCount")) {
            $("resultCount").textContent =
                state.filtered.length + " products";
        }

        if ($("pageInfo")) {
            $("pageInfo").textContent =
                "Page " + state.page + " of " + totalPages;
        }

        if ($("previous")) {
            $("previous").disabled = state.page <= 1;
        }

        if ($("next")) {
            $("next").disabled = state.page >= totalPages;
        }

        if (!items.length) {
            grid.innerHTML = `
                <div class="empty">
                    <h2>No products found</h2>
                    <p>No matching seller-listed products are available.</p>
                </div>`;
            return;
        }

        grid.innerHTML = items.map(product => {
            const id = productId(product);

            if (!id) return "";

            const image = photoUrl(product);
            const price = getPrice(product);
            const mrp = Number(product.mrp || 0);
            const stock = getStock(product);
            const available = isAvailable(product);

            const detailUrl =
                "/marketplace-product.html?id=" +
                encodeURIComponent(id);

            return `
                <article class="product-card">
                    <a class="photo" href="${detailUrl}">
                        ${
                            image
                                ? `
                                <img
                                    src="${escapeHtml(image)}"
                                    alt="${escapeHtml(product.name || "Product")}"
                                    loading="lazy"
                                    onerror="
                                        this.hidden=true;
                                        this.nextElementSibling.hidden=false;
                                    "
                                >
                                <span class="no-photo" hidden>
                                    Photo unavailable
                                </span>`
                                : `
                                <span class="no-photo">
                                    Seller photo not provided
                                </span>`
                        }
                    </a>

                    <div class="product-info">
                        <div class="brand">
                            ${escapeHtml(
                                product.brand || product.manufacturer || ""
                            )}
                        </div>

                        <a class="product-name" href="${detailUrl}">
                            ${escapeHtml(product.name || "Product")}
                        </a>

                        <div class="product-meta">
                            ${escapeHtml(
                                product.subcategory ||
                                product.productType ||
                                product.category ||
                                ""
                            )}
                            ${
                                product.color
                                    ? " | " + escapeHtml(product.color)
                                    : ""
                            }
                            ${
                                product.size
                                    ? " | " + escapeHtml(product.size)
                                    : ""
                            }
                        </div>

                        <div class="price">
                            ${money(price)}
                            ${
                                mrp > price
                                    ? `<span class="mrp">${money(mrp)}</span>`
                                    : ""
                            }
                        </div>

                        <div class="stock ${
                            available ? "in-stock" : "out-stock"
                        }">
                            ${
                                available
                                    ? "Seller-reported stock: " + stock
                                    : "Currently unavailable"
                            }
                        </div>

                        <div class="seller">
                            ${
                                product.sellerName
                                    ? "Seller: " +
                                      escapeHtml(product.sellerName)
                                    : ""
                            }
                        </div>

                        <div class="product-actions">
                            <button
                                class="add-button"
                                data-action="cart"
                                data-id="${escapeHtml(id)}"
                                ${available ? "" : "disabled"}
                            >
                                Add to Cart
                            </button>

                            <button
                                class="details-button"
                                data-action="details"
                                data-id="${escapeHtml(id)}"
                            >
                                Details
                            </button>
                        </div>

                        <button
                            class="wishlist-button"
                            data-action="wishlist"
                            data-id="${escapeHtml(id)}"
                        >
                            Add to Wishlist
                        </button>
                    </div>
                </article>`;
        }).join("");
    }

    function loadSubcategories() {
        const select = $("subcategory");
        if (!select) return;

        const values = [
            ...new Set(
                state.products
                    .map(product => product.subcategory)
                    .filter(Boolean)
            )
        ].sort();

        select.innerHTML =
            '<option value="">All categories</option>' +
            values.map(value => `
                <option value="${escapeHtml(value)}">
                    ${escapeHtml(value)}
                </option>
            `).join("");
    }

    function applyFilters() {
        const query = ($("search")?.value || "")
            .trim()
            .toLowerCase();

        const subcategory = $("subcategory")?.value || "";
        const sort = $("sort")?.value || "featured";
        const availability = $("availability")?.value || "all";

        const minValue = $("minPrice")?.value;
        const maxValue = $("maxPrice")?.value;

        const min = minValue === "" || minValue == null
            ? null
            : Number(minValue);

        const max = maxValue === "" || maxValue == null
            ? null
            : Number(maxValue);

        state.filtered = state.products.filter(product => {
            const searchable = [
                product.name,
                product.brand,
                product.manufacturer,
                product.description,
                product.subcategory,
                product.productType,
                product.modelNumber,
                product.color,
                product.material,
                product.sku,
                ...(Array.isArray(product.searchKeywords)
                    ? product.searchKeywords
                    : [])
            ].join(" ").toLowerCase();

            const price = getPrice(product);
            const stock = getStock(product);

            return (
                (!query || searchable.includes(query)) &&
                (!subcategory ||
                    product.subcategory === subcategory) &&
                (min === null || price >= min) &&
                (max === null || price <= max) &&
                (availability !== "available" || stock > 0) &&
                (availability !== "unavailable" || stock <= 0)
            );
        });

        if (sort === "price-low") {
            state.filtered.sort(
                (a, b) => getPrice(a) - getPrice(b)
            );
        } else if (sort === "price-high") {
            state.filtered.sort(
                (a, b) => getPrice(b) - getPrice(a)
            );
        } else if (sort === "name") {
            state.filtered.sort(
                (a, b) =>
                    String(a.name || "").localeCompare(
                        String(b.name || "")
                    )
            );
        } else if (sort === "newest") {
            state.filtered.sort(
                (a, b) =>
                    new Date(b.createdAt || 0) -
                    new Date(a.createdAt || 0)
            );
        }

        state.page = 1;
        render();
    }

    async function loadProducts() {
        const grid = $("products");

        if (grid) {
            grid.innerHTML =
                '<div class="loading">Loading products...</div>';
        }

        try {
            const response = await fetch(
                "/api/products/category/" +
                encodeURIComponent(category),
                {
                    method: "GET",
                    headers: {
                        "Accept": "application/json"
                    }
                }
            );

            if (!response.ok) {
                throw new Error(
                    "Product API returned HTTP " + response.status
                );
            }

            const data = await response.json();

            if (!Array.isArray(data)) {
                throw new Error("Unexpected product API response.");
            }

            state.products = data.filter(product =>
                product &&
                product.active !== false &&
                product.sellerId &&
                productId(product)
            );

            loadSubcategories();
            applyFilters();

        } catch (error) {
            console.error("Marketplace catalogue error:", error);

            if (grid) {
                grid.innerHTML = `
                    <div class="empty">
                        <h2>Unable to load products</h2>
                        <p>
                            Check that the Product Service is running
                            and the category API is available.
                        </p>
                        <button class="details-button" id="retry">
                            Try Again
                        </button>
                    </div>`;
            }

            if ($("resultCount")) {
                $("resultCount").textContent =
                    "Catalogue unavailable";
            }

            $("retry")?.addEventListener("click", loadProducts);
        }
    }

    async function addToCart(id) {
        const auth = token();

        if (!auth) {
            showMessage(
                "Please sign in before adding products to your cart.",
                true
            );
            return;
        }

        try {
            const response = await fetch(
                "/api/cart/" + encodeURIComponent(id),
                {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/json",
                        "Authorization": "Bearer " + auth
                    },
                    body: JSON.stringify({
                        quantity: 1
                    })
                }
            );

            if (!response.ok) {
                const message = await response.text();
                throw new Error(message || "Cart request failed.");
            }

            showMessage("Product added to your cart.");

        } catch (error) {
            console.error(error);
            showMessage(
                error.message || "Unable to add product to cart.",
                true
            );
        }
    }

    async function addToWishlist(id) {
        const auth = token();

        if (!auth) {
            showMessage(
                "Please sign in before adding products to your wishlist.",
                true
            );
            return;
        }

        try {
            const response = await fetch(
                "/api/customers/wishlist/" +
                encodeURIComponent(id),
                {
                    method: "POST",
                    headers: {
                        "Authorization": "Bearer " + auth,
                        "Content-Type": "application/json"
                    }
                }
            );

            if (!response.ok) {
                const message = await response.text();
                throw new Error(
                    message || "Wishlist request failed."
                );
            }

            showMessage("Product added to your wishlist.");

        } catch (error) {
            console.error(error);
            showMessage(
                error.message || "Unable to add product to wishlist.",
                true
            );
        }
    }

    $("products")?.addEventListener("click", event => {
        const button = event.target.closest("[data-action]");
        if (!button) return;

        const id = button.dataset.id;
        const action = button.dataset.action;

        if (!id) return;

        if (action === "cart") {
            addToCart(id);
        }

        if (action === "wishlist") {
            addToWishlist(id);
        }

        if (action === "details") {
            location.href =
                "/marketplace-product.html?id=" +
                encodeURIComponent(id);
        }
    });

    [
        "search",
        "subcategory",
        "sort",
        "availability",
        "minPrice",
        "maxPrice"
    ].forEach(id => {
        const element = $(id);
        if (!element) return;

        element.addEventListener(
            id === "search" ? "input" : "change",
            applyFilters
        );
    });

    $("previous")?.addEventListener("click", () => {
        if (state.page > 1) {
            state.page--;
            render();
            window.scrollTo({
                top: $("catalogue")?.offsetTop || 0,
                behavior: "smooth"
            });
        }
    });

    $("next")?.addEventListener("click", () => {
        const totalPages = Math.ceil(
            state.filtered.length / pageSize
        );

        if (state.page < totalPages) {
            state.page++;
            render();
            window.scrollTo({
                top: $("catalogue")?.offsetTop || 0,
                behavior: "smooth"
            });
        }
    });

    $("clearFilters")?.addEventListener("click", () => {
        if ($("search")) $("search").value = "";
        if ($("subcategory")) $("subcategory").value = "";
        if ($("sort")) $("sort").value = "featured";
        if ($("availability")) $("availability").value = "all";
        if ($("minPrice")) $("minPrice").value = "";
        if ($("maxPrice")) $("maxPrice").value = "";

        hideMessage();
        applyFilters();
    });

    loadProducts();
})();
