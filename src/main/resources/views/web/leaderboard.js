function renderLeaderboard(data) {
    const tbody = document.getElementById("leaderboardBody");
    tbody.innerHTML = "";

    data.forEach((entry) => {
        const row = document.createElement("tr");

        if (entry.rank <= 3) {
            row.classList.add("top-three");
        }

        row.innerHTML = `
            <td class="rank-cell">#${entry.rank}</td>
            <td class="player-cell">${entry.player}</td>
            <td class="elo-cell">${entry.elo}</td>
            <td class="wins-cell">${entry.wins}</td>
            <td class="losses-cell">${entry.losses}</td>
            <td class="winrate-cell">${entry.winRate}</td>
        `;

        tbody.appendChild(row);
    });
}

function setUserStats(stats) {
    document.getElementById("currentRank").textContent = stats.currentRank;
    document.getElementById("eloRating").textContent = stats.eloRating;
    document.getElementById("winsValue").textContent = stats.wins;
    document.getElementById("lossesValue").textContent = stats.losses;
    document.getElementById("winRateValue").textContent = stats.winRate;
    document.getElementById("gamesPlayedValue").textContent = stats.totalGamesPlayed;

    const percent = parseFloat(stats.winRate);
    if (!Number.isNaN(percent)) {
        document.getElementById("winRateBar").style.width = percent + "%";
    }
}

function setSeasonProgress(progress) {
    document.getElementById("nextRankValue").textContent = progress.nextRank;
    document.getElementById("eloNeededValue").textContent = "+" + progress.eloNeeded;
    document.getElementById("seasonEndsValue").textContent = progress.seasonEndsIn;
}

function bindFilters() {

    const timePeriod = document.getElementById("timePeriod");
    const gameMode = document.getElementById("gameMode");
    const region = document.getElementById("region");

    [timePeriod, gameMode, region].forEach(select => {

        select.addEventListener("change", () => {

            const filters = {
                timePeriod: timePeriod.value,
                gameMode: gameMode.value,
                region: region.value
            };

            console.log("Filters changed:", filters);

        });

    });
}

document.addEventListener("DOMContentLoaded", () => {
    bindFilters();
});