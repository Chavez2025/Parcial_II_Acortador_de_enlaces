import React, { useState } from 'react'
import './LinkShortenerForm.css'

function LinkShortenerForm({ onLinkCreated }) {
  const [formData, setFormData] = useState({
    enlaceOriginal: '',
    enlaceImagen: '',
    descripcion: ''
  })
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')
  const [shortLink, setShortLink] = useState('')

  const handleInputChange = (e) => {
    const { name, value } = e.target
    setFormData(prev => ({
      ...prev,
      [name]: value
    }))
    // Limpiar mensajes al escribir
    setError('')
    setSuccess('')
  }

  const handleSubmit = async (e) => {
    e.preventDefault()
    setLoading(true)
    setError('')
    setSuccess('')
    setShortLink('')

    try {
      // Validaciones en cliente
      if (!formData.enlaceOriginal.trim()) {
        throw new Error('El enlace original es requerido')
      }

      if (!formData.enlaceImagen.trim()) {
        throw new Error('El enlace de imagen es requerido')
      }

      if (!formData.descripcion.trim()) {
        throw new Error('La descripción es requerida')
      }

      // Validar que sean URLs
      new URL(formData.enlaceOriginal)
      new URL(formData.enlaceImagen)

      // Validar descripción: mínimo 5 palabras, máximo 500 caracteres
      const palabras = formData.descripcion.trim().split(/\s+/).length
      if (palabras < 5) {
        throw new Error(`La descripción debe tener mínimo 5 palabras (actualmente tiene ${palabras})`)
      }

      if (formData.descripcion.length > 500) {
        throw new Error(`La descripción debe tener máximo 500 caracteres (actualmente tiene ${formData.descripcion.length})`)
      }

      // Enviar al servidor
      const response = await fetch('/api/links', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json'
        },
        body: JSON.stringify(formData)
      })

      if (!response.ok) {
        const errorData = await response.json().catch(() => ({}))
        throw new Error(errorData.message || `Error ${response.status}`)
      }

      const createdLink = await response.json()

      const shortUrl = `${window.location.origin}/api/links/go/${createdLink.enlaceAcortado}`

      // Actualizar UI
      setSuccess(`✅ Enlace acortado listo: ${shortUrl}`)
      setShortLink(shortUrl)

      // Mostrar el enlace acortado en el mismo campo de enlace original
      setFormData(prev => ({
        ...prev,
        enlaceOriginal: shortUrl
      }))
      
      // Llamar callback para actualizar la lista
      onLinkCreated(createdLink)

    } catch (err) {
      setError(`❌ ${err.message}`)
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="form-container">
      <h2>Crear Nuevo Enlace Acortado</h2>

      <form onSubmit={handleSubmit} className="link-form">
        {/* Campo: Enlace Original */}
        <div className="form-group">
          <label htmlFor="enlaceOriginal">🔗 Enlace Original *</label>
          <input
            type="url"
            id="enlaceOriginal"
            name="enlaceOriginal"
            value={formData.enlaceOriginal}
            onChange={handleInputChange}
            placeholder="https://ejemplo-muy-largo.com/ruta/completa"
            required
            disabled={loading}
          />
          <small>
            Sugerencia: URLs largas (≥50 caracteres) se cachean en Redis para mejor rendimiento
          </small>
        </div>

        {/* Campo: Enlace Imagen */}
        <div className="form-group">
          <label htmlFor="enlaceImagen">🖼️ URL de Imagen *</label>
          <input
            type="url"
            id="enlaceImagen"
            name="enlaceImagen"
            value={formData.enlaceImagen}
            onChange={handleInputChange}
            placeholder="https://ejemplo.com/imagen.jpg"
            required
            disabled={loading}
          />
        </div>

        {/* Campo: Descripción */}
        <div className="form-group">
          <label htmlFor="descripcion">📝 Descripción *</label>
          <textarea
            id="descripcion"
            name="descripcion"
            value={formData.descripcion}
            onChange={handleInputChange}
            placeholder="Escribe una descripción con mínimo 5 palabras y máximo 500 caracteres..."
            rows="4"
            required
            disabled={loading}
          ></textarea>
          <small>
            Palabras: {formData.descripcion.trim().split(/\s+/).filter(w => w).length} / Min. 5
            | Caracteres: {formData.descripcion.length} / Max. 500
          </small>
        </div>

        {/* Mensajes */}
        {error && <div className="alert alert-error">{error}</div>}
        {success && <div className="alert alert-success">{success}</div>}

        {/* Código Acortado Generado */}
        {shortLink && (
          <div className="short-link-display">
            <label>Enlace Acortado Generado:</label>
            <div className="short-link-box">
              <code>{shortLink}</code>
              <button
                type="button"
                className="copy-btn"
                onClick={() => {
                  navigator.clipboard.writeText(shortLink)
                  alert('¡Enlace acortado copiado al portapapeles!')
                }}
              >
                📋 Copiar
              </button>
            </div>
          </div>
        )}

        {/* Botón Submit */}
        <button
          type="submit"
          className="submit-btn"
          disabled={loading}
        >
          {loading ? '⏳ Procesando...' : '🚀 ACORTAR'}
        </button>
      </form>
    </div>
  )
}

export default LinkShortenerForm
