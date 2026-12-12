package net.deanasdogs.crypticCrossword

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class CrypticCrosswordApplication

/**
 * Application entry point.
 */
// The spread is the standard Spring Boot idiom; copying `args` once at startup costs nothing.
@Suppress("SpreadOperator")
fun main(args: Array<String>) {
    runApplication<CrypticCrosswordApplication>(*args)
}
