import React, { useState } from 'react';
import ProfessionCard from './ProfessionCard';
import './../css/popularBlock.css';

// Порядок вкладок по уровню — как в реальности
const LEVEL_ORDER = ['Бакалавриат', 'Специалитет', 'Магистратура', 'Аспирантура'];
const PAGE_SIZE = 4;

export default function PopularBlock({ items, title, type }) {
  // Сколько карточек показывать на активной вкладке (изначально 4)
  const [visibleCount, setVisibleCount] = useState(PAGE_SIZE);
  const [activeLevel, setActiveLevel] = useState(null);

  if (!items || items.length === 0) return null;

  // Сортировка по популярности: сначала по числу добавивших в избранное,
  // при равенстве — по количеству вузов
  const sortedItems = [...items].sort((a, b) =>
    (b.favCount ?? 0) - (a.favCount ?? 0) || (b.vuzCount ?? 0) - (a.vuzCount ?? 0)
  );

  // Группировка по уровням образования (из массива levels)
  const byLevel = {};
  sortedItems.forEach(item => {
    const lv = (item.levels || []).filter(l => LEVEL_ORDER.includes(l));
    if (lv.length === 0) return;
    lv.forEach(level => {
      (byLevel[level] = byLevel[level] || []).push(item);
    });
  });

  const levels = LEVEL_ORDER.filter(l => (byLevel[l] || []).length > 0);
  if (levels.length === 0) return null;

  // Выбранная вкладка: сохранённая, если ещё актуальна, иначе первая доступная
  const selectedLevel = activeLevel && levels.includes(activeLevel)
    ? activeLevel
    : levels[0];

  const group = byLevel[selectedLevel] || [];
  const visibleItems = group.slice(0, visibleCount);
  const hasMore = visibleCount < group.length;

  const handleShowMore = () => {
    setVisibleCount(prev => prev + PAGE_SIZE);
  };

  const handleTabClick = (level) => {
    setActiveLevel(level);
    setVisibleCount(PAGE_SIZE); // сброс порции при смене вкладки
  };

  const levelTabButtonStyle = (isActive) => ({
    background: 'none', border: 'none', cursor: 'pointer',
    padding: '0 0 6px 0', fontSize: '18px', fontWeight: '700',
    color: isActive ? 'var(--green)' : 'var(--gray)',
    borderBottom: isActive ? '2px solid var(--green)' : '2px solid transparent',
    transition: 'all 0.2s ease',
  });

  return (
    <div className="popular-block">
      <h2 className="text-32b popular-block__title">{title}</h2>

      {levels.length > 1 && (
        <div style={{ display: 'flex', gap: '32px', marginBottom: '24px' }}>
          {levels.map(level => (
            <button
              key={level}
              onClick={() => handleTabClick(level)}
              style={levelTabButtonStyle(level === selectedLevel)}
            >
              {level}
            </button>
          ))}
        </div>
      )}

      <div className="professions-block__list">
        {visibleItems.map(item => (
          <ProfessionCard key={item.kod || item.id} data={item} type={type} isGlobal={true} />
        ))}
      </div>

      {/* Кнопка "Загрузить ещё" */}
      {hasMore && (
        <div className="popular-block__more-wrapper">
          <button
            onClick={handleShowMore}
            className="btn btn--green-outline popular-block__btn-more"
          >
            Загрузить ещё
          </button>
        </div>
      )}
    </div>
  );
}
