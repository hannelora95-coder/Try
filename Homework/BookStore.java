package store;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Persistence;
import jakarta.persistence.TypedQuery;

import entities.Author;
import entities.Book;
import entities.StockStatus;

/**
 * Extended BookStore with author management and book-author association operations.
 */
public class BookStore implements AutoCloseable {

    private final EntityManagerFactory emf;
    private final EntityManager em;

    public BookStore(String persistenceUnitName) {
        this.emf = Persistence.createEntityManagerFactory(persistenceUnitName);
        this.em = emf.createEntityManager();
    }

    public Author addAuthor(String name, Date birthDate) {
        LocalDate bd = null;
        if (birthDate != null) {
            bd = Instant.ofEpochMilli(birthDate.getTime()).atZone(ZoneId.systemDefault()).toLocalDate();
        }
        Author a = new Author(null, name, bd, null);
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(a);
            em.flush();
            tx.commit();
            return a;
        } catch (RuntimeException ex) {
            if (tx.isActive()) {
                try { tx.rollback(); } catch (Exception ignored) {}
            }
            throw ex;
        }
    }

    public void removeAuthor(Author author) {
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Author managed = em.find(Author.class, author.getId());
            if (managed != null) {
                // detach associations first
                for (Book b : List.copyOf(managed.getBooks())) {
                    managed.getBooks().remove(b);
                    b.getAuthors().remove(managed);
                    em.merge(b);
                }
                em.remove(managed);
            }
            tx.commit();
        } catch (RuntimeException ex) {
            if (tx.isActive()) {
                try { tx.rollback(); } catch (Exception ignored) {}
            }
            throw ex;
        }
    }

    public Book addBook(String title, Author author) {
        Book b = new Book();
        b.setTitle(title);
        b.setStockStatus(StockStatus.UNKNOWN);
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(b);
            em.flush();
            // associate author if provided
            if (author != null) {
                assignAuthorToBook(author, b);
            }
            tx.commit();
            return b;
        } catch (RuntimeException ex) {
            if (tx.isActive()) {
                try { tx.rollback(); } catch (Exception ignored) {}
            }
            throw ex;
        }
    }

    public void assignAuthorToBook(Author author, Book book) {
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Author managedAuthor = em.find(Author.class, author.getId());
            Book managedBook = em.find(Book.class, book.getId());
            if (managedAuthor == null) {
                throw new IllegalArgumentException("Author not found: " + author.getId());
            }
            if (managedBook == null) {
                throw new IllegalArgumentException("Book not found: " + book.getId());
            }
            if (!managedBook.getAuthors().contains(managedAuthor)) {
                managedBook.getAuthors().add(managedAuthor);
                managedAuthor.getBooks().add(managedBook);
            }
            em.merge(managedBook);
            em.merge(managedAuthor);
            tx.commit();
        } catch (RuntimeException ex) {
            if (tx.isActive()) {
                try { tx.rollback(); } catch (Exception ignored) {}
            }
            throw ex;
        }
    }

    public void removeBook(Book book) {
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Book managed = em.find(Book.class, book.getId());
            if (managed != null) {
                // clear associations
                for (Author a : List.copyOf(managed.getAuthors())) {
                    managed.getAuthors().remove(a);
                    a.getBooks().remove(managed);
                    em.merge(a);
                }
                em.remove(managed);
            }
            tx.commit();
        } catch (RuntimeException ex) {
            if (tx.isActive()) {
                try { tx.rollback(); } catch (Exception ignored) {}
            }
            throw ex;
        }
    }

    public List<Book> getAllBooks() {
        TypedQuery<Book> q = em.createQuery("SELECT b FROM Book b ORDER BY b.id", Book.class);
        return q.getResultList();
    }

    public List<Author> getAllAuthors() {
        TypedQuery<Author> q = em.createQuery("SELECT a FROM Author a ORDER BY a.id", Author.class);
        return q.getResultList();
    }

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