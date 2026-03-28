package com.comp307.lab2.controller;

import com.comp307.lab2.entity.Book;
import com.comp307.lab2.service.BookService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Arrays;
import java.util.List;

@Controller
@RequestMapping("/books")
public class HomeController {

    private final BookService bookService;
    
    private static final List<String> CATEGORIES = Arrays.asList(
        "Fiction", "Non-Fiction", "Science", "Technology", 
        "History", "Biography", "Children", "Fantasy",
        "Mystery", "Romance", "Self-Help", "Business", "Art", "Other"
    );

    public HomeController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping
    public String listBooks(Model model) {
        model.addAttribute("books", bookService.getAllBooks());
        model.addAttribute("totalBooks", bookService.getAllBooks().size());
        return "list";
    }

    @GetMapping("/new")
    public String showAddForm(Model model) {
        model.addAttribute("book", new Book());
        model.addAttribute("categories", CATEGORIES);
        return "add";
    }

    @PostMapping("/save")
    public String saveBook(@Valid @ModelAttribute Book book, 
                          BindingResult result, 
                          RedirectAttributes redirectAttributes,
                          Model model) {
        if (result.hasErrors()) {
            model.addAttribute("categories", CATEGORIES);
            return "add";
        }
        
        try {
            bookService.createBook(book);
            redirectAttributes.addFlashAttribute("successMessage", "Book added successfully!");
        } catch (IllegalArgumentException e) {
            result.rejectValue("isbn", "error.book", e.getMessage());
            model.addAttribute("categories", CATEGORIES);
            return "add";
        }
        
        return "redirect:/books";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Book book = bookService.getBookById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid book Id:" + id));
        model.addAttribute("book", book);
        model.addAttribute("categories", CATEGORIES);
        return "edit";
    }

    @PostMapping("/update/{id}")
    public String updateBook(@PathVariable Long id,
                            @Valid @ModelAttribute Book book,
                            BindingResult result,
                            RedirectAttributes redirectAttributes,
                            Model model) {
        if (result.hasErrors()) {
            model.addAttribute("categories", CATEGORIES);
            return "edit";
        }

        try {
            bookService.updateBook(id, book);
            redirectAttributes.addFlashAttribute("successMessage", "Book updated successfully!");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }

        return "redirect:/books";
    }

    @GetMapping("/delete/{id}")
    public String deleteBook(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            bookService.deleteBook(id);
            redirectAttributes.addFlashAttribute("successMessage", "Book deleted successfully!");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/books";
    }

    @GetMapping("/search")
    public String searchBooks(@RequestParam(required = false) String keyword, Model model) {
        if (keyword != null && !keyword.isEmpty()) {
            List<Book> booksByTitle = bookService.searchByTitle(keyword);
            List<Book> booksByAuthor = bookService.searchByAuthor(keyword);
            booksByTitle.addAll(booksByAuthor);
            model.addAttribute("books", booksByTitle.stream().distinct().toList());
            model.addAttribute("keyword", keyword);
        } else {
            model.addAttribute("books", bookService.getAllBooks());
        }
        model.addAttribute("totalBooks", bookService.getAllBooks().size());
        return "list";
    }
}