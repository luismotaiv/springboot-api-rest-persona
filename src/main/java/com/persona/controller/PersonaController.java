package com.persona.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.persona.modelo.Persona;
import com.persona.service.IPersonaService;

import lombok.RequiredArgsConstructor;

@CrossOrigin(origins = "http://localhost:4200", maxAge = 3600)
@RestController
@RequestMapping({"/persona/v1"})
@RequiredArgsConstructor
public class PersonaController {
	
	private final IPersonaService service;
	
	//ENDPOINT, RECURSO GET: http://localhost:7575/persona/v1/listar
	@GetMapping("listar")
	public ResponseEntity<List<Persona>> listPersonas() {
		List<Persona> personas = (List<Persona>) service.listaPersonas();
		return ResponseEntity.ok(personas);
	}
	
	@GetMapping("/{id}")
	public ResponseEntity<Persona> getPersonaById(@PathVariable int id) {
		Optional<Persona> persona = service.getPersonaById(id);
		
		if (persona.isPresent()) {
			//RETURN SERVER STATUS HTTP 200 OK
			return ResponseEntity.ok(persona.get());
		} else {
			//RETURN SERVER STATUS HTTP 404
			return ResponseEntity.notFound().build();
		}
	}
	
	
	@PostMapping										// {FORMAT JSON}
	public ResponseEntity<Persona> agregarPersona(@RequestBody Persona persona) {
		persona = service.savePersona(persona);
		//RETURN STATUS SERVER HTTP 201 OK
		return new ResponseEntity<>(persona, HttpStatus.CREATED);
	}
	
	@PutMapping("/{id}")
	public ResponseEntity<Persona> modificarPersona(@RequestBody Persona persona, @PathVariable int id) {
		persona.setId(id);
		persona = service.savePersona(persona);
		
		//RETURN STATUS SERVER HTTP 201 OK
		return new ResponseEntity<>(persona, HttpStatus.CREATED);
	}
	
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> eliminarPersona(@PathVariable int id) {
		Optional<Persona> persona = service.getPersonaById(id);
		if (persona.isPresent()) {
			service.deletePersona(id);
			//RETURN STATUS SERVER 200 OK
			return ResponseEntity.ok().build();
		} else {
			//RETURN STATUS SERVER 404 NOT FOUND
			return ResponseEntity.notFound().build();
		}
	}
}
