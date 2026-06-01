const API = "http://localhost:8080/api/movies";

async function loadMovies() {
    const query = document.getElementById("searchInput").value;
    const sortBy = document.getElementById("sortSelect").value;

    const params = new URLSearchParams();

    if (query) params.append("query", query);
    if (sortBy) params.append("sortBy", sortBy);

    params.append("page", 0);
    params.append("size", 20);

    const url = `${API}/search?${params.toString()}`;

    try {
        const res = await fetch(url);
        const data = await res.json();

        renderMovies(data.content || []);
    } catch (e) {
        console.error("Ошибка загрузки фильмов:", e);
    }
}

function renderMovies(movies) {
    const grid = document.getElementById("moviesGrid");
    grid.innerHTML = "";

    if (!movies || movies.length === 0) {
        grid.innerHTML = "<p>Фильмы не найдены</p>";
        return;
    }

    movies.forEach(movie => {
        const card = document.createElement("div");
        card.className = "card";

        card.innerHTML = `
            <img src="${movie.posterUrl || 'https://via.placeholder.com/300'}" />
            <div class="card-content">
                <h3>${movie.title}</h3>
                <p>⭐ ${movie.averageRating ?? 0}</p>
                <p>${movie.releaseYear ?? ""}</p>
            </div>
        `;

        card.onclick = () => {
            window.location.href = `movie.html?id=${movie.id}`;
        };

        grid.appendChild(card);
    });
}

loadMovies();