package com.revenera.gcs

import jakarta.annotation.PostConstruct
import jakarta.annotation.PreDestroy
import org.slf4j.LoggerFactory
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.ConfigurationPropertiesScan
import org.springframework.boot.runApplication
import org.springframework.context.annotation.Bean
import org.springframework.scheduling.annotation.Scheduled
import kotlin.time.Duration.Companion.minutes

@ConfigurationPropertiesScan
@SpringBootApplication
class ConnectedModeService {

	@Bean
	fun ttlCache(): TtlCache = TtlCache(5.minutes)

	private val logger = LoggerFactory.getLogger(ConnectedModeService::class.java)

	@PostConstruct
	fun postConstruct() {
		logger.info("Starting ${this.javaClass.simpleName}")
	}

	@PreDestroy
	fun preDestroy() {
		logger.info("Stopping ${this.javaClass.simpleName}")
	}

	@Scheduled(cron = "0 * * * * *")
	fun housekeeping() {
		logger.debug("housekeeping started...")
	}

	@Scheduled(cron = "*/10 * * * * *")
	fun serialization() {
		logger.info("Housekeeping ${this.javaClass.simpleName}")
	}
}

fun main(args: Array<String>) {
	runApplication<ConnectedModeService>(*args)
}
