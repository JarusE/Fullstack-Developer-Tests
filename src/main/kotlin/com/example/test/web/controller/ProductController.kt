package com.example.test.web.controller

import com.example.test.domain.model.Product
import com.example.test.domain.repo.ProductRepo
import com.example.test.domain.repo.VariantRepo
import jakarta.validation.constraints.NotBlank
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.*

/**
 * MVC controller exposing product management pages and HTMX fragments.
 *
 * Endpoints:
 * - GET "/" renders the main index page with an initially empty product list.
 * - GET "/products/partial" returns the table rows fragment populated from the DB.
 * - POST "/products" inserts a new product and returns updated rows fragment.
 * - DELETE "/products/{id}" removes a product and related variants, returning rows fragment.
 * - GET "/products/{id}/edit" renders a page to edit a single product and view variants.
 * - POST "/products/{id}" updates product fields, then re-renders the edit page.
 */
@Controller
class ProductController (
        private val products: ProductRepo,
        private val variants: VariantRepo
) {
    /** Renders the index page. The table rows are loaded lazily via HTMX. */
    @GetMapping("/")
    fun index(model: Model): String {
        model.addAttribute("products", emptyList<Product>())
        return "index"
    }

    /**
     * Returns the product rows fragment for partial page updates.
     * @param limit maximum number of rows (default 50)
     */
    @GetMapping("/products/partial", produces = ["text/html"])
    fun productsPartial(
        @RequestParam(defaultValue = "50") limit: Int,
        model: Model
    ): String {
        model.addAttribute("products", products.findAllLimited(limit))
        return "fragments/product-rows :: rows"
    }

    /** Creates a new product and returns the updated rows fragment. */
    @PostMapping("/products")
    fun addProduct(
        @RequestParam @NotBlank title: String,
        @RequestParam (required = false) vendor: String?,
        @RequestParam (required = false) handle: String?,
        model: Model
    ): String {
        products.insert(Product(null, null, title, handle, vendor))
        model.addAttribute("products", products.findAllLimited(50))
        return "fragments/product-rows :: rows"
    }

    /** Deletes a product (and its variants first) and returns the rows fragment. */
    @DeleteMapping("/products/{id}")
    fun delete(@PathVariable id: Long, model: Model): String {
        variants.deleteByProductId(id)
        products.deleteById(id)
        model.addAttribute("products", products.findAllLimited(50))
        return "fragments/product-rows :: rows"
    }

    /** Renders the edit page for a given product id, including its variants. */
    @GetMapping("/products/{id}/edit")
    fun editPage(@PathVariable id: Long, model: Model): String {
        val product = products.findById(id).orElse(null)
        model.addAttribute("product", product)
        model.addAttribute("variants", product?.let { variants.findByProductId(id) } ?: emptyList<Any>())
        return "edit"
    }

    /** Updates fields of a product and re-renders the edit page. */
    @PostMapping("/products/{id}")
    fun update(
        @PathVariable id: Long,
        @RequestParam title: String,
        @RequestParam(required = false) vendor: String?,
        @RequestParam(required = false) handle: String?,
        model: Model
    ): String {
        products.update(id, title, handle, vendor)
        val product = products.findById(id).orElse(null)
        model.addAttribute("product", product)
        model.addAttribute("variants", product?.let { variants.findByProductId(id) } ?: emptyList<Any>())
        return "edit"
    }
}