package com.geekyhacker.httpexchange;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.service.annotation.DeleteExchange;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;

@HttpExchange("/books")
public interface BookClient {

    @GetExchange("/{id}")
    Book findById(@PathVariable long id);

    @GetExchange
    List<Book> findByAuthor(@RequestParam String author);

    @PostExchange
    Book create(@RequestBody Book book);

    @DeleteExchange("/{id}")
    ResponseEntity<Void> delete(@PathVariable long id);
}
