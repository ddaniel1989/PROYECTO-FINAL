const API_USERS = "http://localhost:8081/api/v1";
const API_CORE = "http://localhost:8082/api/v1";
const API_TRACE = "http://localhost:8083/api/v1";

let session = JSON.parse(localStorage.getItem("plazoleta_session")) || null;
let selectedRestaurantId = null;
let cart = [];

function showAlert(msg, type = "success") {
    const box = document.getElementById("alertBox");
    box.className = `alert alert-${type}`;
    box.textContent = msg;
    box.classList.remove("d-none");
    setTimeout(() => box.classList.add("d-none"), 6000);
}

function authHeaders() {
    return {
        "Content-Type": "application/json",
        "Authorization": session ? `Bearer ${session.token}` : ""
    };
}

function updateUIByRole() {
    document.getElementById("authSection").classList.add("d-none");
    document.getElementById("adminPanel").classList.add("d-none");
    document.getElementById("ownerPanel").classList.add("d-none");
    document.getElementById("employeePanel").classList.add("d-none");
    document.getElementById("clientPanel").classList.add("d-none");

    if (!session) {
        document.getElementById("authSection").classList.remove("d-none");
        document.getElementById("currentUserLabel").textContent = "No autenticado";
        document.getElementById("btnLogout").classList.add("d-none");
        return;
    }

    document.getElementById("currentUserLabel").textContent = `${session.nombre} (${session.rol} - ID: ${session.id})`;
    document.getElementById("btnLogout").classList.remove("d-none");

    if (session.rol === "ADMINISTRADOR") {
        document.getElementById("adminPanel").classList.remove("d-none");
    } else if (session.rol === "PROPIETARIO") {
        document.getElementById("ownerPanel").classList.remove("d-none");
    } else if (session.rol === "EMPLEADO") {
        document.getElementById("employeePanel").classList.remove("d-none");
        loadRestaurantOrders();
    } else if (session.rol === "CLIENTE") {
        document.getElementById("clientPanel").classList.remove("d-none");
        loadRestaurants();
        loadClientOrders();
    }
}

async function handleLogin(e) {
    e.preventDefault();
    const res = await fetch(`${API_USERS}/auth/login`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
            correo: document.getElementById("loginEmail").value,
            clave: document.getElementById("loginPassword").value
        })
    });
    const data = await res.json();
    if (!res.ok) return showAlert(data.error || "Error de autenticación", "danger");
    session = data;
    localStorage.setItem("plazoleta_session", JSON.stringify(session));
    updateUIByRole();
    showAlert(`Bienvenido ${session.nombre}`);
}

function logout() {
    session = null;
    localStorage.removeItem("plazoleta_session");
    updateUIByRole();
}

async function handleRegisterClient(e) {
    e.preventDefault();
    const body = {
        nombre: document.getElementById("cliNombre").value,
        apellido: document.getElementById("cliApellido").value,
        documentoIdentidad: document.getElementById("cliDoc").value,
        celular: document.getElementById("cliCel").value,
        correo: document.getElementById("cliEmail").value,
        clave: document.getElementById("cliPass").value
    };
    const res = await fetch(`${API_USERS}/users/client`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(body)
    });
    const data = await res.json();
    if (!res.ok) return showAlert(data.error || "Error registrando cliente", "danger");
    showAlert("Cliente registrado exitosamente. Ahora puedes iniciar sesión.");
    e.target.reset();
}

// ADMIN
async function createOwner(e) {
    e.preventDefault();
    const body = {
        nombre: document.getElementById("ownNombre").value,
        apellido: document.getElementById("ownApellido").value,
        documentoIdentidad: document.getElementById("ownDoc").value,
        celular: document.getElementById("ownCel").value,
        fechaNacimiento: document.getElementById("ownBirth").value,
        correo: document.getElementById("ownEmail").value,
        clave: document.getElementById("ownPass").value
    };
    const res = await fetch(`${API_USERS}/users/owner`, {
        method: "POST", headers: authHeaders(), body: JSON.stringify(body)
    });
    const data = await res.json();
    if (!res.ok) return showAlert(data.error, "danger");
    showAlert(`Propietario creado con ID: ${data.id}. Úsalo para crear su restaurante.`);
    e.target.reset();
}

async function createRestaurant(e) {
    e.preventDefault();
    const body = {
        nombre: document.getElementById("restNombre").value,
        nit: document.getElementById("restNit").value,
        telefono: document.getElementById("restTel").value,
        direccion: document.getElementById("restDir").value,
        urlLogo: document.getElementById("restLogo").value,
        idPropietario: Number(document.getElementById("restOwnerId").value)
    };
    const res = await fetch(`${API_CORE}/restaurants`, {
        method: "POST", headers: authHeaders(), body: JSON.stringify(body)
    });
    const data = await res.json();
    if (!res.ok) return showAlert(data.error, "danger");
    showAlert(`Restaurante '${data.nombre}' creado con ID: ${data.id}`);
    e.target.reset();
}

// PROPIETARIO
async function createDish(e) {
    e.preventDefault();
    const body = {
        idRestaurante: Number(document.getElementById("dishRestId").value),
        nombre: document.getElementById("dishNombre").value,
        precio: Number(document.getElementById("dishPrecio").value),
        descripcion: document.getElementById("dishDesc").value,
        categoria: document.getElementById("dishCat").value,
        urlImagen: document.getElementById("dishImg").value
    };
    const res = await fetch(`${API_CORE}/dishes`, {
        method: "POST", headers: authHeaders(), body: JSON.stringify(body)
    });
    const data = await res.json();
    if (!res.ok) return showAlert(data.error, "danger");
    showAlert(`Plato '${data.nombre}' agregado al menú.`);
    e.target.reset();
}

async function createEmployee(e) {
    e.preventDefault();
    const body = {
        idRestaurante: Number(document.getElementById("empRestId").value),
        nombre: document.getElementById("empNombre").value,
        apellido: document.getElementById("empApellido").value,
        documentoIdentidad: document.getElementById("empDoc").value,
        celular: document.getElementById("empCel").value,
        correo: document.getElementById("empEmail").value,
        clave: document.getElementById("empPass").value
    };
    const res = await fetch(`${API_USERS}/users/employee`, {
        method: "POST", headers: authHeaders(), body: JSON.stringify(body)
    });
    const data = await res.json();
    if (!res.ok) return showAlert(data.error, "danger");
    showAlert(`Empleado creado con ID: ${data.id}`);
    e.target.reset();
}

async function loadEfficiencyReport() {
    const restId = document.getElementById("effRestId").value;
    if (!restId) return;
    const res = await fetch(`${API_TRACE}/traceability/restaurant/${restId}/efficiency`);
    const data = await res.json();
    const container = document.getElementById("efficiencyTableContainer");
    if (!data.length) {
        container.innerHTML = "<p class='text-muted'>Sin registros de trazabilidad aún.</p>";
        return;
    }
    container.innerHTML = `
        <table class="table table-sm table-bordered">
            <thead class="table-light">
                <tr><th>Pedido #</th><th>Empleado ID</th><th>Estado Actual</th><th>Duración (seg)</th><th>Duración (min)</th></tr>
            </thead>
            <tbody>
                ${data.map(r => `<tr><td>${r.idPedido}</td><td>${r.idEmpleado || '-'}</td><td>${r.estadoActual}</td><td>${r.duracionSegundos}s</td><td>${r.duracionMinutos} min</td></tr>`).join("")}
            </tbody>
        </table>`;
}

// EMPLEADO
async function loadRestaurantOrders() {
    const res = await fetch(`${API_CORE}/orders/restaurant/${session.idRestaurante}`, { headers: authHeaders() });
    const orders = await res.json();
    const container = document.getElementById("employeeOrdersList");
    if (!orders.length) {
        container.innerHTML = "<p class='text-muted'>No hay pedidos registrados en tu restaurante.</p>";
        return;
    }
    container.innerHTML = orders.map(o => `
        <div class="border rounded p-3 mb-2 d-flex justify-content-between align-items-center">
            <div>
                <strong>Pedido #${o.id}</strong> — <span class="badge bg-info text-dark">${o.estado}</span><br>
                <small>Platos: ${o.platos.map(p => `${p.cantidad}x ${p.nombrePlato}`).join(", ")}</small>
            </div>
            <div>
                ${o.estado === "PENDIENTE" ? `<button class="btn btn-warning btn-sm" onclick="assignOrder(${o.id})">Aceptar / Preparar</button>` : ""}
                ${o.estado === "EN_PREPARACION" ? `<button class="btn btn-primary btn-sm" onclick="readyOrder(${o.id})">Marcar Listo (Enviar PIN)</button>` : ""}
                ${o.estado === "LISTO" ? `
                    <div class="input-group input-group-sm">
                        <input type="text" id="pin_${o.id}" class="form-control" placeholder="PIN Cliente" style="width:110px">
                        <button class="btn btn-success" onclick="deliverOrder(${o.id})">Entregar</button>
                    </div>` : ""}
            </div>
        </div>
    `).join("");
}

async function assignOrder(id) {
    const res = await fetch(`${API_CORE}/orders/${id}/assign`, { method: "PATCH", headers: authHeaders() });
    if (res.ok) { showAlert("Pedido asignado y en preparación."); loadRestaurantOrders(); }
}

async function readyOrder(id) {
    const res = await fetch(`${API_CORE}/orders/${id}/ready`, { method: "PATCH", headers: authHeaders() });
    const data = await res.json();
    if (res.ok) {
        showAlert(`Pedido #${id} LISTO. PIN enviado por SMS al cliente (PIN generado: ${data.pinSeguridad})`);
        loadRestaurantOrders();
    }
}

async function deliverOrder(id) {
    const pin = document.getElementById(`pin_${id}`).value;
    const res = await fetch(`${API_CORE}/orders/${id}/deliver?pin=${pin}`, { method: "PATCH", headers: authHeaders() });
    const data = await res.json();
    if (!res.ok) return showAlert(data.error, "danger");
    showAlert(`Pedido #${id} ENTREGADO exitosamente.`);
    loadRestaurantOrders();
}

// CLIENTE
async function loadRestaurants() {
    const res = await fetch(`${API_CORE}/restaurants`, { headers: authHeaders() });
    const list = await res.json();
    document.getElementById("restaurantsList").innerHTML = list.map(r => `
        <button class="list-group-item list-group-item-action" onclick="selectRestaurant(${r.id}, '${r.nombre}')">
            <strong>${r.nombre}</strong><br><small class="text-muted">${r.direccion}</small>
        </button>
    `).join("");
}

async function selectRestaurant(id, nombre) {
    selectedRestaurantId = id;
    cart = [];
    renderCart();
    document.getElementById("selectedRestaurantTitle").textContent = `Menú de ${nombre}`;
    const res = await fetch(`${API_CORE}/dishes/restaurant/${id}`, { headers: authHeaders() });
    const dishes = await res.json();
    document.getElementById("dishesList").innerHTML = dishes.map(d => `
        <div class="col-md-6 mb-3">
            <div class="border rounded p-3 h-100 d-flex flex-column justify-content-between">
                <div>
                    <h6>${d.nombre} <span class="badge bg-secondary">${d.categoria}</span></h6>
                    <p class="small text-muted mb-1">${d.descripcion}</p>
                    <strong>$${d.precio}</strong>
                </div>
                <button class="btn btn-outline-primary btn-sm mt-2" onclick="addToCart(${d.id}, '${d.nombre}', ${d.precio})">+ Agregar</button>
            </div>
        </div>
    `).join("");
}

function addToCart(idPlato, nombre, precio) {
    const existing = cart.find(i => i.idPlato === idPlato);
    if (existing) existing.cantidad++;
    else cart.push({ idPlato, nombre, precio, cantidad: 1 });
    renderCart();
}

function renderCart() {
    const container = document.getElementById("cartContainer");
    if (!cart.length) {
        container.innerHTML = "Sin platos seleccionados.";
        return;
    }
    container.innerHTML = cart.map(i => `<div>${i.cantidad}x ${i.nombre} ($${i.precio * i.cantidad})</div>`).join("");
}

async function submitOrder() {
    if (!selectedRestaurantId || !cart.length) return showAlert("Selecciona un restaurante y al menos un plato.", "warning");
    const phone = document.getElementById("orderPhone").value;
    if (!phone) return showAlert("Ingresa tu celular para recibir el PIN SMS.", "warning");

    const body = {
        idRestaurante: selectedRestaurantId,
        celularCliente: phone,
        platos: cart.map(c => ({ idPlato: c.idPlato, cantidad: c.cantidad }))
    };
    const res = await fetch(`${API_CORE}/orders`, {
        method: "POST", headers: authHeaders(), body: JSON.stringify(body)
    });
    const data = await res.json();
    if (!res.ok) return showAlert(data.error, "danger");
    cart = [];
    renderCart();
    showAlert(`Pedido #${data.id} creado en estado PENDIENTE.`);
    loadClientOrders();
}

async function loadClientOrders() {
    const res = await fetch(`${API_CORE}/orders/my-orders`, { headers: authHeaders() });
    const orders = await res.json();
    const container = document.getElementById("clientOrdersContainer");
    container.innerHTML = orders.map(o => `
        <div class="border rounded p-3 mb-2">
            <div class="d-flex justify-content-between align-items-center">
                <div>
                    <strong>Pedido #${o.id}</strong> (Restaurante ID: ${o.idRestaurante}) — 
                    <span class="badge bg-primary">${o.estado}</span>
                    ${o.pinSeguridad ? `<span class="badge bg-success ms-2">PIN: ${o.pinSeguridad}</span>` : ""}
                </div>
                <div>
                    ${o.estado === "PENDIENTE" ? `<button class="btn btn-danger btn-sm me-2" onclick="cancelOrder(${o.id})">Cancelar Pedido</button>` : ""}
                    <button class="btn btn-outline-secondary btn-sm" onclick="viewTrace(${o.id})">Ver Trazabilidad</button>
                </div>
            </div>
            <div id="trace_${o.id}" class="mt-2 small text-muted"></div>
        </div>
    `).join("");
}

async function cancelOrder(id) {
    const res = await fetch(`${API_CORE}/orders/${id}/cancel`, { method: "PATCH", headers: authHeaders() });
    const data = await res.json();
    if (!res.ok) return showAlert(data.error, "danger");
    showAlert(`Pedido #${id} cancelado.`);
    loadClientOrders();
}

async function viewTrace(id) {
    const res = await fetch(`${API_TRACE}/traceability/order/${id}`);
    const logs = await res.json();
    const div = document.getElementById(`trace_${id}`);
    if (!logs.length) {
        div.innerHTML = "Sin historial registrado.";
        return;
    }
    div.innerHTML = "<strong>Historial:</strong> " + logs.map(l => `[${l.fecha.replace('T', ' ').substring(0, 19)}] ${l.estadoAnterior} ➔ ${l.estadoNuevo}`).join(" | ");
}

updateUIByRole();
