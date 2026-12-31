package project.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import project.entity.Book;
import project.repository.BookRepository;

import java.util.List;

@Service
public class BookService {

    @Autowired
    BookRepository bookRepository;

    public List<Book> getData()
    {
        return bookRepository.findAll();
    }

    public  Book saveData(Book book)
    {
        return bookRepository.save(book);
    }


    public Book getDataById(Long id)
    {
        return bookRepository.findById(id).orElseThrow(()->new RuntimeException("Book Not Found"));
    }

    public List<Book> getAllData(List<Book> book)
    {
        return bookRepository.saveAll(book);
    }

    public String getDelete(long id)
    {
        bookRepository.deleteById(id);
        return "Delete Data successfully...";

    }
}
