package ar.edu.unq.pelotear

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.autoconfigure.domain.EntityScan
import org.springframework.boot.context.properties.ConfigurationPropertiesScan
import org.springframework.boot.runApplication
import org.springframework.context.annotation.ComponentScan
import org.springframework.data.jpa.repository.config.EnableJpaRepositories
import org.springframework.scheduling.annotation.EnableScheduling

@SpringBootApplication
@ConfigurationPropertiesScan
@EntityScan(basePackages = ["ar.edu.unq.pelotear.model"])
@EnableJpaRepositories(basePackages = ["ar.edu.unq.pelotear.repositories"])
@EnableScheduling
open class PelotearApplication

fun main(args: Array<String>) {
    runApplication<PelotearApplication>(*args)
}