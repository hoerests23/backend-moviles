package com.embrollo.backend.controller

import com.embrollo.backend.model.Usuario
import com.embrollo.backend.service.UsuarioService
import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*

class UsuarioControllerTest {

    private val usuarioService: UsuarioService = mockk()
    private val controller = UsuarioController(usuarioService)

    @Test
    fun `debe listar todos los usuarios`() {
        val usuarios = listOf(
            Usuario(id = 1, nombre = "Juan", correo = "juan@test.com", clave = "123"),
            Usuario(id = 2, nombre = "Maria", correo = "maria@test.com", clave = "456")
        )
        every { usuarioService.listarUsuarios() } returns usuarios

        val resultado = controller.obtenerTodos()

        assertEquals(2, resultado.size)
        assertEquals("Juan", resultado[0].nombre)
        assertEquals("Maria", resultado[1].nombre)
    }

    @Test
    fun `debe registrar usuario correctamente`() {
        val usuario = Usuario(nombre = "Carlos", correo = "carlos@test.com", clave = "pass123")
        val usuarioGuardado = usuario.copy(id = 1)

        every { usuarioService.registrarUsuario(any()) } returns usuarioGuardado

        val resultado = controller.registrar(usuario)

        assertEquals(201, resultado.statusCode.value())
        val body = resultado.body as Usuario
        assertEquals(1, body.id)
        assertEquals("Carlos", body.nombre)
    }

    @Test
    fun `debe fallar registro con correo duplicado`() {
        val usuario = Usuario(nombre = "Test", correo = "duplicado@test.com", clave = "123")
        every { usuarioService.registrarUsuario(any()) } throws RuntimeException("El correo ya está registrado")

        val resultado = controller.registrar(usuario)

        assertEquals(400, resultado.statusCode.value())
    }

    @Test
    fun `debe hacer login exitoso`() {
        val usuario = Usuario(id = 1, nombre = "Test", correo = "test@test.com", clave = "pass123")
        every { usuarioService.login("test@test.com", "pass123") } returns usuario

        val loginRequest = LoginRequest("test@test.com", "pass123")
        val resultado = controller.login(loginRequest)

        assertEquals(200, resultado.statusCode.value())
        val body = resultado.body as Usuario
        assertEquals(1, body.id)
    }

    @Test
    fun `debe fallar login con credenciales incorrectas`() {
        every { usuarioService.login("test@test.com", "wrong") } returns null

        val loginRequest = LoginRequest("test@test.com", "wrong")
        val resultado = controller.login(loginRequest)

        assertEquals(401, resultado.statusCode.value())
    }
}