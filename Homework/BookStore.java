package store;

import java.util.List;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Persistence;
import jakarta.persistence.TypedQuery;

import entities.Book;

/**
 * Simple JPA-backed BookStore that manages Book entities.
 *
 * Usage:
 *   BookStore store = new BookStore("testpu");
 *   int id = store.addBook(newBook);
 *   store.removeBookById(id);
 *   List<Book> books = store.getAllBooks();
 *   store.close(); // or use try-with-resources if converted to AutoCloseable
 */
public class BookStore implements AutoCloseable {

    private final EntityManagerFactory emf;
    private final EntityManager em;

    /**
     * Constructor: creates EntityManagerFactory / EntityManager for the given persistence unit.
     *
     * @param persistenceUnitName the persistence unit name (e.g. "testpu")
     */
    public BookStore(String persistenceUnitName) {
        this.emf = Persistence.createEntityManagerFactory(persistenceUnitName);
        this.em = emf.createEntityManager();
    }

    /**
     * Adds a new book into the database and returns its generated identifier.
     *
     * @param newBook the book to persist; its id will be set after successful persist/flush
     * @return generated id (primitive int)
     */
    public int addBook(Book newBook) {
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(newBook);
            // ensure id is generated
            em.flush();
            tx.commit();
            Integer id = newBook.getId();
            if (id == null) {
                throw new IllegalStateException("Book ID was not generated after persist");
            }
            return id;
        } catch (RuntimeException ex) {
            if (tx.isActive()) {
                try { tx.rollback(); } catch (Exception ignored) {}
            }
            throw ex;
        }
    }

    /**
     * Deletes the book with the given id if present.
     *
     * @param bookId id of the book to remove
     */
    public void removeBookById(int bookId) {
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Book found = em.find(Book.class, bookId);
            if (found != null) {
                em.remove(found);
            }
            tx.commit();
        } catch (RuntimeException ex) {
            if (tx.isActive()) {
                try { tx.rollback(); } catch (Exception ignored) {}
            }
            throw ex;
        }
    }

    /**
     * Returns all books present in the database.
     *
     * @return list of Book entities
     */
    public List<Book> getAllBooks() {
        TypedQuery<Book> q = em.createQuery("SELECT b FROM Book b ORDER BY b.id", Book.class);
        return q.getResultList();
    }

    /**
     * Close the EntityManager and EntityManagerFactory.
     */
    @Override
    public void close() {
        if (em != null && em.isOpen()) {
            try { em.close(); } catch (Exception ignored) {}
        }
        if (emf != null && emf.isOpen()) {
            try { emf.close(); } catch (Exception ignored) {}
        }
    }
}