package com.geekyhacker.httpexchange;

import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;

@Service
public class BookService {

    private final BookClient client;

    public BookService(BookClient client) {
        this.client = client;
    }

    public Optional<Book> find(long id) {
        try {
            return Optional.of(client.findById(id));
        } catch (HttpClientErrorException.NotFound e) {
            return Optional.empty();
        }
    }
}
