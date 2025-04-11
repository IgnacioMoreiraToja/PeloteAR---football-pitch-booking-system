package ar.edu.unq.pelotear

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.autoconfigure.domain.EntityScan
import org.springframework.boot.context.properties.ConfigurationPropertiesScan
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.boot.runApplication
import org.springframework.data.jpa.repository.config.EnableJpaRepositories

@SpringBootApplication
@ConfigurationPropertiesScan
@EntityScan(basePackages = ["ar.edu.unq.pelotear.model"])
@EnableJpaRepositories(basePackages = ["ar.edu.unq.pelotear.repositories"])
open class PelotearApplication

fun main(args: Array<String>) {
    runApplication<PelotearApplication>(*args)
}