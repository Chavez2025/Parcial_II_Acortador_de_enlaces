import React from 'react'
import './LinksList.css'

function LinksList({ links, loading, onLinksUpdated }) {
  if (loading && links.length === 0) {
    return (
      <div className="list-container">
        <h2>📊 Historial de Enlaces</h2>
        <div className="loading">Cargando enlaces...</div>
      </div>
    )
  }

  return (
    <div className="list-container">
      <h2>📊 Historial de Enlaces ({links.length})</h2>

      {links.length === 0 ? (
        <div className="empty-state">
          <p>No hay enlaces creados aún</p>
          <small>Crea tu primer enlace acortado usando el formulario</small>
        </div>
      ) : (
        <div className="table-responsive">
          <table className="links-table">
            <thead>
              <tr>
                <th>Código</th>
                <th>Enlace Original</th>
                <th>Imagen</th>
                <th>Descripción</th>
              </tr>
            </thead>
            <tbody>
              {links.map((link, index) => (
                <tr key={link.id || index}>
                  <td className="code-cell">
                    <a
                      href={`/api/links/go/${link.enlaceAcortado}`}
                      target="_blank"
                      rel="noopener noreferrer"
                      title={`Ir al enlace acortado: /api/links/go/${link.enlaceAcortado}`}
                    >
                      <code>{`${window.location.origin}/api/links/go/${link.enlaceAcortado}`}</code>
                    </a>
                  </td>
                  <td className="url-cell">
                    <a 
                      href={link.enlaceOriginal} 
                      target="_blank" 
                      rel="noopener noreferrer"
                      title={link.enlaceOriginal}
                    >
                      {truncateUrl(link.enlaceOriginal)}
                    </a>
                  </td>
                  <td className="image-cell">
                    <img 
                      src={link.enlaceImagen} 
                      alt="Preview"
                      onError={(e) => {
                        e.target.src = 'https://via.placeholder.com/50?text=No%20Image'
                      }}
                    />
                  </td>
                  <td className="description-cell">
                    <span title={link.descripcion}>
                      {truncateText(link.descripcion, 50)}
                    </span>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  )
}

// Funciones utilitarias
function truncateUrl(url, maxLength = 40) {
  if (url.length > maxLength) {
    return url.substring(0, maxLength) + '...'
  }
  return url
}

function truncateText(text, maxLength = 60) {
  if (!text) return '-'
  if (text.length > maxLength) {
    return text.substring(0, maxLength) + '...'
  }
  return text
}

export default LinksList
