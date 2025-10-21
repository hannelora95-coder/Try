package main.jpa;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import entities.Book;
import entities.StockStatus;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import jakarta.persistence.TypedQuery;
import utils.JpaUtils;

/**
 * Small runner that demonstrates creating and reading Book rows.
 * It mirrors the style used in your existing Main class.
 *
 * Note: This class expects the persistence unit name "testpu" (same as your other runner).
 */
public class MainBooks {
    public static void main(String[] args) {
        JpaUtils.withDbTransaction("testpu", em -> {
            deleteBookRecords(em);
            insertBooks(em);
            selectBookRecords(em);
        });
    }

    private static void deleteBookRecords(EntityManager em) {
        System.out.println("Removing all books.");
        Query q = em.createQuery("DELETE FROM Book b");
        int removed = q.executeUpdate();
        System.out.printf("%d books removed.%n", removed);
    }

    private static void insertBooks(EntityManager em) {
        System.out.println("Inserting some books.");

        Book b1 = new Book(null, "Domain-Driven Design", "Eric Evans", LocalDate.of(2003, 8, 30),
                560, new BigDecimal("49.99"), StockStatus.IN_STOCK);
        Book b2 = new Book(null, "Effective Java", "Joshua Bloch", LocalDate.of(2018, 1, 6),
                416, new BigDecimal("54.99"), StockStatus.IN_STOCK);
        Book b3 = new Book(null, "Clean Code", "Robert C. Martin", LocalDate.of(2008, 8, 1),
                464, new BigDecimal("42.50"), StockStatus.OUT_OF_STOCK);
        Book b4 = new Book(null, "Untitled Future Book", "Jane Doe", null,
                null, null, StockStatus.UNKNOWN);

        em.persist(b1);
        em.persist(b2);
        em.persist(b3);
        em.persist(b4);

        em.flush();

        System.out.println("Inserted books with generated IDs:");
        System.out.printf("b1.id=%s, b2.id=%s, b3.id=%s, b4.id=%s%n", b1.getId(), b2.getId(), b3.getId(), b4.getId());
    }

    private static void selectBookRecords(EntityManager em) {
        TypedQuery<Book> q = em.createQuery("SELECT b FROM Book b ORDER BY b.id", Book.class);
        List<Book> books = q.getResultList();
        System.out.println();
        for (Book b : books) {
            System.out.println(b);
        }
        System.out.println();
    }
}