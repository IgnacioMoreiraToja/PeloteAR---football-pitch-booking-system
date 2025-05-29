package ar.edu.unq.pelotear.ar.edu.unq.pelotear.service.implementations

import ar.edu.unq.pelotear.ar.edu.unq.pelotear.service.EmailSenderService
import jakarta.mail.internet.MimeMessage
import org.springframework.mail.javamail.JavaMailSender
import org.springframework.mail.javamail.MimeMessageHelper
import org.springframework.stereotype.Service


@Service
class EmailSenderServiceImpl(
    private val mailSender: JavaMailSender
): EmailSenderService {
    override fun sendEmail(subject: String, htmlContent: String, recipient: String) {
        val message: MimeMessage = mailSender.createMimeMessage()
        val helper = MimeMessageHelper(message, true, "UTF-8")

        helper.setTo(recipient)
        helper.setSubject(subject)
        helper.setText(htmlContent, true) // El 'true' indica que es HTML
        helper.setFrom("pelotearsrl@gmail.com")

        mailSender.send(message)
    }
}