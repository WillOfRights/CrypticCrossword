package net.deanasdogs.crypticCrossword

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class CrypticCrosswordApplication

/**
 * Application entry point. The spread operator is the standard Spring Boot idiom here, and copying `args` once at
 * startup costs nothing.
 */
@Suppress("SpreadOperator")
fun main(args: Array<String>) {
    runApplication<CrypticCrosswordApplication>(*args)
}
