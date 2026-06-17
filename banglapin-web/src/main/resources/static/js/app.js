const API = '/api';

const map = L.map('map').setView([23.7, 90.4], 7);

L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
    attribution: '&copy; OpenStreetMap contributors',
    maxZoom: 22
}).addTo(map);

let marker = null;
let cellRect = null;
let neighborRects = [];

const codeInput = document.getElementById('code-input');
const decodeBtn = document.getElementById('decode-btn');
const resultDiv = document.getElementById('result');
const resultCode = document.getElementById('result-code');
const resultCenter = document.getElementById('result-center');
const resultSize = document.getElementById('result-size');
const neighborsBtn = document.getElementById('neighbors-btn');

let currentCode = null;

function clearOverlays() {
    if (marker) { map.removeLayer(marker); marker = null; }
    if (cellRect) { map.removeLayer(cellRect); cellRect = null; }
    neighborRects.forEach(r => map.removeLayer(r));
    neighborRects = [];
}

function showResult(data) {
    currentCode = data.code;
    resultCode.textContent = data.code;
    resultCenter.textContent = data.center.lat.toFixed(6) + ', ' + data.center.lng.toFixed(6);
    resultSize.textContent = data.cellWidth.toFixed(2) + 'm x ' + data.cellHeight.toFixed(2) + 'm';
    resultDiv.classList.remove('hidden');
    codeInput.value = data.code;

    clearOverlays();

    marker = L.marker([data.center.lat, data.center.lng])
        .addTo(map)
        .bindPopup('<strong>' + data.code + '</strong>')
        .openPopup();

    const b = data.bounds;
    cellRect = L.rectangle(
        [[b.south, b.west], [b.north, b.east]],
        { color: '#1a5632', weight: 2, fillOpacity: 0.2 }
    ).addTo(map);
}

// Click on map to encode
map.on('click', function (e) {
    const lat = e.latlng.lat;
    const lng = e.latlng.lng;

    fetch(API + '/encode?lat=' + lat + '&lng=' + lng)
        .then(r => r.json())
        .then(data => {
            if (data.error) {
                alert(data.error);
                return;
            }
            showResult(data);
            map.setView([data.center.lat, data.center.lng], Math.max(map.getZoom(), 18));
        })
        .catch(err => alert('Error: ' + err.message));
});

// Decode button
decodeBtn.addEventListener('click', function () {
    const code = codeInput.value.trim();
    if (!code) return;

    fetch(API + '/decode?code=' + encodeURIComponent(code))
        .then(r => r.json())
        .then(data => {
            if (data.error) {
                alert(data.error);
                return;
            }
            showResult(data);
            map.setView([data.center.lat, data.center.lng], 20);
        })
        .catch(err => alert('Error: ' + err.message));
});

// Enter key on input
codeInput.addEventListener('keydown', function (e) {
    if (e.key === 'Enter') decodeBtn.click();
});

// Neighbors button
neighborsBtn.addEventListener('click', function () {
    if (!currentCode) return;

    fetch(API + '/neighbors?code=' + encodeURIComponent(currentCode))
        .then(r => r.json())
        .then(data => {
            if (data.error) {
                alert(data.error);
                return;
            }
            // Clear old neighbor rects
            neighborRects.forEach(r => map.removeLayer(r));
            neighborRects = [];

            // Fetch bounds for each neighbor and draw
            const promises = data.neighbors.map(code =>
                fetch(API + '/info?code=' + encodeURIComponent(code)).then(r => r.json())
            );

            Promise.all(promises).then(cells => {
                cells.forEach(cell => {
                    if (cell.bounds) {
                        const b = cell.bounds;
                        const rect = L.rectangle(
                            [[b.south, b.west], [b.north, b.east]],
                            { color: '#6b8f7b', weight: 1, fillOpacity: 0.1 }
                        ).addTo(map);
                        rect.bindPopup(cell.code);
                        neighborRects.push(rect);
                    }
                });
            });
        })
        .catch(err => alert('Error: ' + err.message));
});
