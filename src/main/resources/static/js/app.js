/* ==========================================================================
   FleetPulse — Smart Vehicle Management System
   Frontend Interactions, 3D Glass Tilt & Page Transitions
   ========================================================================== */

document.addEventListener("DOMContentLoaded", () => {
    initSidebarDrawer();
    initDropdowns();
    initAnimatedCounters();
    initModals();
    initFormValidation();
    initAlertAutoDismiss();
    initFleetChart();
    initLoginCard3D();
    initKpiCard3D();
    initPageTransitions();
});

function prefersReducedMotion() {
    return window.matchMedia && window.matchMedia("(prefers-reduced-motion: reduce)").matches;
}

function supportsHoverPointer() {
    return window.matchMedia && window.matchMedia("(hover: hover) and (pointer: fine)").matches;
}

/* ---------- Subtle 3D Mouse Tilt for Centered Login Glass Card ---------- */
function initLoginCard3D() {
    const card = document.getElementById("loginGlassCard");
    if (!card || prefersReducedMotion() || !supportsHoverPointer()) return;

    const maxTilt = 3.2; // gentle, realistic depth without dizziness

    card.addEventListener("mouseenter", () => {
        card.style.animation = "none";
    });

    card.addEventListener("mousemove", (e) => {
        const rect = card.getBoundingClientRect();
        const x = (e.clientX - rect.left) / rect.width;
        const y = (e.clientY - rect.top) / rect.height;

        const rotateY = (x - 0.5) * (maxTilt * 2);
        const rotateX = (0.5 - y) * (maxTilt * 2);

        card.style.setProperty("--sheen-x", `${Math.round(x * 100)}%`);
        card.style.setProperty("--sheen-y", `${Math.round(y * 100)}%`);
        card.style.transform = `translateY(-5px) rotateX(${rotateX.toFixed(2)}deg) rotateY(${rotateY.toFixed(2)}deg)`;
    });

    card.addEventListener("mouseleave", () => {
        card.style.transform = "translateY(0) rotateX(0deg) rotateY(0deg)";
    });
}

/* ---------- Subtle 3D Lift & Tilt for Dashboard KPI Cards ---------- */
function initKpiCard3D() {
    const cards = document.querySelectorAll(".kpi-card");
    if (!cards.length || prefersReducedMotion() || !supportsHoverPointer()) return;

    const maxTilt = 2.4;

    cards.forEach((card) => {
        card.addEventListener("mousemove", (e) => {
            const rect = card.getBoundingClientRect();
            const x = (e.clientX - rect.left) / rect.width;
            const y = (e.clientY - rect.top) / rect.height;

            const rotateY = (x - 0.5) * (maxTilt * 2);
            const rotateX = (0.5 - y) * (maxTilt * 2);

            card.style.transform = `translateY(-5px) rotateX(${rotateX.toFixed(2)}deg) rotateY(${rotateY.toFixed(2)}deg)`;
        });

        card.addEventListener("mouseleave", () => {
            card.style.transform = "";
        });
    });
}

/* ---------- Smooth Page Transition on Sidebar Navigation ---------- */
function initPageTransitions() {
    if (prefersReducedMotion()) return;
    const content = document.querySelector(".page-content");
    if (!content) return;

    document.querySelectorAll(".sidebar-nav a.nav-item").forEach((link) => {
        link.addEventListener("click", (e) => {
            if (e.metaKey || e.ctrlKey || e.shiftKey || e.altKey || link.classList.contains("active")) {
                return;
            }
            const href = link.getAttribute("href");
            if (!href || href.startsWith("#")) return;
            e.preventDefault();
            content.classList.add("is-leaving");
            setTimeout(() => {
                window.location.href = href;
            }, 130);
        });
    });
}

/* ---------- Mobile Sidebar Drawer ---------- */
function initSidebarDrawer() {
    const sidebar = document.getElementById("sidebar");
    const backdrop = document.getElementById("sidebarBackdrop");
    const openBtn = document.getElementById("mobileMenuBtn");
    const closeBtn = document.getElementById("sidebarCloseBtn");

    if (!sidebar) return;

    const openDrawer = () => {
        sidebar.classList.add("open");
        if (backdrop) backdrop.classList.add("open");
        document.body.style.overflow = "hidden";
    };

    const closeDrawer = () => {
        sidebar.classList.remove("open");
        if (backdrop) backdrop.classList.remove("open");
        document.body.style.overflow = "";
    };

    if (openBtn) openBtn.addEventListener("click", openDrawer);
    if (closeBtn) closeBtn.addEventListener("click", closeDrawer);
    if (backdrop) backdrop.addEventListener("click", closeDrawer);

    document.addEventListener("keydown", (e) => {
        if (e.key === "Escape" && sidebar.classList.contains("open")) {
            closeDrawer();
        }
    });
}

/* ---------- Topbar Dropdowns ---------- */
function initDropdowns() {
    const dropdowns = document.querySelectorAll("[data-dropdown]");
    if (!dropdowns.length) return;

    dropdowns.forEach((dropdown) => {
        const trigger = dropdown.querySelector("[data-dropdown-trigger]");
        if (!trigger) return;

        trigger.addEventListener("click", (e) => {
            e.stopPropagation();
            const isOpen = dropdown.classList.contains("open");
            closeAllDropdowns();
            if (!isOpen) {
                dropdown.classList.add("open");
            }
        });
    });

    document.addEventListener("click", (e) => {
        if (!e.target.closest("[data-dropdown]")) {
            closeAllDropdowns();
        }
    });

    document.addEventListener("keydown", (e) => {
        if (e.key === "Escape") {
            closeAllDropdowns();
        }
    });
}

function closeAllDropdowns() {
    document.querySelectorAll("[data-dropdown].open").forEach((el) => {
        el.classList.remove("open");
    });
}

/* ---------- Animated Dashboard Counters ---------- */
function initAnimatedCounters() {
    const counters = document.querySelectorAll("[data-count-target]");
    if (!counters.length || prefersReducedMotion()) return;

    counters.forEach((el) => {
        const raw = el.getAttribute("data-count-target");
        const target = parseInt(raw, 10);
        if (isNaN(target) || target <= 0) {
            return;
        }

        const duration = 600;
        const startTime = performance.now();

        const step = (now) => {
            const progress = Math.min((now - startTime) / duration, 1);
            const eased = 1 - Math.pow(1 - progress, 3);
            el.textContent = Math.round(eased * target).toString();
            if (progress < 1) {
                requestAnimationFrame(step);
            } else {
                el.textContent = target.toString();
            }
        };

        el.textContent = "0";
        requestAnimationFrame(step);
    });
}

/* ---------- Modal System ---------- */
function initModals() {
    document.querySelectorAll("[data-modal-close]").forEach((btn) => {
        btn.addEventListener("click", () => {
            const overlay = btn.closest(".modal-overlay");
            if (overlay) closeModal(overlay.id);
        });
    });

    document.querySelectorAll(".modal-overlay").forEach((overlay) => {
        overlay.addEventListener("click", (e) => {
            if (e.target === overlay) {
                closeModal(overlay.id);
            }
        });
    });

    document.addEventListener("keydown", (e) => {
        if (e.key === "Escape") {
            document.querySelectorAll(".modal-overlay.open").forEach((overlay) => {
                closeModal(overlay.id);
            });
        }
    });
}

function openModal(modalId) {
    const modal = document.getElementById(modalId);
    if (!modal) return;
    modal.classList.add("open");
    document.body.style.overflow = "hidden";
    const firstInput = modal.querySelector("input:not([type='hidden']), select, textarea");
    if (firstInput) {
        setTimeout(() => firstInput.focus(), 120);
    }
}

function closeModal(modalId) {
    const modal = document.getElementById(modalId);
    if (!modal) return;
    modal.classList.remove("open");
    document.body.style.overflow = "";
}

/* ---------- Delete Confirmation Modal Helper ---------- */
function openDeleteModal(actionUrl, itemLabel) {
    const form = document.getElementById("deleteConfirmForm");
    const labelEl = document.getElementById("deleteItemName");
    if (form) form.setAttribute("action", actionUrl);
    if (labelEl) labelEl.textContent = itemLabel || "this record";
    openModal("deleteConfirmModal");
}

/* ---------- Vehicle Add/Edit Modal Helpers ---------- */
function openAddVehicleModal() {
    const form = document.getElementById("vehicleForm");
    const title = document.getElementById("vehicleModalTitle");
    if (!form) return;

    form.reset();
    clearFormValidation(form);
    document.getElementById("v_id").value = "";
    const today = new Date().toISOString().split("T")[0];
    document.getElementById("v_regDate").value = today;
    document.getElementById("v_status").value = "AVAILABLE";
    if (title) title.textContent = "Add New Vehicle";
    openModal("vehicleModal");
}

function openEditVehicleModal(btn) {
    const form = document.getElementById("vehicleForm");
    const title = document.getElementById("vehicleModalTitle");
    if (!form || !btn) return;

    clearFormValidation(form);
    document.getElementById("v_id").value = btn.dataset.id || "";
    document.getElementById("v_number").value = btn.dataset.number || "";
    document.getElementById("v_name").value = btn.dataset.name || "";
    document.getElementById("v_type").value = btn.dataset.type || "SUV";
    document.getElementById("v_model").value = btn.dataset.model || "";
    document.getElementById("v_fuel").value = btn.dataset.fuel || "Petrol";
    document.getElementById("v_regDate").value = btn.dataset.regdate || "";
    document.getElementById("v_status").value = btn.dataset.status || "AVAILABLE";
    if (title) title.textContent = "Edit Vehicle Details";
    openModal("vehicleModal");
}

/* ---------- Driver Add/Edit Modal Helpers ---------- */
function openAddDriverModal() {
    const form = document.getElementById("driverForm");
    const title = document.getElementById("driverModalTitle");
    if (!form) return;

    form.reset();
    clearFormValidation(form);
    document.getElementById("d_id").value = "";
    document.getElementById("d_vehicleId").value = "";
    if (title) title.textContent = "Add New Driver";
    openModal("driverModal");
}

function openEditDriverModal(btn) {
    const form = document.getElementById("driverForm");
    const title = document.getElementById("driverModalTitle");
    if (!form || !btn) return;

    clearFormValidation(form);
    document.getElementById("d_id").value = btn.dataset.id || "";
    document.getElementById("d_name").value = btn.dataset.name || "";
    document.getElementById("d_contact").value = btn.dataset.contact || "";
    document.getElementById("d_licence").value = btn.dataset.licence || "";
    document.getElementById("d_vehicleId").value = btn.dataset.vehicleid || "";
    if (title) title.textContent = "Edit Driver Details";
    openModal("driverModal");
}

/* ---------- Trip Add/Edit Modal Helpers ---------- */
function openAddTripModal() {
    const form = document.getElementById("tripForm");
    const title = document.getElementById("tripModalTitle");
    if (!form) return;

    form.reset();
    clearFormValidation(form);
    document.getElementById("t_id").value = "";
    document.getElementById("t_date").value = new Date().toISOString().split("T")[0];
    document.getElementById("t_status").value = "PENDING";
    if (title) title.textContent = "Schedule New Trip";
    openModal("tripModal");
}

function openEditTripModal(btn) {
    const form = document.getElementById("tripForm");
    const title = document.getElementById("tripModalTitle");
    if (!form || !btn) return;

    clearFormValidation(form);
    document.getElementById("t_id").value = btn.dataset.id || "";
    document.getElementById("t_vehicleId").value = btn.dataset.vehicleid || "";
    document.getElementById("t_driverId").value = btn.dataset.driverid || "";
    document.getElementById("t_start").value = btn.dataset.start || "";
    document.getElementById("t_dest").value = btn.dataset.dest || "";
    document.getElementById("t_date").value = btn.dataset.date || "";
    document.getElementById("t_status").value = btn.dataset.status || "PENDING";
    document.getElementById("t_notes").value = btn.dataset.notes || "";
    if (title) title.textContent = "Edit Trip Details";
    openModal("tripModal");
}

/* ---------- Maintenance Add/Edit Modal Helpers ---------- */
function openAddMaintenanceModal() {
    const form = document.getElementById("maintenanceForm");
    const title = document.getElementById("maintenanceModalTitle");
    if (!form) return;

    form.reset();
    clearFormValidation(form);
    document.getElementById("m_id").value = "";
    document.getElementById("m_date").value = new Date().toISOString().split("T")[0];
    document.getElementById("m_status").value = "SCHEDULED";
    if (title) title.textContent = "Log Maintenance Record";
    openModal("maintenanceModal");
}

function openEditMaintenanceModal(btn) {
    const form = document.getElementById("maintenanceForm");
    const title = document.getElementById("maintenanceModalTitle");
    if (!form || !btn) return;

    clearFormValidation(form);
    document.getElementById("m_id").value = btn.dataset.id || "";
    document.getElementById("m_vehicleId").value = btn.dataset.vehicleid || "";
    document.getElementById("m_date").value = btn.dataset.date || "";
    document.getElementById("m_desc").value = btn.dataset.desc || "";
    document.getElementById("m_cost").value = btn.dataset.cost || "";
    document.getElementById("m_status").value = btn.dataset.status || "SCHEDULED";
    if (title) title.textContent = "Edit Maintenance Record";
    openModal("maintenanceModal");
}

/* ---------- Client-side Form Validation ---------- */
function initFormValidation() {
    document.querySelectorAll("form[data-validate='true']").forEach((form) => {
        form.addEventListener("submit", (e) => {
            let valid = true;
            const fields = form.querySelectorAll("input, select, textarea");

            fields.forEach((field) => {
                if (field.type === "hidden") return;
                const errorEl = form.querySelector(`[data-error-for="${field.id}"]`);
                field.classList.remove("is-invalid");
                if (errorEl) errorEl.textContent = "";

                if (!field.checkValidity()) {
                    valid = false;
                    field.classList.add("is-invalid");
                    if (errorEl) {
                        errorEl.textContent = field.dataset.errorMsg || field.validationMessage;
                    }
                }
            });

            // Password confirmation check if present
            const newPwd = form.querySelector("#newPassword");
            const confirmPwd = form.querySelector("#confirmPassword");
            if (newPwd && confirmPwd && newPwd.value !== confirmPwd.value) {
                valid = false;
                confirmPwd.classList.add("is-invalid");
                const errorEl = form.querySelector('[data-error-for="confirmPassword"]');
                if (errorEl) errorEl.textContent = "Passwords do not match.";
            }

            if (!valid) {
                e.preventDefault();
            }
        });
    });
}

function clearFormValidation(form) {
    form.querySelectorAll(".is-invalid").forEach((el) => el.classList.remove("is-invalid"));
    form.querySelectorAll(".form-error").forEach((el) => (el.textContent = ""));
}

/* ---------- Auto Dismiss Flash Banners ---------- */
function initAlertAutoDismiss() {
    const alerts = document.querySelectorAll(".alert[data-auto-dismiss]");
    alerts.forEach((alert) => {
        setTimeout(() => {
            alert.style.opacity = "0";
            alert.style.transform = "translateY(-4px)";
            alert.style.transition = "opacity 240ms ease, transform 240ms ease";
            setTimeout(() => alert.remove(), 260);
        }, 5000);
    });
}

/* ---------- Login Page Helpers ---------- */
function fillDemoCredentials(username, password) {
    const u = document.getElementById("username");
    const p = document.getElementById("password");
    if (u) {
        u.value = username;
        u.dispatchEvent(new Event("input", { bubbles: true }));
    }
    if (p) {
        p.value = password;
        p.dispatchEvent(new Event("input", { bubbles: true }));
    }
}

function togglePasswordVisibility(inputId, btn) {
    const input = document.getElementById(inputId);
    if (!input) return;
    const isPassword = input.type === "password";
    input.type = isPassword ? "text" : "password";
    if (btn) {
        btn.setAttribute("aria-label", isPassword ? "Hide password" : "Show password");
    }
}

/* ---------- Dashboard Fleet Statistics SVG Chart ---------- */
function initFleetChart() {
    const container = document.getElementById("fleetTypeChart");
    if (!container) return;

    let labels = [];
    let values = [];
    const dataNodes = container.querySelectorAll(".chart-datum");
    if (dataNodes.length) {
        dataNodes.forEach((node) => {
            labels.push(node.dataset.label || "");
            values.push(parseInt(node.dataset.value || "0", 10));
        });
    } else {
        try {
            labels = JSON.parse(container.dataset.labels || "[]");
            values = JSON.parse(container.dataset.values || "[]");
        } catch {
            return;
        }
    }

    if (!labels.length) {
        container.innerHTML = `<div class="empty-state"><p>No vehicle statistics available yet.</p></div>`;
        return;
    }

    const width = 520;
    const height = 220;
    const padLeft = 36;
    const padRight = 18;
    const padTop = 20;
    const padBottom = 38;
    const chartW = width - padLeft - padRight;
    const chartH = height - padTop - padBottom;
    const maxVal = Math.max(...values, 1);
    const barGap = 18;
    const barW = Math.min(48, (chartW - barGap * (labels.length - 1)) / labels.length);
    const totalBarsWidth = labels.length * barW + (labels.length - 1) * barGap;
    const startX = padLeft + (chartW - totalBarsWidth) / 2;

    const gridSteps = Math.min(maxVal, 4);
    let svgParts = [];
    svgParts.push(`<svg viewBox="0 0 ${width} ${height}" width="100%" height="220" role="img" aria-label="Fleet composition by vehicle type">`);

    // Horizontal grid lines & Y labels
    for (let i = 0; i <= gridSteps; i++) {
        const y = padTop + (chartH / gridSteps) * i;
        const val = Math.round(maxVal - (maxVal / gridSteps) * i);
        svgParts.push(`<line x1="${padLeft}" y1="${y}" x2="${width - padRight}" y2="${y}" stroke="#e2e8f0" stroke-dasharray="3 3" />`);
        svgParts.push(`<text x="${padLeft - 8}" y="${y + 4}" text-anchor="end" fill="#64748b" font-size="11" font-weight="500">${val}</text>`);
    }

    // Bars
    labels.forEach((label, idx) => {
        const val = values[idx] || 0;
        const barH = Math.max(4, (val / maxVal) * chartH);
        const x = startX + idx * (barW + barGap);
        const y = padTop + chartH - barH;
        const fill = idx % 2 === 0 ? "#2563eb" : "#0b1324";

        svgParts.push(`
            <g class="chart-bar-group" data-label="${escapeHtml(label)}" data-value="${val}" style="transition: transform 180ms cubic-bezier(0.22, 1, 0.36, 1);">
                <rect x="${x}" y="${y}" width="${barW}" height="${barH}" rx="7" fill="${fill}" opacity="0.92" style="transition: opacity 160ms ease, filter 160ms ease; cursor: pointer;">
                    <animate attributeName="height" from="0" to="${barH}" dur="0.45s" fill="freeze" />
                    <animate attributeName="y" from="${padTop + chartH}" to="${y}" dur="0.45s" fill="freeze" />
                </rect>
                <text x="${x + barW / 2}" y="${y - 6}" text-anchor="middle" fill="#0f172a" font-size="11.5" font-weight="700">${val}</text>
                <text x="${x + barW / 2}" y="${height - 14}" text-anchor="middle" fill="#475569" font-size="11.5" font-weight="600">${escapeHtml(label)}</text>
            </g>
        `);
    });

    svgParts.push(`</svg>`);
    svgParts.push(`<div class="chart-tooltip" id="chartTooltip"></div>`);
    container.innerHTML = svgParts.join("");

    const tooltip = document.getElementById("chartTooltip");
    container.querySelectorAll(".chart-bar-group").forEach((group) => {
        const rect = group.querySelector("rect");
        group.addEventListener("mouseenter", () => {
            group.style.transform = "translateY(-3px)";
            if (rect) {
                rect.setAttribute("opacity", "1");
                rect.style.filter = "drop-shadow(0 6px 10px rgba(37, 99, 235, 0.28))";
            }
            if (tooltip) {
                tooltip.textContent = `${group.dataset.label}: ${group.dataset.value} vehicle(s)`;
                tooltip.style.opacity = "1";
            }
        });
        group.addEventListener("mousemove", (e) => {
            if (!tooltip) return;
            const bounds = container.getBoundingClientRect();
            tooltip.style.left = `${e.clientX - bounds.left + 10}px`;
            tooltip.style.top = `${e.clientY - bounds.top - 32}px`;
        });
        group.addEventListener("mouseleave", () => {
            group.style.transform = "";
            if (rect) {
                rect.setAttribute("opacity", "0.92");
                rect.style.filter = "";
            }
            if (tooltip) tooltip.style.opacity = "0";
        });
    });
}

function escapeHtml(str) {
    return String(str)
        .replace(/&/g, "&amp;")
        .replace(/</g, "&lt;")
        .replace(/>/g, "&gt;")
        .replace(/"/g, "&quot;");
}

/* ---------- Vehicle-Type Inline SVG Helper ---------- */
function getVehicleTypeSvg(type) {
    const t = (type || "").toLowerCase();
    if (t === "truck") {
        return `<svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M14 18V6a2 2 0 0 0-2-2H4a2 2 0 0 0-2 2v11a1 1 0 0 0 1 1h2"/><path d="M15 18H9"/><path d="M19 18h2a1 1 0 0 0 1-1v-3.65a1 1 0 0 0-.22-.624l-3.48-4.35A1 1 0 0 0 17.52 8H14"/><circle cx="17" cy="18" r="2"/><circle cx="7" cy="18" r="2"/></svg>`;
    }
    if (t === "bus") {
        return `<svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M8 6v6"/><path d="M15 6v6"/><path d="M2 12h19.6"/><path d="M18 18h3s.5-1.7.8-2.8c.1-.4.2-.8.2-1.2 0-.4-.1-.8-.2-1.2l-1.4-5C20.1 6.8 19.1 6 18 6H4a2 2 0 0 0-2 2v10h3"/><circle cx="7" cy="18" r="2"/><path d="M9 18h5"/><circle cx="16" cy="18" r="2"/></svg>`;
    }
    if (t === "van") {
        return `<svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M10 17h4V5H2v12h3"/><path d="M20 17h2v-3.34a4 4 0 0 0-1.17-2.83L19 9h-5v8h1"/><circle cx="7.5" cy="17.5" r="2.5"/><circle cx="17.5" cy="17.5" r="2.5"/></svg>`;
    }
    if (t === "electric") {
        return `<svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><polygon points="13 2 3 14 12 14 11 22 21 10 12 10 13 2"/></svg>`;
    }
    return `<svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M19 17h2c.6 0 1-.4 1-1v-3c0-.9-.7-1.7-1.5-1.9C18.7 10.6 16 10 16 10s-1.3-1.4-2.2-2.3c-.5-.4-1.1-.7-1.8-.7H5c-.6 0-1.1.4-1.4.9l-1.4 2.9A3.7 3.7 0 0 0 2 12v4c0 .6.4 1 1 1h2"/><circle cx="7" cy="17" r="2"/><path d="M9 17h6"/><circle cx="17" cy="17" r="2"/></svg>`;
}

/* ---------- Dashboard KPI Vehicles Modal ---------- */
function openKpiVehiclesModal(statusFilter, title) {
    const titleEl = document.getElementById("kpiVehiclesModalTitle");
    const subtitleEl = document.getElementById("kpiVehiclesModalSubtitle");
    const listEl = document.getElementById("kpiVehicleList");
    const emptyEl = document.getElementById("kpiVehicleEmptyState");
    const manageLink = document.getElementById("kpiVehiclesManageLink");
    if (!listEl) return;

    const items = listEl.querySelectorAll(".kpi-vehicle-item");
    let visibleCount = 0;

    items.forEach((item) => {
        const match = statusFilter === "ALL" || item.dataset.status === statusFilter;
        item.style.display = match ? "flex" : "none";
        if (match) visibleCount++;
    });

    if (titleEl) titleEl.textContent = title || "Fleet Vehicles";
    if (subtitleEl) subtitleEl.textContent = `Showing ${visibleCount} vehicle(s) matching this status`;
    if (emptyEl) emptyEl.style.display = visibleCount === 0 ? "block" : "none";
    if (manageLink) {
        manageLink.setAttribute("href", statusFilter === "ALL" ? "/vehicles" : `/vehicles?status=${encodeURIComponent(statusFilter)}`);
    }

    openModal("kpiVehiclesModal");
}

/* ---------- Vehicle Details Modal (Click Row -> Details + Edit) ---------- */
async function openVehicleDetailModal(row) {
    if (!row) return;
    const id = row.dataset.id;
    const titleEl = document.getElementById("vehicleDetailTitle");
    const subEl = document.getElementById("vd_subtitle");
    const iconEl = document.getElementById("vd_icon");
    const bodyEl = document.getElementById("vehicleDetailBody");
    const editBtn = document.getElementById("vd_editBtn");
    const manageLink = document.getElementById("vd_manageLink");

    if (titleEl) titleEl.textContent = row.dataset.number || "Vehicle Details";
    if (subEl) subEl.textContent = `${row.dataset.formattedid || ""} • ${row.dataset.name || ""}`;
    if (iconEl) {
        const type = row.dataset.type || "";
        iconEl.className = `vehicle-mini-icon lg type-${type.toLowerCase()}`;
        iconEl.innerHTML = getVehicleTypeSvg(type);
    }

    // Wire Edit button to close detail modal & open Edit modal with exact vehicle values
    if (editBtn) {
        editBtn.onclick = () => {
            closeModal("vehicleDetailModal");
            openEditVehicleModal(row);
        };
    }
    if (manageLink) {
        manageLink.setAttribute("href", `/vehicles?search=${encodeURIComponent(row.dataset.number || "")}`);
    }

    if (bodyEl) {
        bodyEl.innerHTML = `<div style="padding: 20px 0; color: var(--slate-500);">Loading vehicle details...</div>`;
    }
    openModal("vehicleDetailModal");

    try {
        const resp = await fetch(`/vehicles/${id}/details`, { headers: { Accept: "application/json" } });
        if (!resp.ok) throw new Error("Request failed");
        const data = await resp.json();

        const driversHtml = (data.assignedDrivers && data.assignedDrivers.length)
            ? data.assignedDrivers.map((d) => `
                <div class="detail-mini-item">
                    <div>
                        <div class="primary-cell">${escapeHtml(d.name)} <span class="code-pill">${escapeHtml(d.formattedId)}</span></div>
                        <div class="secondary-cell">Licence: ${escapeHtml(d.licence)}</div>
                    </div>
                    <div class="tabular-nums" style="font-weight: 600;">${escapeHtml(d.contact)}</div>
                </div>`).join("")
            : `<div class="detail-empty-note">No driver is currently assigned to this vehicle.</div>`;

        const tripsHtml = (data.recentTrips && data.recentTrips.length)
            ? data.recentTrips.map((t) => `
                <div class="detail-mini-item">
                    <div>
                        <div class="primary-cell">${escapeHtml(t.route)}</div>
                        <div class="secondary-cell">${escapeHtml(t.formattedId)} • Driver: ${escapeHtml(t.driver)} • ${escapeHtml(t.date)}</div>
                    </div>
                    <span class="badge badge-${escapeHtml((t.status || "").toLowerCase())}">${escapeHtml(t.statusDisplay)}</span>
                </div>`).join("")
            : `<div class="detail-empty-note">No trips logged for this vehicle yet.</div>`;

        const maintHtml = (data.recentMaintenance && data.recentMaintenance.length)
            ? data.recentMaintenance.map((m) => `
                <div class="detail-mini-item">
                    <div>
                        <div class="primary-cell">${escapeHtml(m.description)}</div>
                        <div class="secondary-cell">${escapeHtml(m.formattedId)} • ${escapeHtml(m.date)} • &#8377;${Number(m.cost).toLocaleString("en-IN", { minimumFractionDigits: 2 })}</div>
                    </div>
                    <span class="badge badge-${escapeHtml((m.status || "").toLowerCase())}">${escapeHtml(m.statusDisplay)}</span>
                </div>`).join("")
            : `<div class="detail-empty-note">No maintenance records logged for this vehicle yet.</div>`;

        bodyEl.innerHTML = `
            <div style="display:flex; align-items:center; justify-content:space-between; margin-bottom:14px; gap:12px; flex-wrap:wrap;">
                <div style="display:flex; align-items:center; gap:8px;">
                    <span class="code-pill">${escapeHtml(data.formattedId)}</span>
                    <span class="badge badge-${escapeHtml((data.status || "").toLowerCase())}">${escapeHtml(data.statusDisplay)}</span>
                </div>
                <div class="secondary-cell" style="margin:0;">Registered on <strong>${escapeHtml(data.registrationDate)}</strong></div>
            </div>
            <div class="detail-summary-grid">
                <div class="detail-stat-box">
                    <div class="detail-stat-label">Vehicle Name</div>
                    <div class="detail-stat-value">${escapeHtml(data.vehicleName)}</div>
                </div>
                <div class="detail-stat-box">
                    <div class="detail-stat-label">Type &amp; Model</div>
                    <div class="detail-stat-value">${escapeHtml(data.vehicleType)} &bull; ${escapeHtml(data.model)}</div>
                </div>
                <div class="detail-stat-box">
                    <div class="detail-stat-label">Fuel Type</div>
                    <div class="detail-stat-value">${escapeHtml(data.fuelType)}</div>
                </div>
                <div class="detail-stat-box">
                    <div class="detail-stat-label">Total Trips</div>
                    <div class="detail-stat-value tabular-nums">${data.totalTrips}</div>
                </div>
                <div class="detail-stat-box">
                    <div class="detail-stat-label">Service Records</div>
                    <div class="detail-stat-value tabular-nums">${data.totalMaintenance}</div>
                </div>
                <div class="detail-stat-box">
                    <div class="detail-stat-label">Maintenance Cost</div>
                    <div class="detail-stat-value tabular-nums">&#8377;${Number(data.totalMaintenanceCost || 0).toLocaleString("en-IN", { minimumFractionDigits: 2 })}</div>
                </div>
            </div>

            <div class="detail-section-title">Assigned Driver(s)</div>
            <div class="detail-mini-list">${driversHtml}</div>

            <div class="detail-section-title">Recent Trips</div>
            <div class="detail-mini-list">${tripsHtml}</div>

            <div class="detail-section-title">Maintenance History</div>
            <div class="detail-mini-list">${maintHtml}</div>
        `;
    } catch {
        // Fallback to row dataset if offline/error
        bodyEl.innerHTML = `
            <div class="detail-summary-grid">
                <div class="detail-stat-box"><div class="detail-stat-label">Vehicle Number</div><div class="detail-stat-value">${escapeHtml(row.dataset.number || "")}</div></div>
                <div class="detail-stat-box"><div class="detail-stat-label">Vehicle Name</div><div class="detail-stat-value">${escapeHtml(row.dataset.name || "")}</div></div>
                <div class="detail-stat-box"><div class="detail-stat-label">Model</div><div class="detail-stat-value">${escapeHtml(row.dataset.model || "")}</div></div>
                <div class="detail-stat-box"><div class="detail-stat-label">Type</div><div class="detail-stat-value">${escapeHtml(row.dataset.type || "")}</div></div>
                <div class="detail-stat-box"><div class="detail-stat-label">Fuel Type</div><div class="detail-stat-value">${escapeHtml(row.dataset.fuel || "")}</div></div>
                <div class="detail-stat-box"><div class="detail-stat-label">Status</div><div class="detail-stat-value">${escapeHtml(row.dataset.statusdisplay || "")}</div></div>
            </div>`;
    }
}

/* ---------- Driver Details Modal (Click Row -> Details + Edit) ---------- */
async function openDriverDetailModal(row) {
    if (!row) return;
    const id = row.dataset.id;
    const name = row.dataset.name || "Driver Details";
    const initials = name.trim().split(/\s+/).map((p) => p[0]).slice(0, 2).join("").toUpperCase() || "DR";

    const titleEl = document.getElementById("driverDetailTitle");
    const subEl = document.getElementById("dd_subtitle");
    const avatarEl = document.getElementById("dd_avatar");
    const bodyEl = document.getElementById("driverDetailBody");
    const editBtn = document.getElementById("dd_editBtn");

    if (titleEl) titleEl.textContent = name;
    if (subEl) subEl.textContent = `${row.dataset.formattedid || ""} • Licence: ${row.dataset.licence || ""}`;
    if (avatarEl) avatarEl.textContent = initials;

    if (editBtn) {
        editBtn.onclick = () => {
            closeModal("driverDetailModal");
            openEditDriverModal(row);
        };
    }

    if (bodyEl) {
        bodyEl.innerHTML = `<div style="padding: 20px 0; color: var(--slate-500);">Loading driver details...</div>`;
    }
    openModal("driverDetailModal");

    try {
        const resp = await fetch(`/drivers/${id}/details`, { headers: { Accept: "application/json" } });
        if (!resp.ok) throw new Error("Request failed");
        const data = await resp.json();

        const v = data.assignedVehicle;
        const vehicleHtml = v
            ? `<div class="detail-mini-item">
                    <div class="vehicle-cell-wrap">
                        <span class="vehicle-mini-icon type-${escapeHtml((v.vehicleType || "").toLowerCase())}">
                            ${getVehicleTypeSvg(v.vehicleType)}
                        </span>
                        <div>
                            <div class="primary-cell">${escapeHtml(v.vehicleNumber)} &bull; ${escapeHtml(v.vehicleName)}</div>
                            <div class="secondary-cell">${escapeHtml(v.formattedId)} &bull; ${escapeHtml(v.vehicleType)} &bull; ${escapeHtml(v.model)} (${escapeHtml(v.fuelType)})</div>
                        </div>
                    </div>
                    <span class="badge badge-${escapeHtml((v.status || "").toLowerCase())}">${escapeHtml(v.statusDisplay)}</span>
               </div>`
            : `<div class="detail-empty-note">No vehicle currently assigned to this driver.</div>`;

        const tripsHtml = (data.recentTrips && data.recentTrips.length)
            ? data.recentTrips.map((t) => `
                <div class="detail-mini-item">
                    <div class="vehicle-cell-wrap">
                        <span class="vehicle-mini-icon type-${escapeHtml((t.vehicleType || "").toLowerCase())}">
                            ${getVehicleTypeSvg(t.vehicleType)}
                        </span>
                        <div>
                            <div class="primary-cell">${escapeHtml(t.route)}</div>
                            <div class="secondary-cell">${escapeHtml(t.formattedId)} &bull; ${escapeHtml(t.vehicleNumber)} &bull; ${escapeHtml(t.date)}</div>
                        </div>
                    </div>
                    <span class="badge badge-${escapeHtml((t.status || "").toLowerCase())}">${escapeHtml(t.statusDisplay)}</span>
                </div>`).join("")
            : `<div class="detail-empty-note">No trips recorded for this driver yet.</div>`;

        bodyEl.innerHTML = `
            <div class="detail-summary-grid">
                <div class="detail-stat-box">
                    <div class="detail-stat-label">Driver ID</div>
                    <div class="detail-stat-value">${escapeHtml(data.formattedId)}</div>
                </div>
                <div class="detail-stat-box">
                    <div class="detail-stat-label">Contact Number</div>
                    <div class="detail-stat-value tabular-nums">${escapeHtml(data.contactNumber)}</div>
                </div>
                <div class="detail-stat-box">
                    <div class="detail-stat-label">Total Trips</div>
                    <div class="detail-stat-value tabular-nums">${data.totalTrips}</div>
                </div>
                <div class="detail-stat-box" style="grid-column: 1 / -1;">
                    <div class="detail-stat-label">Driving Licence Number</div>
                    <div class="detail-stat-value">${escapeHtml(data.licenceNumber)}</div>
                </div>
            </div>

            <div class="detail-section-title">Assigned Vehicle</div>
            <div class="detail-mini-list">${vehicleHtml}</div>

            <div class="detail-section-title">Recent Trips</div>
            <div class="detail-mini-list">${tripsHtml}</div>
        `;
    } catch {
        bodyEl.innerHTML = `
            <div class="detail-summary-grid">
                <div class="detail-stat-box"><div class="detail-stat-label">Driver Name</div><div class="detail-stat-value">${escapeHtml(row.dataset.name || "")}</div></div>
                <div class="detail-stat-box"><div class="detail-stat-label">Contact Number</div><div class="detail-stat-value">${escapeHtml(row.dataset.contact || "")}</div></div>
                <div class="detail-stat-box"><div class="detail-stat-label">Licence Number</div><div class="detail-stat-value">${escapeHtml(row.dataset.licence || "")}</div></div>
            </div>`;
    }
}

/* ---------- Trip Details Modal (Click Row -> Details + Edit) ---------- */
async function openTripDetailModal(row) {
    if (!row) return;
    const id = row.dataset.id;
    const titleEl = document.getElementById("tripDetailTitle");
    const subEl = document.getElementById("td_subtitle");
    const iconEl = document.getElementById("td_icon");
    const bodyEl = document.getElementById("tripDetailBody");
    const editBtn = document.getElementById("td_editBtn");

    const vType = row.dataset.vehicletype || "";
    if (titleEl) titleEl.textContent = `${row.dataset.start || ""} \u2192 ${row.dataset.dest || ""}`;
    if (subEl) subEl.textContent = `${row.dataset.formattedid || ""} • ${row.dataset.vehiclenumber || ""} • ${row.dataset.date || ""}`;
    if (iconEl) {
        iconEl.className = `vehicle-mini-icon lg type-${vType.toLowerCase()}`;
        iconEl.innerHTML = getVehicleTypeSvg(vType);
    }

    if (editBtn) {
        editBtn.onclick = () => {
            closeModal("tripDetailModal");
            openEditTripModal(row);
        };
    }

    if (bodyEl) {
        bodyEl.innerHTML = `<div style="padding: 20px 0; color: var(--slate-500);">Loading trip details...</div>`;
    }
    openModal("tripDetailModal");

    try {
        const resp = await fetch(`/trips/${id}/details`, { headers: { Accept: "application/json" } });
        if (!resp.ok) throw new Error("Request failed");
        const data = await resp.json();
        const v = data.vehicle;
        const d = data.driver;

        bodyEl.innerHTML = `
            <div style="display:flex; align-items:center; justify-content:space-between; margin-bottom:14px; gap:12px; flex-wrap:wrap;">
                <div style="display:flex; align-items:center; gap:8px;">
                    <span class="code-pill">${escapeHtml(data.formattedId)}</span>
                    <span class="badge badge-${escapeHtml((data.status || "").toLowerCase())}">${escapeHtml(data.statusDisplay)}</span>
                </div>
                <div class="secondary-cell" style="margin:0;">Scheduled for <strong>${escapeHtml(data.tripDate)}</strong></div>
            </div>

            <div class="detail-summary-grid">
                <div class="detail-stat-box">
                    <div class="detail-stat-label">Starting Location</div>
                    <div class="detail-stat-value">${escapeHtml(data.startLocation)}</div>
                </div>
                <div class="detail-stat-box">
                    <div class="detail-stat-label">Destination</div>
                    <div class="detail-stat-value">${escapeHtml(data.destination)}</div>
                </div>
                <div class="detail-stat-box">
                    <div class="detail-stat-label">Trip Date</div>
                    <div class="detail-stat-value tabular-nums">${escapeHtml(data.tripDate)}</div>
                </div>
            </div>

            <div class="detail-section-title">Assigned Vehicle</div>
            <div class="detail-mini-list">
                <div class="detail-mini-item">
                    <div class="vehicle-cell-wrap">
                        <span class="vehicle-mini-icon type-${escapeHtml((v.vehicleType || "").toLowerCase())}">
                            ${getVehicleTypeSvg(v.vehicleType)}
                        </span>
                        <div>
                            <div class="primary-cell">${escapeHtml(v.vehicleNumber)} &bull; ${escapeHtml(v.vehicleName)}</div>
                            <div class="secondary-cell">${escapeHtml(v.formattedId)} &bull; ${escapeHtml(v.vehicleType)} &bull; ${escapeHtml(v.model)} (${escapeHtml(v.fuelType)})</div>
                        </div>
                    </div>
                    <span class="badge badge-${escapeHtml((v.status || "").toLowerCase())}">${escapeHtml(v.statusDisplay)}</span>
                </div>
            </div>

            <div class="detail-section-title">Assigned Driver</div>
            <div class="detail-mini-list">
                <div class="detail-mini-item">
                    <div>
                        <div class="primary-cell">${escapeHtml(d.driverName)} <span class="code-pill">${escapeHtml(d.formattedId)}</span></div>
                        <div class="secondary-cell">Licence: ${escapeHtml(d.licenceNumber)}</div>
                    </div>
                    <div class="tabular-nums" style="font-weight: 600;">${escapeHtml(d.contactNumber)}</div>
                </div>
            </div>

            <div class="detail-section-title">Trip Notes</div>
            ${data.notes
                ? `<div class="detail-mini-item">${escapeHtml(data.notes)}</div>`
                : `<div class="detail-empty-note">No additional dispatch notes recorded for this trip.</div>`
            }
        `;
    } catch {
        bodyEl.innerHTML = `
            <div class="detail-summary-grid">
                <div class="detail-stat-box"><div class="detail-stat-label">Route</div><div class="detail-stat-value">${escapeHtml(row.dataset.start || "")} &rarr; ${escapeHtml(row.dataset.dest || "")}</div></div>
                <div class="detail-stat-box"><div class="detail-stat-label">Vehicle</div><div class="detail-stat-value">${escapeHtml(row.dataset.vehiclenumber || "")}</div></div>
                <div class="detail-stat-box"><div class="detail-stat-label">Driver</div><div class="detail-stat-value">${escapeHtml(row.dataset.drivername || "")}</div></div>
            </div>`;
    }
}

/* ---------- Maintenance Details Modal (Click Row -> Details + Edit) ---------- */
async function openMaintenanceDetailModal(row) {
    if (!row) return;
    const id = row.dataset.id;
    const titleEl = document.getElementById("maintenanceDetailTitle");
    const subEl = document.getElementById("md_subtitle");
    const iconEl = document.getElementById("md_icon");
    const bodyEl = document.getElementById("maintenanceDetailBody");
    const editBtn = document.getElementById("md_editBtn");

    const vType = row.dataset.vehicletype || "";
    if (titleEl) titleEl.textContent = `${row.dataset.vehiclenumber || "Maintenance"} Service`;
    if (subEl) subEl.textContent = `${row.dataset.formattedid || ""} • ${row.dataset.vehiclename || ""} • ${row.dataset.date || ""}`;
    if (iconEl) {
        iconEl.className = `vehicle-mini-icon lg type-${vType.toLowerCase()}`;
        iconEl.innerHTML = getVehicleTypeSvg(vType);
    }

    if (editBtn) {
        editBtn.onclick = () => {
            closeModal("maintenanceDetailModal");
            openEditMaintenanceModal(row);
        };
    }

    if (bodyEl) {
        bodyEl.innerHTML = `<div style="padding: 20px 0; color: var(--slate-500);">Loading maintenance details...</div>`;
    }
    openModal("maintenanceDetailModal");

    try {
        const resp = await fetch(`/maintenance/${id}/details`, { headers: { Accept: "application/json" } });
        if (!resp.ok) throw new Error("Request failed");
        const data = await resp.json();
        const v = data.vehicle;

        bodyEl.innerHTML = `
            <div style="display:flex; align-items:center; justify-content:space-between; margin-bottom:14px; gap:12px; flex-wrap:wrap;">
                <div style="display:flex; align-items:center; gap:8px;">
                    <span class="code-pill">${escapeHtml(data.formattedId)}</span>
                    <span class="badge badge-${escapeHtml((data.status || "").toLowerCase())}">${escapeHtml(data.statusDisplay)}</span>
                </div>
                <div class="secondary-cell" style="margin:0;">Service Date: <strong>${escapeHtml(data.maintenanceDate)}</strong></div>
            </div>

            <div class="detail-summary-grid">
                <div class="detail-stat-box">
                    <div class="detail-stat-label">Service Cost</div>
                    <div class="detail-stat-value tabular-nums">&#8377;${Number(data.cost || 0).toLocaleString("en-IN", { minimumFractionDigits: 2 })}</div>
                </div>
                <div class="detail-stat-box">
                    <div class="detail-stat-label">Vehicle Service Count</div>
                    <div class="detail-stat-value tabular-nums">${data.vehicleServiceCount} record(s)</div>
                </div>
                <div class="detail-stat-box">
                    <div class="detail-stat-label">Cumulative Vehicle Spend</div>
                    <div class="detail-stat-value tabular-nums">&#8377;${Number(data.vehicleTotalCost || 0).toLocaleString("en-IN", { minimumFractionDigits: 2 })}</div>
                </div>
            </div>

            <div class="detail-section-title">Serviced Vehicle</div>
            <div class="detail-mini-list">
                <div class="detail-mini-item">
                    <div class="vehicle-cell-wrap">
                        <span class="vehicle-mini-icon type-${escapeHtml((v.vehicleType || "").toLowerCase())}">
                            ${getVehicleTypeSvg(v.vehicleType)}
                        </span>
                        <div>
                            <div class="primary-cell">${escapeHtml(v.vehicleNumber)} &bull; ${escapeHtml(v.vehicleName)}</div>
                            <div class="secondary-cell">${escapeHtml(v.formattedId)} &bull; ${escapeHtml(v.vehicleType)} &bull; ${escapeHtml(v.model)} (${escapeHtml(v.fuelType)})</div>
                        </div>
                    </div>
                    <span class="badge badge-${escapeHtml((v.status || "").toLowerCase())}">${escapeHtml(v.statusDisplay)}</span>
                </div>
            </div>

            <div class="detail-section-title">Service Description</div>
            <div class="detail-mini-item">${escapeHtml(data.description)}</div>
        `;
    } catch {
        bodyEl.innerHTML = `
            <div class="detail-summary-grid">
                <div class="detail-stat-box"><div class="detail-stat-label">Vehicle</div><div class="detail-stat-value">${escapeHtml(row.dataset.vehiclenumber || "")}</div></div>
                <div class="detail-stat-box"><div class="detail-stat-label">Date</div><div class="detail-stat-value">${escapeHtml(row.dataset.date || "")}</div></div>
                <div class="detail-stat-box"><div class="detail-stat-label">Cost</div><div class="detail-stat-value">&#8377;${escapeHtml(row.dataset.cost || "0.00")}</div></div>
            </div>
            <div class="detail-section-title">Service Description</div>
            <div class="detail-mini-item">${escapeHtml(row.dataset.desc || "")}</div>`;
    }
}

/* ---------- Reports KPI Breakdown Modal ---------- */
function openReportBreakdownModal(sectionKey, title) {
    const modal = document.getElementById("reportBreakdownModal");
    if (!modal) return;

    const titleEl = document.getElementById("reportBreakdownTitle");
    const subEl = document.getElementById("reportBreakdownSubtitle");
    const manageLink = document.getElementById("reportBreakdownManageLink");

    if (titleEl) titleEl.textContent = title || "Report Breakdown";

    modal.querySelectorAll(".report-section").forEach((sec) => {
        const isTarget = sec.dataset.reportSection === sectionKey;
        sec.style.display = isTarget ? "flex" : "none";
        if (isTarget && subEl) {
            const count = sec.querySelectorAll(".kpi-vehicle-item").length;
            subEl.textContent = `Showing ${count} record(s)`;
        }
    });

    if (manageLink) {
        if (sectionKey === "trips") {
            manageLink.setAttribute("href", "/trips?status=COMPLETED");
            manageLink.textContent = "Open in Trips";
        } else if (sectionKey === "maintenance") {
            manageLink.setAttribute("href", "/maintenance");
            manageLink.textContent = "Open in Maintenance";
        } else {
            manageLink.setAttribute("href", "/vehicles");
            manageLink.textContent = "Open in Vehicles";
        }
    }

    openModal("reportBreakdownModal");
}
