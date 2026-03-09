package com.alura.forohub.controller;

import com.alura.forohub.dto.DatosAutenticacion;
import com.alura.forohub.dto.DatosTokenJWT;
import com.alura.forohub.entity.Usuario;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/login")
public class AutenticacionController {

    private final AuthenticationManager authenticationManager;
    private final com.alura.forohub.security.TokenService tokenService;

    public AutenticacionController(AuthenticationManager authenticationManager, com.alura.forohub.security.TokenService tokenService) {
        this.authenticationManager = authenticationManager;
        this.tokenService = tokenService;
    }

    @PostMapping
    public ResponseEntity<DatosTokenJWT> autenticar(@RequestBody @Valid DatosAutenticacion datos) {
        var authenticationToken = new UsernamePasswordAuthenticationToken(datos.email(), datos.password());
        var authentication = authenticationManager.authenticate(authenticationToken);
        
        var usuario = (Usuario) authentication.getPrincipal();
        var tokenJWT = tokenService.generarToken(usuario);
        
        return ResponseEntity.ok(new DatosTokenJWT(tokenJWT));
    }
}

