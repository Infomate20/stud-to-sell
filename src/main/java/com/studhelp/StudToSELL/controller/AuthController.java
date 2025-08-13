package com.studhelp.StudToSELL.controller;

import com.studhelp.StudToSELL.dto.request.LoginRequest;
import com.studhelp.StudToSELL.dto.request.SignUpRequest;
import com.studhelp.StudToSELL.dto.request.VerifyOtpRequest;
import com.studhelp.StudToSELL.dto.response.JwtResponse;
import com.studhelp.StudToSELL.dto.response.MessageResponse;
import com.studhelp.StudToSELL.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:5173")
@Tag(name = "Authentification", description = "Endpoints d'authentification et inscription")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/signin")
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
        try {
            JwtResponse jwtResponse = authService.authenticateUser(loginRequest);
            return ResponseEntity.ok(jwtResponse);
        } catch (RuntimeException ex) {
            String msg = ex.getMessage();

            if (msg.contains("requis")) {
                return ResponseEntity
                        .status(HttpStatus.BAD_REQUEST)
                        .body(Map.of("error", msg));
            } else if (msg.contains("incorrect") || msg.contains("désactivé")) {
                return ResponseEntity
                        .status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", msg));
            } else {
                return ResponseEntity
                        .status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body(Map.of("error", "Erreur interne du serveur"));
            }
        }
    }


    @PostMapping("/signup")
    @Operation(summary = "Inscription", description = "Crée un nouveau compte utilisateur")
    @ApiResponse(responseCode = "200", description = "Inscription réussie")
    @ApiResponse(responseCode = "400", description = "Email déjà utilisé ou données invalides")
    public ResponseEntity<MessageResponse> registerUser(@Valid @RequestBody SignUpRequest signUpRequest) {
        String message = authService.registerUser(signUpRequest);
        return ResponseEntity.ok(new MessageResponse(message));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Rafraîchir le token", description = "Génère un nouveau token d'accès à partir du refresh token")
    @ApiResponse(responseCode = "200", description = "Token rafraîchi avec succès")
    @ApiResponse(responseCode = "401", description = "Refresh token invalide")
    public ResponseEntity<JwtResponse> refreshToken(@RequestBody Map<String, String> request) {
        String refreshToken = request.get("refreshToken");
        JwtResponse jwtResponse = authService.refreshToken(refreshToken);
        return ResponseEntity.ok(jwtResponse);
    }

    @PostMapping("/verify-signup")
    @Operation(summary = "Vérifier OTP pour activer le compte", description = "Valide le code OTP reçu par email")
    @ApiResponse(responseCode = "200", description = "Compte activé avec succès")
    @ApiResponse(responseCode = "400", description = "OTP invalide ou expiré")
    public ResponseEntity<MessageResponse> verifySignup(@RequestBody VerifyOtpRequest request) {
        authService.verifySignupOtp(request.getEmail(), request.getOtpCode());
        return ResponseEntity.ok(new MessageResponse("Compte activé avec succès !"));
    }

    @PostMapping("/logout")
    @Operation(summary = "Déconnexion", description = "Déconnecte l'utilisateur (côté client)")
    public ResponseEntity<MessageResponse> logoutUser() {

        return ResponseEntity.ok(new MessageResponse("Déconnexion réussie"));
    }
}