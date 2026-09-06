import { useEffect, useMemo, useState } from 'react';

function formatYear(year) {
  if (year == null || year === '') {
    return 'Unknown year';
  }
  const value = Number(year);
  if (Number.isNaN(value)) {
    return String(year);
  }
  return value < 0 ? `${Math.abs(value)} BCE` : String(value);
}

function uniqueSorted(values) {
  return [...new Set(values.filter(Boolean))].sort((a, b) =>
    String(a).localeCompare(String(b), undefined, { numeric: true })
  );
}

export default function App() {
  const [buildings, setBuildings] = useState([]);
  const [status, setStatus] = useState('loading');
  const [filters, setFilters] = useState({
    city: '',
    style: '',
    architect: '',
    year: '',
    uploader: ''
  });

  useEffect(() => {
    let cancelled = false;

    async function load() {
      try {
        const response = await fetch('/api/map/cities');
        if (!response.ok) {
          throw new Error('Could not load buildings');
        }
        const cities = await response.json();
        const flattened = cities.flatMap((city) =>
          (city.buildings || []).map((building) => ({
            ...building,
            cityName: building.cityName || city.name,
            cityId: city.id
          }))
        );
        if (!cancelled) {
          setBuildings(flattened);
          setStatus('ready');
        }
      } catch (error) {
        console.error(error);
        if (!cancelled) {
          setStatus('error');
        }
      }
    }

    load();
    return () => {
      cancelled = true;
    };
  }, []);

  const options = useMemo(() => ({
    cities: uniqueSorted(buildings.map((item) => item.cityName)),
    styles: uniqueSorted(buildings.map((item) => item.architecturalStyleName)),
    architects: uniqueSorted(buildings.map((item) => item.architectName)),
    years: uniqueSorted(buildings.map((item) => item.yearBuilt)),
    uploaders: uniqueSorted(buildings.map((item) => item.uploadedBy))
  }), [buildings]);

  const visible = useMemo(() => {
    return buildings.filter((building) => {
      if (filters.city && building.cityName !== filters.city) return false;
      if (filters.style && building.architecturalStyleName !== filters.style) return false;
      if (filters.architect && building.architectName !== filters.architect) return false;
      if (filters.year !== '' && String(building.yearBuilt) !== String(filters.year)) return false;
      if (filters.uploader && building.uploadedBy !== filters.uploader) return false;
      return true;
    });
  }, [buildings, filters]);

  function updateFilter(key, value) {
    setFilters((current) => ({ ...current, [key]: value }));
  }

  function resetFilters() {
    setFilters({ city: '', style: '', architect: '', year: '', uploader: '' });
  }

  if (status === 'loading') {
    return <p className="react-status">Loading buildings from the database…</p>;
  }

  if (status === 'error') {
    return <p className="react-status">Could not load buildings from the database.</p>;
  }

  return (
    <div className="react-explore">
      <div className="react-toolbar">
        <label>
          City
          <select value={filters.city} onChange={(event) => updateFilter('city', event.target.value)}>
            <option value="">All cities</option>
            {options.cities.map((city) => (
              <option key={city} value={city}>{city}</option>
            ))}
          </select>
        </label>
        <label>
          Architectural style
          <select value={filters.style} onChange={(event) => updateFilter('style', event.target.value)}>
            <option value="">All styles</option>
            {options.styles.map((style) => (
              <option key={style} value={style}>{style}</option>
            ))}
          </select>
        </label>
        <label>
          Architect
          <select value={filters.architect} onChange={(event) => updateFilter('architect', event.target.value)}>
            <option value="">All architects</option>
            {options.architects.map((architect) => (
              <option key={architect} value={architect}>{architect}</option>
            ))}
          </select>
        </label>
        <label>
          Year built
          <select value={filters.year} onChange={(event) => updateFilter('year', event.target.value)}>
            <option value="">All years</option>
            {options.years.map((year) => (
              <option key={year} value={year}>{formatYear(year)}</option>
            ))}
          </select>
        </label>
        <label>
          Uploaded by
          <select value={filters.uploader} onChange={(event) => updateFilter('uploader', event.target.value)}>
            <option value="">Anyone</option>
            {options.uploaders.map((uploader) => (
              <option key={uploader} value={uploader}>{uploader}</option>
            ))}
          </select>
        </label>
        <button type="button" className="react-reset" onClick={resetFilters}>Reset</button>
      </div>

      <p className="react-count">{visible.length} building{visible.length === 1 ? '' : 's'}</p>

      {visible.length === 0 ? (
        <p className="react-status">No buildings match these filters.</p>
      ) : (
        <div className="react-grid">
          {visible.map((building) => (
            <a
              key={building.id}
              className="react-card"
              href={building.cityId ? `/city/${building.cityId}` : '/gallery'}
            >
              {building.imageUrl ? (
                <img src={building.imageUrl} alt={building.title} />
              ) : (
                <div className="react-card-fallback">🏛️</div>
              )}
              <div className="react-card-body">
                <h3>{building.title}</h3>
                <p>{building.architecturalStyleName} · {formatYear(building.yearBuilt)}</p>
                <p>{building.cityName} · {building.architectName}</p>
                <p>by {building.uploadedBy || 'Unknown'} · {building.photoCount || 0} photos</p>
              </div>
            </a>
          ))}
        </div>
      )}
    </div>
  );
}
