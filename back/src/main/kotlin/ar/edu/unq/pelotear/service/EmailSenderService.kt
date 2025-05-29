package ar.edu.unq.pelotear.ar.edu.unq.pelotear.service

interface EmailSenderService {
    fun sendEmail(subject: String, htmlContent: String, recipient: String)
}