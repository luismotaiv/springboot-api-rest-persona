package com.persona.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.persona.modelo.Persona;
import com.persona.repository.PersonaRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PersonaServiceImpl implements IPersonaService {
	
	//final creas constantes, el objeto sea inmutable.
	private final PersonaRepository repository;

	@Override
	public List<Persona> listaPersonas() {
		return (List<Persona>) repository.findAll();
	}

	@Override
	public Optional<Persona> getPersonaById(int id) {
		return repository.findById(id);
	}

	@Override
	public Persona savePersona(Persona persona) {
		repository.save(persona);
		return persona;
	}

	@Override
	public void deletePersona(int id) {
		repository.deleteById(id);
	}
}
