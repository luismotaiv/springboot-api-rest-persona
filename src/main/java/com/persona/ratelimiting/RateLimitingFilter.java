package com.persona.ratelimiting;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.stereotype.Component;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class RateLimitingFilter implements Filter{
	
	//LA CLASE DEL MARCO DE COLLECIONES DE JAVA QUE PROPORCIONA UN MAPEO SEGURO DE SUBPROCESO
	private final Map<String, AtomicInteger> requestCount = new ConcurrentHashMap<>();
	private final int MAX_REQUEST = 3;
	private final long TIME_WINDOW = 60000;
	private long windowStart = System.currentTimeMillis();

	//FILTER CHAIN ES UNA API DE JAVA PARA INVOCAR FILTROS EN UNA CADENA.
	@Override
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
			throws IOException, ServletException {
		
		String clienteIP = ((HttpServletRequest) request).getRemoteAddr();
		
		long currentTime = System.currentTimeMillis();
		
		if (currentTime - windowStart > TIME_WINDOW) {
			windowStart = currentTime;
			requestCount.clear();
		}
		//ATOMIC INTEGER: SE USA PARA APLICACIONES COMO CONTADORES, Y DONDE SE TRABAJA
		//CON VARIOS HILOS AL MISMO TIEMPO, DERIVA DE NUMBER.
		requestCount.putIfAbsent(clienteIP, new AtomicInteger(0));
		
		int currentCount = requestCount.get(clienteIP).incrementAndGet();
		
		if (currentCount > MAX_REQUEST) {
			//STATUS SERVER 429 SE EMPLEA PARA ENVIAR SOLICITUDES DE RESPUESTA DE TIEMPO DETERMINADO
			((HttpServletResponse) response).setStatus(429);
			response.getWriter().write("DEMASIADAS SOLICITUDES INTENTE DE NUEVO EN UN MINUTO...");
			return;
		}
		chain.doFilter(request, response);
	}
}
