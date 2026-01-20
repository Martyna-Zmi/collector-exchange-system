import React, { useEffect, useState } from 'react';

// Pomocnicza funkcja do dekodowania tokena (zamiast importować całą bibliotekę jwt-decode)
const parseJwt = (token) => {
    try {
        return JSON.parse(atob(token.split('.')[1]));
    } catch (e) {
        return {};
    }
};

const ItemsList = ({ token }) => {
    const [items, setItems] = useState([]);
    const [myItems, setMyItems] = useState([]); // Moje przedmioty do zaoferowania
    const [loading, setLoading] = useState(true);
    const [selectedItem, setSelectedItem] = useState(null); // Przedmiot, który chcę zdobyć
    const [offerItemId, setOfferItemId] = useState(''); // Przedmiot, który daję w zamian
    const [exchangeStatus, setExchangeStatus] = useState('');

    const currentUserId = token ? parseJwt(token).sub : null;

    // 1. Pobieranie wszystkich przedmiotów (Giełda)
    useEffect(() => {
        if (!token) return;

        const fetchAllData = async () => {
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
                    headers: { 'Content-Type': 'application/json', 'Authorization': `Bearer ${token}` },
                    body: JSON.stringify({ query })
                });

                const result = await response.json();
                const allItems = result.data.items || [];

                // Rozdzielamy: Wszystkie vs Moje
                setItems(allItems);
                setMyItems(allItems.filter(i => i.ownerId === currentUserId && i.available));

            } catch (error) {
                console.error("Błąd:", error);
            } finally {
                setLoading(false);
            }
        };

        fetchAllData();
    }, [token, currentUserId]);

    // 2. Obsługa propozycji wymiany
    const handleExchange = async () => {
        if (!offerItemId) {
            alert("Musisz wybrać przedmiot na wymianę!");
            return;
        }

        try {
            const response = await fetch('http://localhost:8080/api/exchanges', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    'Authorization': `Bearer ${token}`
                },
                body: JSON.stringify({
                    // Inicjatora bierzemy z tokena po stronie backendu (dla bezpieczeństwa),
                    // ale możemy wysłać też w body jeśli kontroler tego wymaga (zależy jak zrobiliśmy w ProcessService)
                    // W naszym ProcessController.java braliśmy 'initiatorId' z body, ale potem zmieniliśmy na token.
                    // Wyślijmy puste lub poprawne, backend i tak nadpisze z tokena.
                    initiatorId: currentUserId,
                    offeredItemId: offerItemId,
                    requestedItemId: selectedItem.id
                })
            });

            if (response.ok) {
                setExchangeStatus('Sukces! Propozycja wysłana.');
                setTimeout(() => {
                    setSelectedItem(null); // Zamknij modal
                    setExchangeStatus('');
                }, 2000);
            } else {
                const err = await response.text();
                setExchangeStatus(`Błąd: ${err}`);
            }
        } catch (e) {
            setExchangeStatus('Błąd sieci.');
        }
    };

    if (!token) return <div>Zaloguj się.</div>;
    if (loading) return <div>Ładowanie...</div>;

    return (
        <div style={{ padding: '20px' }}>
            <h2>Giełda</h2>

            {/* Lista Kafelków */}
            <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(250px, 1fr))', gap: '20px' }}>
                {items.map(item => {
                    const isMine = item.ownerId === currentUserId;
                    // Pokazujemy tylko dostępne przedmioty innych osób (lub wszystkie, ale oznaczamy własne)

                    return (
                        <div key={item.id} style={{
                            border: isMine ? '2px solid blue' : '1px solid #ccc',
                            padding: '10px',
                            backgroundColor: '#fff',
                            position: 'relative'
                        }}>
                            {isMine && <span style={{position: 'absolute', top: 0, right: 0, background: 'blue', color: 'white', padding: '2px 5px', fontSize: '10px'}}>Twój</span>}

                            <h3>{item.name}</h3>
                            <p>{item.description}</p>
                            <p>Kategoria: {item.category}</p>

                            {item.available ? (
                                !isMine && (
                                    <button
                                        onClick={() => setSelectedItem(item)}
                                        style={{ background: '#444663', color: 'white', border: 'none', padding: '5px 10px', cursor: 'pointer' }}
                                    >
                                        Zaproponuj Wymianę
                                    </button>
                                )
                            ) : (
                                <span style={{color: 'red'}}>Niedostępny</span>
                            )}
                        </div>
                    );
                })}
            </div>

            {/* Modal Wymiany */}
            {selectedItem && (
                <div style={{
                    position: 'fixed', top: 0, left: 0, right: 0, bottom: 0,
                    background: 'rgba(0,0,0,0.5)', display: 'flex', justifyContent: 'center', alignItems: 'center'
                }}>
                    <div style={{ background: 'white', padding: '20px', borderRadius: '8px', minWidth: '400px' }}>
                        <h3>Wymiana za: {selectedItem.name}</h3>
                        <p>Wybierz swój przedmiot, który oferujesz w zamian:</p>

                        <select
                            value={offerItemId}
                            onChange={(e) => setOfferItemId(e.target.value)}
                            style={{ width: '100%', padding: '8px', marginBottom: '10px' }}
                        >
                            <option value="">-- Wybierz przedmiot --</option>
                            {myItems.map(my => (
                                <option key={my.id} value={my.id}>{my.name}</option>
                            ))}
                        </select>

                        {myItems.length === 0 && <p style={{color: 'red'}}>Nie masz żadnych dostępnych przedmiotów na wymianę! Dodaj coś w swoim panelu.</p>}

                        {exchangeStatus && <p>{exchangeStatus}</p>}

                        <div style={{ marginTop: '20px', display: 'flex', gap: '10px', justifyContent: 'flex-end' }}>
                            <button onClick={() => setSelectedItem(null)}>Anuluj</button>
                            <button
                                onClick={handleExchange}
                                disabled={!offerItemId}
                                style={{ background: '#444663', color: 'white', border: 'none', padding: '5px 15px' }}
                            >
                                Wyślij propozycję
                            </button>
                        </div>
                    </div>
                </div>
            )}
        </div>
    );
};

export default ItemsList;