package com.infy.taskmsystem.auth;

import java.io.IOException;

import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.infy.taskmsystem.user.CustomUserDetailsService;
import com.infy.taskmsystem.user.settings.TokenBlocklistRepository;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

	private final JwtService jwtService;
	private final CustomUserDetailsService userDetailsService;
	private final TokenBlocklistRepository tokenBlocklistRepository;

	public JwtAuthenticationFilter(JwtService jwtService, CustomUserDetailsService userDetailsService,
			TokenBlocklistRepository tokenBlocklistRepository) {

		this.jwtService = jwtService;
		this.userDetailsService = userDetailsService;
		this.tokenBlocklistRepository = tokenBlocklistRepository;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
			throws ServletException, IOException {

		String header = request.getHeader(HttpHeaders.AUTHORIZATION);

		if (header != null && header.startsWith("Bearer ")) {
			String token = header.substring(7);

			try {
				String email = jwtService.extractSubject(token);
				String jti = jwtService.extractJti(token);

				/* ✅ BLOCKLIST ENFORCEMENT */
				if (jti != null && tokenBlocklistRepository.existsById(jti)) {
					response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Session revoked. Please login again.");
					return;
				}

				if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {

					UserDetails userDetails = userDetailsService.loadUserByUsername(email);

					UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
							userDetails, null, userDetails.getAuthorities());

					authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

					SecurityContextHolder.getContext().setAuthentication(authentication);
				}

			} catch (Exception ignored) {
				// invalid / expired token → continue unauthenticated
			}
		}

		chain.doFilter(request, response);
	}
}
