package com.escom.agpaa.services;

import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * Envío de correos automáticos por SMTP. El proveedor (Gmail, Mailtrap, MailHog)
 * se elige solo con variables de entorno; el código es el mismo.
 * Los envíos son asíncronos y nunca lanzan excepción: un fallo SMTP no tumba la operación.
 */
@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender sender;

    @Value("${app.mail.from}")
    private String from;

    @Value("${spring.mail.username:}")
    private String usuarioSmtp;

    /** Si se define, TODOS los correos se redirigen aquí (evita escribir a direcciones institucionales reales). */
    @Value("${app.mail.redirect-to:}")
    private String redirigirA;

    public EmailService(JavaMailSender sender) {
        this.sender = sender;
    }

    @Async
    public void enviar(String para, String asunto, String cuerpoHtml) {
        if (usuarioSmtp == null || usuarioSmtp.isBlank()) {
            log.info("[correo deshabilitado: falta MAIL_USER] Para={} Asunto={}", para, asunto);
            return;
        }
        String destino = (redirigirA != null && !redirigirA.isBlank()) ? redirigirA : para;
        try {
            MimeMessage msg = sender.createMimeMessage();
            MimeMessageHelper h = new MimeMessageHelper(msg, false, "UTF-8");
            h.setFrom(from);
            h.setTo(destino);
            h.setSubject("[AGPAA] " + asunto);
            String nota = destino.equals(para) ? "" :
                    "<p style='color:#888;font-size:12px'>(Destinatario original: " + para + ")</p>";
            h.setText(plantilla(asunto, cuerpoHtml + nota), true);
            sender.send(msg);
            log.info("Correo enviado a {} ({})", destino, asunto);
        } catch (Exception e) {
            log.warn("No se pudo enviar correo a {}: {}", destino, e.getMessage());
        }
    }

    private String plantilla(String titulo, String cuerpo) {
        return """
               <div style="font-family:Arial,sans-serif;max-width:560px;margin:auto;border:1px solid #ddd;border-radius:8px">
                 <div style="background:#6b0f1a;color:#fff;padding:14px 20px;border-radius:8px 8px 0 0">
                   <b>AGPAA · ESCOM IPN</b><br><span style="font-size:13px">%s</span>
                 </div>
                 <div style="padding:20px;color:#222;font-size:14px">%s</div>
                 <div style="padding:10px 20px;color:#999;font-size:11px">Mensaje automático, no responder.</div>
               </div>
               """.formatted(titulo, cuerpo);
    }
}
