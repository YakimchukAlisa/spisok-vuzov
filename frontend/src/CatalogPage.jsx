import React, { useMemo, useState, useEffect } from 'react';
import { useLocation } from 'react-router-dom';
import axios from 'axios';
import SphereCard from './component/SphereCard';
import PopularBlock from './component/PopularBlock';
import CareerTestBlock from './component/CareerTestBlock';
import { getSpheresWithCounts } from './api/api.js';
import './css/catalogPage.css';

export default function CatalogPage() {
  const location = useLocation();
  const [searchQuery, setSearchQuery] = useState('');
  const [spheresData, setSpheresData] = useState([]);
  const [popularItems, setPopularItems] = useState([]);
  const [isLoading, setIsLoading] = useState(true);
  const isSpecialties = location.pathname === '/specialties';
  const type = isSpecialties ? 'specialty' : 'profession';
  const title = isSpecialties ? 'Специальности' : 'Профессии';

  useEffect(() => {
    const fetchSpheres = async () => {
      try {
        const data = await getSpheresWithCounts();
        setSpheresData(data);
      } catch (err) {
        console.error('Ошибка:', err);
      } finally {
        setIsLoading(false);
      }
    };
    fetchSpheres();
  }, []);

  // Популярные — с бэкенда, по числу добавивших в избранное
  useEffect(() => {
    if (!isSpecialties) return;
    axios.get('http://localhost:8080/api/napravlenie/popular')
      .then(res => setPopularItems(Array.isArray(res.data) ? res.data : []))
      .catch(err => console.error('Ошибка загрузки популярных:', err));
  }, [isSpecialties]);

  const spheresWithCounts = useMemo(() => {
    return spheresData.filter(sphere =>
      sphere.name.toLowerCase().includes(searchQuery.toLowerCase())
    );
  }, [searchQuery, spheresData]);

  return (
    <div className="container" style={{ padding: '64px 20px' }}>
      <div className='title-and-catalog'>
        <h1 className="text-32b">{title}</h1>

        <div className="catalog-grid">
          {spheresWithCounts.length > 0 ? (
            spheresWithCounts.map((sphere) => (
              <SphereCard
                key={sphere.id}
                sphere={sphere}
                count={sphere.count}
                type={type}
              />
            ))
          ) : (
            <p className="text-20r">Ничего не найдено</p>
          )}
        </div>

        {isSpecialties && (
          <PopularBlock
            items={popularItems}
            title="Популярные специальности"
            type={type}
          />
        )}

        <CareerTestBlock />
      </div>
    </div>
  );
}
