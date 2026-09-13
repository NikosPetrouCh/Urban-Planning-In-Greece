
// Image data for each city gallery
const imagesData = {
    buildingsAthens: [
        { src: "assets/Aimages/Aimage1.jpg", alt: "Parthenon, Athens" },
        { src: "assets/Aimages/Aimage2.jpg", alt: "National Library of Greece, Athens" },
        { src: "assets/Aimages/Aimage3.jpg", alt: "Athens Olympic Sports Complex" }
    ],
    buildingsIraklion: [
        { src: "assets/Iimages/Iimage1.jpg", alt: "Knossos Palace, Iraklion" },
        { src: "assets/Iimages/Iimage2.jpg", alt: "Historical Museum of Crete, Iraklion" },
        { src: "assets/Iimages/Iimage3.jpg", alt: "Heraklion Port Authority" }
    ],
    buildingsThessaloniki: [
        { src: "assets/Timages/Timage1.jpg", alt: "White Tower, Thessaloniki" },
        { src: "assets/Timages/Timage2.jpg", alt: "Aristotelous Square Buildings, Thessaloniki" },
        { src: "assets/Timages/Timage3.jpg", alt: "Thessaloniki Concert Hall" }
    ]
};

const architecturalCatalog = [
    {
        name: "Parthenon",
        src: "assets/Aimages/Aimage1.jpg",
        alt: "Parthenon, Athens",
        city: "Athens",
        style: "ancient",
        yearBuilt: -438,
        streetAndAddress: "Acropolis Area, Athens"
    },
    {
        name: "National Library of Greece",
        src: "assets/Aimages/Aimage2.jpg",
        alt: "National Library of Greece, Athens",
        city: "Athens",
        style: "neoclassical",
        yearBuilt: 1903,
        streetAndAddress: "Syntagma Square, Athens"
    },
    {
        name: "Knossos Palace",
        src: "assets/Iimages/Iimage1.jpg",
        alt: "Knossos Palace, Iraklion",
        city: "Iraklion",
        style: "ancient",
        yearBuilt: -1700,
        streetAndAddress: "Knossos Palace, Iraklion"
    },
    {
        name: "White Tower",
        src: "assets/Timages/Timage1.jpg",
        alt: "White Tower, Thessaloniki",
        city: "Thessaloniki",
        style: "ancient",
        yearBuilt: 1536,
        streetAndAddress: "White Tower, Thessaloniki"
    }
];

const ARCHITECTURAL_STYLES = ["ancient", "neoclassical", "modern", "futuristic"];

function getBuildingsByCity(city) {
    return architecturalCatalog.filter(item => item.city === city);
}

function getBuildingsByStyle(style) {
    return architecturalCatalog.filter(item => item.style === style);
}
