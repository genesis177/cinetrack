const API = "http://localhost:8080/api/movies";
const REVIEW_API = "http://localhost:8080/api/reviews";

const urlParams = new URLSearchParams(window.location.search);
const movieId = urlParams.get("id");

async function loadMovie() {
    const res = await fetch(`${API}/${movieId}`);
    const movie = await res.json();

    document.getElementById("movieContainer").innerHTML = `
        <div class="movie-detail">
            <img src="${movie.posterUrl}" />
            <div>
                <h1>${movie.title}</h1>
                <p>${movie.overview}</p>
                <p>⭐ ${movie.averageRating}</p>

                <button onclick="addToWatchlist()">➕ Watchlist</button>
            </div>
        </div>

        <h2>Отзывы</h2>
        <div id="reviews"></div>

        <textarea id="reviewText" placeholder="Написать отзыв..."></textarea>
        <button onclick="createReview()">Отправить</button>
    `;

    loadReviews();
}

async function loadReviews() {
    const res = await fetch(`${REVIEW_API}/movie/${movieId}`);
    const data = await res.json();

    const container = document.getElementById("reviews");
    container.innerHTML = "";

    data.content.forEach(r => {
        const div = document.createElement("div");
        div.className = "card";
        div.innerHTML = `
            <p>⭐ ${r.rating}</p>
            <p>${r.title}</p>
            <p>${r.contentPreview}</p>
        `;
        container.appendChild(div);
    });
}

async function createReview() {
    const text = document.getElementById("reviewText").value;

    await fetch("http://localhost:8080/api/reviews", {
        method: "POST",
        headers: {
            "Content-Type": "application/json",
            "Authorization": localStorage.getItem("token")
        },
        body: JSON.stringify({
            movieId: movieId,
            content: text,
            rating: 8
        })
    });

    loadReviews();
}

async function addToWatchlist() {
    await fetch("http://localhost:8080/api/watchlist", {
        method: "POST",
        headers: {
            "Content-Type": "application/json",
            "Authorization": localStorage.getItem("token")
        },
        body: JSON.stringify({
            movieId: movieId,
            status: "PLAN_TO_WATCH"
        })
    });

    alert("Добавлено в watchlist");
}

loadMovie();