package com.example.test.web.controller

import com.example.test.domain.repo.ProductRepo
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestParam

/**
 * MVC controller for the search page and its HTMX partial endpoint.
 *
 * Endpoints:
 * - GET "/search" renders the search page and shows initial results.
 * - GET "/products/search" returns only the table rows fragment based on query.
 */
@Controller
class SearchController(
    private val products: ProductRepo
) {


    /** Renders the search page with an initial list of products. */
    @GetMapping("/search")
    fun page(model: Model): String {
        model.addAttribute("products", products.findAllLimited(50))
        return "search"
    }

    /**
     * Returns the product rows fragment filtered by a case-insensitive search on title.
     * @param q free-text search query
     */
    @GetMapping("/products/search", produces = ["text/html"])
    fun partial(
        @RequestParam(defaultValue = "") q: String,
        model: Model
    ): String {
        model.addAttribute("products", products.searchByTitle(q, 50))
        return "fragments/product-rows :: rows"
    }
}