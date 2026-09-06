// Interactive map fed by /api/map/cities (photos come from the database).

var map = null;
var cities = [];
var cityMarkers = [];
var buildingMarkers = [];
var selectedCityId = null;

function escapeHtml(value) {
    return String(value ?? '').replace(/[&<>"']/g, function (char) {
        return ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' })[char];
    });
}

function toLatLng(item) {
    if (!item || item.latitude == null || item.longitude == null) {
        return null;
    }
    return [Number(item.latitude), Number(item.longitude)];
}

function clearBuildingMarkers() {
    buildingMarkers.forEach(function (marker) {
        map.removeLayer(marker);
    });
    buildingMarkers = [];
}

function renderCityMarkers() {
    cityMarkers.forEach(function (marker) {
        map.removeLayer(marker);
    });
    cityMarkers = [];

    cities.forEach(function (city) {
        var coords = toLatLng(city);
        if (!coords) {
            return;
        }

        var cityIcon = L.icon({
            iconUrl: '/images/map-pin.svg',
            iconSize: [28, 38],
            iconAnchor: [14, 38],
            popupAnchor: [0, -32]
        });

        var marker = L.marker(coords, { icon: cityIcon }).addTo(map);
        marker.bindPopup(
            '<strong>' + escapeHtml(city.name) + '</strong><br>' +
            (city.buildingCount || 0) + ' buildings'
        );
        marker.on('click', function () {
            showCity(city.id);
        });
        cityMarkers.push(marker);
    });
}

function findCity(cityId) {
    return cities.find(function (city) {
        return String(city.id) === String(cityId);
    });
}

function showCity(cityId) {
    var city = findCity(cityId);
    if (!city || !map) {
        return;
    }

    selectedCityId = city.id;
    document.querySelectorAll('.city-chip').forEach(function (chip) {
        chip.classList.toggle('is-active', String(chip.dataset.cityId) === String(city.id));
    });

    var cityCoords = toLatLng(city);
    if (cityCoords) {
        map.setView(cityCoords, city.zoomLevel || 13);
    }

    clearBuildingMarkers();

    (city.buildings || []).forEach(function (building, index) {
        var coords = toLatLng(building) || cityCoords;
        if (!coords) {
            return;
        }

        // Slight offset so buildings that share a point remain clickable.
        var offset = 0.0012 * index;
        var markerCoords = [coords[0] + offset * 0.15, coords[1] + offset];

        var thumb = building.imageUrl
            ? '<img src="' + escapeHtml(building.imageUrl) + '" alt="' + escapeHtml(building.title) + '" class="map-popup-image">'
            : '';

        var marker = L.marker(markerCoords, {
            icon: L.divIcon({
                className: 'building-thumb-marker',
                html: building.imageUrl
                    ? '<img src="' + escapeHtml(building.imageUrl) + '" alt="">'
                    : '<span>🏛️</span>',
                iconSize: [52, 52],
                iconAnchor: [26, 26]
            })
        }).addTo(map);

        marker.buildingId = building.id;
        marker.bindPopup(
            thumb +
            '<div class="map-popup-title">' + escapeHtml(building.title) + '</div>' +
            '<div class="map-popup-meta">' + escapeHtml([
                building.architecturalStyleName,
                building.yearBuilt,
                building.architectName,
                building.photoCount ? building.photoCount + ' photos' : '',
                building.uploadedBy ? 'by ' + building.uploadedBy : ''
            ].filter(Boolean).join(' · ')) + '</div>' +
            '<a class="map-popup-link" href="/building/' + encodeURIComponent(building.id) + '">Open photo →</a>'
        );
        marker.on('click', function () {
            highlightPhoto(building.id);
        });
        buildingMarkers.push(marker);
    });

    renderPhotoStrip(city);
}

function renderPhotoStrip(city) {
    var strip = document.getElementById('map-photo-strip');
    if (!strip) {
        return;
    }

    strip.innerHTML = '';
    var buildings = city.buildings || [];
    if (!buildings.length) {
        strip.innerHTML = '<p class="map-hint">No buildings in the database for this city yet.</p>';
        return;
    }

    buildings.forEach(function (building) {
        var button = document.createElement('button');
        button.type = 'button';
        button.className = 'map-photo-card';
        button.dataset.buildingId = building.id;
        button.innerHTML =
            (building.imageUrl
                ? '<img src="' + escapeHtml(building.imageUrl) + '" alt="' + escapeHtml(building.title) + '">'
                : '<div class="map-photo-fallback">🏛️</div>') +
            '<span>' + escapeHtml(building.title) + '</span>';
        button.addEventListener('click', function () {
            highlightPhoto(building.id);
            var marker = buildingMarkers.find(function (item) {
                return String(item.buildingId) === String(building.id);
            });
            if (marker) {
                marker.openPopup();
                map.panTo(marker.getLatLng());
            }
        });
        strip.appendChild(button);
    });
}

function highlightPhoto(buildingId) {
    document.querySelectorAll('.map-photo-card').forEach(function (card) {
        card.classList.toggle('is-active', String(card.dataset.buildingId) === String(buildingId));
    });
}

async function loadMapData() {
    var strip = document.getElementById('map-photo-strip');
    try {
        var response = await fetch('/api/map/cities');
        if (!response.ok) {
            throw new Error('Could not load map data');
        }
        cities = await response.json();
        renderCityMarkers();
        if (strip) {
            strip.innerHTML = '<p class="map-hint">Click a city on the map (or a city button) to see its photos from the database.</p>';
        }
    } catch (error) {
        console.error(error);
        if (strip) {
            strip.innerHTML = '<p class="map-hint">Could not load cities from the database.</p>';
        }
    }
}

document.addEventListener('DOMContentLoaded', function () {
    var mapElement = document.getElementById('explore-map');
    if (!mapElement || typeof L === 'undefined') {
        return;
    }

    map = L.map('explore-map').setView([39.0742, 21.8243], 6);
    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
        attribution: '© OpenStreetMap contributors'
    }).addTo(map);

    document.querySelectorAll('.city-chip').forEach(function (chip) {
        chip.addEventListener('click', function () {
            showCity(chip.dataset.cityId);
        });
    });

    loadMapData().then(function () {
        setTimeout(function () {
            map.invalidateSize();
        }, 200);
    });
});
