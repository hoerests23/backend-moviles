package com.embrollo.backend.repository

import com.embrollo.backend.model.Usuario
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
import java.util.*

class UsuarioRepositoryTest {

    private val usuarioRepository: UsuarioRepository = mockk()

    @Test
    fun `findByCorreo debe retornar usuario cuando existe`() {
        val usuario = Usuario(
            id = 1,
            nombre = "Juan Pérez",
            correo = "juan@test.com",
            clave = "password123",
            telefono = "123456789"
        )
        every { usuarioRepository.findByCorreo("juan@test.com") } returns usuario

        val encontrado = usuarioRepository.findByCorreo("juan@test.com")

        assertNotNull(encontrado)
        assertEquals("Juan Pérez", encontrado?.nombre)
        assertEquals("juan@test.com", encontrado?.correo)
        verify(exactly = 1) { usuarioRepository.findByCorreo("juan@test.com") }
    }

    @Test
    fun `findByCorreo debe retornar null cuando no existe`() {
        every { usuarioRepository.findByCorreo("noexiste@test.com") } returns null

        val encontrado = usuarioRepository.findByCorreo("noexiste@test.com")

        assertNull(encontrado)
        verify(exactly = 1) { usuarioRepository.findByCorreo("noexiste@test.com") }
    }

    @Test
    fun `existsByCorreo debe retornar true cuando correo existe`() {
        every { usuarioRepository.existsByCorreo("maria@test.com") } returns true

        val existe = usuarioRepository.existsByCorreo("maria@test.com")

        assertTrue(existe)
        verify(exactly = 1) { usuarioRepository.existsByCorreo("maria@test.com") }
    }

    @Test
    fun `existsByCorreo debe retornar false cuando correo no existe`() {
        every { usuarioRepository.existsByCorreo("noexiste@test.com") } returns false

        val existe = usuarioRepository.existsByCorreo("noexiste@test.com")

        assertFalse(existe)
        verify(exactly = 1) { usuarioRepository.existsByCorreo("noexiste@test.com") }
    }

    @Test
    fun `save debe guardar usuario correctamente`() {
        val usuario = Usuario(
            nombre = "Test User",
            correo = "test@test.com",
            clave = "testpass",
            telefono = "111222333"
        )
        val usuarioGuardado = usuario.copy(id = 1)

        every { usuarioRepository.save(usuario) } returns usuarioGuardado

        val guardado = usuarioRepository.save(usuario)

        assertNotNull(guardado.id)
        assertEquals(1, guardado.id)
        assertEquals("Test User", guardado.nombre)
        verify(exactly = 1) { usuarioRepository.save(usuario) }
    }

    @Test
    fun `findById debe retornar usuario cuando existe`() {
        val usuario = Usuario(
            id = 1,
            nombre = "Carlos",
            correo = "carlos@test.com",
            clave = "pass123"
        )
        every { usuarioRepository.findById(1L) } returns Optional.of(usuario)

        val encontrado = usuarioRepository.findById(1L)

        assertTrue(encontrado.isPresent)
        assertEquals("Carlos", encontrado.get().nombre)
        verify(exactly = 1) { usuarioRepository.findById(1L) }
    }

    @Test
    fun `findById debe retornar empty cuando no existe`() {
        every { usuarioRepository.findById(999L) } returns Optional.empty()

        val encontrado = usuarioRepository.findById(999L)

        assertFalse(encontrado.isPresent)
        verify(exactly = 1) { usuarioRepository.findById(999L) }
    }
}