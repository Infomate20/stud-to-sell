package com.studhelp.StudToSELL.service;

import com.studhelp.StudToSELL.dto.request.LoginRequest;
import com.studhelp.StudToSELL.dto.request.SignUpRequest;
import com.studhelp.StudToSELL.dto.response.JwtResponse;
import com.studhelp.StudToSELL.entity.Utilisateur;
import com.studhelp.StudToSELL.exception.BusinessException;
import com.studhelp.StudToSELL.repository.UtilisateurRepository;
import com.studhelp.StudToSELL.security.JwtUtil;
import com.studhelp.StudToSELL.security.UserPrincipal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Random;

@Service
@Transactional
public class AuthService {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private EmailService emailService;

    @Autowired
    private JwtUtil jwtUtil;

    public JwtResponse authenticateUser(LoginRequest loginRequest) {

        if (loginRequest.getEmail() == null || loginRequest.getMotDePasse() == null ||
                loginRequest.getEmail().isBlank() || loginRequest.getMotDePasse().isBlank()) {
            throw new IllegalArgumentException("Email et mot de passe sont requis.");
        }
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getEmail(),
                            loginRequest.getMotDePasse()
                    )
            );

            UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();

            String accessToken = jwtUtil.generateAccessToken(userPrincipal);
            String refreshToken = jwtUtil.generateRefreshToken(userPrincipal);

            return new JwtResponse(
                    accessToken,
                    refreshToken,
                    userPrincipal.getId(),
                    userPrincipal.getNom(),
                    userPrincipal.getUsername(),
                    userPrincipal.getRole()
            );
        } catch (BadCredentialsException e) {
            throw new RuntimeException("Email ou mot de passe incorrect.");
        } catch (DisabledException e) {
            throw new RuntimeException("Le compte est désactivé.");
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de l'authentification : " + e.getMessage());
        }
    }


    public String registerUser(SignUpRequest signUpRequest) {
        if (utilisateurRepository.existsByEmail(signUpRequest.getEmail())) {
            throw new BusinessException("Erreur : Cet email est déjà utilisé !");
        }

        // Créer le nouvel utilisateur
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setNom(signUpRequest.getNom());
        utilisateur.setEmail(signUpRequest.getEmail());
        utilisateur.setMotDePasse(passwordEncoder.encode(signUpRequest.getMotDePasse()));
        utilisateur.setRole(signUpRequest.getRole());
        utilisateur.setTelephone(signUpRequest.getTelephone());
        utilisateur.setEnable(false);
        String otpCode = generateOTP();
        utilisateur.setOtpCode(otpCode);
        utilisateur.setOtpExpiration(LocalDateTime.now().plusMinutes(15));

        utilisateurRepository.save(utilisateur);
        emailService.sendOTP(utilisateur.getEmail(), otpCode);

        return "Utilisateur enregistré avec succès !"+"\n"+
                "veiller consulter votre boite mail, copier le code et venir le soumettre pour activer votre compte";
    }

    public JwtResponse refreshToken(String refreshToken) {
        try {
            if (jwtUtil.isTokenExpired(refreshToken) || !jwtUtil.isRefreshToken(refreshToken)) {
                throw new BusinessException("Refresh token invalide ou expiré");
            }

            String username = jwtUtil.extractUsername(refreshToken);
            Utilisateur utilisateur = utilisateurRepository.findByEmail(username)
                    .orElseThrow(() -> new BusinessException("Utilisateur non trouvé"));

            UserDetails userDetails = UserPrincipal.create(utilisateur);
            String newAccessToken = jwtUtil.generateAccessToken(userDetails);
            String newRefreshToken = jwtUtil.generateRefreshToken(userDetails);

            return new JwtResponse(
                    newAccessToken,
                    newRefreshToken,
                    utilisateur.getId(),
                    utilisateur.getNom(),
                    utilisateur.getEmail(),
                    utilisateur.getRole()
            );

        } catch (Exception e) {
            throw new BusinessException("Erreur lors du rafraîchissement du token : " + e.getMessage());
        }
    }
    public String generateOTP(){
        Random random=new Random();
        int otp=100000 + random.nextInt(900000);
        return String.valueOf(otp);
    }

    public void verifySignupOtp(String email, String otpCode) {
        Utilisateur user = utilisateurRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));
        if (user.getEnable()) {
            throw new RuntimeException("Le compte est déjà activé.");
        }
        if (user.getOtpCode() == null || user.getOtpExpiration() == null) {
            throw new RuntimeException("Aucun OTP trouvé. Veuillez demander un nouveau code.");
        }
        if (!user.getOtpCode().equals(otpCode)) {
            throw new RuntimeException("OTP invalide.");
        }
        if (user.getOtpExpiration().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("OTP expiré. Veuillez demander un nouveau code.");
        }
        // OTP correct => activer le compte
        user.setEnable(true);
        user.setOtpCode(null); // Nettoyer l’OTP
        user.setOtpExpiration(null);
        utilisateurRepository.save(user);
    }

}