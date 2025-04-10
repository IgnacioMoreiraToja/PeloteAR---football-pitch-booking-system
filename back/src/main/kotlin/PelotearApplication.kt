package ar.edu.unq.pelotear

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
open class PelotearApplication

fun main(args: Array<String>) {
    runApplication<PelotearApplication>(*args)
}