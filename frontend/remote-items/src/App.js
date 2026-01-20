import React, { useEffect, useState } from 'react';
import { BrowserRouter, Routes, Route, Link } from 'react-router-dom';
import keycloak from './keycloak';
import './styles.css';


const Home = () => <h2>Witamy w systemie wymiany kolekcjonerskiej!</h2>;

const App = () => {
    const [authenticated, setAuthenticated] = useState(false);
    const [init, setInit] = useState(false);

    useEffect(() => {
        keycloak.init({ onLoad: 'check-sso', checkLoginIframe: false }).then((auth) => {
            setAuthenticated(auth);
            setInit(true);
        });
    }, []);

    const login = () => keycloak.login();
    const logout = () => keycloak.logout();

    if (!init) {
        return <div style={{padding: '20px'}}>Ładowanie systemu...</div>;
    }

    return (
        <BrowserRouter>
            <div>
                <nav className="navbar">
                    <h1>Collector Exchange</h1>
                    <div className="nav-links">
                        <Link to="/">Strona Główna</Link>
                        <Link to="/market">Giełda (Remote A)</Link>
                        {authenticated && <Link to="/dashboard">Mój Panel (Remote B)</Link>}
                    </div>

                    <div>
                        {authenticated ? (
                            <div style={{display: 'flex', alignItems: 'center', gap: '10px'}}>
                                <span>Witaj, {keycloak.tokenParsed?.preferred_username}</span>
                                <button className="btn-login" onClick={logout}>Wyloguj</button>
                            </div>
                        ) : (
                            <button className="btn-login" onClick={login}>Zaloguj / Rejestracja</button>
                        )}
                    </div>
                </nav>

                {/* --- CONTENT AREA (MIEJSCE NA MIKROFRONTENDY) --- */}
                <div className="container">
                    <Routes>
                        <Route path="/" element={<Home />} />
                        <Route path="/market" element={<div>Tu załadujemy Remote A</div>} />
                        <Route path="/dashboard" element={
                            authenticated ? <div>Tu załadujemy Remote B</div> : <div>Musisz się zalogować</div>
                        } />
                    </Routes>
                </div>
            </div>
        </BrowserRouter>
    );
};

export default App;