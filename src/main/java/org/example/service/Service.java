package org.example.service;

import java.util.List;

public interface Service<T, ID> {
    T getById(int id);
    List<T> getAll();
}
