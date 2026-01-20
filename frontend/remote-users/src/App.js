import React from 'react';
import ItemsList from "./ItemsList";


const App = () => (
    <div>
        <h1>Development Mode: Remote A</h1>
        {/* W trybie dev nie mamy tokena z Hosta, więc lista może być pusta lub rzucić błąd */}
        <ItemsList token={null} />
    </div>
);

export default App;