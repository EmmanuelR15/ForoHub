package com.alura.forohub.security;

import com.alura.forohub.entity.Usuario;
import com.alura.forohub.repository.UsuarioRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class SecurityFilter extends OncePerRequestFilter {

    private final TokenService tokenService;
    private final UsuarioRepository usuarioRepository;

    public SecurityFilter(TokenService tokenService, UsuarioRepository usuarioRepository) {
        this.tokenService = tokenService;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        System.out.println(">>> FILTER: " + request.getMethod() + " " + request.getRequestURI());
        
        var requestURI = request.getRequestURI();
        
        // Skip ALL processing for login endpoint - let it go directly to controller
        if (requestURI.equals("/login")) {
            System.out.println(">>> SKIPPING SECURITY FILTER FOR LOGIN");
            filterChain.doFilter(request, response);
            return;
        }
        
        var authHeader = request.getHeader("Authorization");
        
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            try {
                var token = authHeader.replace("Bearer ", "");
                var subject = tokenService.getSubject(token);
                
                if (subject != null) {
                    var usuario = usuarioRepository.findByEmail(subject).orElse(null);
                    if (usuario != null) {
                        var authentication = new UsernamePasswordAuthenticationToken(
                                usuario, 
                                null, 
                                usuario.getAuthorities()
                        );
                        SecurityContextHolder.getContext().setAuthentication(authentication);
                    }
                }
            } catch (Exception e) {
                // Si hay algún error con el token, simplemente continuamos sin autenticación
                // El filtro de seguridad se encargará de denegar el acceso si es necesario
            }
        }
        
        filterChain.doFilter(request, response);
    }
}
