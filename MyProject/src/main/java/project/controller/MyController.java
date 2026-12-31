package project.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;
import project.entity.Book;
import project.entity.Employee;
import project.service.BookService;
import project.service.EmployeeService;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api")
public class MyController {

    @Autowired
    BookService bookService;
    @Autowired
    EmployeeService employeeService;

    private  final PasswordEncoder passwordEncoder;
    private  final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;

    public MyController(PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager, SecurityContextRepository securityContextRepository) {
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.securityContextRepository = securityContextRepository;
    }

    @PostMapping("/save")
    public Book save(@RequestBody Book book)
    {
        return bookService.saveData(book);
    }
    @GetMapping("/get")
    public  List<Book> getdata()
    {
        return bookService.getData();
    }
    @PutMapping("/update/{id}")
    public ResponseEntity<?> updateBook(
            @PathVariable long id,
            @RequestBody Book updatedBook) {

        Book dataById = bookService.getDataById(id);

        if (dataById==null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Book not found with ID: " + id);
        }

        Book existingBook = dataById;

        existingBook.setAuthor(updatedBook.getAuthor());
        existingBook.setBookName(updatedBook.getBookName());
        existingBook.setCategory(updatedBook.getCategory());
        existingBook.setPrice(updatedBook.getPrice());
        existingBook.setPublisher(updatedBook.getPublisher());

        Book savedBook = bookService.saveData(existingBook);

        return ResponseEntity.ok(savedBook);
    }

    @GetMapping("/getdata/{id}")
    public  Book getdataById(@PathVariable long id)
    {
        return bookService.getDataById(id);
    }

    @PostMapping("/allsave")
    @PreAuthorize("hasRole('ADMIN')")
    public List<Book> getAll(@RequestBody  List<Book> book)
    {
        return bookService.getAllData(book);
    }

    @GetMapping("/csrfToken")

    public CsrfToken getTokrn(CsrfToken token)
    {
        return token;
    }

    @DeleteMapping("/delete/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getDeleteData(@PathVariable  long id)
    {
        bookService.getDelete(id);
        return ResponseEntity.ok("Delete Data Successfully....");
    }

    @PostMapping("/register")
    public ResponseEntity<?> getRegister(@RequestBody Employee employee)
    {
        Employee emp = new Employee();
        emp.setName(employee.getName());
        emp.setPassword(passwordEncoder.encode(employee.getPassword()));
        emp.setRole("ROLE_USER");
        emp.setMobileNumber(employee.getMobileNumber());
        emp.setEmailId(employee.getEmailId());
        employeeService.saveData(emp);
        return ResponseEntity.ok(" Registration Successfully....");
    }

    @PostMapping("/login")
    public ResponseEntity<?> getLogin(@RequestBody Map<String , String> map, HttpServletRequest request , HttpServletResponse response)
    {
        Authentication authenticate = authenticationManager
                .authenticate(new UsernamePasswordAuthenticationToken
                        (map.get("emailId"), map.get("password")));
        SecurityContext emptyContext = SecurityContextHolder.createEmptyContext();
        emptyContext.setAuthentication(authenticate);
        SecurityContextHolder.setContext(emptyContext);
        securityContextRepository.saveContext(emptyContext,request,response);
        return ResponseEntity.ok("Login Successfully: " + authenticate.getName());
    }

    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(Authentication authentication) {

        if (authentication == null) {
            return ResponseEntity.status(401).body("Not logged in");
        }

        Optional<Employee> byEmailId = employeeService.getByEmailId(authentication.getName());

        return ResponseEntity.ok(byEmailId);
    }
}
