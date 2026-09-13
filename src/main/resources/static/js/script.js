// DEFAULT HOME PAGE SETUP

document.addEventListener('DOMContentLoaded', function() {
    // Show home page by default and hide other sections
    const homepage = document.getElementById('homepage');
    const uploadsPreview = document.getElementById('uploadsPreview');
    const eventsPreview = document.getElementById('eventsPreview');
    const mapContainer = document.getElementById('map-container');

    if (homepage) homepage.style.display = 'block';
    if (uploadsPreview) uploadsPreview.style.display = 'block';
    if (eventsPreview) eventsPreview.style.display = 'block';
    if (mapContainer) mapContainer.style.display = 'block';

    const homeLogoButton = document.getElementById('homeLogoButton');
    if (homeLogoButton) {
        homeLogoButton.addEventListener('click', (e) => {
            e.preventDefault();
            window.location.href = '/';
        });
    }
});


