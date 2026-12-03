async function api(metodo, url, datos, volverA, boton) {
    const aviso = document.getElementById("msg");
    aviso.textContent = "";
    aviso.className = "";
    const opciones = { method: metodo };
    if (datos) {
        opciones.headers = { "Content-Type": "application/json" };
        opciones.body = JSON.stringify(datos);
    }
    if (boton) boton.disabled = true;
    try {
        const respuesta = await fetch(url, opciones);
        if (!respuesta.ok) throw new Error(await mensajeError(respuesta));
        location.assign(volverA);
    } catch (error) {
        aviso.textContent = error instanceof TypeError
            ? "No se pudo conectar. Intenta de nuevo."
            : error.message;
        aviso.className = "error";
    } finally {
        if (boton) boton.disabled = false;
    }
}

async function mensajeError(respuesta) {
    if (respuesta.status === 401) return "Tu sesión terminó. Vuelve a iniciar sesión.";
    const cuerpo = await respuesta.json().catch(() => null);
    return cuerpo?.message || "No se pudo completar la solicitud.";
}

function datosDe(formulario) {
    const datos = Object.fromEntries(new FormData(formulario));
    for (const campo in datos) {
        if (datos[campo] === "") datos[campo] = null;
    }
    return datos;
}

const dialogoCuenta = document.getElementById("cuenta");
if (dialogoCuenta) {
    const aviso = dialogoCuenta.querySelector("[role=status]");
    const datos = dialogoCuenta.querySelector("dl");
    let peticion;

    dialogoCuenta.addEventListener("close", () => {
        if (!dialogoCuenta.open) peticion?.abort();
    });
    document.querySelectorAll("[data-cuenta]").forEach(boton => {
        boton.addEventListener("click", async () => {
            peticion?.abort();
            const actual = new AbortController();
            peticion = actual;
            datos.hidden = true;
            aviso.textContent = "Cargando cuenta…";
            aviso.className = "";
            dialogoCuenta.showModal();
            try {
                const respuesta = await fetch(boton.dataset.cuenta, { signal: actual.signal });
                if (!respuesta.ok) throw new Error(await mensajeError(respuesta));
                const cuenta = await respuesta.json();
                if (actual.signal.aborted) return;
                datos.querySelector("[data-id]").textContent = cuenta.id;
                datos.querySelector("[data-correo]").textContent = cuenta.email;
                datos.querySelector("[data-estado]").textContent = cuenta.activo ? "Activa" : "Inactiva";
                datos.hidden = false;
                aviso.textContent = "";
            } catch (error) {
                if (actual.signal.aborted) return;
                aviso.textContent = error instanceof TypeError
                    ? "No se pudo conectar. Intenta de nuevo."
                    : error.message;
                aviso.className = "error";
            }
        });
    });
}
