import React, { useEffect, useState } from 'react';

// Komponent przyjmuje token z Hosta jako props!
const ItemsList = ({ token }) => {
    const [items, setItems] = useState([]);
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        // Zapytanie GraphQL przez Gateway (8080)
        const fetchItems = async () => {
            try {
                const query = `
          query {
            items {
              id
              name
              category
              description
              available
              ownerId
            }
          }
        `;

                const response = await fetch('http://localhost:8080/graphql', {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json',
                        'Authorization': `Bearer ${token}` // Używamy tokena z propsów
                    },
                    body: JSON.stringify({ query })
                });

                const result = await response.json();
                setItems(result.data.items);
            } catch (error) {
                console.error("Błąd pobierania:", error);
            } finally {
                setLoading(false);
            }
        };

        if(token) fetchItems();
    }, [token]);

    if (!token) return <div>Zaloguj się, aby widzieć giełdę.</div>;
    if (loading) return <div>Ładowanie ofert...</div>;

    return (
        <div style={{ padding: '20px', border: '1px solid #ddd', borderRadius: '8px' }}>
            <h2>Giełda (Moduł Remote A)</h2>
            <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(250px, 1fr))', gap: '20px' }}>
                {items.map(item => (
                    <div key={item.id} style={{ border: '1px solid #ccc', padding: '10px', backgroundColor: '#fff' }}>
                        <h3>{item.name}</h3>
                        <span style={{ background: '#eee', padding: '2px 6px', fontSize: '12px' }}>{item.category}</span>
                        <p>{item.description}</p>
                        <p>Status: <strong>{item.available ? 'Dostępny' : 'Zarezerwowany'}</strong></p>
                        {/* Tutaj później dodamy przycisk "Wymień" */}
                    </div>
                ))}
            </div>
        </div>
    );
};

export default ItemsList;