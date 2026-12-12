package net.deanasdogs.crypticCrossword.controllers

import org.springframework.stereotype.Controller
import org.springframework.web.bind.annotation.GetMapping

/**
 * Serves the home page, which only mounts the React root.
 */
@Controller
class HomePageController {
    /**
     * Returns the name of the Mustache view to render - Spring MVC resolves the view from the handler's return value,
     * so returning a constant is the idiom here.
     */
    @Suppress("FunctionOnlyReturningConstant")
    @GetMapping("/")
    fun home(): String = "homePage"
}
