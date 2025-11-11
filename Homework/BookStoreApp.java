package main.jpa;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import entities.Book;
import entities.StockStatus;
import store.BookStore;

/**
 * Command-line application that tests the BookStore class.
 *
 * This runner is placed next to the other Homework files. For JPA to find persistence.xml
 * at runtime you typically want the persistence descriptor under src/main/resources/META-INF,
 * but this file shows the application runner you requested.
 */
public class BookStoreApp {
    public static void main(String[] args) {
        try (BookStore store = new BookStore("testpu")) {
            // create sample books
            Book b1 = new Book(null, "Domain-Driven Design", "Eric Evans", LocalDate.of(2003, 8, 30),
                    560, new BigDecimal("49.99"), StockStatus.IN_STOCK);
            Book b2 = new Book(null, "Effective Java", "Joshua Bloch", LocalDate.of(2018, 1, 6),
                    416, new BigDecimal("54.99"), StockStatus.IN_STOCK);

            int id1 = store.addBook(b1);
            int id2 = store.addBook(b2);

            System.out.printf("Added books with ids: %d, %d%n", id1, id2);

            List<Book> all = store.getAllBooks();
            System.out.println("All books in store:");
            for (Book b : all) {
                System.out.println(b);
            }

            // remove first book and show remaining
            store.removeBookById(id1);
            System.out.printf("Removed book with id %d%n", id1);

            all = store.getAllBooks();
            System.out.println("Books after removal:");
            for (Book b : all) {
                System.out.println(b);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}