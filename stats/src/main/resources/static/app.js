document.addEventListener("DOMContentLoaded", () => {
    // --- REFERENCIAS DOM ---
    const menuTeams    = document.getElementById("menu-teams");
    const menuPlayers  = document.getElementById("menu-players");
    const menuMatches  = document.getElementById("menu-matches");
    const sectionTitle = document.getElementById("section-title");

    const playerFilterRow   = document.getElementById("player-filter-row");
    const playerSearchRow   = document.getElementById("player-search-row");
    const playerSearchInput = document.getElementById("player-search-input");
    const seasonSelect      = document.getElementById("season-select");

    const matchSeasonRow    = document.getElementById("match-season-row");
    const matchSeasonSelect = document.getElementById("match-season-select");

    const tableHead      = document.getElementById("table-head");
    const tableBody      = document.getElementById("table-body");
    const loader         = document.getElementById("loader");
    const tableCard      = document.querySelector(".table-card");
    const toastContainer = document.getElementById("toast-container");

    // Modal
    const statsModal      = document.getElementById("stats-modal");
    const modalClose      = document.getElementById("modal-close");
    const modalTableBody  = document.getElementById("modal-table-body");
    const modalPlayerName = document.getElementById("modal-player-name");

    // Estado
    let currentView = "teams";
    const SEASONS = ["2025", "2024", "2023"];
    const DEFAULT_SEASON = "2025";
    let searchTimeout = null;

    // --- NAVEGACIÓN ---
    function setActive(menu) {
        [menuTeams, menuPlayers, menuMatches].forEach(m => m.classList.remove("active"));
        menu.classList.add("active");
    }

    menuTeams.addEventListener("click", e => {
        e.preventDefault();
        currentView = "teams";
        setActive(menuTeams);
        sectionTitle.textContent = "Gestión de Equipos";
        playerFilterRow.classList.add("hidden");
        playerSearchRow.classList.add("hidden");
        matchSeasonRow.classList.add("hidden");
        loadTeams();
    });

    menuPlayers.addEventListener("click", e => {
        e.preventDefault();
        currentView = "players";
        setActive(menuPlayers);
        sectionTitle.textContent = "Jugadores por Temporada";
        playerFilterRow.classList.remove("hidden");
        playerSearchRow.classList.remove("hidden");
        matchSeasonRow.classList.add("hidden");
        populateSelect(seasonSelect, SEASONS);
        loadPlayers(seasonSelect.value);
    });

    menuMatches.addEventListener("click", e => {
        e.preventDefault();
        currentView = "matches";
        setActive(menuPlayers); // Fixed reference
        setActive(menuMatches);
        sectionTitle.textContent = "Calendario de Partidos";
        playerFilterRow.classList.add("hidden");
        playerSearchRow.classList.add("hidden");
        matchSeasonRow.classList.remove("hidden");
        populateSelect(matchSeasonSelect, SEASONS);
        loadMatches(matchSeasonSelect.value);
    });

    // --- FILTROS Y BÚSQUEDA ---
    seasonSelect.addEventListener("change", () => loadPlayers(seasonSelect.value));
    matchSeasonSelect.addEventListener("change", () => loadMatches(matchSeasonSelect.value));

    playerSearchInput.addEventListener("input", () => {
        clearTimeout(searchTimeout);
        searchTimeout = setTimeout(() => {
            loadPlayers(seasonSelect.value, playerSearchInput.value);
        }, 400);
    });

    // --- MODAL ---
    modalClose.addEventListener("click", () => statsModal.classList.add("hidden"));
    statsModal.addEventListener("click", e => { if (e.target === statsModal) statsModal.classList.add("hidden"); });

    // --- CARGA DE DATOS ---
    async function loadTeams() {
        showLoader();
        try {
            const data = await apiFetch("/api/teams");
            renderTable(["Logotipo", "ID", "Franquicia", "Ciudad"], data, renderTeamRow);
        } catch { showToast("Error cargando equipos.", "error"); }
        finally { hideLoader(); }
    }

    async function loadPlayers(season = DEFAULT_SEASON, query = "") {
        showLoader();
        try {
            let url = `/players?season=${encodeURIComponent(season)}`;
            if (query) url += `&q=${encodeURIComponent(query)}`;
            
            const data = await apiFetch(url);
            renderTable(
                ["Avatar", "ID", "Atleta", "Equipo", "Posición", "Estadísticas"],
                data,
                renderPlayerRow
            );
            if (!data || data.length === 0) {
                showEmpty(6, `No se encontraron jugadores para la temporada ${season}${query ? ' con esa búsqueda' : ''}.`);
            }
        } catch { showToast("Error cargando jugadores.", "error"); }
        finally { hideLoader(); }
    }

    async function loadMatches(season = DEFAULT_SEASON) {
        showLoader();
        try {
            const url = season ? `/partidos?season=${encodeURIComponent(season)}` : "/partidos";
            const data = await apiFetch(url);
            const preview = data ? data.slice(0, 100) : [];
            renderTable(
                ["Sem.", "Equipo Local", "Score", "Equipo Visitante", "Estado"],
                preview,
                renderMatchRow
            );
            if (!preview || preview.length === 0) {
                showEmpty(5, `No hay partidos registrados para ${season}.`);
            }
        } catch { showToast("Error cargando partidos.", "error"); }
        finally { hideLoader(); }
    }

    // --- RENDERIZADORES ---
    function renderTeamRow(team) {
        const initial = (team.name || "?").charAt(0).toUpperCase();
        return `<tr>
            <td><div class="avatar">${initial}</div></td>
            <td class="num-cell">${team.id ?? "N/A"}</td>
            <td style="font-weight:700;color:var(--color-primary)">${team.name ?? "N/A"}</td>
            <td><span class="tag">${team.city ?? "—"}</span></td>
        </tr>`;
    }

    function renderPlayerRow(player) {
        const pId   = player.playerID ?? player.id ?? "N/A";
        const name  = player.name ?? "Desconocido";
        const team  = player.teamName ?? "Sin equipo";
        const pos   = player.position ?? "—";
        const initial = name.charAt(0).toUpperCase();
        const tagClass = ["QB","RB","WR","TE"].includes(pos) ? "tag green" : "tag";
        return `<tr>
            <td><div class="avatar">${initial}</div></td>
            <td class="num-cell">${pId}</td>
            <td style="font-weight:700;color:var(--color-primary)">${name}</td>
            <td><span style="font-weight:600;color:var(--color-text-muted)">${team}</span></td>
            <td><span class="${tagClass}">${pos}</span></td>
            <td><button class="btn-stats" onclick="openPlayerStats(${pId}, '${name.replace(/'/g, "\\'")}', '${seasonSelect.value}')">Ver Totales</button></td>
        </tr>`;
    }

    function renderMatchRow(match) {
        const local   = match.equipoLocal?.name ?? "??";
        const visitor = match.equipoVisitante?.name ?? "??";
        const week    = match.jornada?.numero ?? "?";
        const mL = match.marcadorLocal ?? 0;
        const mV = match.marcadorVisitante ?? 0;
        const winnerLocal = mL > mV;
        return `<tr>
            <td class="num-cell">Sem. ${week}</td>
            <td style="font-weight:${winnerLocal ? '700' : '400'}">${local}</td>
            <td class="num-cell score-cell">${mL} – ${mV}</td>
            <td style="font-weight:${!winnerLocal ? '700' : '400'}">${visitor}</td>
            <td><span class="tag">${match.estado ?? "Final"}</span></td>
        </tr>`;
    }

    // --- MODAL STATS ---
    window.openPlayerStats = async function(playerId, playerName, season) {
        modalPlayerName.textContent = `Totales Temporada ${season}: ${playerName}`;
        statsModal.classList.remove("hidden");
        modalTableBody.innerHTML = `<tr><td colspan="4" style="text-align:center;padding:2rem">Calculando totales...</td></tr>`;
        
        try {
            const data = await apiFetch(`/estadisticas/resumen-temporada?jugadorId=${playerId}&season=${season}`);
            
            modalTableBody.innerHTML = `
                <tr>
                    <td><span class="tag" style="background:#1a2a40;color:white">RESUMEN ANUAL</span></td>
                    <td class="num-cell" style="font-size:1.1rem">${data.yardas.toLocaleString()} yds</td>
                    <td class="num-cell" style="color:var(--color-success);font-size:1.1rem">${data.touchdowns} TD</td>
                    <td class="num-cell" style="color:#dc3545;font-size:1.1rem">${data.intercepciones} INT</td>
                </tr>
            `;
        } catch {
            modalTableBody.innerHTML = `<tr><td colspan="4" style="text-align:center;color:#dc3545">Error al calcular las estadísticas.</td></tr>`;
        }
    };

    // --- UTILIDADES ---
    function populateSelect(selectEl, seasons) {
        if (selectEl.options.length === 0) {
            seasons.forEach(s => selectEl.appendChild(new Option(`Temporada ${s}`, s)));
            selectEl.value = seasons[0];
        }
    }

    function renderTable(headers, data, rowRenderer) {
        tableHead.innerHTML = "<tr>" + headers.map(h => `<th>${h}</th>`).join("") + "</tr>";
        if (!data || data.length === 0) {
            showEmpty(headers.length, "Sin resultados para mostrar.");
            return;
        }
        tableBody.innerHTML = data.map(rowRenderer).join("");
    }

    function showEmpty(cols, msg) {
        tableBody.innerHTML = `<tr><td colspan="${cols}" style="text-align:center;padding:3rem;color:var(--color-text-muted)">${msg}</td></tr>`;
    }

    async function apiFetch(url) {
        const r = await fetch(url);
        if (!r.ok) throw new Error(`HTTP ${r.status}`);
        return r.json();
    }

    function showLoader()  { tableCard.classList.add("hidden"); loader.classList.remove("hidden"); }
    function hideLoader()  { loader.classList.add("hidden"); tableCard.classList.remove("hidden"); }

    function showToast(message, type = "success") {
        const toast = document.createElement("div");
        toast.className = `toast ${type}`;
        toast.textContent = message;
        toastContainer.appendChild(toast);
        setTimeout(() => { toast.style.opacity = "0"; setTimeout(() => toast.remove(), 300); }, 3000);
    }

    // Carga inicial
    loadTeams();
});
