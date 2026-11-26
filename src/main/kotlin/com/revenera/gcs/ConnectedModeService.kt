package com.revenera.gcs

import jakarta.annotation.PostConstruct
import jakarta.annotation.PreDestroy
import org.slf4j.LoggerFactory
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.ConfigurationPropertiesScan
import org.springframework.boot.runApplication
import org.springframework.scheduling.annotation.Scheduled

@ConfigurationPropertiesScan
@SpringBootApplication
class ConnectedModeService {

	private val logger = LoggerFactory.getLogger(ConnectedModeService::class.java)

	@PostConstruct
	fun postConstruct() {
		logger.info("Starting ${ConnectedModeService::class.java}")
	}

	@PreDestroy
	fun preDestroy() {
		logger.info("Stopping ${ConnectedModeService::class.java}")
	}

	@Scheduled(cron = "0 * * * * *")
	fun housekeeping() {
		logger.debug("housekeeping started...")
	}

	@Scheduled(cron = "*/10 * * * * *")
	fun serialization() {
		logger.debug("serialization started...")
	}
}

fun main(args: Array<String>) {
	runApplication<ConnectedModeService>(*args)
}
