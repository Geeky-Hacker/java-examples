package com.geekyhacker.spring.binder;

import java.util.ArrayList;
import java.util.List;

public class Form {

    private List<String> items = new ArrayList<>();

    public List<String> getItems() {
        return items;
    }

    public void setItems(List<String> items) {
        this.items = items;
    }
}
