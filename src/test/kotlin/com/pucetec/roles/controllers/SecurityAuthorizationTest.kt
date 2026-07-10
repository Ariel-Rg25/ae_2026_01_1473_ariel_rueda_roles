package com.pucetec.roles.controllers

import com.pucetec.roles.config.SecurityConfig
import com.pucetec.roles.services.ParkingSpaceService
import com.pucetec.roles.services.TicketService
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.context.annotation.Import
import org.springframework.http.MediaType
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.mockito.Mockito.`when`
import org.mockito.ArgumentMatchers.any
import com.pucetec.roles.dto.CreateParkingSpaceRequest
import com.pucetec.roles.dto.ParkingSpaceResponse

@WebMvcTest(controllers = [ParkingSpaceController::class, TicketController::class])
@Import(SecurityConfig::class)
class SecurityAuthorizationTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @MockitoBean
    private lateinit var parkingSpaceService: ParkingSpaceService
    
    @MockitoBean
    private lateinit var ticketService: TicketService

    @Test
    fun `endpoint publico de disponibles retorna 200 sin token`() {
        mockMvc.perform(
            get("/parking-spaces/available")
        ).andExpect(status().isOk)
    }

    @Test
    fun `un USER no puede crear espacios y recibe 403`() {
        mockMvc.perform(
            post("/parking-spaces")
                .with(jwt().authorities(SimpleGrantedAuthority("ROLE_USER")))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"code":"A1"}""")
        ).andExpect(status().isForbidden)
    }

    @Test
    fun `un ADMIN si puede crear espacios`() {
        // Mockeamos la respuesta del servicio para que retorne algo y nos dé 201 Created
        val response = ParkingSpaceResponse(id = 1L, code = "A1", occupied = false)
        `when`(parkingSpaceService.createSpace(any(CreateParkingSpaceRequest::class.java))).thenReturn(response)

        mockMvc.perform(
            post("/parking-spaces")
                .with(jwt().authorities(SimpleGrantedAuthority("ROLE_ADMIN")))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"code":"A1"}""")
        ).andExpect(status().isCreated)
    }
    
    @Test
    fun `peticion sin token a ruta privada retorna 401 Unauthorized`() {
        mockMvc.perform(
            post("/parking-spaces")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"code":"A1"}""")
        ).andExpect(status().isUnauthorized)
    }
}
