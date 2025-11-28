package com.embrollo.backend.service

import com.embrollo.backend.model.Usuario
import com.embrollo.backend.repository.UsuarioRepository
import io.mockk.every
import io.mockk.impl.annotations.InjectMockKs
import io.mockk.impl.annotations.MockK
import io.mockk.junit5.MockKExtension
import io.mockk.verify
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import java.util.*

@ExtendWith(MockKExtension::class)
class UsuarioServiceTest {

    @MockK
    private lateinit var usuarioRepository: UsuarioRepository

    @InjectMockKs
    private lateinit var usuarioService: UsuarioService

    @Test
    fun `listarUsuarios debe retornar lista completa de usuarios`() {

        val usuarios = listOf(
            Usuario(
                id = 1,
                nombre = "Juan Pérez",
                correo = "juan@test.com",
                clave = "123456",
                telefono = "123456789",
                generosFavoritos = "Acción,Drama"
            ),
            Usuario(
                id = 2,
                nombre = "María López",
                correo = "maria@test.com",
                clave = "abcdef",
                telefono = "987654321",
                generosFavoritos = "Comedia,Romance"
            )
        )
        every { usuarioRepository.findAll() } returns usuarios

        val resultado = usuarioService.listarUsuarios()

        assertThat(resultado).hasSize(2)
        assertThat(resultado[0].nombre).isEqualTo("Juan Pérez")
        assertThat(resultado[1].correo).isEqualTo("maria@test.com")
        verify(exactly = 1) { usuarioRepository.findAll() }
    }

    @Test
    fun `listarUsuarios debe retornar lista vacia cuando no hay usuarios`() {
        every { usuarioRepository.findAll() } returns emptyList()

        val resultado = usuarioService.listarUsuarios()

        assertThat(resultado).isEmpty()
        verify(exactly = 1) { usuarioRepository.findAll() }
    }

    @Test
    fun `registrarUsuario debe guardar usuario correctamente cuando correo no existe`() {
        val nuevoUsuario = Usuario(
            nombre = "Carlos Ruiz",
            correo = "carlos@test.com",
            clave = "password123",
            telefono = "555123456",
            generosFavoritos = "Ciencia Ficción,Thriller"
        )
        val usuarioGuardado = nuevoUsuario.copy(id = 1)

        every { usuarioRepository.existsByCorreo("carlos@test.com") } returns false
        every { usuarioRepository.save(nuevoUsuario) } returns usuarioGuardado

        val resultado = usuarioService.registrarUsuario(nuevoUsuario)

        assertThat(resultado.id).isEqualTo(1)
        assertThat(resultado.nombre).isEqualTo("Carlos Ruiz")
        assertThat(resultado.correo).isEqualTo("carlos@test.com")
        verify(exactly = 1) { usuarioRepository.existsByCorreo("carlos@test.com") }
        verify(exactly = 1) { usuarioRepository.save(nuevoUsuario) }
    }

    @Test
    fun `registrarUsuario debe lanzar RuntimeException cuando correo ya existe`() {
        val usuario = Usuario(
            nombre = "Usuario Duplicado",
            correo = "duplicado@test.com",
            clave = "123456"
        )
        every { usuarioRepository.existsByCorreo("duplicado@test.com") } returns true

        val exception = assertThrows<RuntimeException> {
            usuarioService.registrarUsuario(usuario)
        }

        assertThat(exception.message).isEqualTo("El correo ya está registrado")
        verify(exactly = 1) { usuarioRepository.existsByCorreo("duplicado@test.com") }
        verify(exactly = 0) { usuarioRepository.save(any()) }
    }

    @Test
    fun `login debe retornar usuario cuando credenciales son correctas`() {

        val correo = "test@test.com"
        val clave = "password123"
        val usuarioEsperado = Usuario(
            id = 1,
            nombre = "Test User",
            correo = correo,
            clave = clave,
            telefono = "123456789"
        )

        every { usuarioRepository.findByCorreo(correo) } returns usuarioEsperado

        val resultado = usuarioService.login(correo, clave)

        assertThat(resultado).isNotNull
        assertThat(resultado?.id).isEqualTo(1)
        assertThat(resultado?.correo).isEqualTo(correo)
        assertThat(resultado?.nombre).isEqualTo("Test User")
        verify(exactly = 1) { usuarioRepository.findByCorreo(correo) }
    }

    @Test
    fun `login debe retornar null cuando correo no existe`() {
        val correo = "noexiste@test.com"
        val clave = "password123"

        every { usuarioRepository.findByCorreo(correo) } returns null

        val resultado = usuarioService.login(correo, clave)

        assertThat(resultado).isNull()
        verify(exactly = 1) { usuarioRepository.findByCorreo(correo) }
    }

    @Test
    fun `login debe retornar null cuando clave es incorrecta`() {

        val correo = "test@test.com"
        val claveCorrecta = "password123"
        val claveIncorrecta = "wrongpassword"
        val usuario = Usuario(
            id = 1,
            nombre = "Test User",
            correo = correo,
            clave = claveCorrecta
        )

        every { usuarioRepository.findByCorreo(correo) } returns usuario

        val resultado = usuarioService.login(correo, claveIncorrecta)

        assertThat(resultado).isNull()
        verify(exactly = 1) { usuarioRepository.findByCorreo(correo) }
    }

    @Test
    fun `login debe retornar null cuando clave es null o vacia`() {
        val correo = "test@test.com"
        val usuario = Usuario(
            id = 1,
            nombre = "Test User",
            correo = correo,
            clave = "password123"
        )

        every { usuarioRepository.findByCorreo(correo) } returns usuario

        val resultadoVacio = usuarioService.login(correo, "")

        assertThat(resultadoVacio).isNull()
    }

    @Test
    fun `obtenerPorId debe retornar usuario cuando existe`() {

        val id = 1L
        val usuario = Usuario(
            id = id,
            nombre = "Test User",
            correo = "test@test.com",
            clave = "123456"
        )
        every { usuarioRepository.findById(id) } returns Optional.of(usuario)

        val resultado = usuarioService.obtenerPorId(id)

        assertThat(resultado).isNotNull
        assertThat(resultado?.id).isEqualTo(id)
        assertThat(resultado?.nombre).isEqualTo("Test User")
        verify(exactly = 1) { usuarioRepository.findById(id) }
    }

    @Test
    fun `obtenerPorId debe retornar null cuando usuario no existe`() {

        val id = 999L
        every { usuarioRepository.findById(id) } returns Optional.empty()

        val resultado = usuarioService.obtenerPorId(id)

        assertThat(resultado).isNull()
        verify(exactly = 1) { usuarioRepository.findById(id) }
    }
}