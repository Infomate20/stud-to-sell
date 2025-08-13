package com.studhelp.StudToSELL.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.util.Random;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Value("${app.mail.from:singoyann@gmail.com}")
    private String fromEmail;

    public void envoyerEmailSimple(String destinataire, String sujet, String contenu) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(destinataire);
            message.setSubject(sujet);
            message.setText(contenu);

            mailSender.send(message);
        } catch (Exception e) {
            // Log l'erreur mais ne pas faire échouer l'opération principale
            System.err.println("Erreur lors de l'envoi d'email: " + e.getMessage());
        }
    }

    public void notifierNouvelleOffre(String emailAuteur, String titreAnnonce, Double montantOffre) {
        String sujet = "Nouvelle offre reçue - " + titreAnnonce;
        String contenu = String.format(
                "Bonjour,\n\n" +
                        "Vous avez reçu une nouvelle offre de %.2f € pour votre annonce \"%s\".\n\n" +
                        "Connectez-vous à votre compte pour consulter les détails.\n\n" +
                        "Cordialement,\n" +
                        "L'équipe Aménagement",
                montantOffre, titreAnnonce
        );

        envoyerEmailSimple(emailAuteur, sujet, contenu);
    }

    public void notifierReponseOffre(String emailProposeur, String titreAnnonce, String statut) {
        String sujet = "Réponse à votre offre - " + titreAnnonce;
        String contenu = String.format(
                "Bonjour,\n\n" +
                        "Votre offre pour l'annonce \"%s\" a été %s.\n\n" +
                        "Connectez-vous à votre compte pour consulter les détails.\n\n" +
                        "Cordialement,\n" +
                        "L'équipe Aménagement",
                titreAnnonce, statut.toLowerCase()
        );

        envoyerEmailSimple(emailProposeur, sujet, contenu);
    }

    public void sendOTP(String receiver, String otp){
        SimpleMailMessage otpmessage=new SimpleMailMessage();
        otpmessage.setTo(receiver);
        otpmessage.setSubject("Code OTP");
        otpmessage.setText("Votre OTP code est: "+otp+ "\n ce code expire dans 15 minutes.");
        mailSender.send(otpmessage);
    }
}