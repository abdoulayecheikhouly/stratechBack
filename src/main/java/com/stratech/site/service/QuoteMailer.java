package com.stratech.site.service;

import com.stratech.site.config.StratechProperties;
import com.stratech.site.domain.SiteSettings;
import com.stratech.site.dto.QuoteResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

/** Prévient l'équipe et le client après l'enregistrement. Un échec d'envoi ne fait jamais perdre la demande. */
@Component
public class QuoteMailer {

    private static final Logger log = LoggerFactory.getLogger(QuoteMailer.class);

    private final ObjectProvider<JavaMailSender> mailSender;
    private final SettingsService settings;
    private final StratechProperties properties;

    public QuoteMailer(ObjectProvider<JavaMailSender> mailSender, SettingsService settings,
                       StratechProperties properties) {
        this.mailSender = mailSender;
        this.settings = settings;
        this.properties = properties;
    }

    @Async
    @TransactionalEventListener
    public void onQuoteSubmitted(QuoteSubmittedEvent event) {
        JavaMailSender sender = mailSender.getIfAvailable();
        if (sender == null) {
            log.info("Messagerie non configurée : aucun e-mail envoyé pour {}", event.quote().number());
            return;
        }
        QuoteResponse quote = event.quote();
        SiteSettings site = settings.current();
        if (!site.getQuoteEmail().isBlank()) {
            send(sender, site.getQuoteEmail(), quote.email(), "Nouvelle demande " + quote.number(), summary(quote));
        }
        if (site.isQuoteAcknowledgement()) {
            send(sender, quote.email(), site.getQuoteEmail(), "Votre demande " + quote.number(), """
                    Bonjour %s,

                    Nous avons bien reçu votre demande %s. Nous revenons vers vous rapidement.

                    %s""".formatted(quote.customerName(), quote.number(), site.getSiteName()));
        }
    }

    private void send(JavaMailSender sender, String to, String replyTo, String subject, String text) {
        SimpleMailMessage message = new SimpleMailMessage();
        if (properties.mail().from() != null && !properties.mail().from().isBlank()) {
            message.setFrom(properties.mail().from());
        }
        if (replyTo != null && !replyTo.isBlank()) {
            message.setReplyTo(replyTo);
        }
        message.setTo(to);
        message.setSubject(subject);
        message.setText(text);
        try {
            sender.send(message);
        } catch (MailException exception) {
            log.error("E-mail « {} » non envoyé", subject, exception);
        }
    }

    private static String summary(QuoteResponse quote) {
        StringBuilder text = new StringBuilder()
                .append("Client : ").append(quote.customerName()).append('\n')
                .append("Entreprise : ").append(orDash(quote.company())).append('\n')
                .append("E-mail : ").append(quote.email()).append('\n')
                .append("Téléphone : ").append(orDash(quote.phone())).append('\n')
                .append("Domaine : ").append(orDash(quote.topic())).append("\n\n");
        quote.items().forEach(item -> text.append(item.quantity()).append(" x ").append(item.productName()).append('\n'));
        return text.append('\n').append(quote.message()).toString();
    }

    private static String orDash(String value) {
        return value == null || value.isBlank() ? "-" : value;
    }
}
