import React, { useEffect, useState } from 'react';

// --- PODKOMPONENT: FORMULARZ DODAWANIA ---
const AddItemForm = ({ token, onAdd }) => {
    const [name, setName] = useState('');
    const [category, setCategory] = useState('Inne');
    const [desc, setDesc] = useState('');

    const handleSubmit = async (e) => {
        e.preventDefault();
        try {
            const res = await fetch('http://localhost:8080/api/items', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json', 'Authorization': `Bearer ${token}` },
                body: JSON.stringify({ name, category, description: desc })
            });
            if(res.ok) {
                alert('Dodano przedmiot!');
                setName(''); setDesc('');
                if(onAdd) onAdd(); // Odśwież listę
            }
        } catch(e) { alert('Błąd'); }
    };

    return (
        <div style={{border: '1px solid #ccc', padding: '15px', marginBottom: '20px', borderRadius: '8px'}}>
            <h3>Dodaj nowy przedmiot</h3>
            <form onSubmit={handleSubmit} style={{display: 'flex', gap: '10px', flexWrap: 'wrap'}}>
                <input placeholder="Nazwa" value={name} onChange={e => setName(e.target.value)} required />
                <select value={category} onChange={e => setCategory(e.target.value)}>
                    <option>Klocki</option> <option>Monety</option> <option>Znaczki</option>
                    <option>Historyczne</option> <option>Karty</option> <option>Inne</option>
                </select>
                <input placeholder="Opis" value={desc} onChange={e => setDesc(e.target.value)} />
                <button type="submit" style={{background: '#444663', color: 'white', border: 'none', padding: '5px 15px'}}>Dodaj</button>
            </form>
        </div>
    );
};

// --- KOMPONENT GŁÓWNY ---
const UserDashboard = ({ token }) => {
    const [exchanges, setExchanges] = useState([]);
    const [myItemsIds, setMyItemsIds] = useState([]); // ID moich przedmiotów (żeby wiedzieć co jest do mnie)
    const currentUserId = JSON.parse(atob(token.split('.')[1])).sub;

    const refreshData = async () => {
        // 1. Pobierz moje przedmioty (GraphQL) - żeby wiedzieć, które wymiany dotyczą mnie
        const query = `query { users { id items { id } } }`;
        // ^ Uproszczenie: Pobieramy userów, znajdujemy siebie.
        // Lepiej byłoby query user(id: "JA"), ale w GraphQLu zrobiliśmy tylko findAll users.

        const resGql = await fetch('http://localhost:8080/graphql', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json', 'Authorization': `Bearer ${token}` },
            body: JSON.stringify({ query })
        });
        const dataGql = await resGql.json();
        const me = dataGql.data.users.find(u => u.id === currentUserId);
        const myIds = me ? me.items.map(i => i.id) : [];
        setMyItemsIds(myIds);

        // 2. Pobierz wszystkie wymiany (REST)
        // ZAKŁADAMY, ŻE DODAŁAŚ ENDPOINT GET /api/exchanges W PROCESS SERVICE!
        const resEx = await fetch('http://localhost:8080/api/exchanges', {
            headers: { 'Authorization': `Bearer ${token}` }
        });
        const dataEx = await resEx.json();
        setExchanges(dataEx);
    };

    useEffect(() => {
        if(token) refreshData();
    }, [token]);

    // Akcje
    const handleAccept = async (exchangeId) => {
        const res = await fetch(`http://localhost:8080/api/exchanges/${exchangeId}/accept`, {
            method: 'POST',
            headers: { 'Authorization': `Bearer ${token}` }
        });
        if(res.ok) { alert('Zaakceptowano!'); refreshData(); }
        else alert('Błąd akceptacji (może nie jesteś właścicielem?)');
    };

    const handleDownloadReport = () => {
        // Pobieranie pliku binarnego
        fetch('http://localhost:8080/api/reports/history/excel', {
            headers: { 'Authorization': `Bearer ${token}` }
        })
            .then(response => response.blob())
            .then(blob => {
                const url = window.URL.createObjectURL(blob);
                const a = document.createElement('a');
                a.href = url;
                a.download = "raport_wymian.xlsx";
                document.body.appendChild(a); // append for firefox
                a.click();
                a.remove();
            });
    };

    // Filtrowanie
    const incoming = exchanges.filter(ex => myItemsIds.includes(ex.requestedItemId) && ex.status === 'PENDING');
    const outgoing = exchanges.filter(ex => ex.initiatorId === currentUserId && ex.status === 'PENDING');
    const history = exchanges.filter(ex => ex.status === 'ACCEPTED' || ex.status === 'FAILED');

    return (
        <div style={{padding: '20px'}}>
            <h2>Mój Panel Użytkownika</h2>

            <AddItemForm token={token} onAdd={refreshData} />

            <div style={{marginBottom: '30px'}}>
                <button onClick={handleDownloadReport} style={{background: 'green', color: 'white', padding: '10px', border: 'none'}}>
                    Pobierz Raport Excel (Admin/Stats)
                </button>
            </div>

            <div style={{display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '20px'}}>

                {/* Otrzymane */}
                <div style={{background: '#eef', padding: '10px'}}>
                    <h3>Otrzymane Propozycje (Decyzja)</h3>
                    {incoming.length === 0 && <p>Brak nowych ofert.</p>}
                    {incoming.map(ex => (
                        <div key={ex.id} style={{background: 'white', padding: '10px', marginBottom: '10px', border: '1px solid blue'}}>
                            <p>Ktoś chce Twój przedmiot (ID: {ex.requestedItemId})</p>
                            <p>Oferuje w zamian: {ex.offeredItemId}</p>
                            <button onClick={() => handleAccept(ex.id)} style={{background: 'blue', color: 'white'}}>Akceptuj Wymianę</button>
                        </div>
                    ))}
                </div>

                {/* Wysłane */}
                <div style={{background: '#fee', padding: '10px'}}>
                    <h3>Twoje Wysłane Oferty (Czekają)</h3>
                    {outgoing.length === 0 && <p>Nic nie oferujesz.</p>}
                    {outgoing.map(ex => (
                        <div key={ex.id} style={{background: 'white', padding: '10px', marginBottom: '10px'}}>
                            <p>Chcesz zdobyć: {ex.requestedItemId}</p>
                            <p>Za Twój przedmiot: {ex.offeredItemId}</p>
                            <span>Status: Oczekiwanie...</span>
                        </div>
                    ))}
                </div>
            </div>

            <div style={{marginTop: '30px'}}>
                <h3>Historia Wymian</h3>
                <ul>
                    {history.map(ex => (
                        <li key={ex.id}>
                            {ex.id} - <strong>{ex.status}</strong> - {ex.createdAt}
                            {/* Tutaj można by dodać link do PDF, ale PDF jest w ReportService, a my mamy ID wymiany */}
                            {/* W prawdziwym systemie ReportService zapisałby URL PDFa w bazie ProcessService przy statusie ACCEPTED */}
                        </li>
                    ))}
                </ul>
            </div>
        </div>
    );
};

export default UserDashboard;