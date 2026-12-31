package project.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import project.entity.Book;

public interface BookRepository extends JpaRepository<Book, Long> {
}
