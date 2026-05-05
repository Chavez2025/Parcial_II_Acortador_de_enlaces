import React, { useState, useEffect } from 'react'
import './App.css'
import LinkShortenerForm from './components/LinkShortenerForm'
import LinksList from './components/LinksList'

function App() {
  const [links, setLinks] = useState([])
  const [loading, setLoading] = useState(false)

  // Cargar enlaces al montar el componente
  useEffect(() => {
    fetchLinks()
  }, [])

  const fetchLinks = async () => {
    try {
      setLoading(true)
      const response = await fetch('/api/links')
      if (response.ok) {
        const data = await response.json()
        setLinks(data)
      }
    } catch (error) {
      console.error('Error al cargar enlaces:', error)
    } finally {
      setLoading(false)
    }
  }

  const handleLinkCreated = (newLink) => {
    // Agregar el nuevo enlace al inicio de la lista
    setLinks([newLink, ...links])
  }

  return (
    <div className="app-container">
      <header className="app-header">
        <h1>🔗 Acortador de Enlaces</h1>
        <p>Implementacion de un acortador de enlaces</p>
      </header>

      <main className="app-main">
        {/* Sección del formulario */}
        <section className="form-section">
          <LinkShortenerForm onLinkCreated={handleLinkCreated} />
        </section>

        {/* Sección de lista de enlaces */}
        <section className="list-section">
          <LinksList 
            links={links} 
            loading={loading}
            onLinksUpdated={fetchLinks}
          />
        </section>
      </main>

      <footer className="app-footer">
        <p>
          Acortador de Enlaces
        </p>
      </footer>
    </div>
  )
}

export default App
