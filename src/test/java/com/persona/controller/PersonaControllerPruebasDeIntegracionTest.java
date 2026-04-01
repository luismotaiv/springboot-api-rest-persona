package com.persona.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.persona.modelo.Persona;

@SpringBootTest
@AutoConfigureMockMvc
public class PersonaControllerPruebasDeIntegracionTest {

	@Autowired
	private MockMvc mockMvc;
	
	@Autowired
	private ObjectMapper objectMapper;
	
	/*
	 * PRUEBAS DE INTEGRACION: COMPRUEBAN EL CORRECTO FUNCIONAMIENTO DE TODO
	 * EL FLUJO DE TRABAJO DE LA APP.
	 * 
	 * NO NECESITA LEVANTAR EL SERVIDOR, Y NO OCUPA RECURSOS COMO BASE DE DATOS
	 * ETC...
	 * */
	
	//PRUEBA DE INTEGRACION LISTAR PERSONAS
	@Test
	void listarPersonas() throws Exception {
		mockMvc.perform(get("/persona/v1/listar"))
		.andExpect(status().isOk());
	}
	
	//PRUEBA DE INTEGRACION OBTENER PERSONA POR ID
	@Test
	void obtenerPorIdPersonas() throws Exception {
		
		Persona persona = new Persona();
		persona.setNombre("Ana");
		persona.setTelefono("1234");
		
		String response = mockMvc.perform(post("/persona/v1")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(persona)))
				.andReturn()
				.getResponse()
				.getContentAsString();
		
		Persona creada = objectMapper.readValue(response, Persona.class);
		
		mockMvc.perform(get("/persona/v1/{id}", creada.getId()))
		.andExpect(status().isOk())
		.andExpect(jsonPath("$.nombre").value("Ana"))
		.andExpect(jsonPath("$.telefono").value("1234"));
	}
	
	//PRUEBA DE INTEGRACION AGREGAR NUEVA PERSONA
	@Test
	void agregarPersonas() throws Exception {
		Persona persona = new Persona();
		
		persona.setNombre("Juan");
		persona.setTelefono("235253");
		
		mockMvc.perform(post("/persona/v1")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(persona)))
		.andExpect(status().isCreated())
		.andExpect(jsonPath("$.nombre").value("Juan"))
		.andExpect(jsonPath("$.telefono").value("235253"));
	}
	
	//PRUEBA DE INTEGRACION MODIFICAR PERSONA POR ID
		@Test
		void modificarPersonas() throws Exception {
			
			Persona persona = new Persona();
			persona.setNombre("PABLO");
			persona.setTelefono("2346246");
			
			String response = mockMvc.perform(post("/persona/v1")
					.contentType(MediaType.APPLICATION_JSON)
					.content(objectMapper.writeValueAsString(persona)))
					.andReturn()
					.getResponse()
					.getContentAsString();
			
			Persona creada = objectMapper.readValue(response, Persona.class);
			creada.setNombre("PABLO EDITADO");
			creada.setTelefono("234624-6");
			
			mockMvc.perform(put("/persona/v1/{id}", creada.getId())
					.contentType(MediaType.APPLICATION_JSON)
					.content(objectMapper.writeValueAsString(creada)))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.nombre").value("PABLO EDITADO"))
			.andExpect(jsonPath("$.telefono").value("234624-6"));
		}
		
		//PRUEBA DE INTEGRACION ELIMINAR PERSONA POR ID
		@Test
		void eliminarPersona() throws Exception {
			Persona persona = new Persona();
			persona.setNombre("LUIS");
			persona.setTelefono("246346");
			
			String response = mockMvc.perform(post("/persona/v1")
					.contentType(MediaType.APPLICATION_JSON)
					.content(objectMapper.writeValueAsString(persona)))
					.andReturn()
					.getResponse()
					.getContentAsString();
			
			Persona creada = objectMapper.readValue(response, Persona.class);
			
			mockMvc.perform(delete("/persona/v1/{id}", creada.getId()))
			.andExpect(status().isOk());
			
			mockMvc.perform(get("/persona/v1/{id}", creada.getId()))
			.andExpect(status().isNotFound());
		}
}
