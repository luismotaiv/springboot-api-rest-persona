package com.persona.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.persona.modelo.Persona;
import com.persona.service.IPersonaService;

@WebMvcTest(PersonaController.class)
public class PersonaControllerPruebasUnitariasJUnitTest {

	@Autowired
	private MockMvc mockMvc;
	
	@MockitoBean
	private IPersonaService personaService;
	
	@Autowired
	private ObjectMapper objectMapper;
	
	private Persona persona1;
	private Persona persona2;
	
	@BeforeEach
	void init() {
		persona1 = new Persona(1,"Miguel","123456");
		persona2 = new Persona(2,"Arantza","34636");
	}
	
	/*
	 * PRUEBAS UNITARIAS: todos los metodos deben llevar la anotacion @Test
	 * */
	@Test
	@DisplayName("Debe listar todas las personas (GET /persona/v1/listar)")
	void listarPersonas() throws Exception {
		List<Persona> personas = Arrays.asList(persona1, persona2);
		when(personaService.listaPersonas()).thenReturn(personas);
		
		mockMvc.perform(get("/persona/v1/listar"))
		.andExpect(status().isOk())
		.andExpect(jsonPath("$.length()").value(2))
		.andExpect(jsonPath("$[0].nombre").value("Miguel"))
		.andExpect(jsonPath("$[0].telefono").value("123456"));
		
	}
	
	/*
	 * PRUEBAS UNITARIAS: todos los metodos deben llevar la anotacion @Test
	 * */
	@Test
	@DisplayName("Debe devolver el nombre de Persona por el id (GET /persona/v1/{id})")
	void getPersonas() throws Exception {
		when(personaService.getPersonaById(1)).thenReturn(Optional.of(persona1));
		
		mockMvc.perform(get("/persona/v1/{id}", 1))
		.andExpect(status().isOk())
		.andExpect(jsonPath("$.nombre").value("Miguel"));
	}
	
	@Test
	@DisplayName("Debe devolver status server 404 si no se encuentra la persona (GET /persona/v1/{id})")
	void listarPersonasPorIdNoExistente() throws Exception {
		when(personaService.getPersonaById(99)).thenReturn(Optional.empty());
		
		mockMvc.perform(get("/persona/v1/{id}", 99))
		.andExpect(status().isNotFound());
	}
	
	@Test
	@DisplayName("Debe modificar Persona (PUT /persona/v1{id})")
	void modificarPersona() throws Exception {
		Persona modificada = new Persona(1, "Miguel Editar", "34565");
		
		when(personaService.savePersona(any(Persona.class))).thenReturn(modificada);
		
		mockMvc.perform(put("/persona/v1/{id}",1)
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(modificada))
				)
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.nombre").value("Miguel Editar"))
			.andExpect(jsonPath("$.telefono").value("34565"));
	}
	
	@Test
	@DisplayName("Debe eliminar a la Persona (DELETE /persona/v1{id})")
	void eliminarPersona() throws Exception {
		when(personaService.getPersonaById(1)).thenReturn(Optional.of(persona1));
		
		doNothing().when(personaService).deletePersona(1);
		
		mockMvc.perform(delete("/persona/v1/{id}", 1))
		.andExpect(status().isOk());
	}
	
	@Test
	@DisplayName("Debe devolver 404 si intenta eliminar una persona no existente")
	void eliminarPersonaNoExistente() throws Exception {
		when(personaService.getPersonaById(99)).thenReturn(Optional.empty());
		
		mockMvc.perform(delete("/persona/v1/{id}", 99))
		.andExpect(status().isNotFound());
	}
	
}
