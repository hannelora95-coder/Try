package main.jpa;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

import entities.Author;
import entities.Book;
import entities.StockStatus;
import store.BookStore;

/**
 * Command-line app that exercises author and book operations.
 */
public class AuthorBookApp {
    public static void main(String[] args) {
        try (BookStore store = new BookStore("testpu")) {
            // Add authors
            Author a1 = store.addAuthor("Eric Evans", Date.from(LocalDate.of(1960, 1, 1).atStartOfDay(ZoneId.systemDefault()).toInstant()));
            Author a2 = store.addAuthor("Joshua Bloch", null);

            System.out.printf("Added authors: %s (id=%d), %s (id=%d)%n", a1.getName(), a1.getId(), a2.getName(), a2.getId());

            // Add a book with one author
            Book b1 = store.addBook("Domain-Driven Design", a1);
            b1.setPrice(new BigDecimal("49.99"));
            b1.setPublishedAt(LocalDate.of(2003, 8, 30));
            // persist changes
            store.assignAuthorToBook(a1, b1); // ensure association set (addBook already did if author provided)

            Book b2 = store.addBook("Effective Java", a2);
            b2.setPrice(new BigDecimal("54.99"));
            b2.setPublishedAt(LocalDate.of(2018, 1, 6));

            System.out.println("Books after creation:");
            for (Book b : store.getAllBooks()) {
                System.out.println(b);
            }

            // Assign second author to first book
            store.assignAuthorToBook(a2, b1);
            System.out.println("After assigning second author to first book:");
            for (Book b : store.getAllBooks()) {
                System.out.println(b + " authors=" + b.getAuthors());
            }

            // Remove a book
            store.removeBook(b2);
            System.out.println("After removing second book:");
            for (Book b : store.getAllBooks()) {
                System.out.println(b + " authors=" + b.getAuthors());
            }

            // Remove an author
            store.removeAuthor(a2);
            System.out.println("After removing author 2:");
            List<Author> authors = store.getAllAuthors();
            for (Author a : authors) {
                System.out.println(a + " books=" + a.getBooks());
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}